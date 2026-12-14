package com.birikio.servis;

import com.birikio.model.FirsatSonucu;
import com.birikio.model.Islem;
import com.birikio.model.Kategori;
import com.birikio.model.Tahmin;
import com.birikio.model.YatirimSecenegi;
import com.birikio.veri.PiyasaVerisi;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * BİRİKİO'NUN BEYNİ: Tahmin, birikim planı, fırsat maliyeti, abonelik tespiti ve uyarılar.
 * Tüm hesaplar döngüler ve karar yapılarıyla (if-else / switch) yapılır.
 */
public class Analizci {

    /** Otomatik bütçede gelirin ne kadarının birikime ayrılacağı (%20). */
    public static final double BIRIKIM_HEDEFI_ORANI = 0.20;

    private final List<Islem> islemler;
    private final PiyasaVerisi piyasa;
    private double sonPlanKazanci = 0;   // birikimPlani() en son çalıştığında önerilerin toplam aylık kazancı

    public Analizci(List<Islem> islemler, PiyasaVerisi piyasa) {
        this.islemler = islemler;
        this.piyasa = piyasa;
    }

    /** Bugünün içinde bulunduğu ay hariç, tamamlanmış son ay. */
    public YearMonth sonTamamlananAy() {
        return YearMonth.now().minusMonths(1);
    }

    // ------------------------------------------------------------------
    //  TEMEL TOPLAMLAR
    // ------------------------------------------------------------------

    /** Bir ayın toplam gideri. */
    public double aylikGider(YearMonth ay) {
        double toplam = 0;
        for (Islem islem : islemler) {
            if (islem.isGider() && islem.getAy().equals(ay)) {
                toplam += islem.getTutar();
            }
        }
        return toplam;
    }

    /** Bir ayın toplam geliri. */
    public double aylikGelir(YearMonth ay) {
        double toplam = 0;
        for (Islem islem : islemler) {
            if (!islem.isGider() && islem.getAy().equals(ay)) {
                toplam += islem.getTutar();
            }
        }
        return toplam;
    }

    /** Bir kategorinin belirli bir aydaki toplam gideri. */
    public double kategoriGideri(Kategori kategori, YearMonth ay) {
        double toplam = 0;
        for (Islem islem : islemler) {
            if (islem.isGider() && islem.getKategori() == kategori && islem.getAy().equals(ay)) {
                toplam += islem.getTutar();
            }
        }
        return toplam;
    }

    /** Bir ayın kategori kategori dağılımı (pasta grafik için). */
    public Map<Kategori, Double> kategoriDagilimi(YearMonth ay) {
        Map<Kategori, Double> dagilim = new LinkedHashMap<>();
        for (Kategori kategori : Kategori.values()) {
            if (kategori == Kategori.GELIR) {
                continue;
            }
            double tutar = kategoriGideri(kategori, ay);
            if (tutar > 0) {
                dagilim.put(kategori, tutar);
            }
        }
        return dagilim;
    }

    // ------------------------------------------------------------------
    //  ENFLASYON DÜZELTMESİ
    // ------------------------------------------------------------------

    /**
     * Bir ayın harcamasını, başka bir ayın fiyatlarına çevirir.
     * Örn: 2025 Mart'ın 1.000 TL'lik market harcaması, 2026 Kasım fiyatlarıyla kaç TL eder?
     */
    public double reelDeger(double tutar, Kategori kategori, YearMonth harcamaAyi, YearMonth referansAy) {
        return tutar * piyasa.endeks(kategori, referansAy) / piyasa.endeks(kategori, harcamaAyi);
    }

    private double reelKategoriGideri(Kategori kategori, YearMonth ay, YearMonth referansAy) {
        return reelDeger(kategoriGideri(kategori, ay), kategori, ay, referansAy);
    }

    // ------------------------------------------------------------------
    //  TAHMİN MODELİ
    // ------------------------------------------------------------------

