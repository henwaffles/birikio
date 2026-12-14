package com.birikio.servis;

import com.birikio.model.Islem;
import com.birikio.model.Kategori;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Harcamaları açıklamasındaki anahtar kelimelere göre OTOMATİK kategorilere ayırır.
 * Kullanıcı bir kategoriyi düzelttiğinde bunu yeni bir kural olarak öğrenir.
 */
public class KategoriMotoru {

    // Anahtar kelime -> kategori. LinkedHashMap: kurallar eklendiği sırayla denenir.
    private final Map<String, Kategori> kurallar = new LinkedHashMap<>();

    public KategoriMotoru() {
        // Sıra önemli: daha özel kural ("TRENDYOL YEMEK") daha genel kuraldan ("TRENDYOL") önce gelir.
        kuralEkle("TRENDYOL YEMEK", Kategori.YEMEK_SIPARISI);
        kuralEkle("YEMEKSEPETI", Kategori.YEMEK_SIPARISI);
        kuralEkle("GETIR", Kategori.YEMEK_SIPARISI);
        kuralEkle("MIGROS YEMEK", Kategori.YEMEK_SIPARISI);

        kuralEkle("MIGROS", Kategori.MARKET);
        kuralEkle("A101", Kategori.MARKET);
        kuralEkle("BIM", Kategori.MARKET);
        kuralEkle("SOK MARKET", Kategori.MARKET);
        kuralEkle("CARREFOUR", Kategori.MARKET);
        kuralEkle("MACROCENTER", Kategori.MARKET);
        kuralEkle("BAKKAL", Kategori.MARKET);

        kuralEkle("STARBUCKS", Kategori.KAFE);
        kuralEkle("KAHVE", Kategori.KAFE);
        kuralEkle("ESPRESSOLAB", Kategori.KAFE);
        kuralEkle("SIMIT", Kategori.KAFE);
        kuralEkle("TCHIBO", Kategori.KAFE);

        kuralEkle("YEMEKHANE", Kategori.RESTORAN);
        kuralEkle("BURGER", Kategori.RESTORAN);
        kuralEkle("MCDONALDS", Kategori.RESTORAN);
        kuralEkle("DONER", Kategori.RESTORAN);
        kuralEkle("KOFTECI", Kategori.RESTORAN);
        kuralEkle("LOKANTA", Kategori.RESTORAN);
        kuralEkle("PIDE", Kategori.RESTORAN);

        kuralEkle("ISTANBULKART", Kategori.ULASIM);
        kuralEkle("BITAKSI", Kategori.ULASIM);
        kuralEkle("UBER", Kategori.ULASIM);
        kuralEkle("MARTI", Kategori.ULASIM);

        kuralEkle("FATURA", Kategori.FATURA);
        kuralEkle("DOGALGAZ", Kategori.FATURA);
        kuralEkle("ELEKTRIK", Kategori.FATURA);

        kuralEkle("NETFLIX", Kategori.ABONELIK);
        kuralEkle("SPOTIFY", Kategori.ABONELIK);
        kuralEkle("YOUTUBE", Kategori.ABONELIK);
        kuralEkle("DISNEY", Kategori.ABONELIK);
        kuralEkle("APPLE.COM", Kategori.ABONELIK);
        kuralEkle("CHATGPT", Kategori.ABONELIK);
        kuralEkle("SPOR SALONU", Kategori.ABONELIK);

        kuralEkle("TRENDYOL", Kategori.ALISVERIS);
        kuralEkle("HEPSIBURADA", Kategori.ALISVERIS);
        kuralEkle("AMAZON", Kategori.ALISVERIS);
        kuralEkle("ZARA", Kategori.ALISVERIS);
        kuralEkle("WAIKIKI", Kategori.ALISVERIS);
        kuralEkle("DECATHLON", Kategori.ALISVERIS);
        kuralEkle("MEDIAMARKT", Kategori.ALISVERIS);

        kuralEkle("BILETIX", Kategori.EGLENCE);
        kuralEkle("STEAM", Kategori.EGLENCE);
        kuralEkle("PLAYSTATION", Kategori.EGLENCE);
        kuralEkle("CINEMAXIMUM", Kategori.EGLENCE);
        kuralEkle("BOWLING", Kategori.EGLENCE);
        // Eşleşmeyen her şey (eczane, berber, kırtasiye, ATM, arkadaşa havale...) "Diğer" olur.
    }

    /** Yeni kural ekler. Kullanıcının düzeltmesiyle öğrenilen kurallar EN ÖNE alınır. */
    public void kuralEkle(String anahtarKelime, Kategori kategori) {
        String anahtar = anahtarKelime.toUpperCase(Locale.ROOT).trim();
        kurallar.remove(anahtar);
        kurallar.put(anahtar, kategori);
    }

    /** Kullanıcının elle yaptığı düzeltmeyi öğrenir: öncelikli kural olarak başa ekler. */
    public void ogren(String aciklama, Kategori kategori) {
        Map<String, Kategori> yeni = new LinkedHashMap<>();
        yeni.put(aciklama.toUpperCase(Locale.ROOT).trim(), kategori);
        for (Map.Entry<String, Kategori> kural : kurallar.entrySet()) {
            if (!yeni.containsKey(kural.getKey())) {
                yeni.put(kural.getKey(), kural.getValue());
            }
        }
        kurallar.clear();
        kurallar.putAll(yeni);
    }

    /** Açıklamaya uyan ilk kuralın kategorisini döndürür. Hiçbiri uymazsa DIGER. */
    public Kategori kategoriBul(String aciklama) {
        String metin = aciklama.toUpperCase(Locale.ROOT);
        for (Map.Entry<String, Kategori> kural : kurallar.entrySet()) {
            if (metin.contains(kural.getKey())) {
                return kural.getValue();
            }
        }
        return Kategori.DIGER;
    }

    /** Tek bir işlemi kategorize eder (gelirler zaten GELIR kategorisindedir). */
    public void kategorile(Islem islem) {
        if (islem.isGider()) {
            islem.setKategori(kategoriBul(islem.getAciklama()));
        }
    }

    /** Öğrenilen yeni kurala göre tüm işlemleri baştan kategorize eder. */
    public void hepsiniYenidenKategorile(List<Islem> islemler) {
        for (Islem islem : islemler) {
            kategorile(islem);
        }
    }
}
