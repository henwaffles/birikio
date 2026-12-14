package com.birikio.ui;

import com.birikio.model.Kategori;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JTextField;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ScrollPaneConstants;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.LayoutManager;

/**
 * Birikio'nun görsel kimliği: renkler, yazı tipleri ve sık kullanılan bileşenler.
 * (CSS'teki değişkenler ve ortak sınıflar gibi düşünülebilir.)
 */
public final class Tema {

    // ---- Renk paleti ----
    public static final Color ARKA = new Color(0x0F1115);
    public static final Color YAN_MENU = new Color(0x13161B);
    public static final Color KART = new Color(0x181B21);
    public static final Color KART_ACIK = new Color(0x1F232A);
    public static final Color KENAR = new Color(0x262A33);
    public static final Color YAZI = new Color(0xE8EAED);
    public static final Color GRI = new Color(0x8B93A1);
    public static final Color YESIL = new Color(0x3DDC97);
    public static final Color MAVI = new Color(0x5B9BE6);
    public static final Color SARI = new Color(0xF5B94A);
    public static final Color KIRMIZI = new Color(0xFF6B6B);
    public static final Color MOR = new Color(0x9B7BE0);
    public static final Color TURKUAZ = new Color(0x4CC3D9);
    public static final Color TURUNCU = new Color(0xF0894E);
    public static final Color PEMBE = new Color(0xE57BB5);

    private Tema() {
    }

    /** FlatLaf varsayılanlarını Birikio renklerine göre ayarlar. Main'de bir kez çağrılır. */
    public static void uygula() {
        UIManager.put("Panel.background", ARKA);
        UIManager.put("Component.arc", 12);
        UIManager.put("Button.arc", 12);
        UIManager.put("TextComponent.arc", 12);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("TextField.background", KART_ACIK);
        UIManager.put("PasswordField.background", KART_ACIK);
        UIManager.put("ComboBox.background", KART_ACIK);
        UIManager.put("Spinner.background", KART_ACIK);
        UIManager.put("Component.borderColor", KENAR);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.thumbInsets", new java.awt.Insets(2, 2, 2, 2));
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("ScrollBar.track", KART);
        UIManager.put("Table.background", KART);
        UIManager.put("Table.selectionBackground", new Color(0x23302C));
        UIManager.put("Table.selectionForeground", YAZI);
        UIManager.put("TableHeader.background", KART);
        UIManager.put("OptionPane.background", KART);

        // ---- Modern görünüm: işletim sisteminin varsayılan parçalarını gizle ----
        UIManager.put("Component.arrowType", "chevron");          // ok yerine ince ">" işareti
        UIManager.put("ComboBox.buttonStyle", "icon-only");       // macOS'un yeşil oklu kutusu yerine sade ok
        UIManager.put("ComboBox.buttonBackground", KART_ACIK);   // FlatMacDarkLaf bunu yeşil yapıyor
        UIManager.put("ComboBox.buttonArrowColor", GRI);
        UIManager.put("ComboBox.buttonPressedArrowColor", YAZI);
        UIManager.put("ComboBox.buttonHoverArrowColor", YAZI);
        UIManager.put("ComboBox.popupBackground", KART_ACIK);
        UIManager.put("ComboBox.selectionBackground", new Color(0x23302C));
        UIManager.put("ComboBox.selectionForeground", YAZI);
        UIManager.put("ComboBox.padding", new java.awt.Insets(4, 10, 4, 6));
        UIManager.put("List.selectionBackground", new Color(0x23302C));
        UIManager.put("List.selectionForeground", YAZI);
        UIManager.put("PopupMenu.background", KART_ACIK);
        UIManager.put("PopupMenu.borderColor", KENAR);
        UIManager.put("TextField.margin", new java.awt.Insets(4, 10, 4, 10));
        UIManager.put("PasswordField.margin", new java.awt.Insets(4, 10, 4, 10));
        UIManager.put("TextField.placeholderForeground", GRI);
        UIManager.put("Component.focusedBorderColor", karistir(YESIL, KENAR, 0.7));
        UIManager.put("Component.focusColor", saydam(YESIL, 60));
        UIManager.put("Button.background", KART_ACIK);
        UIManager.put("Button.foreground", YAZI);
        UIManager.put("Button.borderColor", KENAR);
        UIManager.put("Button.hoverBackground", new Color(0x272C35));
        UIManager.put("Button.pressedBackground", new Color(0x2E3440));
        UIManager.put("Button.focusedBorderColor", KENAR);
        UIManager.put("Button.default.background", YESIL);
        UIManager.put("Button.default.foreground", ARKA);
        UIManager.put("Button.default.hoverBackground", new Color(0x55E3A6));
        UIManager.put("Button.default.borderColor", YESIL);
        UIManager.put("Button.default.focusedBorderColor", YESIL);
        UIManager.put("ScrollBar.showButtons", false);
        UIManager.put("ScrollBar.thumb", KENAR);
        UIManager.put("ScrollBar.hoverThumbColor", new Color(0x343A46));
        UIManager.put("TitlePane.unifiedBackground", true);       // Windows: başlık çubuğu pencereyle aynı renk
        UIManager.put("TitlePane.background", ARKA);
        UIManager.put("ToolTip.background", KART_ACIK);
        UIManager.put("ToolTip.foreground", YAZI);
    }

