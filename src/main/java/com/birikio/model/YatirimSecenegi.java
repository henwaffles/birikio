package com.birikio.model;

/**
 * Fırsat maliyeti hesabındaki tek bir yatırım aracı (Altın, Dolar, Hisse, Mevduat).
 *
 * Üç değer tutar:
 *   bugunkuDeger : Harcanan para o aylarda bu araca yatırılsaydı BUGÜN ne ederdi (geçmiş fiyatlarla)
 *   gelecekDeger : Bugünkü değer, varsayılan yıllık getiriyle N yıl daha bekletilseydi ne olurdu
 *   reelDeger    : Gelecek değerin "bugünün parasıyla" karşılığı (enflasyon düşülmüş hali)
 */
public class YatirimSecenegi {

    private final String ad;
    private final double yillikGetiri;   // Gelecek için varsayılan yıllık getiri (%)
    private final double bugunkuDeger;
    private final double gelecekDeger;
    private final double reelDeger;

    public YatirimSecenegi(String ad, double yillikGetiri, double bugunkuDeger, double gelecekDeger, double reelDeger) {
        this.ad = ad;
        this.yillikGetiri = yillikGetiri;
        this.bugunkuDeger = bugunkuDeger;
        this.gelecekDeger = gelecekDeger;
        this.reelDeger = reelDeger;
    }

    public String getAd() {
        return ad;
    }

    public double getYillikGetiri() {
        return yillikGetiri;
    }

    public double getBugunkuDeger() {
        return bugunkuDeger;
    }

    public double getGelecekDeger() {
        return gelecekDeger;
    }

    public double getReelDeger() {
        return reelDeger;
    }
}
