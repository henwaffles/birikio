package com.birikio.model;

import java.time.LocalDate;

/** Hesaptan para çıkışı (harcama). Islem sınıfından KALITIM alır. */
public class GiderIslemi extends Islem {

    public GiderIslemi(LocalDate tarih, String aciklama, double tutar, Kategori kategori) {
        super(tarih, aciklama, tutar, kategori);
    }

    @Override
    public String getTur() {
        return "Gider";
    }

    @Override
    public boolean isGider() {
        return true;
    }
}
