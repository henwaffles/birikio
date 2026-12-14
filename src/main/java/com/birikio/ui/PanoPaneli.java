package com.birikio.ui;

import com.birikio.model.Kategori;
import com.birikio.servis.Analizci;
import com.birikio.servis.ParaBicimi;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Pano: bu ayın özeti, grafikler, akıllı uyarılar ve canlı akış. */
public class PanoPaneli extends JPanel {

    private final AnaPencere pencere;

    private final JLabel harcananDegeri = degerEtiketi();
    private final JLabel harcananAlt = Tema.griYazi(" ");
    private final JLabel butceDegeri = degerEtiketi();
    private final JLabel butceAlt = Tema.griYazi(" ");
    private final IlerlemeCubugu butceCubugu = new IlerlemeCubugu();
    private final JLabel projeksiyonDegeri = degerEtiketi();
    private final JLabel projeksiyonAlt = Tema.griYazi("Bugünkü harcama hızına göre");
    private final JLabel abonelikDegeri = degerEtiketi();
    private final JLabel abonelikAlt = Tema.griYazi(" ");

    private final HalkaGrafik halkaGrafik = new HalkaGrafik();
    private final CubukGrafik cubukGrafik = new CubukGrafik();
    private final MaddeListesi uyarilar = new MaddeListesi();

    public PanoPaneli(AnaPencere pencere) {
        this.pencere = pencere;
        setOpaque(false);
        setLayout(new BorderLayout(0, 18));

        // Üst: özet kartları
        JPanel kartlar = Tema.panel(new GridLayout(1, 4, 18, 0));
        kartlar.add(ozetKarti("Bu ay harcanan", harcananDegeri, harcananAlt));
        JPanel butceAltPaneli = Tema.panel(new BorderLayout(0, 8));
        butceAltPaneli.add(butceCubugu, BorderLayout.NORTH);
        butceAltPaneli.add(butceAlt, BorderLayout.SOUTH);
        kartlar.add(ozetKarti("Bütçe kullanımı", butceDegeri, butceAltPaneli));
        kartlar.add(ozetKarti("Ay sonu projeksiyonu", projeksiyonDegeri, projeksiyonAlt));
        kartlar.add(ozetKarti("Aylık abonelikler", abonelikDegeri, abonelikAlt));
        add(kartlar, BorderLayout.NORTH);

        // Orta: grafikler
        JPanel grafikler = Tema.panel(new GridLayout(1, 2, 18, 0));
        grafikler.add(Tema.baslikliKart("Bu ay kategoriler", halkaGrafik));
        grafikler.add(Tema.baslikliKart("Son 12 ayın giderleri", cubukGrafik));
        add(grafikler, BorderLayout.CENTER);

        // Alt: uyarılar ve canlı akış
        JPanel alt = Tema.panel(new GridLayout(1, 2, 18, 0));
        alt.setPreferredSize(new Dimension(100, 250));
        alt.add(Tema.baslikliKart("Akıllı uyarılar", Tema.kaydirma(uyarilar)));
        alt.add(Tema.baslikliKart("Canlı akış ve sistem günlüğü", Tema.kaydirma(pencere.getGunluk())));
        add(alt, BorderLayout.SOUTH);
    }

    private static JLabel degerEtiketi() {
        return Tema.etiket(" ", 28f, Font.BOLD, Tema.YAZI);
    }

    private Kart ozetKarti(String baslik, JLabel deger, JComponent alt) {
        Kart kart = new Kart(new BorderLayout(0, 8));
        kart.add(Tema.griYazi(baslik), BorderLayout.NORTH);
        kart.add(deger, BorderLayout.CENTER);
        kart.add(alt, BorderLayout.SOUTH);
        return kart;
    }

    public void yenile() {
        Analizci analizci = pencere.getAnalizci();
        double butce = pencere.getKullanici().getAylikButce();
        YearMonth buAy = YearMonth.now();

        // --- Kartlar ---
        double harcanan = analizci.aylikGider(buAy);
        harcananDegeri.setText(ParaBicimi.tl(harcanan));
        double gecenAy = analizci.aylikGider(buAy.minusMonths(1));
        double gelen = analizci.aylikGelir(buAy);
        harcananAlt.setText("<html>Bu ay gelen: <font color='" + Tema.hex(Tema.YESIL) + "'>" + ParaBicimi.tl(gelen)
                + "</font></html>");
        harcananAlt.setToolTipText("Geçen ay harcanan: " + ParaBicimi.tl(gecenAy));

        double oran = harcanan / butce;
        Color durumRengi;
        if (oran >= 1) {
            durumRengi = Tema.KIRMIZI;
        } else if (oran >= 0.8) {
            durumRengi = Tema.SARI;
        } else {
            durumRengi = Tema.YESIL;
        }
        butceDegeri.setText("%" + Math.round(oran * 100));
        butceDegeri.setForeground(durumRengi);
        butceCubugu.ayarla(oran, durumRengi);
        butceAlt.setText(ParaBicimi.tl(harcanan) + " / " + ParaBicimi.tl(butce));

        double projeksiyon = analizci.ayIciProjeksiyon();
        projeksiyonDegeri.setText(ParaBicimi.tl(projeksiyon));
        projeksiyonDegeri.setForeground(projeksiyon > butce ? Tema.KIRMIZI : Tema.YESIL);

        Map<String, Double> abonelikler = analizci.abonelikleriBul();
        abonelikDegeri.setText(ParaBicimi.tl(analizci.toplamAbonelik()));
        abonelikAlt.setText(abonelikler.size() + " abonelik otomatik tespit edildi");

        // --- Halka grafik: bu ayın kategori dağılımı ---
        List<String> etiketler = new ArrayList<>();
        List<Double> degerler = new ArrayList<>();
        List<Color> renkler = new ArrayList<>();
        for (Map.Entry<Kategori, Double> parca : analizci.kategoriDagilimi(buAy).entrySet()) {
            etiketler.add(parca.getKey().getAd());
            degerler.add(parca.getValue());
            renkler.add(Tema.kategoriRengi(parca.getKey()));
        }
        halkaGrafik.veriAyarla(etiketler, degerler, renkler);

        // --- Çubuk grafik: son 12 ay (bu ay vurgulu) ---
        List<String> aylar = new ArrayList<>();
        List<Double> giderler = new ArrayList<>();
        for (int i = 11; i >= 0; i--) {
            YearMonth ay = buAy.minusMonths(i);
            aylar.add(ParaBicimi.ay(ay).substring(0, 3));
            giderler.add(analizci.aylikGider(ay));
        }
        cubukGrafik.veriAyarla(aylar, giderler, 11, false);

        // --- Uyarılar ---
        uyarilar.temizle();
        for (String uyari : analizci.uyarilar(butce)) {
            uyarilar.ekle(uyari);
        }
    }

    /** İnce, yuvarlak bütçe çubuğu. */
    private static class IlerlemeCubugu extends JPanel {
        private double oran = 0;
        private Color renk = Tema.YESIL;

        IlerlemeCubugu() {
            setOpaque(false);
            setPreferredSize(new Dimension(100, 8));
        }

        void ayarla(double oran, Color renk) {
            this.oran = Math.min(1.0, Math.max(0, oran));
            this.renk = renk;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int h = getHeight();
            g2.setColor(Tema.KART_ACIK);
            g2.fillRoundRect(0, 0, getWidth(), h, h, h);
            g2.setColor(renk);
            g2.fillRoundRect(0, 0, (int) (getWidth() * oran), h, h, h);
            g2.dispose();
        }
    }
}