    /**
     * Bir ayın harcamasını tahmin eder. Sadece "sonBilinenAy"a kadarki veriyi kullanır.
     *
     * Her kategori için:
     *   1) Son 3 ayın harcaması enflasyondan arındırılır ve ortalaması alınır (TREND)
     *   2) Geçen yıl aynı dönemde harcamanın nasıl değiştiğine bakılır (MEVSİMSELLİK)
     *   3) Beklenen enflasyon geri eklenir
     *   4) Sabit giderlere dar, değişken giderlere geniş belirsizlik payı verilir
     */
    public Tahmin tahminEt(YearMonth hedefAy, YearMonth sonBilinenAy) {
        Map<Kategori, Double> kategoriTahminleri = new LinkedHashMap<>();
        double alt = 0;
        double orta = 0;
        double ust = 0;

        for (Kategori kategori : Kategori.values()) {
            if (kategori == Kategori.GELIR) {
                continue;
            }

            // 1) Trend: son 3 ayın enflasyondan arındırılmış ortalaması
            double toplam = 0;
            for (int i = 0; i < 3; i++) {
                toplam += reelKategoriGideri(kategori, sonBilinenAy.minusMonths(i), sonBilinenAy);
            }
            double ortalama = toplam / 3;
            if (ortalama == 0) {
                continue;
            }

            // 2) Mevsimsellik: geçen yıl hedef ay, önceki 3 aya göre ne kadar farklıydı?
            double mevsimKatsayisi = mevsimKatsayisiHesapla(kategori, hedefAy, sonBilinenAy);

            // 3) Beklenen enflasyonu geri ekle
            double enflasyonOrani = piyasa.endeksTahmini(kategori, hedefAy, sonBilinenAy)
                    / piyasa.endeks(kategori, sonBilinenAy);
            double kategoriTahmini = ortalama * mevsimKatsayisi * enflasyonOrani;

            // 4) Belirsizlik payı
            double pay;
            if (kategori.isSabitGider()) {
                pay = 0.08;
            } else {
                pay = 0.20;
            }

            kategoriTahminleri.put(kategori, kategoriTahmini);
            orta += kategoriTahmini;
            alt += kategoriTahmini * (1 - pay);
            ust += kategoriTahmini * (1 + pay);
        }
        return new Tahmin(hedefAy, alt, orta, ust, kategoriTahminleri);
    }

    /** Gelecek ayın tahmini (kullanıcıya gösterilen ana tahmin). */
    public Tahmin gelecekAyTahmini() {
        return tahminEt(YearMonth.now().plusMonths(1), sonTamamlananAy());
    }

    private double mevsimKatsayisiHesapla(Kategori kategori, YearMonth hedefAy, YearMonth sonBilinenAy) {
        YearMonth gecenYilHedef = hedefAy.minusYears(1);
        YearMonth gecenYilSon = sonBilinenAy.minusYears(1);
        // Geçen yılın verisi yoksa mevsim etkisi uygulanmaz
        if (gecenYilSon.minusMonths(2).isBefore(ilkVeriAyi())) {
            return 1.0;
        }
        double oncekiToplam = 0;
        for (int i = 0; i < 3; i++) {
            oncekiToplam += reelKategoriGideri(kategori, gecenYilSon.minusMonths(i), gecenYilSon);
        }
        double oncekiOrtalama = oncekiToplam / 3;
        double hedefDegeri = reelKategoriGideri(kategori, gecenYilHedef, gecenYilSon);
        if (oncekiOrtalama == 0) {
            return 1.0;
        }
        double katsayi = hedefDegeri / oncekiOrtalama;
        // Aşırı uç değerleri sınırla
        if (katsayi < 0.6) {
            katsayi = 0.6;
        } else if (katsayi > 1.8) {
            katsayi = 1.8;
        }
        return katsayi;
    }

    private YearMonth ilkVeriAyi() {
        YearMonth ilk = YearMonth.now();
        for (Islem islem : islemler) {
            if (islem.getAy().isBefore(ilk)) {
                ilk = islem.getAy();
            }
        }
        return ilk;
    }

