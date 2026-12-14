package com.birikio.model;

/** Kullanıcının birikim hedefi. Örn: "Yaz tatili", 30.000 TL. */
public class Hedef {

    private final String ad;
    private final double tutar;

    public Hedef(String ad, double tutar) {
        if (ad == null || ad.isBlank()) {
            throw new IllegalArgumentException("Hedef adı boş olamaz.");
        }
        if (tutar <= 0) {
            throw new IllegalArgumentException("Hedef tutarı 0'dan büyük olmalıdır.");
        }
        this.ad = ad.trim();
        this.tutar = tutar;
    }

    public String getAd() {
        return ad;
    }

    public double getTutar() {
        return tutar;
    }
}
