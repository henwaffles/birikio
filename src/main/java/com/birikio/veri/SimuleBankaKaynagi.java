package com.birikio.veri;

import com.birikio.model.Kategori;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * DEMO İÇİN BANKA SİMÜLATÖRÜ.
 *
 * Senaryo: İstanbul'da ailesiyle yaşayan, yarı zamanlı çalışan bir üniversite öğrencisi.
 * Gelirleri: yarı zamanlı iş maaşı, KYK bursu, aile harçlığı, arkadaşlardan gelen küçük havaleler.
 * Ayda 60-80 civarı hesap hareketi üretilir (gerçek bir banka ekstresine benzer yoğunlukta).
 *
 * Fiyatlar PiyasaVerisi'ndeki enflasyon endeksine göre her ay artar; maaş ve burs ise
 * gerçekteki gibi yılda bir kez (ocak ayında) zamlanır.
 *
 * Demoyu ilginç kılmak için bilinçli olarak eklenen senaryolar:
 *   - Son 6 ayda yemek siparişi giderek artıyor
 *   - 8 ay önce başlamış, unutulmuş bir abonelik (DISNEY PLUS)
 *   - Bu ay olağandışı büyük bir harcama (MEDIAMARKT)
 *   - Canlı akışta ara sıra BOZUK veri gönderilir (hata yönetimini göstermek için)
 */
public class SimuleBankaKaynagi implements VeriKaynagi {

    private static final Locale TR = Locale.forLanguageTag("tr-TR");

    private static final String[] MARKETLER = {"MIGROS KADIKOY", "A101 MODA", "BIM ACIBADEM", "SOK MARKET",
            "CARREFOURSA KOZYATAGI", "MACROCENTER", "BAKKAL HUSEYIN"};
    private static final String[] YEMEK = {"YEMEKSEPETI", "GETIR YEMEK", "TRENDYOL YEMEK", "MIGROS YEMEK"};
    private static final String[] KAFE = {"STARBUCKS", "KAHVE DUNYASI", "ESPRESSOLAB", "SIMIT SARAYI", "TCHIBO"};
    private static final String[] RESTORAN = {"BURGER KING", "MCDONALDS", "DONERCI ALI USTA", "KOFTECI YUSUF",
            "ESNAF LOKANTASI", "PIDECI KARADENIZ"};
    private static final String[] ALISVERIS = {"TRENDYOL", "HEPSIBURADA", "AMAZON TR", "ZARA", "LC WAIKIKI", "DECATHLON"};
    private static final String[] EGLENCE = {"BILETIX", "STEAM PURCHASE", "PLAYSTATION STORE", "CINEMAXIMUM", "BOWLING ISTANBUL"};
    private static final String[] ARKADASLAR = {"EMRE K.", "ZEYNEP A.", "MERT Y.", "ELIF S.", "CAN D."};

    // Canlı akışta gönderilecek bozuk satırlar (try-catch'i göstermek için)
    private static final String[] BOZUK_SATIRLAR = {
            "32.13.2026;MIGROS;-245,90",       // geçersiz tarih
            "14.12.2026;GETIR YEMEK;-abc",     // tutar sayı değil
            "14.12.2026;;-120,00",             // açıklama boş
            ";;",                              // tamamen boş
            "14.12.2026;STARBUCKS"             // eksik alan
    };

    private final PiyasaVerisi piyasa;
    private final Random rastgele;
    private int canliSayac = 0;

    public SimuleBankaKaynagi(PiyasaVerisi piyasa, long tohum) {
        this.piyasa = piyasa;
        this.rastgele = new Random(tohum);
    }

    @Override
    public String getAd() {
        return "Simüle Banka (Demo)";
    }

