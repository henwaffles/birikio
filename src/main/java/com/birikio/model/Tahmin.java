package com.birikio.model;

import java.time.YearMonth;
import java.util.Map;

/** Bir ay için yapılan harcama tahmininin sonucu. Tek sayı değil, ALT-ÜST aralık verir. */
public class Tahmin {

    private final YearMonth hedefAy;
    private final double alt;
    private final double orta;
    private final double ust;
    private final Map<Kategori, Double> kategoriTahminleri;

    public Tahmin(YearMonth hedefAy, double alt, double orta, double ust, Map<Kategori, Double> kategoriTahminleri) {
        this.hedefAy = hedefAy;
        this.alt = alt;
        this.orta = orta;
        this.ust = ust;
        this.kategoriTahminleri = kategoriTahminleri;
    }

    public YearMonth getHedefAy() {
        return hedefAy;
    }

    public double getAlt() {
        return alt;
    }

    public double getOrta() {
        return orta;
    }

    public double getUst() {
        return ust;
    }

    public Map<Kategori, Double> getKategoriTahminleri() {
        return kategoriTahminleri;
    }

    /** Gerçekleşen tutar tahmin aralığının içinde mi? (Modelin isabet kontrolü için) */
    public boolean araliktaMi(double gerceklesen) {
        return gerceklesen >= alt && gerceklesen <= ust;
    }
}