    /**
     * MODEL DOĞRULAMA: Model, geçmiş ayları "bilmiyormuş gibi" tahmin eder ve
     * gerçekleşen tutarla karşılaştırır. Her satır "ISABET|..." ya da "ISKA|..." biçimindedir.
     */
    public List<String> tahminIsabetiDetay(int aySayisi) {
        List<String> sonuc = new ArrayList<>();
        YearMonth son = sonTamamlananAy();
        for (int i = aySayisi - 1; i >= 0; i--) {
            YearMonth hedef = son.minusMonths(i);
            Tahmin tahmin = tahminEt(hedef, hedef.minusMonths(1));
            double gercek = aylikGider(hedef);
            String isaret = tahmin.araliktaMi(gercek) ? "ISABET|" : "ISKA|";
            sonuc.add(isaret + ParaBicimi.ay(hedef) + ":  tahmin " + ParaBicimi.tl(tahmin.getAlt())
                    + " – " + ParaBicimi.tl(tahmin.getUst()) + "   gerçekleşen " + ParaBicimi.tl(gercek));
        }
        return sonuc;
    }

    /** Son N ayda tahminin kaç kez aralık içinde kaldığı. */
    public int tahminIsabetSayisi(int aySayisi) {
        int isabet = 0;
        YearMonth son = sonTamamlananAy();
        for (int i = 0; i < aySayisi; i++) {
            YearMonth hedef = son.minusMonths(i);
            Tahmin tahmin = tahminEt(hedef, hedef.minusMonths(1));
            if (tahmin.araliktaMi(aylikGider(hedef))) {
                isabet++;
            }
        }
        return isabet;
    }

    // ------------------------------------------------------------------
    //  BİRİKİM PLANI
    // ------------------------------------------------------------------

    /**
     * Tahmin bütçeyi aşıyorsa, açığı kapatmak için somut öneriler üretir.
     * Sadece KONTROL EDİLEBİLİR harcamalara dokunur (fatura kısılamaz, yemek siparişi kısılabilir).
     */
    public List<String> birikimPlani(Tahmin tahmin, double butce) {
        List<String> oneriler = new ArrayList<>();
        double acik = tahmin.getOrta() - butce;

        if (acik <= 0) {
            oneriler.add("İyi haber: Tahminin bütçenin altında. Ay sonunda yaklaşık "
                    + ParaBicimi.tl(-acik) + " biriktirebilirsin.");
        } else {
            oneriler.add("Bütçeni yaklaşık " + ParaBicimi.tl(acik) + " aşman bekleniyor. Açığı kapatmak için:");
        }

        double kazanilan = 0;

        // 1) En son başlayan abonelik: genellikle unutulan deneme üyeliğidir
        Map<String, Double> abonelikler = abonelikleriBul();
        String sonAbonelik = enYeniAbonelik(abonelikler);
        if (sonAbonelik != null) {
            double tutar = abonelikler.get(sonAbonelik);
            oneriler.add("• " + sonAbonelik + " aboneliği son aylarda başlamış. Kullanmıyorsan iptal et: ayda "
                    + ParaBicimi.tl(tutar) + " (yılda " + ParaBicimi.tl(tutar * 12) + ")");
            kazanilan += tutar;
        }

        // 2) Artışı en yüksek kontrol edilebilir kategorilerden kısıntı öner
        Map<Kategori, Double> tahminler = tahmin.getKategoriTahminleri();
        List<Kategori> siralama = kontrolEdilebilirleriSirala(tahminler);
        for (Kategori kategori : siralama) {
            if (acik > 0 && kazanilan >= acik) {
                break;
            }
            double kategoriTahmini = tahminler.get(kategori);
            double kisinti = kategoriTahmini * kisintiOrani(kategori);
            double artis = artisYuzdesi(kategori);
            String artisMetni = artis > 10 ? " (son 3 ayda %" + Math.round(artis) + " arttı)" : "";
            oneriler.add("• " + kategori.getAd() + artisMetni + ": %" + Math.round(kisintiOrani(kategori) * 100)
                    + " azaltırsan ayda " + ParaBicimi.tl(kisinti) + " kazanırsın");
            kazanilan += kisinti;
        }

        if (acik > 0) {
            if (kazanilan >= acik) {
                oneriler.add("→ Toplam " + ParaBicimi.tl(kazanilan) + ": açık kapanıyor.");
            } else {
                oneriler.add("→ Toplam " + ParaBicimi.tl(kazanilan) + ": açığın bir kısmı kapanıyor. Bütçeni gözden geçir.");
            }
        } else {
            oneriler.add("→ Bu önerilerle birikimini ayda " + ParaBicimi.tl(kazanilan) + " daha artırabilirsin.");
        }
        sonPlanKazanci = kazanilan;
        return oneriler;
    }

