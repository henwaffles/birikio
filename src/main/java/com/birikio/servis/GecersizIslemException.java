package com.birikio.servis;

/**
 * KENDİ YAZDIĞIMIZ İSTİSNA SINIFI.
 * Bankadan gelen bir satır okunamadığında fırlatılır; program çökmez,
 * hatalı satır atlanır ve sebebiyle birlikte kayda geçer.
 */
public class GecersizIslemException extends Exception {

    private final String hamSatir;

    public GecersizIslemException(String mesaj, String hamSatir) {
        super(mesaj);
        this.hamSatir = hamSatir;
    }

    public String getHamSatir() {
        return hamSatir;
    }
}
