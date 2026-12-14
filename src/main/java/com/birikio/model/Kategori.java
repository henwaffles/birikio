package com.birikio.model;

/**
 * Harcama kategorileri.
 * kontrolEdilebilir: Kullanıcı bu harcamayı kısabilir mi? (kira/fatura kısılamaz, yemek siparişi kısılabilir)
 * enflasyonCarpani: Bu kategorinin fiyatları genel enflasyona göre ne kadar hızlı artıyor.
 *                   (TÜFE ana harcama gruplarına göre yaklaşık değerler. 1.15 = genelden %15 hızlı)
 */
public enum Kategori {
    MARKET("Market", true, 1.00),
    YEMEK_SIPARISI("Yemek Siparişi", true, 1.15),
    KAFE("Kafe & Kahve", true, 1.15),
    RESTORAN("Restoran", true, 1.15),
    ULASIM("Ulaşım", false, 0.90),
    FATURA("Fatura", false, 1.20),
    ABONELIK("Abonelik", true, 0.80),
    ALISVERIS("Alışveriş", true, 0.80),
    EGLENCE("Eğlence", true, 0.90),
    DIGER("Diğer", true, 1.00),
    GELIR("Gelir", false, 1.00);

    private final String ad;
    private final boolean kontrolEdilebilir;
    private final double enflasyonCarpani;

    Kategori(String ad, boolean kontrolEdilebilir, double enflasyonCarpani) {
        this.ad = ad;
        this.kontrolEdilebilir = kontrolEdilebilir;
        this.enflasyonCarpani = enflasyonCarpani;
    }

    public String getAd() {
        return ad;
    }

    public boolean isKontrolEdilebilir() {
        return kontrolEdilebilir;
    }

    public double getEnflasyonCarpani() {
        return enflasyonCarpani;
    }

    /** Sabit giderlerin tahmini daha kesindir, bu yüzden belirsizlik payları daha dardır. */
    public boolean isSabitGider() {
        return this == FATURA || this == ABONELIK || this == ULASIM;
    }

    @Override
    public String toString() {
        return ad;
    }
}
