package com.birikio.model;

import java.util.List;

/**
 * "Bu parayı harcamak yerine yatırsaydın ne olurdu?" hesabının sonucu.
 * Her yatırım aracı (altın, dolar, hisse, mevduat) bir YatirimSecenegi nesnesidir.
 */
public class FirsatSonucu {

    private final Kategori kategori;
    private final int aySayisi;                       // Geriye dönük kaç ayın harcaması
    private final int yilSayisi;                      // Bugünden sonra kaç yıl bekletileceği
    private final double harcanan;                    // Gerçekte harcanan toplam (nominal TL)
    private final List<YatirimSecenegi> secenekler;

    public FirsatSonucu(Kategori kategori, int aySayisi, int yilSayisi, double harcanan,
                        List<YatirimSecenegi> secenekler) {
        this.kategori = kategori;
        this.aySayisi = aySayisi;
        this.yilSayisi = yilSayisi;
        this.harcanan = harcanan;
        this.secenekler = secenekler;
    }

    public Kategori getKategori() {
        return kategori;
    }

    public int getAySayisi() {
        return aySayisi;
    }

    public int getYilSayisi() {
        return yilSayisi;
    }

    public double getHarcanan() {
        return harcanan;
    }

    public List<YatirimSecenegi> getSecenekler() {
        return secenekler;
    }

    /** Gelecekte en çok değere ulaşan yatırım seçeneği. */
    public YatirimSecenegi getEnIyiSecenek() {
        YatirimSecenegi enIyi = secenekler.get(0);
        for (YatirimSecenegi secenek : secenekler) {
            if (secenek.getGelecekDeger() > enIyi.getGelecekDeger()) {
                enIyi = secenek;
            }
        }
        return enIyi;
    }
}
