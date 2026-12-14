package com.birikio.ui;

import com.birikio.model.Hedef;
import com.birikio.model.Tahmin;
import com.birikio.servis.Analizci;
import com.birikio.servis.HedefServisi;
import com.birikio.servis.ParaBicimi;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.time.YearMonth;
import java.util.List;

/**
 * Birikim hedefleri: "Yaz tatili için 30.000 TL" gibi hedefler eklenir.
 * Uygulama, şu anki gidişle ve birikim planı uygulanırsa hedefe kaç ayda ulaşılacağını gösterir.
 */
public class HedefPaneli extends JPanel {

    private final AnaPencere pencere;
    private final HedefServisi hedefServisi;
    private final JTextField adAlani = Tema.metinAlani("örn. Yaz tatili");
    private final TutarAlani tutarAlani = new TutarAlani("örn. 30.000");
    private final JLabel formHatasi = Tema.etiket(" ", 12.5f, Font.PLAIN, Tema.KIRMIZI);
    private final JLabel aylikBirikimDegeri = Tema.etiket(" ", 30f, Font.BOLD, Tema.YESIL);
    private final JLabel aylikBirikimAlt = Tema.griYazi(" ");
    private final JLabel planliBirikim = Tema.etiket(" ", 14f, Font.BOLD, Tema.YAZI);
    private final JPanel hedefListesi = Tema.panel(null);

    public HedefPaneli(AnaPencere pencere) {
        this.pencere = pencere;
        this.hedefServisi = new HedefServisi(pencere.getKullanici().getKullaniciAdi());
        setOpaque(false);
        setLayout(new BorderLayout(0, 18));

        // ---- Üst sol: yeni hedef formu ----
        Kart formKarti = new Kart(new BorderLayout(0, 12));
        formKarti.add(Tema.etiket("Yeni hedef", 14f, Font.BOLD, Tema.YAZI), BorderLayout.NORTH);
        JPanel alanlar = Tema.panel(new GridLayout(1, 2, 12, 0));
        alanlar.add(Tema.formAlani("Ne için biriktiriyorsun?", adAlani));
        alanlar.add(Tema.formAlani("Hedef tutar (TL)", tutarAlani));
        formKarti.add(alanlar, BorderLayout.CENTER);
        JButton ekleButonu = Tema.anaButon("Hedef Ekle");
        ekleButonu.addActionListener(e -> hedefEkle());
        tutarAlani.addActionListener(e -> hedefEkle());   // Enter tuşu da ekler
        JPanel formAlt = Tema.panel(new BorderLayout(12, 0));
        formAlt.add(formHatasi, BorderLayout.CENTER);
        formAlt.add(ekleButonu, BorderLayout.EAST);
        formKarti.add(formAlt, BorderLayout.SOUTH);

        // ---- Üst sağ: aylık birikim gücü ----
        Kart gucKarti = new Kart(new BorderLayout(0, 6));
        gucKarti.add(Tema.griYazi("Aylık birikim gücün (son 3 ay ortalaması)"), BorderLayout.NORTH);
        gucKarti.add(aylikBirikimDegeri, BorderLayout.CENTER);
        JPanel gucAlt = Tema.panel(new BorderLayout(0, 4));
        gucAlt.add(aylikBirikimAlt, BorderLayout.NORTH);
        gucAlt.add(planliBirikim, BorderLayout.SOUTH);
        gucKarti.add(gucAlt, BorderLayout.SOUTH);

        JPanel ust = Tema.panel(new GridLayout(1, 2, 18, 0));
        ust.add(formKarti);
        ust.add(gucKarti);
        add(ust, BorderLayout.NORTH);

        // ---- Orta: hedef listesi ----
        hedefListesi.setLayout(new BoxLayout(hedefListesi, BoxLayout.Y_AXIS));
        JPanel listeSarici = Tema.panel(new BorderLayout());
        listeSarici.add(hedefListesi, BorderLayout.NORTH);
        add(Tema.baslikliKart("Hedeflerin", Tema.kaydirma(listeSarici)), BorderLayout.CENTER);
        add(Tema.griYazi("Birikim gücü = hesabına gelen para − harcadığın para. Hedefler bu bilgisayarda saklanır."),
                BorderLayout.SOUTH);
    }

    private void hedefEkle() {
        try {
            hedefServisi.hedefEkle(adAlani.getText(), tutarAlani.getText());
            pencere.gunlugeYaz("Yeni hedef eklendi: " + adAlani.getText().trim());
            adAlani.setText("");
            tutarAlani.setText("");
            formHatasi.setText(" ");
            yenile();
        } catch (IllegalArgumentException | IllegalStateException e) {
            // Hatalı girişte program çökmez; ne yanlış olduğu formun altında yazar
            formHatasi.setText(e.getMessage());
        }
    }

    private void hedefSil(Hedef hedef) {
        if (!Diyalog.onayla(this, "Hedefi sil", "\"" + hedef.getAd() + "\" hedefi silinsin mi?", "Sil")) {
            return;
        }
        try {
            hedefServisi.hedefSil(hedef);
            yenile();
        } catch (IllegalStateException e) {
            Diyalog.hata(this, "Silinemedi", e.getMessage());
        }
    }

