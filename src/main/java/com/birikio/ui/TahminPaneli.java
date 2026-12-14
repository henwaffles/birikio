package com.birikio.ui;

import com.birikio.model.Kategori;
import com.birikio.model.Tahmin;
import com.birikio.servis.Analizci;
import com.birikio.servis.ParaBicimi;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import java.util.Map;

/** Gelecek ay tahmini, birikim planı, modelin isabet oranı ve abonelikler. */
public class TahminPaneli extends JPanel {

    private static final int ISABET_AY_SAYISI = 6;

    private final AnaPencere pencere;
    private final JLabel ayBasligi = Tema.griYazi(" ");
    private final JLabel aralik = Tema.etiket(" ", 36f, Font.BOLD, Tema.YAZI);
    private final Rozet beklenenRozeti = new Rozet(" ", Tema.MAVI);
    private final Rozet butceRozeti = new Rozet(" ", Tema.GRI);
    private final Rozet farkRozeti = new Rozet(" ", Tema.KIRMIZI);
    private final Rozet isabetRozeti = new Rozet(" ", Tema.YESIL);
    private final MaddeListesi plan = new MaddeListesi();
    private final MaddeListesi isabetler = new MaddeListesi();
    private final MaddeListesi abonelikler = new MaddeListesi();
    private final DefaultTableModel kategoriTablosu;
    private final JLabel endeksBilgisi = Tema.etiket(" ", 14f, Font.BOLD, Tema.YAZI);
    private final JLabel beklentiBilgisi = Tema.griYazi(" ");

