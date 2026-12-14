package com.birikio.veri;

import com.birikio.model.Kategori;

import java.time.YearMonth;

/**
 * Enflasyon endeksi, gram altın, dolar kuru, BIST 100 ve mevduat faizi tabloları;
 * ayrıca fırsat maliyetinde kullanılan gelecek yıllar için yıllık getiri varsayımları.
 *
 * NOT: Değerler Aralık 2024 - Aralık 2026 arası AYLIK ve YAKLAŞIKTIR.
 * 2025 enflasyon oranları TÜİK açıklamalarına yakın tutulmuştur; 2026 değerleri ve
 * piyasa fiyatları demo amaçlı yaklaşık değerlerdir. Gerçek kullanımda TÜİK ve TCMB
 * verileriyle güncellenmelidir (sadece aşağıdaki dizileri değiştirmek yeterli).
 */
public class PiyasaVerisi {

    private static final YearMonth BASLANGIC = YearMonth.of(2024, 12);

    // Genel TÜFE aylık değişim (%). İlk eleman (Aralık 2024) baz aydır.
    private static final double[] AYLIK_ENFLASYON = {
            0.00,                                                     // 2024-12 (baz)
            5.03, 2.27, 2.46, 3.00, 1.53, 1.37, 2.06, 2.04, 3.23, 2.55, 0.87, 0.89,  // 2025
            4.10, 2.20, 2.00, 2.40, 1.50, 1.40, 1.90, 1.80, 2.40, 2.10, 1.30, 1.20   // 2026
    };

    // İTO İstanbul Ücretliler Geçinme İndeksi aylık değişim (%). TÜFE'ye alternatif endeks (yaklaşık).
    private static final double[] ITO_AYLIK_ENFLASYON = {
            0.00,                                                     // 2024-12 (baz)
            5.94, 3.53, 2.81, 3.42, 2.02, 1.75, 2.58, 2.43, 3.71, 2.94, 1.27, 1.21,  // 2025
            4.60, 2.60, 2.40, 2.80, 1.90, 1.80, 2.30, 2.20, 2.80, 2.50, 1.70, 1.60   // 2026
    };

    /** Ayarlar ekranında gösterilen endeks seçenekleri (sıra = endeksTuru). */
    public static final String[] ENDEKS_ADLARI = {"TÜFE (TÜİK)", "İTO İstanbul Geçinme İndeksi"};

    // Gram altın (TL)
    private static final double[] ALTIN_GRAM = {
            2990,
            3140, 3330, 3560, 3830, 3790, 3850, 4010, 4210, 4850, 5300, 5400, 5850,
            6050, 6150, 6250, 6400, 6500, 6600, 6700, 6800, 6950, 7050, 7150, 7250
    };

    // Dolar kuru (TL)
    private static final double[] DOLAR = {
            35.3,
            35.8, 36.4, 37.9, 38.4, 39.0, 39.6, 40.6, 41.2, 41.5, 41.9, 42.4, 42.9,
            43.4, 43.9, 44.4, 44.9, 45.4, 45.9, 46.4, 46.9, 47.4, 47.9, 48.4, 48.9
    };

    // Mevduat aylık NET getiri (%)
    private static final double[] MEVDUAT_AYLIK = {
            3.6,
            3.6, 3.5, 3.5, 3.6, 3.5, 3.4, 3.3, 3.2, 3.1, 3.0, 2.9, 2.9,
            2.8, 2.8, 2.7, 2.7, 2.6, 2.6, 2.5, 2.5, 2.4, 2.4, 2.3, 2.3
    };

    // BIST 100 endeksi (puan). Hisse senedi fonu alınmış gibi düşünülür.
    private static final double[] BIST100 = {
            9800,
            9900, 9800, 9300, 9200, 9300, 9500, 10500, 10900, 10800, 10600, 10900, 11200,
            11500, 11800, 12000, 12300, 12500, 12800, 13100, 13300, 13600, 13900, 14100, 14300
    };

    // GELECEK SENARYOSU: Önümüzdeki yıllar için varsayılan YILLIK getiriler (%).
    // Bunlar tahmin değil, makul birer varsayımdır; geçmiş getiri geleceği garanti etmez.
    private static final double ALTIN_YILLIK_BEKLENTI = 30.0;
    private static final double DOLAR_YILLIK_BEKLENTI = 20.0;
    private static final double HISSE_YILLIK_BEKLENTI = 35.0;

    /** Kullanıcının Ayarlar'dan seçtiği endeks: 0 = TÜFE, 1 = İTO. */
    private int endeksTuru = 0;

    public YearMonth getBaslangic() {
        return BASLANGIC;
    }

    public YearMonth getSonAy() {
        return BASLANGIC.plusMonths(AYLIK_ENFLASYON.length - 1);
    }

    public int getEndeksTuru() {
        return endeksTuru;
    }

    public String getEndeksAdi() {
        return ENDEKS_ADLARI[endeksTuru];
    }