    public void yenile() {
        Analizci analizci = pencere.getAnalizci();
        double aylikBirikim = analizci.ortalamaAylikBirikim(3);

        // Birikim planı uygulanırsa ayda ne kadar daha birikir?
        Tahmin tahmin = analizci.gelecekAyTahmini();
        analizci.birikimPlani(tahmin, pencere.getKullanici().getAylikButce());
        double planliAylik = aylikBirikim + analizci.getSonPlanKazanci();

        aylikBirikimDegeri.setText(ParaBicimi.tl(aylikBirikim) + " / ay");
        aylikBirikimDegeri.setForeground(aylikBirikim > 0 ? Tema.YESIL : Tema.KIRMIZI);
        aylikBirikimAlt.setText("Hesabına gelen para ile harcamaların arasındaki fark");
        planliBirikim.setText("Birikim planını uygularsan: " + ParaBicimi.tl(planliAylik) + " / ay");

        // Hedef listesi
        hedefListesi.removeAll();
        List<Hedef> hedefler;
        try {
            hedefler = hedefServisi.hedefleriGetir();
        } catch (IllegalStateException e) {
            hedefListesi.add(Tema.etiket(e.getMessage(), 13f, Font.PLAIN, Tema.KIRMIZI));
            hedefListesi.revalidate();
            return;
        }
        if (hedefler.isEmpty()) {
            JLabel bos = Tema.griYazi("Henüz bir hedefin yok. Yukarıdan ekle: örn. \"Yaz tatili\" – 30.000 TL");
            bos.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
            hedefListesi.add(bos);
        }
        for (Hedef hedef : hedefler) {
            int normalAy = analizci.hedefeKacAy(hedef.getTutar(), aylikBirikim);
            int planliAy = analizci.hedefeKacAy(hedef.getTutar(), planliAylik);
            hedefListesi.add(hedefSatiri(hedef, normalAy, planliAy));
            hedefListesi.add(Box.createVerticalStrut(12));
        }
        hedefListesi.revalidate();
        hedefListesi.repaint();
    }

    /** Tek bir hedefin kartı: adı, tutarı ve iki süre çubuğu. */
    private JComponent hedefSatiri(Hedef hedef, int normalAy, int planliAy) {
        JPanel satir = new JPanel(new BorderLayout(24, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Tema.KART_ACIK);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.dispose();
            }
        };
        satir.setOpaque(false);
        satir.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 12));
        satir.setAlignmentX(Component.LEFT_ALIGNMENT);
        satir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        JPanel sol = Tema.panel(new BorderLayout(0, 4));
        sol.setPreferredSize(new Dimension(220, 60));
        sol.add(Tema.etiket(hedef.getAd(), 16f, Font.BOLD, Tema.YAZI), BorderLayout.NORTH);
        sol.add(Tema.etiket(ParaBicimi.tl(hedef.getTutar()), 22f, Font.BOLD, Tema.YESIL), BorderLayout.CENTER);
        satir.add(sol, BorderLayout.WEST);

        // En uzun süre çubuğun tamamı kabul edilir, diğeri ona oranla çizilir
        int enUzun = Math.max(normalAy, planliAy);
        JPanel cubuklar = Tema.panel(new GridLayout(2, 1, 0, 10));
        cubuklar.add(sureSatiri("Şu gidişle", normalAy, enUzun, Tema.MAVI));
        cubuklar.add(sureSatiri("Birikim planıyla", planliAy, enUzun, Tema.YESIL));
        satir.add(cubuklar, BorderLayout.CENTER);

        JButton sil = Tema.yaziButonu("Sil", Tema.GRI);
        sil.addActionListener(e -> hedefSil(hedef));
        JPanel sag = Tema.panel(new FlowLayout(FlowLayout.RIGHT, 0, 12));
        sag.add(sil);
        satir.add(sag, BorderLayout.EAST);
        return satir;
    }

    private JComponent sureSatiri(String baslik, int ay, int enUzun, Color renk) {
        JPanel panel = Tema.panel(new BorderLayout(12, 0));
        JLabel etiket = Tema.griYazi(baslik);
        etiket.setPreferredSize(new Dimension(110, 20));
        panel.add(etiket, BorderLayout.WEST);

        String metin;
        double oran;
        if (ay < 0) {
            metin = "Şu an birikim yok";
            oran = 0;
        } else if (ay > 600) {
            metin = "50 yıldan uzun";
            oran = 1;
        } else {
            YearMonth varis = YearMonth.now().plusMonths(ay);
            metin = ay + " ay  ·  " + ParaBicimi.ay(varis);
            oran = (double) ay / enUzun;
        }
        panel.add(new SureCubugu(oran, renk), BorderLayout.CENTER);
        JLabel sure = Tema.etiket(metin, 13f, Font.BOLD, ay < 0 ? Tema.KIRMIZI : Tema.YAZI);
        sure.setPreferredSize(new Dimension(170, 20));
        panel.add(sure, BorderLayout.EAST);
        return panel;
    }

    /** İnce, yuvarlak süre çubuğu (elle çizilir). */
    private static class SureCubugu extends JComponent {
        private final double oran;
        private final Color renk;

        SureCubugu(double oran, Color renk) {
            this.oran = oran;
            this.renk = renk;
            setPreferredSize(new Dimension(100, 20));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int yukseklik = 8;
            int y = (getHeight() - yukseklik) / 2;
            g2.setColor(Tema.KENAR);
            g2.fillRoundRect(0, y, getWidth(), yukseklik, yukseklik, yukseklik);
            g2.setColor(renk);
            g2.fillRoundRect(0, y, (int) (getWidth() * oran), yukseklik, yukseklik, yukseklik);
            g2.dispose();
        }
    }
}
