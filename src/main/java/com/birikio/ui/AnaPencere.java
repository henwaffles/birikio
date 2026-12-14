package com.birikio.ui;

import com.birikio.model.Islem;
import com.birikio.model.Kullanici;
import com.birikio.servis.Analizci;
import com.birikio.servis.GecersizIslemException;
import com.birikio.servis.IslemAyristirici;
import com.birikio.servis.KategoriMotoru;
import com.birikio.servis.KullaniciServisi;
import com.birikio.servis.ParaBicimi;
import com.birikio.veri.AcikBankacilikKaynagi;
import com.birikio.veri.PiyasaVerisi;
import com.birikio.veri.SimuleBankaKaynagi;
import com.birikio.veri.VeriKaynagi;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Ana uygulama penceresi: solda menü, sağda sayfalar.
 * Veriyi yükler, canlı akışı yönetir ve sayfaları günceller.
 *
 * Akış:  VeriKaynagi (ham satır) -> IslemAyristirici (Islem nesnesi) -> KategoriMotoru (kategori)
 *        -> islemler listesi -> Analizci (tahmin, plan, uyarı) -> ekranlar
 */
public class AnaPencere extends JFrame {

    private static final int CANLI_AKIS_ARALIGI_MS = 2500;
    private static final double VARSAYILAN_BUTCE = 15000;
    private static final DateTimeFormatter SAAT = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final String[] MENU_ADLARI = {"Pano", "İşlemler", "Tahmin & Birikim", "Hedefler",
            "Fırsat Maliyeti", "Rapor", "Ayarlar"};
    private static final String[] SAYFA_ANAHTARLARI = {"pano", "islemler", "tahmin", "hedef", "firsat",
            "rapor", "ayarlar"};

    private final Kullanici kullanici;
    private final PiyasaVerisi piyasa = new PiyasaVerisi();
    private final VeriKaynagi veriKaynagi;          // Arayüz tipinde tutulur (polimorfizm)
    private final IslemAyristirici ayristirici = new IslemAyristirici();
    private final KategoriMotoru kategoriMotoru = new KategoriMotoru();
    private final KullaniciServisi kullaniciServisi = new KullaniciServisi();
    private final List<Islem> islemler = new ArrayList<>();
    private final List<Islem> elleEklenenler = new ArrayList<>();   // Sadece bunlar silinebilir
    private final Analizci analizci;
    private final MaddeListesi gunluk = new MaddeListesi();

    private final PanoPaneli panoPaneli;
    private final IslemlerPaneli islemlerPaneli;
    private final TahminPaneli tahminPaneli;
    private final FirsatPaneli firsatPaneli;
    private final HedefPaneli hedefPaneli;
    private final RaporPaneli raporPaneli;
    private final AyarlarPaneli ayarlarPaneli;

    private final CardLayout sayfaYerlesimi = new CardLayout();
    private final JPanel sayfalar = Tema.panel(sayfaYerlesimi);
    private final JLabel sayfaBasligi = Tema.etiket("", 26f, Font.BOLD, Tema.YAZI);
    private final JLabel sayfaAltBasligi = Tema.griYazi("");
    private final List<MenuButonu> menuButonlari = new ArrayList<>();

    private final Timer canliAkis;
    private final JButton canliAkisButonu = Tema.anaButon("Canlı Akışı Başlat");
    private final Rozet canliRozeti = new Rozet("Durdu", Tema.GRI);
    private final JLabel butceYazisi = Tema.griYazi(" ");

    public AnaPencere(Kullanici kullanici) {
        super("Birikio");
        this.kullanici = kullanici;
        this.veriKaynagi = new SimuleBankaKaynagi(piyasa, 42);
        this.analizci = new Analizci(islemler, piyasa);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1400, 900);
        setMinimumSize(new Dimension(1200, 760));
        setLocationRelativeTo(null);
        Tema.modernBaslikCubugu(this);

        gunluk.setEnFazlaSatir(80);
        gecmisVeriyiYukle();
        otomatikButceyiHesapla();

        panoPaneli = new PanoPaneli(this);
        islemlerPaneli = new IslemlerPaneli(this);
        tahminPaneli = new TahminPaneli(this);
        firsatPaneli = new FirsatPaneli(this);
        hedefPaneli = new HedefPaneli(this);
        raporPaneli = new RaporPaneli(this);
        ayarlarPaneli = new AyarlarPaneli(this);

