package com.birikio.servis;

import com.birikio.model.Kullanici;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;

/**
 * Kayıt olma ve giriş yapma işlemleri.
 * Kullanıcılar bilgisayarda yerel bir dosyada saklanır: ~/.birikio/kullanicilar.txt
 * Şifreler SHA-256 + rastgele tuz (salt) ile hash'lenir; düz metin şifre hiçbir yere yazılmaz.
 */
public class KullaniciServisi {

    private final Path dosya;

    public KullaniciServisi() {
        this.dosya = Paths.get(System.getProperty("user.home"), ".birikio", "kullanicilar.txt");
    }

    /** Dosyada bütçe yerine bu yazıyorsa bütçe otomatik hesaplanır. */
    private static final String OTOMATIK = "OTO";

    /**
     * Yeni kullanıcı kaydeder. Bütçe sorulmaz: hesaba gelen paradan otomatik hesaplanır.
     * Hatalı girişlerde IllegalArgumentException fırlatır, mesajı doğrudan kullanıcıya gösterilir.
     */
    public Kullanici kayitOl(String kullaniciAdi, String sifre) {
        // Girdi kontrolleri
        if (kullaniciAdi == null || kullaniciAdi.isBlank()) {
            throw new IllegalArgumentException("Kullanıcı adı boş olamaz.");
        }
        if (kullaniciAdi.contains(";") || kullaniciAdi.contains(" ")) {
            throw new IllegalArgumentException("Kullanıcı adında boşluk veya ';' olamaz.");
        }
        if (sifre == null || sifre.length() < 6) {
            throw new IllegalArgumentException("Şifre en az 6 karakter olmalıdır.");
        }
        if (kullaniciBul(kullaniciAdi) != null) {
            throw new IllegalArgumentException("Bu kullanıcı adı zaten alınmış.");
        }

        String salt = saltUret();
        Kullanici kullanici = new Kullanici(kullaniciAdi.trim(), salt, hashle(sifre, salt));
        String satir = kullanici.getKullaniciAdi() + ";" + salt + ";" + kullanici.getSifreHash() + ";" + OTOMATIK;

        try {
            Files.createDirectories(dosya.getParent());
            Files.writeString(dosya, satir + System.lineSeparator(), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new IllegalStateException("Kullanıcı dosyasına yazılamadı: " + e.getMessage());
        }
        return kullanici;
    }

    /**
     * Kullanıcının aylık bütçesini elle belirler ve dosyaya kaydeder.
     * Hatalı girişte IllegalArgumentException, dosya hatasında IllegalStateException fırlatır.
     */
    public void butceGuncelle(Kullanici kullanici, String butceMetni) {
        double yeniButce = butceOku(butceMetni);
        butceAlaniniYaz(kullanici, String.valueOf(yeniButce));
        // Dosyaya yazma başarılı olduysa nesneyi de güncelle
        kullanici.setAylikButce(yeniButce);
        kullanici.setOtomatikButce(false);
    }

    /** Bütçeyi tekrar otomatik hesaplamaya döndürür. */
    public void butceyiOtomatikYap(Kullanici kullanici) {
        butceAlaniniYaz(kullanici, OTOMATIK);
        kullanici.setOtomatikButce(true);
    }

    /** Dosyadaki tüm satırları okur, sadece bu kullanıcının bütçe alanını değiştirir. */
    private void butceAlaniniYaz(Kullanici kullanici, String deger) {
        List<String> yeniSatirlar = new ArrayList<>();
        try {
            for (String satir : Files.readAllLines(dosya, StandardCharsets.UTF_8)) {
                String[] alanlar = satir.split(";");
                if (alanlar.length == 4 && alanlar[0].equals(kullanici.getKullaniciAdi())) {
                    yeniSatirlar.add(alanlar[0] + ";" + alanlar[1] + ";" + alanlar[2] + ";" + deger);
                } else {
                    yeniSatirlar.add(satir);
                }
            }
            Files.write(dosya, yeniSatirlar, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Kullanıcı dosyası güncellenemedi: " + e.getMessage());
        }
    }

    /** Bütçe metnini sayıya çevirir ve kontrol eder. "17.500" ve "17500,50" biçimleri kabul edilir. */
    private double butceOku(String butceMetni) {
        if (butceMetni == null || butceMetni.isBlank()) {
            throw new IllegalArgumentException("Aylık bütçe boş olamaz.");
        }
        double butce;
        try {
            butce = Double.parseDouble(butceMetni.trim().replace(".", "").replace(",", "."));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Aylık bütçe bir sayı olmalıdır. Örn: 25000");
        }
        if (Double.isNaN(butce) || Double.isInfinite(butce)) {
            throw new IllegalArgumentException("Aylık bütçe bir sayı olmalıdır. Örn: 25000");
        }
        if (butce <= 0) {
            throw new IllegalArgumentException("Aylık bütçe 0'dan büyük olmalıdır.");
        }
        if (butce > 10_000_000) {
            throw new IllegalArgumentException("Aylık bütçe en fazla 10.000.000 TL olabilir.");
        }
        return butce;
    }

    /** Kullanıcı adı ve şifre doğruysa kullanıcıyı, değilse null döndürür. */
    public Kullanici girisYap(String kullaniciAdi, String sifre) {
        Kullanici kullanici = kullaniciBul(kullaniciAdi);
        if (kullanici == null) {
            return null;
        }
        String girilenHash = hashle(sifre, kullanici.getSalt());
        if (girilenHash.equals(kullanici.getSifreHash())) {
            return kullanici;
        }
        return null;
    }

    private Kullanici kullaniciBul(String kullaniciAdi) {
        for (Kullanici kullanici : tumKullanicilar()) {
            if (kullanici.getKullaniciAdi().equalsIgnoreCase(kullaniciAdi.trim())) {
                return kullanici;
            }
        }
        return null;
    }

    private List<Kullanici> tumKullanicilar() {
        List<Kullanici> liste = new ArrayList<>();
        if (!Files.exists(dosya)) {
            return liste;
        }
        try {
            for (String satir : Files.readAllLines(dosya, StandardCharsets.UTF_8)) {
                String[] alanlar = satir.split(";");
                if (alanlar.length != 4) {
                    continue; // Bozuk satırı atla, programı çökertme
                }
                try {
                    if (alanlar[3].equals(OTOMATIK)) {
                        liste.add(new Kullanici(alanlar[0], alanlar[1], alanlar[2]));
                    } else {
                        liste.add(new Kullanici(alanlar[0], alanlar[1], alanlar[2], Double.parseDouble(alanlar[3])));
                    }
                } catch (IllegalArgumentException e) {
                    // Bütçe alanı bozuksa (NumberFormatException da buraya düşer) satırı atla
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Kullanıcı dosyası okunamadı: " + e.getMessage());
        }
        return liste;
    }

    /** Her kullanıcıya özel 16 baytlık rastgele tuz üretir. */
    private String saltUret() {
        byte[] bayt = new byte[16];
        new SecureRandom().nextBytes(bayt);
        return onaltilik(bayt);
    }

    /** SHA-256(tuz + şifre) değerini onaltılık metin olarak döndürür. */
    private String hashle(String sifre, String salt) {
        try {
            MessageDigest ozet = MessageDigest.getInstance("SHA-256");
            byte[] sonuc = ozet.digest((salt + sifre).getBytes(StandardCharsets.UTF_8));
            return onaltilik(sonuc);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 bu sistemde desteklenmiyor.");
        }
    }

    private String onaltilik(byte[] bayt) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bayt) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
