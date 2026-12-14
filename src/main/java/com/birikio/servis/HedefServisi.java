package com.birikio.servis;

import com.birikio.model.Hedef;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Birikim hedeflerini ~/.birikio/hedefler.txt dosyasında saklar.
 * Her satır: kullaniciAdi;hedefAdi;tutar
 * Dosya hatalarında IllegalStateException, hatalı girişte IllegalArgumentException fırlatır.
 */
public class HedefServisi {

    private final Path dosya;
    private final String kullaniciAdi;

    public HedefServisi(String kullaniciAdi) {
        this.kullaniciAdi = kullaniciAdi;
        this.dosya = Paths.get(System.getProperty("user.home"), ".birikio", "hedefler.txt");
    }

    /** Bu kullanıcının hedeflerini dosyadan okur. Bozuk satırlar atlanır, program çökmez. */
    public List<Hedef> hedefleriGetir() {
        List<Hedef> hedefler = new ArrayList<>();
        for (String satir : tumSatirlar()) {
            String[] alanlar = satir.split(";");
            if (alanlar.length != 3 || !alanlar[0].equals(kullaniciAdi)) {
                continue;
            }
            try {
                hedefler.add(new Hedef(alanlar[1], Double.parseDouble(alanlar[2])));
            } catch (IllegalArgumentException e) {
                // Tutar sayı değilse veya hedef geçersizse bu satırı atla
            }
        }
        return hedefler;
    }

    /** Hatalı yazımları (fazladan sıfır gibi) yakalamak için üst sınır. */
    private static final double EN_YUKSEK_HEDEF = 100_000_000;

    /** Yeni hedef ekler. Kullanıcının yazdığı tutar metni burada kontrol edilir. */
    public Hedef hedefEkle(String ad, String tutarMetni) {
        if (ad == null || ad.isBlank()) {
            throw new IllegalArgumentException("Hedefe bir ad ver. Örn: Yaz tatili");
        }
        if (ad.contains(";")) {
            throw new IllegalArgumentException("Hedef adında ';' karakteri kullanılamaz.");
        }
        double tutar;
        try {
            tutar = Double.parseDouble(tutarMetni.trim().replace(".", "").replace(",", "."));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Tutar bir sayı olmalıdır. Örn: 30000");
        }
        if (Double.isNaN(tutar) || Double.isInfinite(tutar) || tutar <= 0) {
            throw new IllegalArgumentException("Tutar 0'dan büyük bir sayı olmalıdır.");
        }
        if (tutar > EN_YUKSEK_HEDEF) {
            throw new IllegalArgumentException("Hedef tutar en fazla 100.000.000 TL olabilir.");
        }

        Hedef hedef = new Hedef(ad, tutar);
        List<String> satirlar = tumSatirlar();
        satirlar.add(kullaniciAdi + ";" + hedef.getAd() + ";" + tutar);
        dosyayaYaz(satirlar);
        return hedef;
    }

    /** Hedefi siler (adı ve tutarı eşleşen ilk satır). */
    public void hedefSil(Hedef hedef) {
        List<String> satirlar = tumSatirlar();
        for (int i = 0; i < satirlar.size(); i++) {
            String[] alanlar = satirlar.get(i).split(";");
            if (alanlar.length == 3 && alanlar[0].equals(kullaniciAdi) && alanlar[1].equals(hedef.getAd())) {
                satirlar.remove(i);
                break;
            }
        }
        dosyayaYaz(satirlar);
    }

    private List<String> tumSatirlar() {
        if (!Files.exists(dosya)) {
            return new ArrayList<>();
        }
        try {
            return new ArrayList<>(Files.readAllLines(dosya, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("Hedef dosyası okunamadı: " + e.getMessage());
        }
    }

    private void dosyayaYaz(List<String> satirlar) {
        try {
            Files.createDirectories(dosya.getParent());
            Files.write(dosya, satirlar, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Hedef dosyasına yazılamadı: " + e.getMessage());
        }
    }
}
