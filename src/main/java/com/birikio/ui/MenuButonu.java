package com.birikio.ui;

import javax.swing.JComponent;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Yan menüdeki sayfa butonu. Seçiliyken yeşil vurgu çubuğu ve açık arka plan gösterir. */
public class MenuButonu extends JComponent {

    private final String metin;
    private final Runnable tiklaninca;
    private boolean secili = false;
    private boolean fareUstunde = false;

    public MenuButonu(String metin, Runnable tiklaninca) {
        this.metin = metin;
        this.tiklaninca = tiklaninca;
        setPreferredSize(new Dimension(200, 42));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                MenuButonu.this.tiklaninca.run();
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                fareUstunde = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                fareUstunde = false;
                repaint();
            }
        });
    }

    public void setSecili(boolean secili) {
        this.secili = secili;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        if (secili) {
            g2.setColor(Tema.saydam(Tema.YESIL, 28));
            g2.fillRoundRect(0, 2, getWidth(), getHeight() - 4, 12, 12);
            g2.setColor(Tema.YESIL);
            g2.fillRoundRect(0, 11, 4, getHeight() - 22, 4, 4);
        } else if (fareUstunde) {
            g2.setColor(Tema.KART_ACIK);
            g2.fillRoundRect(0, 2, getWidth(), getHeight() - 4, 12, 12);
        }

        g2.setFont(Tema.font(secili ? Font.BOLD : Font.PLAIN, 14f));
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(secili ? Tema.YAZI : Tema.GRI);
        g2.drawString(metin, 18, getHeight() / 2 + fm.getAscent() / 2 - 2);
        g2.dispose();
    }
}