    // ---- Butonlar ----

    /** Yeşil, dolu ana buton (sayfadaki en önemli eylem). */
    public static JButton anaButon(String metin) {
        JButton buton = new JButton(metin);
        buton.putClientProperty("FlatLaf.style", "background: #3DDC97; foreground: #0F1115; "
                + "hoverBackground: #55E3A6; pressedBackground: #2FBF80; borderWidth: 0; focusWidth: 0; "
                + "innerFocusWidth: 0; arc: 12");
        butonBoyutu(buton, Font.BOLD);
        return buton;
    }

    /** Koyu, çerçeveli ikincil buton. */
    public static JButton ikincilButon(String metin) {
        JButton buton = new JButton(metin);
        buton.putClientProperty("FlatLaf.style", "background: #1F232A; foreground: #E8EAED; "
                + "hoverBackground: #272C35; pressedBackground: #2E3440; borderColor: #2F3540; "
                + "focusWidth: 0; innerFocusWidth: 0; arc: 12");
        butonBoyutu(buton, Font.PLAIN);
        return buton;
    }

    /** Çerçevesiz, yazı gibi görünen buton (ör. "Sil"). */
    public static JButton yaziButonu(String metin, Color renk) {
        JButton buton = new JButton(metin);
        buton.putClientProperty("JButton.buttonType", "borderless");
        buton.setForeground(renk);
        buton.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        return buton;
    }

    private static void butonBoyutu(JButton buton, int stil) {
        buton.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        buton.setFont(font(stil, 13.5f));
        Dimension boyut = buton.getPreferredSize();
        buton.setPreferredSize(new Dimension(boyut.width + 24, 38));
    }

    /** Yer tutucu yazılı metin kutusu. */
    public static JTextField metinAlani(String yerTutucu) {
        JTextField alan = new JTextField();
        alan.putClientProperty("JTextField.placeholderText", yerTutucu);
        alan.setFont(font(Font.PLAIN, 14f));
        alan.setPreferredSize(new Dimension(220, 38));
        return alan;
    }

    /** Üstte gri başlık, altında bileşen: form alanları için. */
    public static JPanel formAlani(String baslik, JComponent alan) {
        JPanel panel = panel(new BorderLayout(0, 6));
        panel.add(griYazi(baslik), BorderLayout.NORTH);
        panel.add(alan, BorderLayout.CENTER);
        return panel;
    }

    /** macOS'ta başlık çubuğunu şeffaf yapar; içerik pencerenin en üstüne kadar uzanır. */
    public static boolean macMi() {
        return System.getProperty("os.name", "").toLowerCase().contains("mac");
    }

    public static void modernBaslikCubugu(javax.swing.RootPaneContainer pencere) {
        if (macMi()) {
            javax.swing.JRootPane kok = pencere.getRootPane();
            kok.putClientProperty("apple.awt.fullWindowContent", true);
            kok.putClientProperty("apple.awt.transparentTitleBar", true);
            kok.putClientProperty("apple.awt.windowTitleVisible", false);
        }
    }

    // ---- Yazı ----

    public static Font font(int stil, float boyut) {
        Font temel = UIManager.getFont("Label.font");
        if (temel == null) {
            temel = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
        }
        return temel.deriveFont(stil, boyut);
    }

    public static JLabel etiket(String metin, float boyut, int stil, Color renk) {
        JLabel etiket = new JLabel(metin);
        etiket.setFont(font(stil, boyut));
        etiket.setForeground(renk);
        return etiket;
    }

    public static JLabel griYazi(String metin) {
        return etiket(metin, 12.5f, Font.PLAIN, GRI);
    }

    /** Belirli genişlikte alt satıra kayan gri paragraf. */
    public static JLabel griParagraf(String metin, int genislik) {
        return griYazi("<html><div style='width:" + genislik + "px'>" + metin + "</div></html>");
    }

    // ---- Yerleşim yardımcıları ----

    /** Arka planı görünmeyen (şeffaf) panel. Kartların içinde her zaman bu kullanılır. */
    public static JPanel panel(LayoutManager yerlesim) {
        JPanel panel = new JPanel(yerlesim);
        panel.setOpaque(false);
        return panel;
    }

    /** Başlıklı kart: üstte başlık, altında içerik. */
    public static Kart baslikliKart(String baslik, JComponent icerik) {
        return baslikliKart(baslik, null, icerik);
    }

