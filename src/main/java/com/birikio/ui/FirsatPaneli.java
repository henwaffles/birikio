package com.birikio.ui;

import com.birikio.model.FirsatSonucu;
import com.birikio.model.Kategori;
import com.birikio.model.YatirimSecenegi;
import com.birikio.servis.ParaBicimi;
import com.birikio.veri.PiyasaVerisi;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

/**
 * "Bu harcamayı yatırsaydın, X yıl sonra ne olurdu?" ekranı.
 * Geçmişte harcanan para önce bugünkü değerine getirilir, sonra X yıl ileri taşınır.
 */
public class FirsatPaneli extends JPanel {

    private static final int[] AY_SECENEKLERI = {6, 12, 24};
    private static final int[] YIL_SECENEKLERI = {1, 3, 5, 10};
    // Kart sırası Analizci'deki seçenek sırasıyla aynıdır: Altın, Dolar, Hisse, Mevduat
    private static final Color[] KART_RENKLERI = {Tema.SARI, Tema.YESIL, Tema.MOR, Tema.MAVI};

    private final AnaPencere pencere;
    private final JComboBox<Kategori> kategoriSecici = new JComboBox<>();
    private final JComboBox<String> sureSecici = new JComboBox<>(new String[]{"Son 6 ay", "Son 12 ay", "Son 24 ay"});
    private final JComboBox<String> yilSecici = new JComboBox<>(new String[]{"1 yıl sonra", "3 yıl sonra", "5 yıl sonra", "10 yıl sonra"});
    private final JLabel anaCumle = Tema.etiket(" ", 19f, Font.PLAIN, Tema.YAZI);
    private final JLabel varsayimNotu = Tema.griYazi(" ");

    // Her yatırım kartı için: başlık, büyük değer, alt açıklama
    private final JLabel[] kartBasliklari = new JLabel[4];
    private final JLabel[] kartDegerleri = new JLabel[4];
    private final JLabel[] kartAltYazilari = new JLabel[4];
    private final CubukGrafik grafik = new CubukGrafik();

    public FirsatPaneli(AnaPencere pencere) {
        this.pencere = pencere;
        setOpaque(false);
        setLayout(new BorderLayout(0, 18));

        for (Kategori kategori : Kategori.values()) {
            if (kategori.isKontrolEdilebilir()) {
                kategoriSecici.addItem(kategori);
            }
        }
        kategoriSecici.setSelectedItem(Kategori.KAFE);
        sureSecici.setSelectedIndex(1);   // Son 12 ay
        yilSecici.setSelectedIndex(2);    // 5 yıl sonra
        kategoriSecici.setPreferredSize(new Dimension(200, 36));
        sureSecici.setPreferredSize(new Dimension(140, 36));
        yilSecici.setPreferredSize(new Dimension(140, 36));
        kategoriSecici.addActionListener(e -> yenile());
        sureSecici.addActionListener(e -> yenile());
        yilSecici.addActionListener(e -> yenile());

        // Üst: seçimler + ana cümle + yatırım kartları
        JPanel secimler = Tema.panel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        secimler.add(Tema.griYazi("Alışkanlık"));
        secimler.add(kategoriSecici);
        secimler.add(Tema.griYazi("   Harcama dönemi"));
        secimler.add(sureSecici);
        secimler.add(Tema.griYazi("   Ne zaman?"));
        secimler.add(yilSecici);

        Kart cumleKarti = new Kart(new BorderLayout());
        cumleKarti.add(anaCumle);

        JPanel yatirimKartlari = Tema.panel(new GridLayout(1, 4, 18, 0));
        for (int i = 0; i < 4; i++) {
            kartBasliklari[i] = Tema.griYazi(" ");
            kartDegerleri[i] = Tema.etiket(" ", 26f, Font.BOLD, KART_RENKLERI[i]);
            kartAltYazilari[i] = Tema.griYazi(" ");
            yatirimKartlari.add(yatirimKarti(kartBasliklari[i], kartDegerleri[i], kartAltYazilari[i]));
        }

        JPanel ust = Tema.panel(new BorderLayout(0, 18));
        ust.add(secimler, BorderLayout.NORTH);
        ust.add(cumleKarti, BorderLayout.CENTER);
        ust.add(yatirimKartlari, BorderLayout.SOUTH);
        add(ust, BorderLayout.NORTH);

        grafik.renkleriAyarla(Tema.MAVI, Tema.YESIL);
        add(Tema.baslikliKart("Harcadığın para ve yatırsaydın ulaşacağı değer", grafik), BorderLayout.CENTER);
        add(varsayimNotu, BorderLayout.SOUTH);
    }

