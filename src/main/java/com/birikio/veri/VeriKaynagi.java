package com.birikio.veri;

import java.util.List;

/**
 * Banka verisinin NEREDEN geldiğini soyutlayan arayüz (INTERFACE).
 *
 * Uygulamanın geri kalanı verinin simülatörden mi, gerçek bankadan mı geldiğini bilmez;
 * sadece bu arayüzle konuşur. İleride gerçek açık bankacılık eklendiğinde
 * yalnızca yeni bir sınıf yazmak yeterli olur (POLİMORFİZM).
 *
 * Satırlar bankaların ekstre formatındaki gibi ham metin olarak gelir:
 *   "14.12.2026;MIGROS;-312,40"
 */
public interface VeriKaynagi {

    /** Kaynağın kullanıcıya gösterilecek adı. */
    String getAd();

    /** Geçmiş hesap hareketlerini ham satırlar halinde getirir. */
    List<String> gecmisHareketleriGetir();

    /** Yeni (canlı) bir hesap hareketi getirir. Yeni hareket yoksa null döner. */
    String yeniHareketGetir();
}