    @Override
    public List<String> gecmisHareketleriGetir() {
        List<String> satirlar = new ArrayList<>();
        LocalDate bugun = LocalDate.now();
        YearMonth buAy = YearMonth.from(bugun);
        YearMonth baslangic = buAy.minusMonths(24);

        YearMonth ay = baslangic;
        while (!ay.isAfter(buAy)) {
            int sonGun = ay.equals(buAy) ? bugun.getDayOfMonth() : ay.lengthOfMonth();
            int buAydanOnce = (buAy.getYear() - ay.getYear()) * 12 + (buAy.getMonthValue() - ay.getMonthValue());
            ayUret(ay, sonGun, buAydanOnce, satirlar);
            ay = ay.plusMonths(1);
        }

        // Bu ay: olağandışı büyük harcama (anomali senaryosu)
        int anomaliGunu = Math.max(1, bugun.getDayOfMonth() - 2);
        ekle(satirlar, buAy, anomaliGunu, bugun.getDayOfMonth(), "MEDIAMARKT", Kategori.ALISVERIS, 6500);
        return satirlar;
    }

    /** Tek bir ayın hareketlerini üretir. buAydanOnce: bu aydan kaç ay önce olduğu (0 = bu ay). */
    private void ayUret(YearMonth ay, int sonGun, int buAydanOnce, List<String> s) {
        int ayNo = ay.getMonthValue();
        boolean okulDonemi = ayNo != 7 && ayNo != 8;   // Temmuz-Ağustos yaz tatili

        // --- Gelirler (yılda bir zamlanır) ---
        gelirEkle(s, ay, 1, sonGun, "MAAS ODEMESI - D&R YARI ZAMANLI", maas(ay));
        gelirEkle(s, ay, 3, sonGun, "HAVALE - AILE HARCLIK", harclik(ay));
        gelirEkle(s, ay, 6, sonGun, "KYK BURS ODEMESI", kykBursu(ay));
        int gelenHavale = rastgele.nextInt(3);
        for (int i = 0; i < gelenHavale; i++) {
            double tutar = (100 + rastgele.nextInt(500)) * piyasa.endeks(Kategori.GELIR, ay) / 100.0;
            gelirEkle(s, ay, 1 + rastgele.nextInt(28), sonGun, "FAST GELEN - " + sec(ARKADASLAR), Math.round(tutar));
        }

        // --- Fatura (sadece telefon; ev faturalarını aile ödüyor) ---
        ekle(s, ay, 10, sonGun, "TURKCELL FATURA", Kategori.FATURA, 380);

        // --- Abonelikler (her ay aynı gün) ---
        ekle(s, ay, 3, sonGun, "NETFLIX.COM", Kategori.ABONELIK, 190);
        ekle(s, ay, 7, sonGun, "SPOTIFY STUDENT", Kategori.ABONELIK, 60);
        ekle(s, ay, 12, sonGun, "YOUTUBE PREMIUM", Kategori.ABONELIK, 58);
        ekle(s, ay, 15, sonGun, "APPLE.COM/BILL ICLOUD", Kategori.ABONELIK, 40);
        ekle(s, ay, 20, sonGun, "MACFIT SPOR SALONU", Kategori.ABONELIK, 900);
        if (buAydanOnce <= 14) {
            ekle(s, ay, 17, sonGun, "OPENAI CHATGPT PLUS", Kategori.ABONELIK, 650);
        }
        if (buAydanOnce <= 8) {
            ekle(s, ay, 22, sonGun, "DISNEY PLUS", Kategori.ABONELIK, 150);  // unutulmuş abonelik
        }

        // --- Ulaşım ---
        cokluEkle(s, ay, sonGun, 4 + rastgele.nextInt(3), new String[]{"ISTANBULKART DOLUM"}, Kategori.ULASIM, 150, 300);
        cokluEkle(s, ay, sonGun, 1 + rastgele.nextInt(3), new String[]{"MARTI SCOOTER"}, Kategori.ULASIM, 45, 90);
        cokluEkle(s, ay, sonGun, rastgele.nextInt(3), new String[]{"BITAKSI"}, Kategori.ULASIM, 150, 320);

        // --- Market ---
        cokluEkle(s, ay, sonGun, 6 + rastgele.nextInt(5), MARKETLER, Kategori.MARKET, 40, 380);

        // --- Kafe & kahve ---
        cokluEkle(s, ay, sonGun, 7 + rastgele.nextInt(5), KAFE, Kategori.KAFE, 55, 170);

        // --- Restoran: okul yemekhanesi (ucuz, sık) + dışarıda yemek ---
        if (okulDonemi) {
            cokluEkle(s, ay, sonGun, 8 + rastgele.nextInt(7), new String[]{"KAMPUS YEMEKHANE"}, Kategori.RESTORAN, 25, 40);
        }
        cokluEkle(s, ay, sonGun, 5 + rastgele.nextInt(4), RESTORAN, Kategori.RESTORAN, 120, 380);

        // --- Yemek siparişi: son 6 ayda giderek artıyor ---
        int yemekSayisi = 3 + rastgele.nextInt(3);
        if (buAydanOnce <= 6) {
            yemekSayisi += (7 - buAydanOnce) / 2 + 1;
        }
        cokluEkle(s, ay, sonGun, yemekSayisi, YEMEK, Kategori.YEMEK_SIPARISI, 170, 360);

        // --- Alışveriş: Eylül (okul) ve Kasım (Black Friday) aylarında artar ---
        int alisverisSayisi = 1 + rastgele.nextInt(3);
        if (ayNo == 9 || ayNo == 11) {
            alisverisSayisi += 2;
        }
        cokluEkle(s, ay, sonGun, alisverisSayisi, ALISVERIS, Kategori.ALISVERIS, 200, 1100);

        // --- Eğlence: Aralık'ta (yılbaşı) artar ---
        int eglenceSayisi = 1 + rastgele.nextInt(2);
        if (ayNo == 12) {
            eglenceSayisi += 2;
        }
        cokluEkle(s, ay, sonGun, eglenceSayisi, EGLENCE, Kategori.EGLENCE, 150, 450);

        // --- Diğer: berber, eczane, kırtasiye, arkadaşa havale, ATM ---
        ekle(s, ay, 1 + rastgele.nextInt(28), sonGun, "BERBER MUSTAFA", Kategori.DIGER, 250);
        cokluEkle(s, ay, sonGun, rastgele.nextInt(2), new String[]{"ECZANE SIFA"}, Kategori.DIGER, 80, 300);
        if (okulDonemi) {
            cokluEkle(s, ay, sonGun, 1 + rastgele.nextInt(3), new String[]{"KIRTASIYE", "FOTOKOPI MERKEZI"},
                    Kategori.DIGER, 20, 120);
        }
        int gidenHavale = rastgele.nextInt(3);
        for (int i = 0; i < gidenHavale; i++) {
            ekle(s, ay, 1 + rastgele.nextInt(28), sonGun, "FAST GIDEN - " + sec(ARKADASLAR), Kategori.DIGER,
                    100 + rastgele.nextInt(400));
        }
        if (rastgele.nextInt(2) == 0) {
            // ATM'den çekilen para yuvarlak tutardır, enflasyonla büyütülmez
            int gun = 1 + rastgele.nextInt(28);
            if (gun <= sonGun) {
                s.add(satirOlustur(ay.atDay(gun), "ATM NAKIT CEKIM", -(500 + rastgele.nextInt(2) * 500)));
            }
        }
    }