    private Kart yatirimKarti(JLabel baslik, JLabel deger, JLabel alt) {
        Kart kart = new Kart(new BorderLayout(0, 8));
        kart.add(baslik, BorderLayout.NORTH);
        kart.add(deger, BorderLayout.CENTER);
        kart.add(alt, BorderLayout.SOUTH);
        return kart;
    }

    public void yenile() {
        Kategori kategori = (Kategori) kategoriSecici.getSelectedItem();
        if (kategori == null) {
            return;
        }
        int aySayisi = AY_SECENEKLERI[Math.max(0, sureSecici.getSelectedIndex())];
        int yilSayisi = YIL_SECENEKLERI[Math.max(0, yilSecici.getSelectedIndex())];
        FirsatSonucu sonuc = pencere.getAnalizci().firsatMaliyeti(kategori, aySayisi, yilSayisi);
        YatirimSecenegi enIyi = sonuc.getEnIyiSecenek();

        // Ana cümle
        String yesil = Tema.hex(Tema.YESIL);
        anaCumle.setText("<html>Son <b>" + aySayisi + " ayda</b> " + kategori.getAd() + " için <b>"
                + ParaBicimi.tl(sonuc.getHarcanan()) + "</b> harcadın.<br>Bu parayı yatırsaydın en iyi seçenek <b>"
                + enIyi.getAd().toLowerCase() + "</b>: <b>" + yilSayisi + " yıl sonra</b> elinde "
                + "<b><font color='" + yesil + "'>" + ParaBicimi.tl(enIyi.getGelecekDeger()) + "</font></b> olurdu."
                + "<br><font color='" + Tema.hex(Tema.GRI) + "'>Bugünün parasıyla bu " + ParaBicimi.tl(enIyi.getReelDeger())
                + " eder (enflasyon düşülmüş hali).</font></html>");

        // Yatırım kartları + grafik verisi
        List<String> etiketler = new ArrayList<>();
        List<Double> degerler = new ArrayList<>();
        etiketler.add("Harcanan");
        degerler.add(sonuc.getHarcanan());

        int enIyiSira = 1;
        for (int i = 0; i < sonuc.getSecenekler().size(); i++) {
            YatirimSecenegi secenek = sonuc.getSecenekler().get(i);
            kartBasliklari[i].setText(secenek.getAd() + "  ·  yıllık ~%" + Math.round(secenek.getYillikGetiri()));
            kartDegerleri[i].setText(ParaBicimi.tl(secenek.getGelecekDeger()));
            kartAltYazilari[i].setText("Bugünkü değeri: " + ParaBicimi.tl(secenek.getBugunkuDeger()));

            etiketler.add(secenek.getAd());
            degerler.add(secenek.getGelecekDeger());
            if (secenek == enIyi) {
                enIyiSira = i + 1;   // grafikte ilk çubuk "Harcanan" olduğu için +1
            }
        }
        grafik.veriAyarla(etiketler, degerler, enIyiSira, true);

        // Varsayımlar ekranda açıkça yazılır (akademik dürüstlük)
        PiyasaVerisi piyasa = pencere.getPiyasa();
        varsayimNotu.setText("<html><div style='width:810px'>Bugüne kadarki kısım geçmiş (yaklaşık) fiyatlarla hesaplanır. Sonraki yıllar bir "
                + "<b>varsayımdır</b>: yıllık altın %" + Math.round(piyasa.altinYillikBeklenti())
                + ", dolar %" + Math.round(piyasa.dolarYillikBeklenti())
                + ", hisse (BIST 100) %" + Math.round(piyasa.hisseYillikBeklenti())
                + ", mevduat %" + Math.round(piyasa.mevduatYillikBeklenti())
                + ". \"Bugünün parasıyla\" değeri, yıllık %" + Math.round(piyasa.yillikEnflasyonBeklentisi())
                + " enflasyon (" + piyasa.getEndeksAdi() + ", son 12 ay ortalaması) düşülerek bulunur. Geçmiş getiri geleceği garanti etmez.</div></html>");
    }
}