    /** Kullanıcı sadece HANGİ endeksin kullanılacağını seçer; oranlara dokunamaz. */
    public void setEndeksTuru(int tur) {
        if (tur < 0 || tur >= ENDEKS_ADLARI.length) {
            throw new IllegalArgumentException("Geçersiz endeks seçimi.");
        }
        this.endeksTuru = tur;
    }

    /** Seçili endeksin aylık değişim tablosu. */
    private double[] aylikEnflasyonTablosu() {
        if (endeksTuru == 1) {
            return ITO_AYLIK_ENFLASYON;
        }
        return AYLIK_ENFLASYON;
    }

    /**
     * Gelecek aylar için beklenen aylık enflasyon (%).
     * Kullanıcı girmez: seçili endeksin son 12 ayının ortalamasıdır.
     */
    public double getBeklenenAylikEnflasyon() {
        double[] tablo = aylikEnflasyonTablosu();
        double toplam = 0;
        for (int i = tablo.length - 12; i < tablo.length; i++) {
            toplam += tablo[i];
        }
        return toplam / 12;
    }

    /** Ayı tablo sırasına çevirir. Tablo dışındaysa en yakın uca sabitler. */
    private int sira(YearMonth ay) {
        int fark = (ay.getYear() - BASLANGIC.getYear()) * 12 + (ay.getMonthValue() - BASLANGIC.getMonthValue());
        if (fark < 0) {
            return 0;
        }
        if (fark >= AYLIK_ENFLASYON.length) {
            return AYLIK_ENFLASYON.length - 1;
        }
        return fark;
    }

    /**
     * Kategoriye özel fiyat endeksi (Aralık 2024 = 100).
     * Her ayın genel enflasyonu, kategorinin çarpanıyla çarpılıp birikimli olarak uygulanır.
     */
    public double endeks(Kategori kategori, YearMonth ay) {
        double[] tablo = aylikEnflasyonTablosu();
        double endeks = 100.0;
        int son = sira(ay);
        for (int i = 1; i <= son; i++) {
            endeks = endeks * (1 + tablo[i] * kategori.getEnflasyonCarpani() / 100.0);
        }
        return endeks;
    }

    /**
     * Endeks TAHMİNİ: "bilinenSonAy"a kadar gerçek tablo, sonrası beklenen enflasyonla uzatılır.
     * Tahmin modelinin geleceği "kopya çekmeden" hesaplaması için kullanılır.
     */
    public double endeksTahmini(Kategori kategori, YearMonth ay, YearMonth bilinenSonAy) {
        if (!ay.isAfter(bilinenSonAy)) {
            return endeks(kategori, ay);
        }
        double endeks = endeks(kategori, bilinenSonAy);
        double beklenenAylikEnflasyon = getBeklenenAylikEnflasyon();
        YearMonth gecici = bilinenSonAy;
        while (gecici.isBefore(ay)) {
            endeks = endeks * (1 + beklenenAylikEnflasyon * kategori.getEnflasyonCarpani() / 100.0);
            gecici = gecici.plusMonths(1);
        }
        return endeks;
    }

    public double altin(YearMonth ay) {
        return ALTIN_GRAM[sira(ay)];
    }

    public double dolar(YearMonth ay) {
        return DOLAR[sira(ay)];
    }

    public double mevduatAylikOrani(YearMonth ay) {
        return MEVDUAT_AYLIK[sira(ay)];
    }

    public double bist100(YearMonth ay) {
        return BIST100[sira(ay)];
    }

    // ------------------------------------------------------------------
    //  GELECEK SENARYOSU (yıllık %)
    // ------------------------------------------------------------------

    public double altinYillikBeklenti() {
        return ALTIN_YILLIK_BEKLENTI;
    }

    public double dolarYillikBeklenti() {
        return DOLAR_YILLIK_BEKLENTI;
    }

    public double hisseYillikBeklenti() {
        return HISSE_YILLIK_BEKLENTI;
    }

    /** Mevduat: tablodaki son aylık faiz 12 ay boyunca bileşik işletilir (%2,3 aylık -> ~%31 yıllık). */
    public double mevduatYillikBeklenti() {
        return aylikOraniYillikYap(mevduatAylikOrani(getSonAy()));
    }

    /** Enflasyon: seçili endeksin beklenen aylık enflasyonunun yıllık karşılığı (%2 aylık -> ~%27 yıllık). */
    public double yillikEnflasyonBeklentisi() {
        return aylikOraniYillikYap(getBeklenenAylikEnflasyon());
    }

    /** Aylık oranı 12 ay bileşik işleterek yıllık orana çevirir. */
    private double aylikOraniYillikYap(double aylikOran) {
        double carpan = 1.0;
        for (int i = 0; i < 12; i++) {
            carpan = carpan * (1 + aylikOran / 100.0);
        }
        return (carpan - 1) * 100.0;
    }
}