    // ------------------------------------------------------------------
    //  GELİRLER: Gerçek hayattaki gibi yılda bir kez zamlanır (if-else ile)
    // ------------------------------------------------------------------

    /** Yarı zamanlı iş maaşı (yaklaşık net asgari ücretin yarısı). */
    private double maas(YearMonth ay) {
        if (ay.getYear() <= 2024) {
            return 8500;
        } else if (ay.getYear() == 2025) {
            return 11050;
        } else {
            return 14000;
        }
    }

    private double harclik(YearMonth ay) {
        if (ay.getYear() <= 2024) {
            return 4000;
        } else if (ay.getYear() == 2025) {
            return 5000;
        } else {
            return 6000;
        }
    }

    /** KYK bursu her eğitim yılı başında (Ekim) güncellenir. */
    private double kykBursu(YearMonth ay) {
        if (ay.isBefore(YearMonth.of(2025, 10))) {
            return 3000;
        } else if (ay.isBefore(YearMonth.of(2026, 10))) {
            return 4000;
        } else {
            return 5000;
        }
    }

    // ------------------------------------------------------------------
    //  SATIR ÜRETME YARDIMCILARI
    // ------------------------------------------------------------------

    /** Aynı türden birden çok harcama ekler: rastgele gün, rastgele yer, [enAz, enCok) arası tutar. */
    private void cokluEkle(List<String> s, YearMonth ay, int sonGun, int adet, String[] yerler, Kategori kategori,
                           int enAz, int enCok) {
        for (int i = 0; i < adet; i++) {
            ekle(s, ay, 1 + rastgele.nextInt(28), sonGun, sec(yerler), kategori, enAz + rastgele.nextInt(enCok - enAz));
        }
    }