        // Sayfa sırası SAYFA_ANAHTARLARI ile aynıdır
        sayfalar.add(panoPaneli, "pano");
        sayfalar.add(islemlerPaneli, "islemler");
        sayfalar.add(tahminPaneli, "tahmin");
        sayfalar.add(hedefPaneli, "hedef");
        sayfalar.add(firsatPaneli, "firsat");
        sayfalar.add(raporPaneli, "rapor");
        sayfalar.add(ayarlarPaneli, "ayarlar");

        JPanel kok = new JPanel(new BorderLayout());
        kok.setBackground(Tema.ARKA);
        kok.add(yanMenuOlustur(), BorderLayout.WEST);
        kok.add(icerikOlustur(), BorderLayout.CENTER);
        setContentPane(kok);

        // Zamanlayıcı: her 2,5 saniyede bir bankadan yeni hareket gelir (otomatik tetiklenme)
        canliAkis = new Timer(CANLI_AKIS_ARALIGI_MS, e -> canliHareketiIsle());
        canliAkisButonu.addActionListener(e -> canliAkisiAcKapa());

        hepsiniYenile();
        sayfaAc(0);
    }

    // ------------------------------------------------------------------
    //  ARAYÜZ İSKELETİ
    // ------------------------------------------------------------------

    private JComponent yanMenuOlustur() {
        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(Tema.YAN_MENU);
        menu.setPreferredSize(new Dimension(240, 100));
        menu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, Tema.KENAR),
                // macOS'ta pencere düğmeleri (kırmızı-sarı-yeşil) menünün üstüne gelir, onlara yer bırak
                BorderFactory.createEmptyBorder(Tema.macMi() ? 50 : 26, 18, 22, 18)));

        JLabel logo = Tema.etiket("Birikio", 28f, Font.BOLD, Tema.YESIL);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel slogan = Tema.griYazi("Akıllı birikim asistanı");
        slogan.setAlignmentX(Component.LEFT_ALIGNMENT);
        menu.add(logo);
        menu.add(slogan);
        menu.add(Box.createVerticalStrut(34));

        for (int i = 0; i < MENU_ADLARI.length; i++) {
            final int sira = i;
            MenuButonu buton = new MenuButonu(MENU_ADLARI[i], () -> sayfaAc(sira));
            buton.setAlignmentX(Component.LEFT_ALIGNMENT);
            menuButonlari.add(buton);
            menu.add(buton);
            menu.add(Box.createVerticalStrut(4));
        }

        menu.add(Box.createVerticalGlue());

        // Alt kısım: kullanıcı ve canlı akış kontrolü (diğer ayarlar "Ayarlar" sayfasında)
        Kart kullaniciKarti = new Kart(new BorderLayout(0, 12));
        kullaniciKarti.setAlignmentX(Component.LEFT_ALIGNMENT);
        kullaniciKarti.setMaximumSize(new Dimension(Integer.MAX_VALUE, 170));
        JPanel bilgi = Tema.panel(new BorderLayout(0, 2));
        JPanel adSatiri = Tema.panel(new BorderLayout());
        adSatiri.add(Tema.etiket(kullanici.getKullaniciAdi(), 15f, Font.BOLD, Tema.YAZI), BorderLayout.WEST);
        adSatiri.add(canliRozeti, BorderLayout.EAST);
        bilgi.add(adSatiri, BorderLayout.NORTH);
        butceYazisiniGuncelle();
        bilgi.add(butceYazisi, BorderLayout.CENTER);
        kullaniciKarti.add(bilgi, BorderLayout.NORTH);
        kullaniciKarti.add(canliAkisButonu, BorderLayout.SOUTH);
        menu.add(kullaniciKarti);
        return menu;
    }

    private JComponent icerikOlustur() {
        JPanel icerik = new JPanel(new BorderLayout());
        icerik.setBackground(Tema.ARKA);

        JPanel baslik = Tema.panel(new BorderLayout(0, 4));
        baslik.setBorder(BorderFactory.createEmptyBorder(Tema.macMi() ? 40 : 26, 30, 8, 30));
        baslik.add(sayfaBasligi, BorderLayout.NORTH);
        baslik.add(sayfaAltBasligi, BorderLayout.CENTER);

        sayfalar.setBorder(BorderFactory.createEmptyBorder(12, 30, 26, 30));
        icerik.add(baslik, BorderLayout.NORTH);
        icerik.add(sayfalar, BorderLayout.CENTER);
        return icerik;
    }

    private void sayfaAc(int sira) {
        String[] basliklar = {"Pano", "İşlemler", "Tahmin & Birikim Planı", "Birikim Hedefleri", "Fırsat Maliyeti",
                "Gelir-Gider Raporu", "Ayarlar"};
        String[] altBasliklar = {
                ParaBicimi.ay(YearMonth.now()) + " özeti",
                "Bankadan gelen ve elle eklenen tüm hareketler, otomatik kategorilenmiş",
                "Alışkanlıkların aynı kalırsa gelecek ay ne olur?",
                "Hedefine şu gidişle ve birikim planıyla ne zaman ulaşırsın?",
                "Harcamak yerine yatırsaydın yıllar sonra elinde ne olurdu?",
                "Hesabına giren ve çıkan para, son 12 ay",
                "Enflasyon endeksi, bütçe, veri kaynağı ve hesap"
        };
        sayfaYerlesimi.show(sayfalar, SAYFA_ANAHTARLARI[sira]);
        sayfaBasligi.setText(basliklar[sira]);
        sayfaAltBasligi.setText(altBasliklar[sira]);
        for (int i = 0; i < menuButonlari.size(); i++) {
            menuButonlari.get(i).setSecili(i == sira);
        }
    }

    // ------------------------------------------------------------------
    //  VERİ AKIŞI
    // ------------------------------------------------------------------

    /** Geçmiş hareketleri okur. Bozuk satırlar programı çökertmez, sadece günlüğe yazılır. */
    private void gecmisVeriyiYukle() {
        int basarili = 0;
        int hatali = 0;
        for (String satir : veriKaynagi.gecmisHareketleriGetir()) {
            try {
                Islem islem = ayristirici.ayristir(satir);
                kategoriMotoru.kategorile(islem);
                islemler.add(islem);
                basarili++;
            } catch (GecersizIslemException e) {
                hatali++;
                gunlugeYaz("HATA|Hatalı satır atlandı (" + e.getMessage() + "): " + e.getHamSatir());
            }
        }
        gunlugeYaz(veriKaynagi.getAd() + ": " + basarili + " işlem yüklendi, " + hatali + " hatalı satır atlandı.");
    }

    /** Zamanlayıcı her tetiklendiğinde çalışır: yeni hareketi alır, işler, ekranları günceller. */
    private void canliHareketiIsle() {
        String satir = veriKaynagi.yeniHareketGetir();
        if (satir == null) {
            return;
        }
        try {
            Islem islem = ayristirici.ayristir(satir);
            kategoriMotoru.kategorile(islem);
            islemler.add(islem);
            gunlugeYaz("Yeni işlem: " + islem.getAciklama() + "  " + ParaBicimi.tlKurus(islem.getTutar())
                    + "  →  " + islem.getKategori().getAd());
            hepsiniYenile();
        } catch (GecersizIslemException e) {
            gunlugeYaz("HATA|Bozuk veri yakalandı ve atlandı (" + e.getMessage() + "): \"" + e.getHamSatir() + "\"");
        }
    }

    private void canliAkisiAcKapa() {
        if (canliAkis.isRunning()) {
            canliAkis.stop();
            canliAkisButonu.setText("Canlı Akışı Başlat");
            canliRozeti.setText("Durdu");
            canliRozeti.setRenk(Tema.GRI);
            gunlugeYaz("Canlı akış durduruldu.");
        } else {
            canliAkis.start();
            canliAkisButonu.setText("Canlı Akışı Durdur");
            canliRozeti.setText("Canlı");
            canliRozeti.setRenk(Tema.YESIL);
            gunlugeYaz("Canlı akış başladı: banka hareketleri otomatik olarak alınıyor...");
        }
    }

    /** Açık bankacılık kaynağı denenir; henüz desteklenmediği için istisna yakalanıp kullanıcıya açıklanır. */
    public void gercekBankayaBaglan() {
        VeriKaynagi gercekKaynak = new AcikBankacilikKaynagi();
        try {
            gercekKaynak.gecmisHareketleriGetir();
        } catch (UnsupportedOperationException e) {
            Diyalog.bilgi(this, gercekKaynak.getAd(), e.getMessage()
                    + "<br><br>Birikio mimarisi buna hazır: VeriKaynagi arayüzünü uygulayan AcikBankacilikKaynagi "
                    + "sınıfı tamamlandığında başka hiçbir kod değişmeyecek.");
        }
    }

    /** Oturumu kapatır: canlı akışı durdurur ve giriş ekranına döner. */
    public void cikisYap() {
        canliAkis.stop();
        dispose();
        new GirisEkrani().setVisible(true);
    }

    /** Kullanıcıdan yeni bütçeyi ister. Hatalı girişte program çökmez, hata mesajı gösterilir. */
    public void butceDegistir() {
        String girilen = Diyalog.tutarSor(this, "Bütçeyi Değiştir",
                "Aylık bütçeni elle belirle. Bundan sonra otomatik hesaplanmaz (Ayarlar'dan geri alabilirsin).",
                String.valueOf(Math.round(kullanici.getAylikButce())));
        if (girilen == null) {
            return; // Kullanıcı vazgeçti
        }
        try {
            kullaniciServisi.butceGuncelle(kullanici, girilen);
            butceYazisiniGuncelle();
            gunlugeYaz("Aylık bütçe güncellendi: " + ParaBicimi.tl(kullanici.getAylikButce()));
            hepsiniYenile();
        } catch (IllegalArgumentException | IllegalStateException e) {
            Diyalog.hata(this, "Bütçe değiştirilemedi", e.getMessage());
        }
    }

    private void butceYazisiniGuncelle() {
        if (kullanici.isOtomatikButce()) {
            butceYazisi.setText("Bütçe (otomatik): " + ParaBicimi.tl(kullanici.getAylikButce()));
        } else {
            butceYazisi.setText("Bütçe: " + ParaBicimi.tl(kullanici.getAylikButce()) + " / ay");
        }
    }

    /** Bütçe otomatikse, hesaba gelen paradan yeniden hesaplanır (gelirin %80'i). */
    private void otomatikButceyiHesapla() {
        if (!kullanici.isOtomatikButce()) {
            return;
        }
        double oneri = analizci.onerilenButce();
        if (oneri <= 0) {
            oneri = VARSAYILAN_BUTCE;   // Hiç gelir kaydı yoksa geçici bir bütçe kullanılır
        }
        kullanici.setAylikButce(oneri);
        butceYazisiniGuncelle();
    }

    /** Elle girilmiş bütçeyi bırakıp tekrar otomatik hesaplamaya döner. */
    public void butceyiOtomatikYap() {
        try {
            kullaniciServisi.butceyiOtomatikYap(kullanici);
            gunlugeYaz("Bütçe otomatik hesaplamaya alındı.");
            hepsiniYenile();
        } catch (IllegalStateException e) {
            Diyalog.hata(this, "Bütçe değiştirilemedi", e.getMessage());
        }
    }

    /** Elle eklenen işlemi listeye ekler ve tüm ekranları günceller. */
    public void islemEkle(Islem islem) {
        islemler.add(islem);
        elleEklenenler.add(islem);
        gunlugeYaz("Elle eklendi: " + islem.getAciklama() + "  " + ParaBicimi.tlKurus(islem.getTutar())
                + "  →  " + islem.getKategori().getAd());
        hepsiniYenile();
    }

    /** Bankadan gelen işlemler silinemez; sadece kullanıcının elle eklediği işlemler silinebilir. */
    public boolean elleEklendiMi(Islem islem) {
        return elleEklenenler.contains(islem);
    }

    public void islemSil(Islem islem) {
        if (!elleEklendiMi(islem)) {
            return;
        }
        islemler.remove(islem);
        elleEklenenler.remove(islem);
        gunlugeYaz("Elle eklenen işlem silindi: " + islem.getAciklama());
        hepsiniYenile();
    }

    /** Tüm ekranları güncel veriyle yeniden çizer. */
    public void hepsiniYenile() {
        otomatikButceyiHesapla();
        panoPaneli.yenile();
        islemlerPaneli.yenile();
        tahminPaneli.yenile();
        firsatPaneli.yenile();
        hedefPaneli.yenile();
        raporPaneli.yenile();
        ayarlarPaneli.yenile();
    }

    public void gunlugeYaz(String mesaj) {
        String seviye = "BILGI";
        String metin = mesaj;
        if (mesaj.startsWith("HATA|")) {
            seviye = "KRITIK";
            metin = mesaj.substring(5);
        }
        gunluk.basaEkle(seviye + "|" + LocalTime.now().format(SAAT) + "   " + metin);
    }

    // Paneller verilere bu getter'lar üzerinden erişir
    public Kullanici getKullanici() {
        return kullanici;
    }

    public List<Islem> getIslemler() {
        return islemler;
    }

    public Analizci getAnalizci() {
        return analizci;
    }

    public IslemAyristirici getAyristirici() {
        return ayristirici;
    }

    public KategoriMotoru getKategoriMotoru() {
        return kategoriMotoru;
    }

    public PiyasaVerisi getPiyasa() {
        return piyasa;
    }

    public MaddeListesi getGunluk() {
        return gunluk;
    }
}
