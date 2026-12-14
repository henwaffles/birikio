package com.birikio.ui;

import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

/**
 * Her ay için yan yana iki çubuk: gelen para (yeşil) ve giden para (kırmızı).
 * CubukGrafik gibi tamamen paintComponent ile elle çizilir.
 */
public class GelirGiderGrafik extends JComponent {

    private final List<String> etiketler = new ArrayList<>();
    private final List<Double> gelirler = new ArrayList<>();
    private final List<Double> giderler = new ArrayList<>();

    public void veriAyarla(List<String> yeniEtiketler, List<Double> yeniGelirler, List<Double> yeniGiderler) {
        etiketler.clear();
        gelirler.clear();
        giderler.clear();
        etiketler.addAll(yeniEtiketler);
        gelirler.addAll(yeniGelirler);
        giderler.addAll(yeniGiderler);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (etiketler.isEmpty()) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int ust = 34;   // üstte açıklama (lejant) için yer
        int alt = 26;
        int cizimYuksekligi = getHeight() - ust - alt;

        // En büyük değer grafiğin tavanı olur
        double enBuyuk = 1;
        for (int i = 0; i < etiketler.size(); i++) {
            enBuyuk = Math.max(enBuyuk, Math.max(gelirler.get(i), giderler.get(i)));
        }

        // Lejant
        g2.setFont(Tema.font(Font.PLAIN, 12f));
        lejant(g2, getWidth() - 170, 12, Tema.YESIL, "Gelen para");
        lejant(g2, getWidth() - 80, 12, Tema.KIRMIZI, "Giden");

        // Kılavuz çizgileri
        g2.setColor(Tema.KENAR);
        g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{4f, 4f}, 0f));
        for (int i = 0; i <= 3; i++) {
            int y = ust + cizimYuksekligi * i / 3;
            g2.drawLine(0, y, getWidth(), y);
        }

        // Çubuklar: her ay bir grup, grupta iki çubuk
        double grupGenisligi = getWidth() / (double) etiketler.size();
        int cubuk = (int) Math.min(16, grupGenisligi * 0.3);
        for (int i = 0; i < etiketler.size(); i++) {
            int grupOrtasi = (int) (grupGenisligi * i + grupGenisligi / 2);
            cubukCiz(g2, grupOrtasi - cubuk - 1, cubuk, gelirler.get(i) / enBuyuk, ust, cizimYuksekligi, Tema.YESIL);
            cubukCiz(g2, grupOrtasi + 1, cubuk, giderler.get(i) / enBuyuk, ust, cizimYuksekligi,
                    Tema.karistir(Tema.KIRMIZI, Tema.KART, 0.85));

            g2.setFont(Tema.font(Font.PLAIN, 11.5f));
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(Tema.GRI);
            String etiket = etiketler.get(i);
            g2.drawString(etiket, grupOrtasi - fm.stringWidth(etiket) / 2, getHeight() - 8);
        }
        g2.dispose();
    }

    private void cubukCiz(Graphics2D g2, int x, int genislik, double oran, int ust, int cizimYuksekligi, Color renk) {
        int yukseklik = (int) Math.round(oran * cizimYuksekligi);
        int y = ust + cizimYuksekligi - yukseklik;
        g2.setColor(renk);
        g2.fillRoundRect(x, y, genislik, yukseklik, 6, 6);
        if (yukseklik > 6) {
            g2.fillRect(x, y + yukseklik - 6, genislik, 6);   // altı düz olsun
        }
    }

    private void lejant(Graphics2D g2, int x, int y, Color renk, String metin) {
        g2.setColor(renk);
        g2.fillRoundRect(x, y, 10, 10, 4, 4);
        g2.setColor(Tema.GRI);
        g2.drawString(metin, x + 16, y + 10);
    }
}