    /**
     * Gider satırı ekler. bazTutar Aralık 2024 fiyatıdır; o ayın enflasyon endeksiyle büyütülür.
     * Ayın henüz gelmemiş günleri için satır üretilmez.
     */
    private void ekle(List<String> s, YearMonth ay, int gun, int sonGun, String aciklama, Kategori kategori, double bazTutar) {
        if (gun > sonGun) {
            return;
        }
        double tutar = bazTutar * piyasa.endeks(kategori, ay) / 100.0;
        s.add(satirOlustur(ay.atDay(gun), aciklama, -tutar));
    }

    /** Gelir satırı ekler. Tutar olduğu gibi yazılır (zamlar maas/harclik/kykBursu metotlarında). */
    private void gelirEkle(List<String> s, YearMonth ay, int gun, int sonGun, String aciklama, double tutar) {
        if (gun > sonGun) {
            return;
        }
        s.add(satirOlustur(ay.atDay(gun), aciklama, tutar));
    }

    private String satirOlustur(LocalDate tarih, String aciklama, double tutar) {
        return String.format(TR, "%02d.%02d.%d;%s;%.2f",
                tarih.getDayOfMonth(), tarih.getMonthValue(), tarih.getYear(), aciklama, tutar);
    }

    private String sec(String[] dizi) {
        return dizi[rastgele.nextInt(dizi.length)];
    }

    /**
     * CANLI AKIŞ: Her çağrıldığında bugüne ait yeni bir harcama üretir.
     * Her 5 hareketten biri bilerek BOZUK gönderilir.
     */
    @Override
    public String yeniHareketGetir() {
        canliSayac++;
        if (canliSayac % 5 == 0) {
            return BOZUK_SATIRLAR[(canliSayac / 5 - 1) % BOZUK_SATIRLAR.length];
        }
        YearMonth buAy = YearMonth.now();
        int gun = LocalDate.now().getDayOfMonth();
        int secim = rastgele.nextInt(10);
        List<String> tek = new ArrayList<>();
        switch (secim) {
            case 0:
            case 1:
            case 2:
                ekle(tek, buAy, gun, gun, sec(YEMEK), Kategori.YEMEK_SIPARISI, 170 + rastgele.nextInt(190));
                break;
            case 3:
            case 4:
                ekle(tek, buAy, gun, gun, sec(KAFE), Kategori.KAFE, 55 + rastgele.nextInt(115));
                break;
            case 5:
                ekle(tek, buAy, gun, gun, sec(RESTORAN), Kategori.RESTORAN, 120 + rastgele.nextInt(260));
                break;
            case 6:
            case 7:
                ekle(tek, buAy, gun, gun, sec(MARKETLER), Kategori.MARKET, 40 + rastgele.nextInt(340));
                break;
            case 8:
                ekle(tek, buAy, gun, gun, "MARTI SCOOTER", Kategori.ULASIM, 45 + rastgele.nextInt(45));
                break;
            default:
                ekle(tek, buAy, gun, gun, sec(EGLENCE), Kategori.EGLENCE, 150 + rastgele.nextInt(300));
                break;
        }
        return tek.get(0);
    }
}
