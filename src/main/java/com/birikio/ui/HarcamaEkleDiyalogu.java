package com.birikio.ui;

import com.birikio.model.Islem;
import com.birikio.model.Kategori;
import com.birikio.servis.GecersizIslemException;

import java.time.LocalDate;

import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Elle harcama veya para girişi ekleme formu (Diyalog'dan KALITIM alır).
 *
 * Kullanıcının girdiği bilgiler banka satırı biçimine çevrilir ("14.12.2026;NAKIT KAHVE;-85,00")
 * ve bankadan gelen verilerle AYNI kontrolden (IslemAyristirici) geçer.
 * Hatalı girişte pencere kapanmaz; hata kırmızı yazıyla gösterilir, program çökmez.
 */
public class HarcamaEkleDiyalogu extends Diyalog {

    /** Tek seferde elle girilebilecek en yüksek tutar (yanlışlıkla fazladan sıfır yazılmasına karşı). */
    private static final double EN_YUKSEK_TUTAR = 1_000_000;

    private static final String OTOMATIK = "Otomatik bul";
    private static final DateTimeFormatter TARIH_FORMATI = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private final AnaPencere pencere;
    private final JComboBox<String> turSecici = new JComboBox<>(new String[]{"Harcama", "Para girişi"});
    private final TutarAlani tutarAlani = new TutarAlani("örn. 250,50");
    private final JTextField aciklamaAlani = Tema.metinAlani("örn. Pazar alışverişi");
    private final JTextField tarihAlani = Tema.metinAlani("gg.aa.yyyy");
    private final JComboBox<Object> kategoriSecici = new JComboBox<>();

    public HarcamaEkleDiyalogu(AnaPencere pencere) {
        super(pencere, "Elle İşlem Ekle");
        this.pencere = pencere;

        tarihAlani.setText(LocalDate.now().format(TARIH_FORMATI));
        kategoriSecici.addItem(OTOMATIK);
        for (Kategori kategori : Kategori.values()) {
            if (kategori != Kategori.GELIR) {
                kategoriSecici.addItem(kategori);
            }
        }
        turSecici.setFont(Tema.font(Font.PLAIN, 14f));
        kategoriSecici.setFont(Tema.font(Font.PLAIN, 14f));
        // Para girişinin kategorisi her zaman "Gelir"dir, bu yüzden kategori seçimi kapatılır (Enabled kısıtı)
        turSecici.addActionListener(e -> kategoriSecici.setEnabled(turSecici.getSelectedIndex() == 0));

        JPanel form = Tema.panel(new GridLayout(3, 2, 14, 14));
        form.add(Tema.formAlani("Tür", turSecici));
        form.add(Tema.formAlani("Tutar (TL)", tutarAlani));
        form.add(Tema.formAlani("Açıklama", aciklamaAlani));
        form.add(Tema.formAlani("Tarih", tarihAlani));
        form.add(Tema.formAlani("Kategori", kategoriSecici));
        form.add(Tema.panel(null));
        icerikAyarla(form);

        butonEkle("Vazgeç", false, this::dispose);
        butonEkle("Ekle", true, this::kaydet);
    }

    private void kaydet() {
        String aciklama = aciklamaAlani.getText().trim().toUpperCase(Locale.ROOT);
        String tutar = tutarAlani.getTemizMetin();   // "1.250,50" -> "1250,50"
        boolean gider = turSecici.getSelectedIndex() == 0;

        // ';' banka satırında alan ayırıcıdır; açıklamada olursa satır bozulur
        if (aciklama.contains(";")) {
            hataGoster("Açıklamada ';' karakteri kullanılamaz.");
            return;
        }
        if (tutar.isEmpty()) {
            hataGoster("Tutar boş bırakılamaz.");
            return;
        }

        // Banka satırı biçimine çevir: gider negatif, gelir pozitif yazılır
        String satir = tarihAlani.getText().trim() + ";" + aciklama + ";" + (gider ? "-" : "") + tutar;
        try {
            Islem islem = pencere.getAyristirici().ayristir(satir);
            // Ayrıştırıcının kurallarına ek olarak formda iki makullük kontrolü
            if (islem.getTarih().isBefore(LocalDate.now().minusYears(2))) {
                hataGoster("Tarih son 2 yıl içinde olmalı (uygulama son 24 ayı analiz eder).");
                return;
            }
            if (islem.getTutar() > EN_YUKSEK_TUTAR) {
                hataGoster("Tutar en fazla 1.000.000 TL olabilir. Fazladan sıfır yazmış olabilir misin?");
                return;
            }
            if (gider) {
                Object secim = kategoriSecici.getSelectedItem();
                if (OTOMATIK.equals(secim)) {
                    pencere.getKategoriMotoru().kategorile(islem);
                } else {
                    islem.setKategori((Kategori) secim);
                }
            }
            pencere.islemEkle(islem);
            dispose();
        } catch (GecersizIslemException e) {
            // Aynı istisna sınıfı: bankadan gelen bozuk veri de, kullanıcının hatalı girişi de böyle yakalanır
            hataGoster(e.getMessage() + ". Lütfen kontrol et.");
        }
    }
}
