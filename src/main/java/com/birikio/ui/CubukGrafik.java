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
import java.util.Locale;

/** Üstü yuvarlatılmış çubuk grafik. Vurgulanan çubuk farklı renkte çizilir. Tamamen elle çizilir. */
public class CubukGrafik extends JComponent {

    private final List<String> etiketler = new ArrayList<>();
    private final List<Double> degerler = new ArrayList<>();
    private int vurguSirasi = -1;
    private boolean tumDegerleriGoster = false;
    private Color anaRenk = Tema.MAVI;
    private Color vurguRengi = Tema.YESIL;

    public void renkleriAyarla(Color anaRenk, Color vurguRengi) {
        this.anaRenk = anaRenk;
        this.vurguRengi = vurguRengi;
    }

    public void veriAyarla(List<String> yeniEtiketler, List<Double> yeniDegerler, int vurgu, boolean degerleriGoster) {
        etiketler.clear();
        degerler.clear();
        etiketler.addAll(yeniEtiketler);
        degerler.addAll(yeniDegerler);
        vurguSirasi = vurgu;
        tumDegerleriGoster = degerleriGoster;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (degerler.isEmpty()) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int ust = 26;
        int alt = 28;
        int cizimYuksekligi = getHeight() - ust - alt;

        double enBuyuk = 0;
        for (double deger : degerler) {
            enBuyuk = Math.max(enBuyuk, deger);
        }
        if (enBuyuk <= 0) {
            enBuyuk = 1;
        }

        // Yatay kılavuz çizgileri
        g2.setColor(Tema.KENAR);
        g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{4f, 4f}, 0f));
        for (int i = 0; i <= 3; i++) {
            int cizgiY = ust + cizimYuksekligi * i / 3;
            g2.drawLine(0, cizgiY, getWidth(), cizgiY);
        }

        // Çubuklar
        double aralik = getWidth() / (double) degerler.size();
        int genislik = (int) Math.min(54, aralik * 0.56);
        for (int i = 0; i < degerler.size(); i++) {
            int yukseklik = (int) Math.round(degerler.get(i) / enBuyuk * cizimYuksekligi);
            int x = (int) (aralik * i + (aralik - genislik) / 2);
            int y = ust + cizimYuksekligi - yukseklik;
            boolean vurgulu = i == vurguSirasi;

            g2.setColor(vurgulu ? vurguRengi : Tema.karistir(anaRenk, Tema.KART, 0.62));
            int yaricap = Math.min(10, genislik / 2);
            g2.fillRoundRect(x, y, genislik, yukseklik, yaricap, yaricap);
            if (yukseklik > yaricap) {
                g2.fillRect(x, y + yukseklik - yaricap, genislik, yaricap); // altı düz olsun
            }

            // Değer yazısı
            if (tumDegerleriGoster || vurgulu) {
                String metin = kisaTutar(degerler.get(i));
                g2.setFont(Tema.font(Font.BOLD, 12f));
                FontMetrics fm = g2.getFontMetrics();
                g2.setColor(vurgulu ? vurguRengi : Tema.YAZI);
                int metinX = x + genislik / 2 - fm.stringWidth(metin) / 2;
                metinX = Math.max(0, Math.min(getWidth() - fm.stringWidth(metin), metinX)); // kenardan taşmasın
                g2.drawString(metin, metinX, y - 7);
            }

            // Alt etiket
            g2.setFont(Tema.font(Font.PLAIN, 11.5f));
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(vurgulu ? Tema.YAZI : Tema.GRI);
            String etiket = etiketler.get(i);
            g2.drawString(etiket, x + genislik / 2 - fm.stringWidth(etiket) / 2, getHeight() - 8);
        }
        g2.dispose();
    }

    /** 18240 -> "18,2 bin" */
    private String kisaTutar(double tutar) {
        if (tutar >= 1000) {
            return String.format(Locale.forLanguageTag("tr-TR"), "%.1f bin", tutar / 1000);
        }
        return String.format(Locale.forLanguageTag("tr-TR"), "%.0f", tutar);
    }
}