    public static Kart baslikliKart(String baslik, JComponent sagUst, JComponent icerik) {
        Kart kart = new Kart(new BorderLayout(0, 12));
        JPanel ust = panel(new BorderLayout());
        ust.add(etiket(baslik, 14f, Font.BOLD, YAZI), BorderLayout.WEST);
        if (sagUst != null) {
            ust.add(sagUst, BorderLayout.EAST);
        }
        kart.add(ust, BorderLayout.NORTH);
        kart.add(icerik, BorderLayout.CENTER);
        return kart;
    }

    /** Çerçevesiz, şeffaf kaydırma alanı. */
    public static JScrollPane kaydirma(JComponent icerik) {
        JScrollPane kaydirma = new JScrollPane(icerik);
        kaydirma.setBorder(BorderFactory.createEmptyBorder());
        kaydirma.setOpaque(false);
        kaydirma.getViewport().setOpaque(false);
        kaydirma.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        kaydirma.getVerticalScrollBar().setUnitIncrement(16);
        return kaydirma;
    }

    /** Tabloları sade, çizgisiz ve ferah hale getirir. */
    public static JScrollPane tabloStili(JTable tablo, int satirYuksekligi) {
        tablo.setShowGrid(false);
        tablo.setIntercellSpacing(new Dimension(0, 0));
        tablo.setRowHeight(satirYuksekligi);
        tablo.setFillsViewportHeight(true);
        tablo.setBackground(KART);
        tablo.setForeground(YAZI);
        tablo.setFont(font(Font.PLAIN, 13f));
        tablo.setFocusable(false);

        JTableHeader baslik = tablo.getTableHeader();
        baslik.setReorderingAllowed(false);
        DefaultTableCellRenderer baslikCizici = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object deger, boolean secili, boolean odak,
                                                           int satir, int sutun) {
                JLabel etiket = (JLabel) super.getTableCellRendererComponent(t, deger, false, false, satir, sutun);
                etiket.setBackground(KART);
                etiket.setForeground(GRI);
                etiket.setFont(font(Font.BOLD, 12f));
                etiket.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, KENAR),
                        BorderFactory.createEmptyBorder(10, 14, 10, 14)));
                return etiket;
            }
        };
        baslik.setDefaultRenderer(baslikCizici);

        tablo.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object deger, boolean secili, boolean odak,
                                                           int satir, int sutun) {
                JLabel etiket = (JLabel) super.getTableCellRendererComponent(t, deger, secili, false, satir, sutun);
                etiket.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
                return etiket;
            }
        });

        JScrollPane kaydirma = new JScrollPane(tablo);
        kaydirma.setBorder(BorderFactory.createEmptyBorder());
        kaydirma.getViewport().setBackground(KART);
        return kaydirma;
    }

    // ---- Renk kuralları ----

    /** Her kategorinin sabit bir rengi vardır (grafiklerde ve etiketlerde aynı renk). */
    public static Color kategoriRengi(Kategori kategori) {
        switch (kategori) {
            case MARKET:
                return MAVI;
            case YEMEK_SIPARISI:
                return KIRMIZI;
            case KAFE:
                return TURUNCU;
            case RESTORAN:
                return new Color(0xD4A373);
            case ULASIM:
                return TURKUAZ;
            case FATURA:
                return SARI;
            case ABONELIK:
                return MOR;
            case ALISVERIS:
                return PEMBE;
            case EGLENCE:
                return new Color(0x7ED36F);
            case GELIR:
                return YESIL;
            default:
                return GRI;
        }
    }

    /** "SEVIYE|metin" biçimindeki mesajların seviyesine göre renk. */
    public static Color seviyeRengi(String seviye) {
        switch (seviye) {
            case "KRITIK":
            case "ISKA":
                return KIRMIZI;
            case "UYARI":
                return SARI;
            case "OK":
            case "ISABET":
                return YESIL;
            case "BILGI":
                return MAVI;
            case "ABONELIK":
                return MOR;
            default:
                return GRI;
        }
    }

    /** Rengi yarı saydam hale getirir (arka plan vurguları için). */
    public static Color saydam(Color renk, int alfa) {
        return new Color(renk.getRed(), renk.getGreen(), renk.getBlue(), alfa);
    }

    /** İki rengi karıştırır. oran=1 -> tamamen birinci renk. */
    public static Color karistir(Color birinci, Color ikinci, double oran) {
        int r = (int) (birinci.getRed() * oran + ikinci.getRed() * (1 - oran));
        int g = (int) (birinci.getGreen() * oran + ikinci.getGreen() * (1 - oran));
        int b = (int) (birinci.getBlue() * oran + ikinci.getBlue() * (1 - oran));
        return new Color(r, g, b);
    }

    public static String hex(Color renk) {
        return String.format("#%06x", renk.getRGB() & 0xFFFFFF);
    }
}
