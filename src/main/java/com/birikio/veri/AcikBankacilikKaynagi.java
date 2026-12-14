package com.birikio.veri;

import java.util.List;

/**
 * GELECEK SÜRÜM İÇİN İSKELET.
 *
 * Gerçek hayatta veriler, TCMB/BKM'nin Açık Bankacılık Geçidi (GEÇİT) üzerinden,
 * kullanıcının bankada verdiği onayla çekilir. Bu servisi kullanmak için
 * lisanslı bir ödeme kuruluşu olmak gerekir; bu yüzden şimdilik bağlantı kurulmaz.
 *
 * Önemli nokta: Bu sınıf VeriKaynagi arayüzünü uyguladığı için, ileride içi doldurulduğunda
 * uygulamanın başka hiçbir yerini değiştirmeye gerek kalmaz.
 */
public class AcikBankacilikKaynagi implements VeriKaynagi {

    @Override
    public String getAd() {
        return "Açık Bankacılık (BKM GEÇİT) - yakında";
    }

    @Override
    public List<String> gecmisHareketleriGetir() {
        throw new UnsupportedOperationException(
                "Açık bankacılık bağlantısı için lisanslı bir ödeme kuruluşuyla iş birliği gereklidir.");
    }

    @Override
    public String yeniHareketGetir() {
        throw new UnsupportedOperationException(
                "Açık bankacılık bağlantısı için lisanslı bir ödeme kuruluşuyla iş birliği gereklidir.");
    }
}
