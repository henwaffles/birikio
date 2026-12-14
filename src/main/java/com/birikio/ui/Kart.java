package com.birikio.ui;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/** Yuvarlak köşeli kart. Arayüzdeki tüm kutular bu sınıftan oluşur. */
public class Kart extends JPanel {

    private static final int YARICAP = 22;

    public Kart(LayoutManager yerlesim) {
        super(yerlesim);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        RoundRectangle2D sekil = new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1, getHeight() - 1, YARICAP, YARICAP);
        g2.setColor(Tema.KART);
        g2.fill(sekil);
        g2.setColor(Tema.KENAR);
        g2.draw(sekil);
        g2.dispose();
        super.paintComponent(g);
    }
}
