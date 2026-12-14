package com.birikio.model;

import java.time.LocalDate;

/** Hesaba para girişi (burs, harçlık, maaş). Islem sınıfından KALITIM alır. */
public class GelirIslemi extends Islem {

    public GelirIslemi(LocalDate tarih, String aciklama, double tutar) {
        super(tarih, aciklama, tutar, Kategori.GELIR);
    }

    @Override
    public String getTur() {
        return "Gelir";
    }

    @Override
    public boolean isGider() {
        return false;
    }
}