    /** Kategoriye göre önerilecek kısıntı oranı (SWITCH ile karar). */
    private double kisintiOrani(Kategori kategori) {
        switch (kategori) {
            case YEMEK_SIPARISI:
            case KAFE:
                return 0.30;
            case RESTORAN:
            case EGLENCE:
            case ALISVERIS:
                return 0.25;
            default:
                return 0.15;
        }
    }

    /** Kontrol edilebilir kategorileri, son 3 aydaki artışa göre büyükten küçüğe sıralar. */
    private List<Kategori> kontrolEdilebilirleriSirala(Map<Kategori, Double> tahminler) {
        List<Kategori> liste = new ArrayList<>();
        for (Kategori kategori : tahminler.keySet()) {
            if (kategori.isKontrolEdilebilir() && kategori != Kategori.ABONELIK && kategori != Kategori.MARKET) {
                liste.add(kategori);
            }
        }
        // Basit seçmeli sıralama (selection sort): en çok artan başa
        for (int i = 0; i < liste.size() - 1; i++) {
            int enBuyuk = i;
            for (int j = i + 1; j < liste.size(); j++) {
                if (artisYuzdesi(liste.get(j)) > artisYuzdesi(liste.get(enBuyuk))) {
                    enBuyuk = j;
                }
            }
            Kategori gecici = liste.get(i);
            liste.set(i, liste.get(enBuyuk));
            liste.set(enBuyuk, gecici);
        }
        return liste;
    }

    /** Son 3 ayın reel ortalaması, ondan önceki 3 aya göre yüzde kaç değişti? */
    public double artisYuzdesi(Kategori kategori) {
        YearMonth son = sonTamamlananAy();
        double yeni = 0;
        double eski = 0;
        for (int i = 0; i < 3; i++) {
            yeni += reelKategoriGideri(kategori, son.minusMonths(i), son);
            eski += reelKategoriGideri(kategori, son.minusMonths(i + 3), son);
        }
        if (eski == 0) {
            return 0;
        }
        return (yeni - eski) / eski * 100;
    }

    /** En son hesaplanan birikim planı uygulanırsa ayda kaç TL daha biriktirilir. */
    public double getSonPlanKazanci() {
        return sonPlanKazanci;
    }

    // ------------------------------------------------------------------
    //  BİRİKİM HEDEFİ VE GELİR RAPORU
    // ------------------------------------------------------------------

    /** Son N tamamlanmış ayda ortalama aylık birikim: (gelen para - giden para). */
    public double ortalamaAylikBirikim(int aySayisi) {
        YearMonth son = sonTamamlananAy();
        double toplam = 0;
        for (int i = 0; i < aySayisi; i++) {
            YearMonth ay = son.minusMonths(i);
            toplam += aylikGelir(ay) - aylikGider(ay);
        }
        return toplam / aySayisi;
    }

    /**
     * OTOMATİK BÜTÇE: Son 3 ayda hesaba gelen paranın ortalamasının %80'i.
     * Böylece gelirin en az %20'si birikime kalır (yaygın "%20 birikim" kuralı). 100 TL'ye yuvarlanır.
     */
    public double onerilenButce() {
        YearMonth son = sonTamamlananAy();
        double toplamGelir = 0;
        for (int i = 0; i < 3; i++) {
            toplamGelir += aylikGelir(son.minusMonths(i));
        }
        double butce = toplamGelir / 3 * (1 - BIRIKIM_HEDEFI_ORANI);
        return Math.round(butce / 100) * 100.0;
    }

    /** Hedef tutara, ayda belirli bir miktar biriktirerek kaç ayda ulaşılır? Birikim yoksa -1. */
    public int hedefeKacAy(double hedefTutari, double aylikBirikim) {
        if (aylikBirikim <= 0) {
            return -1;
        }
        return (int) Math.ceil(hedefTutari / aylikBirikim);
    }

