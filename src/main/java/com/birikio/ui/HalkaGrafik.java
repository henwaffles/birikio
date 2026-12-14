package com.birikio.ui;

import com.birikio.servis.ParaBicimi;

import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.util.ArrayList;
import java.util.List;

/** Ortası boş halka (donut) grafik + sağında açıklama listesi. Tamamen elle çizilir. */
public class HalkaGrafik extends JComponent {

    private final List<String> etiketler = new ArrayList<>();
    private final List<Double> degerler = new ArrayList<>();
    private final List<Color> renkler = new ArrayList<>();

    public void veriAyarla(List<String> yeniEtiketler, List<Double> yeniDegerler, List<Color> yeniRenkler) {
        etiketler.clear();
        degerler.clear();
        renkler.clear();
        etiketler.addAll(yeniEtiketler);
        degerler.addAll(yeniDegerler);
        renkler.addAll(yeniRenkler);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        double toplam = 0;
        for (double deger : degerler) {
            toplam += deger;
        }
        if (toplam <= 0) {
            g2.setColor(Tema.GRI);
            g2.drawString("Bu ay henüz harcama yok", 10, getHeight() / 2);
            g2.dispose();
            return;
        }

        // Halkanın boyutu ve konumu
        int boyut = Math.max(60, Math.min(getHeight() - 10, (int) (getWidth() * 0.46)));
        int x = 6;
        int y = (getHeight() - boyut) / 2;
        float kalinlik = boyut * 0.15f;
        double ic = kalinlik / 2.0;

        // Dilimler (her dilim arasında küçük bir boşluk bırakılır)
        g2.setStroke(new BasicStroke(kalinlik, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
        double baslangic = 90;
        for (int i = 0; i < degerler.size(); i++) {
            double aci = degerler.get(i) / toplam * 360.0;
            double cizilen = aci > 4 ? aci - 2 : aci;
            g2.setColor(renkler.get(i));
            g2.draw(new Arc2D.Double(x + ic, y + ic, boyut - kalinlik, boyut - kalinlik,
                    baslangic, -cizilen, Arc2D.OPEN));
            baslangic -= aci;
        }

        // Ortadaki toplam yazısı
        String toplamMetni = ParaBicimi.tl(toplam);
        g2.setFont(Tema.font(Font.BOLD, Math.max(14f, boyut / 9f)));
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(Tema.YAZI);
        int merkezX = x + boyut / 2;
        int merkezY = y + boyut / 2;
        g2.drawString(toplamMetni, merkezX - fm.stringWidth(toplamMetni) / 2, merkezY + fm.getAscent() / 2 - 6);
        g2.setFont(Tema.font(Font.PLAIN, 12f));
        FontMetrics kucuk = g2.getFontMetrics();
        g2.setColor(Tema.GRI);
        g2.drawString("toplam", merkezX - kucuk.stringWidth("toplam") / 2, merkezY + fm.getAscent() / 2 + 12);

        // Sağdaki açıklama listesi
        int satirYuksekligi = 26;
        int lx = x + boyut + 28;
        int ly = Math.max(14, getHeight() / 2 - degerler.size() * satirYuksekligi / 2 + 8);
        int sag = getWidth() - 8;
        for (int i = 0; i < degerler.size(); i++) {
            int satirY = ly + i * satirYuksekligi;
            g2.setColor(renkler.get(i));
            g2.fillRoundRect(lx, satirY - 9, 10, 10, 4, 4);

            g2.setFont(Tema.font(Font.PLAIN, 13f));
            g2.setColor(Tema.YAZI);
            g2.drawString(etiketler.get(i), lx + 18, satirY);

            String sagMetin = ParaBicimi.tl(degerler.get(i)) + "   %" + Math.round(degerler.get(i) / toplam * 100);
            FontMetrics sagFm = g2.getFontMetrics();
            g2.setColor(Tema.GRI);
            g2.drawString(sagMetin, sag - sagFm.stringWidth(sagMetin), satirY);
        }
        g2.dispose();
    }
}
