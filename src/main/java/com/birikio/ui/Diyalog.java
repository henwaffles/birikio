package com.birikio.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.KeyEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Uygulamanın kendi tasarımına uygun açılır pencere (JOptionPane'in yerine).
 * İşletim sisteminin varsayılan diyalogları yerine yuvarlak köşeli, koyu temalı bir kart gösterir.
 *
 * İki şekilde kullanılır:
 *   1) Hazır kısayollar: Diyalog.bilgi(...), Diyalog.hata(...), Diyalog.metinSor(...), Diyalog.secimYap(...)
 *   2) Kalıtım: HarcamaEkleDiyalogu gibi sınıflar Diyalog'dan türeyip kendi formunu ekler.
 */
public class Diyalog extends JDialog {

    private static final int YARICAP = 22;

    private final JPanel icerik = Tema.panel(new BorderLayout());
    private final JPanel butonlar = Tema.panel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
    private final JLabel hataYazisi = Tema.etiket(" ", 12.5f, Font.PLAIN, Tema.KIRMIZI);
    private Object sonuc = null;   // Kullanıcının verdiği cevap (vazgeçerse null kalır)

    public Diyalog(Component sahip, String baslik) {
        this(sahip, baslik, Tema.YAZI);
    }

    public Diyalog(Component sahip, String baslik, Color baslikRengi) {
        super(sahip == null ? null : SwingUtilities.getWindowAncestor(sahip), baslik, ModalityType.APPLICATION_MODAL);
        setUndecorated(true);

        Kart kart = new Kart(new BorderLayout(0, 18));
        kart.setBorder(BorderFactory.createEmptyBorder(24, 26, 20, 26));
        kart.add(Tema.etiket(baslik, 18f, Font.BOLD, baslikRengi), BorderLayout.NORTH);
        kart.add(icerik, BorderLayout.CENTER);

        JPanel alt = Tema.panel(new BorderLayout(0, 10));
        alt.add(hataYazisi, BorderLayout.NORTH);
        alt.add(butonlar, BorderLayout.SOUTH);
        kart.add(alt, BorderLayout.SOUTH);

        JPanel kok = new JPanel(new BorderLayout());
        kok.setBackground(Tema.KART);
        kok.add(kart);
        setContentPane(kok);

        // ESC tuşu pencereyi kapatır (vazgeç)
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    // ------------------------------------------------------------------
    //  ALT SINIFLARIN KULLANDIĞI METOTLAR
    // ------------------------------------------------------------------

    protected void icerikAyarla(JComponent bilesen) {
        icerik.removeAll();
        icerik.add(bilesen, BorderLayout.CENTER);
    }

    /** Alt kısma buton ekler. ana=true ise yeşil olur ve Enter tuşuyla da çalışır. */
    protected JButton butonEkle(String metin, boolean ana, Runnable tiklaninca) {
        JButton buton = ana ? Tema.anaButon(metin) : Tema.ikincilButon(metin);
        buton.addActionListener(e -> tiklaninca.run());
        butonlar.add(buton);
        if (ana) {
            getRootPane().setDefaultButton(buton);
        }
        return buton;
    }

    /** Formdaki hatayı pencereyi kapatmadan kırmızı yazıyla gösterir. */
    protected void hataGoster(String mesaj) {
        hataYazisi.setText(mesaj);
    }

    protected void setSonuc(Object sonuc) {
        this.sonuc = sonuc;
    }

    public Object getSonuc() {
        return sonuc;
    }

    /** Pencereyi boyutlandırır, köşelerini yuvarlar, ortalar ve gösterir (kapanana kadar bekler). */
    public void goster() {
        pack();
        try {
            setShape(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), YARICAP, YARICAP));
        } catch (UnsupportedOperationException e) {
            // Sistem şekilli pencereyi desteklemiyorsa köşeler düz kalır, sorun değil
        }
        setLocationRelativeTo(getOwner());
        setVisible(true);
    }

    /** Uzun mesajların alt satıra kayması için genişliği sınırlı yazı. */
    protected static JLabel mesajEtiketi(String mesaj) {
        JLabel etiket = Tema.etiket("<html><div style='width:340px'>" + mesaj + "</div></html>",
                14f, Font.PLAIN, Tema.YAZI);
        return etiket;
    }

    // ------------------------------------------------------------------
    //  HAZIR KISAYOLLAR
    // ------------------------------------------------------------------

    public static void bilgi(Component sahip, String baslik, String mesaj) {
        Diyalog diyalog = new Diyalog(sahip, baslik);
        diyalog.icerikAyarla(mesajEtiketi(mesaj));
        diyalog.butonEkle("Tamam", true, diyalog::dispose);
        diyalog.goster();
    }

    public static void hata(Component sahip, String baslik, String mesaj) {
        Diyalog diyalog = new Diyalog(sahip, baslik, Tema.KIRMIZI);
        diyalog.icerikAyarla(mesajEtiketi(mesaj));
        diyalog.butonEkle("Tamam", true, diyalog::dispose);
        diyalog.goster();
    }

    /** Evet/Hayır sorusu. Kullanıcı onaylarsa true döner. */
    public static boolean onayla(Component sahip, String baslik, String soru, String onayMetni) {
        Diyalog diyalog = new Diyalog(sahip, baslik);
        diyalog.icerikAyarla(mesajEtiketi(soru));
        diyalog.butonEkle("Vazgeç", false, diyalog::dispose);
        diyalog.butonEkle(onayMetni, true, () -> {
            diyalog.setSonuc(Boolean.TRUE);
            diyalog.dispose();
        });
        diyalog.goster();
        return diyalog.getSonuc() != null;
    }

    /** Kullanıcıdan metin ister. Vazgeçerse null döner. */
    public static String metinSor(Component sahip, String baslik, String soru, String varsayilan) {
        Diyalog diyalog = new Diyalog(sahip, baslik);
        JTextField alan = Tema.metinAlani("");
        alan.setText(varsayilan);
        JPanel govde = Tema.panel(new BorderLayout(0, 10));
        govde.add(mesajEtiketi(soru), BorderLayout.NORTH);
        govde.add(alan, BorderLayout.CENTER);
        diyalog.icerikAyarla(govde);
        diyalog.butonEkle("Vazgeç", false, diyalog::dispose);
        diyalog.butonEkle("Kaydet", true, () -> {
            diyalog.setSonuc(alan.getText());
            diyalog.dispose();
        });
        diyalog.goster();
        return (String) diyalog.getSonuc();
    }

    /** Kullanıcıdan para tutarı ister (binlik noktalar otomatik). Vazgeçerse null döner. */
    public static String tutarSor(Component sahip, String baslik, String soru, String varsayilan) {
        Diyalog diyalog = new Diyalog(sahip, baslik);
        TutarAlani alan = new TutarAlani("");
        alan.setText(varsayilan);
        JPanel govde = Tema.panel(new BorderLayout(0, 10));
        govde.add(mesajEtiketi(soru), BorderLayout.NORTH);
        govde.add(alan, BorderLayout.CENTER);
        diyalog.icerikAyarla(govde);
        diyalog.butonEkle("Vazgeç", false, diyalog::dispose);
        diyalog.butonEkle("Kaydet", true, () -> {
            diyalog.setSonuc(alan.getText());
            diyalog.dispose();
        });
        diyalog.goster();
        return (String) diyalog.getSonuc();
    }

    /** Kullanıcıya bir listeden seçim yaptırır. Vazgeçerse null döner. */
    public static Object secimYap(Component sahip, String baslik, String soru, Object[] secenekler, Object varsayilan) {
        Diyalog diyalog = new Diyalog(sahip, baslik);
        JComboBox<Object> kutu = new JComboBox<>(secenekler);
        kutu.setSelectedItem(varsayilan);
        kutu.setFont(Tema.font(Font.PLAIN, 14f));
        JPanel govde = Tema.panel(new BorderLayout(0, 10));
        govde.add(mesajEtiketi(soru), BorderLayout.NORTH);
        govde.add(kutu, BorderLayout.CENTER);
        diyalog.icerikAyarla(govde);
        diyalog.butonEkle("Vazgeç", false, diyalog::dispose);
        diyalog.butonEkle("Kaydet", true, () -> {
            diyalog.setSonuc(kutu.getSelectedItem());
            diyalog.dispose();
        });
        diyalog.goster();
        return diyalog.getSonuc();
    }
}