    /**
     * Son N ayda hesaba gelen paranın kaynaklara göre toplamı.
     * Arkadaşlardan gelen FAST havaleleri tek kalemde toplanır.
     */
    public Map<String, Double> gelirKaynaklari(int aySayisi) {
        Map<String, Double> kaynaklar = new LinkedHashMap<>();
        YearMonth son = sonTamamlananAy();
        YearMonth baslangic = son.minusMonths(aySayisi - 1);
        for (Islem islem : islemler) {
            if (islem.isGider() || islem.getAy().isBefore(baslangic) || islem.getAy().isAfter(son)) {
                continue;
            }
            String kaynak = islem.getAciklama();
            if (kaynak.startsWith("FAST GELEN")) {
                kaynak = "Arkadaşlardan gelen havaleler";
            }
            double onceki = kaynaklar.getOrDefault(kaynak, 0.0);
            kaynaklar.put(kaynak, onceki + islem.getTutar());
        }
        return kaynaklar;
    }

    // ------------------------------------------------------------------
    //  ABONELİK TESPİTİ
    // ------------------------------------------------------------------

    /**
     * Son 4 ayın en az 3'ünde aynı yere, ayın aynı günlerinde (±3 gün) ve benzer tutarda (±%15)
     * ödeme yapılmışsa bu bir aboneliktir. Dönen harita: açıklama -> son aylık tutar.
     */
    public Map<String, Double> abonelikleriBul() {
        Map<String, Double> abonelikler = new LinkedHashMap<>();
        YearMonth son = sonTamamlananAy();

        // Son ayda ödenen her farklı açıklamayı aday olarak değerlendir
        for (Islem aday : islemler) {
            if (!aday.isGider() || !aday.getAy().equals(son) || abonelikler.containsKey(aday.getAciklama())) {
                continue;
            }
            int ayliTekrar = 0;
            boolean tutarlarBenzer = true;
            for (int i = 0; i < 4; i++) {
                YearMonth ay = son.minusMonths(i);
                int buAydakiSayi = 0;
                double buAydakiTutar = 0;
                int buAydakiGun = 0;
                for (Islem islem : islemler) {
                    if (islem.isGider() && islem.getAy().equals(ay) && islem.getAciklama().equals(aday.getAciklama())) {
                        buAydakiSayi++;
                        buAydakiTutar = islem.getTutar();
                        buAydakiGun = islem.getTarih().getDayOfMonth();
                    }
                }
                if (buAydakiSayi == 1) {
                    ayliTekrar++;
                    double fark = Math.abs(buAydakiTutar - aday.getTutar()) / aday.getTutar();
                    int gunFarki = Math.abs(buAydakiGun - aday.getTarih().getDayOfMonth());
                    if (fark > 0.15 || gunFarki > 3) {
                        tutarlarBenzer = false;
                    }
                }
            }
            if (ayliTekrar >= 3 && tutarlarBenzer && aday.getKategori() != Kategori.FATURA) {
                abonelikler.put(aday.getAciklama(), aday.getTutar());
            }
        }
        return abonelikler;
    }

    public double toplamAbonelik() {
        double toplam = 0;
        for (double tutar : abonelikleriBul().values()) {
            toplam += tutar;
        }
        return toplam;
    }

    /** Bulunan abonelikler arasından en son başlamış olanı (ilk ödeme tarihi en yeni). */
    private String enYeniAbonelik(Map<String, Double> abonelikler) {
        String enYeni = null;
        LocalDate enYeniTarih = null;
        for (String aciklama : abonelikler.keySet()) {
            LocalDate ilkOdeme = null;
            for (Islem islem : islemler) {
                if (islem.getAciklama().equals(aciklama)
                        && (ilkOdeme == null || islem.getTarih().isBefore(ilkOdeme))) {
                    ilkOdeme = islem.getTarih();
                }
            }
            // Sadece son 12 ay içinde başlamış abonelikler "yeni" sayılır
            if (ilkOdeme != null && ilkOdeme.isAfter(LocalDate.now().minusMonths(12))
                    && (enYeniTarih == null || ilkOdeme.isAfter(enYeniTarih))) {
                enYeni = aciklama;
                enYeniTarih = ilkOdeme;
            }
        }
        return enYeni;
    }

