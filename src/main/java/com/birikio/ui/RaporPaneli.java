package com.birikio.ui;

import com.birikio.servis.Analizci;
import com.birikio.servis.ParaBicimi;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Gelir-gider raporu: hesaba giren ve çıkan para, ay ay kalan ve gelir kaynakları. */
public class RaporPaneli extends JPanel {

    private static final int AY_SAYISI = 12;

    private final AnaPencere pencere;
    private final JLabel gelenDegeri = degerEtiketi(Tema.YESIL);
    private final JLabel gidenDegeri = degerEtiketi(Tema.YAZI);
    private final JLabel kalanDegeri = degerEtiketi(Tema.YESIL);
    private final JLabel oranDegeri = degerEtiketi(Tema.YAZI);
    private final JLabel oranAlt = Tema.griYazi(" ");
    private final GelirGiderGrafik grafik = new GelirGiderGrafik();
    private final DefaultTableModel tabloModeli;
    private final MaddeListesi kaynaklar = new MaddeListesi();

    public RaporPaneli(AnaPencere pencere) {
        this.pencere = pencere;
        setOpaque(false);
        setLayout(new BorderLayout(0, 18));

        // Üst: özet kartları
        JPanel kartlar = Tema.panel(new GridLayout(1, 4, 18, 0));
        kartlar.add(ozetKarti("Son 12 ayda gelen para", gelenDegeri, Tema.griYazi("Maaş, burs, harçlık, havale")));
        kartlar.add(ozetKarti("Son 12 ayda harcanan", gidenDegeri, Tema.griYazi("Tüm kartlı ve nakit harcamalar")));
        kartlar.add(ozetKarti("Biriktirilen", kalanDegeri, Tema.griYazi("Gelen − harcanan")));
        kartlar.add(ozetKarti("Birikim oranı", oranDegeri, oranAlt));
        add(kartlar, BorderLayout.NORTH);

        // Orta sol: grafik
        JPanel orta = Tema.panel(new GridLayout(1, 2, 18, 0));
        orta.add(Tema.baslikliKart("Aylık gelen ve giden para", grafik));

        // Orta sağ: ay ay tablo + gelir kaynakları
        tabloModeli = new DefaultTableModel(new Object[]{"Ay", "Gelen", "Giden", "Kalan"}, 0) {
            @Override
            public boolean isCellEditable(int satir, int sutun) {
                return false;
            }
        };
        JTable tablo = new JTable(tabloModeli);
        javax.swing.JScrollPane tabloAlani = Tema.tabloStili(tablo, 30);
        DefaultTableCellRenderer sagaYasli = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object deger, boolean secili, boolean odak,
                                                           int satir, int sutun) {
                JLabel etiket = (JLabel) super.getTableCellRendererComponent(t, deger, secili, false, satir, sutun);
                etiket.setHorizontalAlignment(SwingConstants.RIGHT);
                etiket.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
                if (sutun == 1) {
                    etiket.setForeground(Tema.YESIL);
                } else if (sutun == 3) {
                    etiket.setForeground(String.valueOf(deger).startsWith("-") ? Tema.KIRMIZI : Tema.YAZI);
                } else {
                    etiket.setForeground(Tema.YAZI);
                }
                return etiket;
            }
        };
        for (int i = 1; i <= 3; i++) {
            tablo.getColumnModel().getColumn(i).setCellRenderer(sagaYasli);
        }

        JPanel sag = Tema.panel(new GridLayout(2, 1, 0, 18));
        sag.add(Tema.baslikliKart("Ay ay özet", tabloAlani));
        sag.add(Tema.baslikliKart("Para girişleri (son 12 ay)", Tema.kaydirma(kaynaklar)));
        orta.add(sag);
        add(orta, BorderLayout.CENTER);
    }

    private static JLabel degerEtiketi(java.awt.Color renk) {
        return Tema.etiket(" ", 26f, Font.BOLD, renk);
    }

    private Kart ozetKarti(String baslik, JLabel deger, JLabel alt) {
        Kart kart = new Kart(new BorderLayout(0, 8));
        kart.add(Tema.griYazi(baslik), BorderLayout.NORTH);
        kart.add(deger, BorderLayout.CENTER);
        kart.add(alt, BorderLayout.SOUTH);
        return kart;
    }

    public void yenile() {
        Analizci analizci = pencere.getAnalizci();
        YearMonth son = analizci.sonTamamlananAy();

        double toplamGelen = 0;
        double toplamGiden = 0;
        List<String> etiketler = new ArrayList<>();
        List<Double> gelirler = new ArrayList<>();
        List<Double> giderler = new ArrayList<>();
        tabloModeli.setRowCount(0);

        // Eskiden yeniye 12 ay
        for (int i = AY_SAYISI - 1; i >= 0; i--) {
            YearMonth ay = son.minusMonths(i);
            double gelen = analizci.aylikGelir(ay);
            double giden = analizci.aylikGider(ay);
            toplamGelen += gelen;
            toplamGiden += giden;
            etiketler.add(ParaBicimi.ay(ay).substring(0, 3));
            gelirler.add(gelen);
            giderler.add(giden);
            // Tabloda en yeni ay en üstte dursun
            tabloModeli.insertRow(0, new Object[]{ParaBicimi.ay(ay), ParaBicimi.tl(gelen), ParaBicimi.tl(giden),
                    (gelen - giden < 0 ? "-" : "") + ParaBicimi.tl(Math.abs(gelen - giden))});
        }
        grafik.veriAyarla(etiketler, gelirler, giderler);

        double kalan = toplamGelen - toplamGiden;
        gelenDegeri.setText(ParaBicimi.tl(toplamGelen));
        gidenDegeri.setText(ParaBicimi.tl(toplamGiden));
        kalanDegeri.setText(ParaBicimi.tl(kalan));
        kalanDegeri.setForeground(kalan >= 0 ? Tema.YESIL : Tema.KIRMIZI);

        double oran = toplamGelen > 0 ? kalan / toplamGelen * 100 : 0;
        oranDegeri.setText("%" + Math.round(oran));
        if (oran >= 20) {
            oranAlt.setText("%20 hedefinin üstünde");
            oranDegeri.setForeground(Tema.YESIL);
        } else if (oran >= 10) {
            oranAlt.setText("İyi; hedef %20");
            oranDegeri.setForeground(Tema.SARI);
        } else {
            oranAlt.setText("Düşük: birikim planına göz at");
            oranDegeri.setForeground(Tema.KIRMIZI);
        }

        // Gelir kaynakları
        kaynaklar.temizle();
        for (Map.Entry<String, Double> kaynak : analizci.gelirKaynaklari(AY_SAYISI).entrySet()) {
            kaynaklar.ekle("OK|" + kaynak.getKey() + "  ·  " + ParaBicimi.tl(kaynak.getValue())
                    + "  (aylık ort. " + ParaBicimi.tl(kaynak.getValue() / AY_SAYISI) + ")");
        }
    }
}
