package com.birikio.ui;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Küçük, yuvarlak, renkli etiket ("chip"). Örn: kategori adı, "4/6 isabet". */
public class Rozet extends JLabel {

    private Color renk;

    public Rozet(String metin, Color renk) {
        super(metin);
        setFont(Tema.font(Font.BOLD, 12f));
        setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        setOpaque(false);
        setRenk(renk);
    }

    public final void setRenk(Color renk) {
        this.renk = renk;
        setForeground(renk);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Tema.saydam(renk, 38));
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
        g2.dispose();
        super.paintComponent(g);
    }
}