    // ------------------------------------------------------------------
    //  FIRSAT MALİYETİ
    // ------------------------------------------------------------------

    /**
     * "Son N ayda bu kategoriye harcadığın parayı yatırsaydın, X yıl sonra elinde ne olurdu?"
     *
     * İki aşamada hesaplanır:
     *   1) GEÇMİŞ: Her ayın harcaması o ayın fiyatından altın, dolar, hisse veya mevduata yatırılır
     *      ve bugünkü fiyatlarla değerlenir. (Geçmiş fiyat tablolarıyla, tahmin içermez.)
     *   2) GELECEK: Bugünkü değer, her aracın varsayılan yıllık getirisiyle X yıl daha büyütülür.
     *      Ayrıca enflasyon düşülerek "bugünün parasıyla" karşılığı da hesaplanır.
     */
    public FirsatSonucu firsatMaliyeti(Kategori kategori, int aySayisi, int yilSayisi) {
        YearMonth son = sonTamamlananAy();
        YearMonth bugun = YearMonth.now();

        double harcanan = 0;
        double altinGram = 0;
        double dolarMiktari = 0;
        double hisseAdedi = 0;   // BIST 100 endeksinden kaç "birim" alındığı
        double mevduat = 0;

        // 1) GEÇMİŞ: her ay harcanan para o ayın fiyatından yatırılır
        for (int i = aySayisi - 1; i >= 0; i--) {
            YearMonth ay = son.minusMonths(i);
            double tutar = kategoriGideri(kategori, ay);

            harcanan += tutar;
            altinGram += tutar / piyasa.altin(ay);
            dolarMiktari += tutar / piyasa.dolar(ay);
            hisseAdedi += tutar / piyasa.bist100(ay);
            // Mevduat: o ay yatırılan para, o aydan itibaren faiz işler
            mevduat = (mevduat + tutar) * (1 + piyasa.mevduatAylikOrani(ay) / 100.0);
        }

        // 2) GELECEK: bugünkü değerler yıllık beklentilerle büyütülür
        double enflasyon = piyasa.yillikEnflasyonBeklentisi();
        List<YatirimSecenegi> secenekler = new ArrayList<>();
        secenekler.add(secenekOlustur("Altın", altinGram * piyasa.altin(bugun),
                piyasa.altinYillikBeklenti(), yilSayisi, enflasyon));
        secenekler.add(secenekOlustur("Dolar", dolarMiktari * piyasa.dolar(bugun),
                piyasa.dolarYillikBeklenti(), yilSayisi, enflasyon));
        secenekler.add(secenekOlustur("Hisse", hisseAdedi * piyasa.bist100(bugun),
                piyasa.hisseYillikBeklenti(), yilSayisi, enflasyon));
        secenekler.add(secenekOlustur("Mevduat", mevduat,
                piyasa.mevduatYillikBeklenti(), yilSayisi, enflasyon));

        return new FirsatSonucu(kategori, aySayisi, yilSayisi, harcanan, secenekler);
    }

    /** Bugünkü değeri yıl yıl bileşik büyütür; aynı sürede fiyatlar da enflasyonla artar. */
    private YatirimSecenegi secenekOlustur(String ad, double bugunkuDeger, double yillikGetiri,
                                           int yilSayisi, double yillikEnflasyon) {
        double gelecekDeger = bugunkuDeger;
        double fiyatSeviyesi = 1.0;
        for (int yil = 0; yil < yilSayisi; yil++) {
            gelecekDeger = gelecekDeger * (1 + yillikGetiri / 100.0);
            fiyatSeviyesi = fiyatSeviyesi * (1 + yillikEnflasyon / 100.0);
        }
        double reelDeger = gelecekDeger / fiyatSeviyesi;
        return new YatirimSecenegi(ad, yillikGetiri, bugunkuDeger, gelecekDeger, reelDeger);
    }

    // ------------------------------------------------------------------
    //  ANLIK UYARILAR
    // ------------------------------------------------------------------

