package com.birikio.servis;

import com.birikio.model.GelirIslemi;
import com.birikio.model.GiderIslemi;
import com.birikio.model.Islem;
import com.birikio.model.Kategori;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/**
 * Bankadan gelen ham metin satırını ("14.12.2026;MIGROS;-312,40") Islem nesnesine çevirir.
 * Hatalı her durumda GecersizIslemException fırlatır; böylece program ASLA çökmez.
 */
public class IslemAyristirici {

    // "uuuu" + STRICT: 31 Şubat gibi var olmayan tarihleri de reddeder
    private static final DateTimeFormatter TARIH_FORMATI =
            DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(ResolverStyle.STRICT);

    public Islem ayristir(String satir) throws GecersizIslemException {
        // 1) Boş satır kontrolü
        if (satir == null || satir.isBlank()) {
            throw new GecersizIslemException("Boş satır", String.valueOf(satir));
        }

        // 2) Alan sayısı kontrolü (tarih;açıklama;tutar)
        String[] alanlar = satir.split(";", -1);
        if (alanlar.length != 3) {
            throw new GecersizIslemException("Eksik veya fazla alan", satir);
        }

        // 3) Tarih kontrolü
        LocalDate tarih;
        try {
            tarih = LocalDate.parse(alanlar[0].trim(), TARIH_FORMATI);
        } catch (DateTimeParseException e) {
            throw new GecersizIslemException("Geçersiz tarih", satir);
        }
        if (tarih.isAfter(LocalDate.now())) {
            throw new GecersizIslemException("Gelecek tarihli işlem", satir);
        }

        // 4) Açıklama kontrolü
        String aciklama = alanlar[1].trim();
        if (aciklama.isEmpty()) {
            throw new GecersizIslemException("Açıklama boş", satir);
        }

        // 5) Tutar kontrolü (Türkçe format: 1.234,56)
        double tutar;
        try {
            String metin = alanlar[2].trim();
            if (metin.contains(",")) {
                metin = metin.replace(".", "").replace(",", ".");
            }
            tutar = Double.parseDouble(metin);
        } catch (NumberFormatException e) {
            throw new GecersizIslemException("Geçersiz tutar", satir);
        }
        // Double.parseDouble "NaN" ve "Infinity" yazısını da kabul eder; bunlar geçerli tutar değildir
        if (Double.isNaN(tutar) || Double.isInfinite(tutar)) {
            throw new GecersizIslemException("Geçersiz tutar", satir);
        }
        if (tutar == 0) {
            throw new GecersizIslemException("Tutar sıfır olamaz", satir);
        }

        // Negatif tutar = gider, pozitif tutar = gelir
        if (tutar < 0) {
            return new GiderIslemi(tarih, aciklama, -tutar, Kategori.DIGER);
        }
        return new GelirIslemi(tarih, aciklama, tutar);
    }
}
