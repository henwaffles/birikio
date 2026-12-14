package com.birikio.ui;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.Scrollable;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;

/**
 * Renkli noktalı, satırları otomatik kayan (word-wrap) madde listesi.
 * Uyarılar, birikim planı, sistem günlüğü gibi listelerde kullanılır.
 */
public class MaddeListesi extends JPanel implements Scrollable {

    private final JPanel govde = Tema.panel(null);
    private int enFazlaSatir = Integer.MAX_VALUE;
    private int sonGenislik = -1;

    public MaddeListesi() {
        super(new BorderLayout());
        setOpaque(false);
        govde.setLayout(new BoxLayout(govde, BoxLayout.Y_AXIS));
        // Gövde NORTH'a konur ki satırlar gereğinden fazla uzamasın
        add(govde, BorderLayout.NORTH);
    }

    public void setEnFazlaSatir(int sayi) {
        this.enFazlaSatir = sayi;
    }

    public void temizle() {
        govde.removeAll();
        yenidenCiz();
    }

    /** "SEVIYE|metin" biçimindeki satırı sona ekler. */
    public void ekle(String seviyeliMetin) {
        govde.add(satirOlustur(seviyeliMetin));
        yenidenCiz();
    }

    /** "SEVIYE|metin" biçimindeki satırı en üste ekler (günlük için). */
    public void basaEkle(String seviyeliMetin) {
        govde.add(satirOlustur(seviyeliMetin), 0);
        while (govde.getComponentCount() > enFazlaSatir) {
            govde.remove(govde.getComponentCount() - 1);
        }
        yenidenCiz();
    }

    public void ekle(String metin, Color renk, boolean kalin) {
        govde.add(satir(metin, renk, kalin));
        yenidenCiz();
    }

    private JComponent satirOlustur(String seviyeliMetin) {
        String seviye = "";
        String metin = seviyeliMetin;
        int ayirici = seviyeliMetin.indexOf('|');
        if (ayirici > 0) {
            seviye = seviyeliMetin.substring(0, ayirici);
            metin = seviyeliMetin.substring(ayirici + 1);
        }
        return satir(metin, Tema.seviyeRengi(seviye), false);
    }

    private JComponent satir(String metin, Color renk, boolean kalin) {
        JPanel satir = Tema.panel(new BorderLayout(10, 0));
        satir.setBorder(BorderFactory.createEmptyBorder(7, 0, 7, 0));
        satir.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Yazının, listenin genişliğine göre alt satıra kayması için genişliği önceden bildiriyoruz
        JTextArea yazi = new JTextArea(metin) {
            @Override
            public Dimension getPreferredSize() {
                int genislik = MaddeListesi.this.getWidth() - 24;
                if (genislik > 0) {
                    setSize(genislik, Short.MAX_VALUE);
                }
                return super.getPreferredSize();
            }
        };
        yazi.setLineWrap(true);
        yazi.setWrapStyleWord(true);
        yazi.setEditable(false);
        yazi.setFocusable(false);
        yazi.setOpaque(false);
        yazi.setBorder(null);
        yazi.setForeground(kalin ? renk : Tema.YAZI);
        yazi.setFont(Tema.font(kalin ? Font.BOLD : Font.PLAIN, 13f));

        satir.add(new Nokta(renk), BorderLayout.WEST);
        satir.add(yazi, BorderLayout.CENTER);
        return satir;
    }

    /** Genişlik değişince satır yükseklikleri yeniden hesaplansın (alt satıra kayma için). */
    @Override
    public void doLayout() {
        super.doLayout();
        if (getWidth() != sonGenislik) {
            sonGenislik = getWidth();
            javax.swing.SwingUtilities.invokeLater(this::revalidate);
        }
    }

    private void yenidenCiz() {
        revalidate();
        repaint();
    }

    // ---- Kaydırma alanı içinde genişliğe uyması için (word-wrap çalışsın diye) ----

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle gorunur, int yon, int yonelim) {
        return 16;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle gorunur, int yon, int yonelim) {
        return 64;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return false;
    }

    /** Satırın solundaki renkli nokta. */
    private static class Nokta extends JComponent {
        private final Color renk;

        Nokta(Color renk) {
            this.renk = renk;
            setPreferredSize(new Dimension(10, 10));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(renk);
            g2.fillOval(1, 5, 8, 8);
            g2.dispose();
        }
    }
}