    /**
     * Bu ayki harcamaya göre ay sonu projeksiyonu.
     * Olağan harcamalar günlük hıza göre ay sonuna uzatılır; olağandışı tek seferlik
     * harcamalar (anomaliler) uzatılmaz, sadece bir kez eklenir.
     */
    public double ayIciProjeksiyon() {
        LocalDate bugun = LocalDate.now();
        YearMonth buAy = YearMonth.now();
        double olagan = 0;
        double olagandisi = 0;
        for (Islem islem : islemler) {
            if (islem.isGider() && islem.getAy().equals(buAy)) {
                if (olagandisiMi(islem)) {
                    olagandisi += islem.getTutar();
                } else {
                    olagan += islem.getTutar();
                }
            }
        }
        return olagan / bugun.getDayOfMonth() * bugun.lengthOfMonth() + olagandisi;
    }

    /** Harcama, kategorisinin 12 aylık ortalama işlem tutarının 4 katından büyükse olağandışıdır. */
    private boolean olagandisiMi(Islem islem) {
        double ortalama = ortalamaIslemTutari(islem.getKategori(), 12);
        return ortalama > 0 && islem.getTutar() > ortalama * 4;
    }

    /** Uyarılar "SEVIYE|metin" biçimindedir. Seviye: KRITIK, UYARI veya OK (arayüz rengi buna göre seçer). */
    public List<String> uyarilar(double butce) {
        List<String> uyarilar = new ArrayList<>();
        YearMonth buAy = YearMonth.now();
        double harcanan = aylikGider(buAy);
        double oran = harcanan / butce * 100;

        // Bütçe kullanımı
        if (oran >= 100) {
            uyarilar.add("KRITIK|Bu ay bütçeni aştın: " + ParaBicimi.tl(harcanan) + " / " + ParaBicimi.tl(butce));
        } else if (oran >= 80) {
            uyarilar.add("UYARI|Bütçe kullanımı %" + Math.round(oran) + ". Kalan: " + ParaBicimi.tl(butce - harcanan));
        }

        // Ay sonu projeksiyonu
        double projeksiyon = ayIciProjeksiyon();
        if (projeksiyon > butce) {
            uyarilar.add("UYARI|Bu gidişle ay sonunda " + ParaBicimi.tl(projeksiyon) + " harcayacaksın (bütçe "
                    + ParaBicimi.tl(butce) + ")");
        }

        // Hızla artan kategoriler
        Kategori[] izlenenler = {Kategori.YEMEK_SIPARISI, Kategori.KAFE, Kategori.RESTORAN, Kategori.EGLENCE, Kategori.ALISVERIS};
        for (Kategori kategori : izlenenler) {
            double artis = artisYuzdesi(kategori);
            if (artis >= 25) {
                uyarilar.add("UYARI|" + kategori.getAd() + " harcaman son 3 ayda enflasyondan arındırılmış olarak %"
                        + Math.round(artis) + " arttı");
            }
        }

        // Olağandışı tek harcama
        for (Islem islem : islemler) {
            if (islem.isGider() && islem.getAy().equals(buAy) && olagandisiMi(islem)) {
                double ortalama = ortalamaIslemTutari(islem.getKategori(), 12);
                uyarilar.add("KRITIK|Olağandışı harcama: " + islem.getAciklama() + " " + ParaBicimi.tl(islem.getTutar())
                        + " (bu kategoride ortalama " + ParaBicimi.tl(ortalama) + ")");
            }
        }

        if (uyarilar.isEmpty()) {
            uyarilar.add("OK|Her şey yolunda, bu ay planın dahilindesin.");
        }
        return uyarilar;
    }

    private double ortalamaIslemTutari(Kategori kategori, int aySayisi) {
        YearMonth baslangic = sonTamamlananAy().minusMonths(aySayisi - 1);
        double toplam = 0;
        int sayi = 0;
        for (Islem islem : islemler) {
            if (islem.isGider() && islem.getKategori() == kategori
                    && !islem.getAy().isBefore(baslangic) && !islem.getAy().isAfter(sonTamamlananAy())) {
                toplam += islem.getTutar();
                sayi++;
            }
        }
        return sayi == 0 ? 0 : toplam / sayi;
    }
}
