package com.birikio.ui;

import com.birikio.model.Islem;
import com.birikio.model.Kategori;
import com.birikio.servis.ParaBicimi;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Tüm hesap hareketlerinin tablosu. Arama, filtre ve "kategoriyi düzelt ve öğret". */
public class IslemlerPaneli extends JPanel {

    private static final DateTimeFormatter TARIH = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.forLanguageTag("tr-TR"));
    private static final String TUMU = "Tüm kategoriler";
    private static final int KATEGORI_SUTUNU = 2;
    private static final int TUTAR_SUTUNU = 3;

    private final AnaPencere pencere;
    private final DefaultTableModel tabloModeli;
    private final JTable tablo;
    private final JComboBox<Object> filtre = new JComboBox<>();
    private final JTextField arama = Tema.metinAlani("Ara: MIGROS, NETFLIX...");
    private final JLabel ozet = Tema.griYazi(" ");
    private final JButton silButonu = Tema.ikincilButon("Sil");
    private final List<Islem> gosterilenler = new ArrayList<>();

    public IslemlerPaneli(AnaPencere pencere) {
        this.pencere = pencere;
        setOpaque(false);
        setLayout(new BorderLayout(0, 16));

        tabloModeli = new DefaultTableModel(new Object[]{"Tarih", "Açıklama", "Kategori", "Tutar"}, 0) {
            @Override
            public boolean isCellEditable(int satir, int sutun) {
                return false;
            }
        };
        tablo = new JTable(tabloModeli);
        javax.swing.JScrollPane tabloAlani = Tema.tabloStili(tablo, 44);
        tablo.getColumnModel().getColumn(0).setPreferredWidth(120);
        tablo.getColumnModel().getColumn(1).setPreferredWidth(360);
        tablo.getColumnModel().getColumn(KATEGORI_SUTUNU).setPreferredWidth(180);
        tablo.getColumnModel().getColumn(TUTAR_SUTUNU).setPreferredWidth(140);
        tablo.getColumnModel().getColumn(KATEGORI_SUTUNU).setCellRenderer(new KategoriHucresi());
        tablo.getColumnModel().getColumn(TUTAR_SUTUNU).setCellRenderer(new TutarHucresi());

        // Üst araç çubuğu
        arama.setPreferredSize(new Dimension(220, 38));
        arama.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                yenile();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                yenile();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                yenile();
            }
        });

        filtre.addItem(TUMU);
        for (Kategori kategori : Kategori.values()) {
            filtre.addItem(kategori);
        }
        filtre.setPreferredSize(new Dimension(170, 38));
        filtre.addActionListener(e -> yenile());

        JButton duzeltButonu = Tema.ikincilButon("Kategoriyi Düzelt");
        duzeltButonu.addActionListener(e -> kategoriDuzelt());
        silButonu.addActionListener(e -> seciliIslemiSil());
        silButonu.setEnabled(false);
        // Seçim değişince "Sil" butonu sadece elle eklenen işlemlerde aktif olur (Enabled kısıtı)
        tablo.getSelectionModel().addListSelectionListener(e -> silButonuGuncelle());
        JButton ekleButonu = Tema.anaButon("+  İşlem Ekle");
        ekleButonu.addActionListener(e -> new HarcamaEkleDiyalogu(pencere).goster());
        JPanel sagButonlar = Tema.panel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        sagButonlar.add(silButonu);
        sagButonlar.add(duzeltButonu);
        sagButonlar.add(ekleButonu);

        JPanel aracCubugu = Tema.panel(new BorderLayout());
        JPanel sol = Tema.panel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        sol.add(arama);
        sol.add(filtre);
        aracCubugu.add(sol, BorderLayout.WEST);
        aracCubugu.add(sagButonlar, BorderLayout.EAST);

        Kart tabloKarti = new Kart(new BorderLayout());
        tabloKarti.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        tabloKarti.add(tabloAlani);

        add(aracCubugu, BorderLayout.NORTH);
        add(tabloKarti, BorderLayout.CENTER);
        JPanel altSatir = Tema.panel(new BorderLayout(20, 0));
        altSatir.add(Tema.griYazi("İpucu: Bir satır seçip kategorisini düzeltirsen Birikio bunu öğrenir ve aynı yerden "
                + "gelen tüm harcamalara uygular."), BorderLayout.CENTER);
        altSatir.add(ozet, BorderLayout.EAST);
        add(altSatir, BorderLayout.SOUTH);
    }

    public void yenile() {
        // Canlı akış tabloyu her 2,5 saniyede yeniler; kullanıcının seçtiği satır kaybolmasın diye hatırlanır
        Islem seciliIslem = null;
        int seciliSatir = tablo.getSelectedRow();
        if (seciliSatir >= 0 && seciliSatir < gosterilenler.size()) {
            seciliIslem = gosterilenler.get(seciliSatir);
        }

        Object secili = filtre.getSelectedItem();
        String aranan = arama.getText().trim().toUpperCase(Locale.ROOT);
        gosterilenler.clear();
        double toplamGider = 0;
        for (Islem islem : pencere.getIslemler()) {
            boolean kategoriUyuyor = TUMU.equals(secili) || islem.getKategori() == secili;
            boolean aramaUyuyor = aranan.isEmpty() || islem.getAciklama().toUpperCase(Locale.ROOT).contains(aranan);
            if (kategoriUyuyor && aramaUyuyor) {
                gosterilenler.add(islem);
                if (islem.isGider()) {
                    toplamGider += islem.getTutar();
                }
            }
        }
        // En yeni işlem en üstte
        gosterilenler.sort(Comparator.comparing(Islem::getTarih).reversed());

        tabloModeli.setRowCount(0);
        for (Islem islem : gosterilenler) {
            tabloModeli.addRow(new Object[]{islem.getTarih().format(TARIH), islem.getAciklama(),
                    islem.getKategori(), islem});
        }
        ozet.setText(gosterilenler.size() + " işlem  ·  toplam gider " + ParaBicimi.tl(toplamGider));

        // Önceden seçili işlem hâlâ listedeyse yeniden seç
        int yeniSatir = gosterilenler.indexOf(seciliIslem);
        if (yeniSatir >= 0) {
            tablo.setRowSelectionInterval(yeniSatir, yeniSatir);
        }
        silButonuGuncelle();
    }

    private Islem seciliIslem() {
        int satir = tablo.getSelectedRow();
        if (satir < 0 || satir >= gosterilenler.size()) {
            return null;
        }
        return gosterilenler.get(satir);
    }

    private void silButonuGuncelle() {
        Islem islem = seciliIslem();
        silButonu.setEnabled(islem != null && pencere.elleEklendiMi(islem));
        silButonu.setToolTipText("Sadece elle eklediğin işlemler silinebilir");
    }

    private void seciliIslemiSil() {
        Islem islem = seciliIslem();
        if (islem == null) {
            return;
        }
        boolean onay = Diyalog.onayla(this, "İşlemi Sil",
                "\"" + islem.getAciklama() + "\" (" + ParaBicimi.tlKurus(islem.getTutar()) + ") silinsin mi?", "Sil");
        if (onay) {
            pencere.islemSil(islem);
        }
    }

    private void kategoriDuzelt() {
        int satir = tablo.getSelectedRow();
        if (satir < 0) {
            Diyalog.bilgi(this, "İşlem seçilmedi", "Önce tablodan kategorisini düzeltmek istediğin işlemi seç.");
            return;
        }
        Islem islem = gosterilenler.get(satir);
        if (!islem.isGider()) {
            Diyalog.bilgi(this, "Değiştirilemez", "Para girişlerinin kategorisi her zaman \"Gelir\"dir.");
            return;
        }

        List<Kategori> secenekler = new ArrayList<>();
        for (Kategori kategori : Kategori.values()) {
            if (kategori != Kategori.GELIR) {
                secenekler.add(kategori);
            }
        }
        Object secim = Diyalog.secimYap(this, "Kategoriyi Düzelt",
                "\"" + islem.getAciklama() + "\" hangi kategoriye ait? Birikio bunu öğrenip aynı yerden gelen "
                        + "tüm harcamalara uygulayacak.", secenekler.toArray(), islem.getKategori());
        if (secim == null) {
            return; // Kullanıcı vazgeçti
        }

        Kategori yeniKategori = (Kategori) secim;
        pencere.getKategoriMotoru().ogren(islem.getAciklama(), yeniKategori);
        pencere.getKategoriMotoru().hepsiniYenidenKategorile(pencere.getIslemler());
        pencere.gunlugeYaz("Yeni kural öğrenildi: \"" + islem.getAciklama() + "\" → " + yeniKategori.getAd());
        pencere.hepsiniYenile();
    }

    /** Kategori sütunu: renkli yuvarlak etiket. */
    private static class KategoriHucresi implements TableCellRenderer {
        private final JPanel kap = Tema.panel(new FlowLayout(FlowLayout.LEFT, 10, 11));
        private final Rozet rozet = new Rozet("", Tema.GRI);

        KategoriHucresi() {
            kap.setOpaque(true);
            kap.add(rozet);
        }

        @Override
        public Component getTableCellRendererComponent(JTable tablo, Object deger, boolean secili, boolean odak,
                                                       int satir, int sutun) {
            Kategori kategori = (Kategori) deger;
            rozet.setText(kategori.getAd());
            rozet.setRenk(Tema.kategoriRengi(kategori));
            kap.setBackground(secili ? tablo.getSelectionBackground() : Tema.KART);
            return kap;
        }
    }

    /** Tutar sütunu: sağa yaslı, gider beyaz, gelir yeşil. */
    private static class TutarHucresi extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tablo, Object deger, boolean secili, boolean odak,
                                                       int satir, int sutun) {
            Islem islem = (Islem) deger;
            String metin = (islem.isGider() ? "-" : "+") + ParaBicimi.tlKurus(islem.getTutar());
            JLabel etiket = (JLabel) super.getTableCellRendererComponent(tablo, metin, secili, false, satir, sutun);
            etiket.setHorizontalAlignment(SwingConstants.RIGHT);
            etiket.setFont(Tema.font(Font.BOLD, 13f));
            etiket.setForeground(islem.isGider() ? Tema.YAZI : Tema.YESIL);
            etiket.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 18));
            return etiket;
        }
    }
}