    public TahminPaneli(AnaPencere pencere) {
        this.pencere = pencere;
        setOpaque(false);
        setLayout(new BorderLayout(0, 18));

        // ---- Üst: büyük tahmin kartı ----
        Kart ust = new Kart(new BorderLayout(20, 0));
        ust.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));
        JPanel yazilar = Tema.panel(null);
        yazilar.setLayout(new BoxLayout(yazilar, BoxLayout.Y_AXIS));
        ayBasligi.setAlignmentX(Component.LEFT_ALIGNMENT);
        aralik.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel rozetler = Tema.panel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        rozetler.setAlignmentX(Component.LEFT_ALIGNMENT);
        rozetler.add(beklenenRozeti);
        rozetler.add(javax.swing.Box.createHorizontalStrut(8));
        rozetler.add(butceRozeti);
        rozetler.add(javax.swing.Box.createHorizontalStrut(8));
        rozetler.add(farkRozeti);
        yazilar.add(ayBasligi);
        yazilar.add(javax.swing.Box.createVerticalStrut(6));
        yazilar.add(aralik);
        yazilar.add(javax.swing.Box.createVerticalStrut(12));
        yazilar.add(rozetler);
        yazilar.add(javax.swing.Box.createVerticalStrut(10));
        JLabel not = Tema.griYazi("Geçmiş harcamalar seçili endeksle enflasyondan arındırılır; trend ve mevsimsellikle tahmin edilir.");
        not.setAlignmentX(Component.LEFT_ALIGNMENT);
        yazilar.add(not);
        ust.add(yazilar, BorderLayout.CENTER);

        // Sağ üst: hangi endeksin kullanıldığı (Ayarlar'dan değiştirilir, oranlara kullanıcı karışmaz)
        JPanel endeksKutusu = Tema.panel(new BorderLayout(0, 6));
        endeksKutusu.add(Tema.griYazi("Enflasyon endeksi"), BorderLayout.NORTH);
        endeksKutusu.add(endeksBilgisi, BorderLayout.CENTER);
        endeksKutusu.add(beklentiBilgisi, BorderLayout.SOUTH);
        JPanel sagUst = Tema.panel(new BorderLayout());
        sagUst.add(endeksKutusu, BorderLayout.NORTH);
        ust.add(sagUst, BorderLayout.EAST);
        add(ust, BorderLayout.NORTH);

        // ---- Orta: solda birikim planı + abonelikler, sağda kategori tahmini + model doğrulama ----
        JPanel orta = Tema.panel(new GridLayout(1, 2, 18, 0));
        JPanel sol = Tema.panel(new GridLayout(2, 1, 0, 18));
        sol.add(Tema.baslikliKart("Birikim planı", Tema.kaydirma(plan)));
        sol.add(Tema.baslikliKart("Tespit edilen abonelikler", Tema.kaydirma(abonelikler)));
        orta.add(sol);

        JPanel sag = Tema.panel(new GridLayout(2, 1, 0, 18));
        kategoriTablosu = new DefaultTableModel(new Object[]{"Kategori", "Tahmin", "Son 3 ay (reel)"}, 0) {
            @Override
            public boolean isCellEditable(int satir, int sutun) {
                return false;
            }
        };
        JTable tablo = new JTable(kategoriTablosu);
        javax.swing.JScrollPane tabloAlani = Tema.tabloStili(tablo, 30);
        DefaultTableCellRenderer sagaYasli = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object deger, boolean secili, boolean odak,
                                                           int satir, int sutun) {
                JLabel etiket = (JLabel) super.getTableCellRendererComponent(t, deger, secili, false, satir, sutun);
                etiket.setHorizontalAlignment(SwingConstants.RIGHT);
                etiket.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
                String metin = String.valueOf(deger);
                if (sutun == 2) {
                    etiket.setForeground(metin.startsWith("+") ? Tema.KIRMIZI : Tema.YESIL);
                } else {
                    etiket.setForeground(Tema.YAZI);
                }
                return etiket;
            }
        };
        tablo.getColumnModel().getColumn(1).setCellRenderer(sagaYasli);
        tablo.getColumnModel().getColumn(2).setCellRenderer(sagaYasli);
        sag.add(Tema.baslikliKart("Kategori bazında tahmin", tabloAlani));
        sag.add(Tema.baslikliKart("Model doğrulama (geçmiş aylar)", isabetRozeti, Tema.kaydirma(isabetler)));
        orta.add(sag);
        add(orta, BorderLayout.CENTER);
    }

    public void yenile() {
        Analizci analizci = pencere.getAnalizci();
        double butce = pencere.getKullanici().getAylikButce();
        Tahmin tahmin = analizci.gelecekAyTahmini();

        // Üst kart
        endeksBilgisi.setText(pencere.getPiyasa().getEndeksAdi());
        beklentiBilgisi.setText(String.format(java.util.Locale.forLanguageTag("tr-TR"), "beklenen aylık %%%.1f",
                pencere.getPiyasa().getBeklenenAylikEnflasyon()));
        ayBasligi.setText(ParaBicimi.ay(tahmin.getHedefAy()).toUpperCase() + " TAHMİNİ  ·  alışkanlıkların aynı kalırsa");
        aralik.setText(ParaBicimi.tl(tahmin.getAlt()) + "  –  " + ParaBicimi.tl(tahmin.getUst()));
        double fark = tahmin.getOrta() - butce;
        aralik.setForeground(fark > 0 ? Tema.KIRMIZI : Tema.YESIL);
        beklenenRozeti.setText("Beklenen " + ParaBicimi.tl(tahmin.getOrta()));
        butceRozeti.setText("Bütçe " + ParaBicimi.tl(butce));
        if (fark > 0) {
            farkRozeti.setText("Açık " + ParaBicimi.tl(fark));
            farkRozeti.setRenk(Tema.KIRMIZI);
        } else {
            farkRozeti.setText("Birikim " + ParaBicimi.tl(-fark));
            farkRozeti.setRenk(Tema.YESIL);
        }

        // Birikim planı: ilk satır özet, "•" maddeler öneri, "→" satırı sonuç
        plan.temizle();
        List<String> oneriler = analizci.birikimPlani(tahmin, butce);
        for (int i = 0; i < oneriler.size(); i++) {
            String oneri = oneriler.get(i);
            if (i == 0) {
                plan.ekle(oneri, fark > 0 ? Tema.SARI : Tema.YESIL, true);
            } else if (oneri.startsWith("→")) {
                plan.ekle(oneri.substring(1).trim(), Tema.YESIL, true);
            } else if (oneri.startsWith("•")) {
                plan.ekle(oneri.substring(1).trim(), Tema.MAVI, false);
            } else {
                plan.ekle(oneri, Tema.GRI, false);
            }
        }

        // Kategori tablosu
        kategoriTablosu.setRowCount(0);
        for (Map.Entry<Kategori, Double> satir : tahmin.getKategoriTahminleri().entrySet()) {
            long degisim = Math.round(analizci.artisYuzdesi(satir.getKey()));
            String degisimMetni;
            if (degisim > 0) {
                degisimMetni = "+%" + degisim;
            } else if (degisim < 0) {
                degisimMetni = "-%" + Math.abs(degisim);
            } else {
                degisimMetni = "%0";
            }
            kategoriTablosu.addRow(new Object[]{satir.getKey().getAd(), ParaBicimi.tl(satir.getValue()), degisimMetni});
        }

        // Model doğrulama
        isabetler.temizle();
        for (String sonuc : analizci.tahminIsabetiDetay(ISABET_AY_SAYISI)) {
            isabetler.ekle(sonuc);
        }
        int isabet = analizci.tahminIsabetSayisi(ISABET_AY_SAYISI);
        isabetRozeti.setText(isabet + " / " + ISABET_AY_SAYISI + " isabet");
        isabetRozeti.setRenk(isabet * 2 >= ISABET_AY_SAYISI ? Tema.YESIL : Tema.SARI);

        // Abonelikler
        abonelikler.temizle();
        for (Map.Entry<String, Double> abonelik : analizci.abonelikleriBul().entrySet()) {
            abonelikler.ekle("ABONELIK|" + abonelik.getKey() + "  ·  ayda " + ParaBicimi.tl(abonelik.getValue())
                    + "  ·  yılda " + ParaBicimi.tl(abonelik.getValue() * 12));
        }
    }
}
