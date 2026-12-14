package com.birikio.model;

import java.time.LocalDate;
import java.time.YearMonth;

/**
 * Tüm banka hareketlerinin ortak atası (SOYUT SINIF).
 * Doğrudan "Islem" nesnesi oluşturulamaz; ya GiderIslemi ya da GelirIslemi oluşturulur.
 * Alanlar private'tır (veri gizliliği), dışarıdan sadece getter ile okunur.
 */
public abstract class Islem {

    private final LocalDate tarih;
    private final String aciklama;
    private final double tutar;      // Her zaman pozitif tutulur, yönünü alt sınıf belirler
    private Kategori kategori;

    protected Islem(LocalDate tarih, String aciklama, double tutar, Kategori kategori) {
        this.tarih = tarih;
        this.aciklama = aciklama;
        this.tutar = tutar;
        this.kategori = kategori;
    }

    /** Alt sınıflar kendi türünü söylemek ZORUNDA (abstract metot). */
    public abstract String getTur();

    public abstract boolean isGider();

    public LocalDate getTarih() {
        return tarih;
    }

    public YearMonth getAy() {
        return YearMonth.from(tarih);
    }

    public String getAciklama() {
        return aciklama;
    }

    public double getTutar() {
        return tutar;
    }

    public Kategori getKategori() {
        return kategori;
    }

    public void setKategori(Kategori kategori) {
        this.kategori = kategori;
    }
}
