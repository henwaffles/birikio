package com.birikio.ui;

import com.birikio.servis.ParaBicimi;
import com.birikio.veri.PiyasaVerisi;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.Locale;

/**
 * Ayarlar: enflasyon endeksi seçimi, aylık bütçe, veri kaynağı ve hesap.
 * Enflasyon ORANLARINA kullanıcı karışmaz; sadece hangi resmi endeksin kullanılacağını seçer.
 */
public class AyarlarPaneli extends JPanel {

    private final AnaPencere pencere;
    private final JComboBox<String> endeksSecici = new JComboBox<>(PiyasaVerisi.ENDEKS_ADLARI);
    private final JLabel endeksAciklamasi = Tema.griYazi(" ");
    private final JLabel butceDegeri = Tema.etiket(" ", 26f, Font.BOLD, Tema.YAZI);
    private final JLabel butceAciklamasi = Tema.griYazi(" ");
    private final JButton otomatikButonu = Tema.ikincilButon("Otomatiğe Al");

    public AyarlarPaneli(AnaPencere pencere) {
        this.pencere = pencere;
        setOpaque(false);
        setLayout(new BorderLayout());

        JPanel izgara = Tema.panel(new GridLayout(2, 2, 18, 18));

        // ---- Enflasyon endeksi ----
        endeksSecici.setSelectedIndex(pencere.getPiyasa().getEndeksTuru());
        endeksSecici.setFont(Tema.font(Font.PLAIN, 14f));
        endeksSecici.setPreferredSize(new Dimension(300, 38));
        endeksSecici.addActionListener(e -> endeksDegisti());
        JPanel endeksGovde = Tema.panel(new BorderLayout(0, 12));
        endeksGovde.add(Tema.griParagraf("Harcamaların enflasyondan arındırılmasında ve tahminde kullanılan endeks. "
                + "Gelecek aylar için beklenen enflasyon, seçilen endeksin son 12 aylık ortalamasıdır.", 290),
                BorderLayout.NORTH);
        JPanel seciciSatiri = Tema.panel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        seciciSatiri.add(endeksSecici);
        endeksGovde.add(seciciSatiri, BorderLayout.CENTER);
        endeksGovde.add(endeksAciklamasi, BorderLayout.SOUTH);
        izgara.add(Tema.baslikliKart("Enflasyon endeksi", endeksGovde));

        // ---- Aylık bütçe ----
        JButton butceButonu = Tema.ikincilButon("Elle Belirle");
        butceButonu.addActionListener(e -> pencere.butceDegistir());
        otomatikButonu.addActionListener(e -> pencere.butceyiOtomatikYap());
        JPanel butceButonlari = Tema.panel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        butceButonlari.add(butceButonu);
        butceButonlari.add(javax.swing.Box.createHorizontalStrut(10));
        butceButonlari.add(otomatikButonu);
        JPanel butceGovde = Tema.panel(new BorderLayout(0, 12));
        butceGovde.add(butceAciklamasi, BorderLayout.NORTH);
        butceGovde.add(butceDegeri, BorderLayout.CENTER);
        butceGovde.add(butceButonlari, BorderLayout.SOUTH);
        izgara.add(Tema.baslikliKart("Aylık bütçe", butceGovde));

        // ---- Veri kaynağı ----
        JButton bankaButonu = Tema.ikincilButon("Gerçek Bankaya Bağlan");
        bankaButonu.addActionListener(e -> pencere.gercekBankayaBaglan());
        JPanel kaynakGovde = Tema.panel(new BorderLayout(0, 12));
        kaynakGovde.add(Tema.griParagraf("Şu an demo amaçlı simüle banka verisi kullanılıyor. Gerçek bankaya bağlantı "
                + "açık bankacılık (BKM GEÇİT) ile eklenecek.", 290), BorderLayout.NORTH);
        kaynakGovde.add(Tema.etiket("Simüle Banka (Demo)", 16f, Font.BOLD, Tema.YAZI), BorderLayout.CENTER);
        kaynakGovde.add(butonSatiri(bankaButonu), BorderLayout.SOUTH);
        izgara.add(Tema.baslikliKart("Veri kaynağı", kaynakGovde));

        // ---- Hesap ----
        JButton cikisButonu = Tema.ikincilButon("Çıkış Yap");
        cikisButonu.addActionListener(e -> pencere.cikisYap());
        JPanel hesapGovde = Tema.panel(new BorderLayout(0, 12));
        hesapGovde.add(Tema.griParagraf("Şifren SHA-256 + tuz (salt) ile saklanır; verilerin bu bilgisayardan çıkmaz.", 290),
                BorderLayout.NORTH);
        hesapGovde.add(Tema.etiket(pencere.getKullanici().getKullaniciAdi(), 16f, Font.BOLD, Tema.YAZI), BorderLayout.CENTER);
        hesapGovde.add(butonSatiri(cikisButonu), BorderLayout.SOUTH);
        izgara.add(Tema.baslikliKart("Hesap", hesapGovde));

        add(izgara, BorderLayout.NORTH);
    }

    private JPanel butonSatiri(JButton buton) {
        JPanel satir = Tema.panel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        satir.add(buton);
        return satir;
    }

    private void endeksDegisti() {
        try {
            pencere.getPiyasa().setEndeksTuru(endeksSecici.getSelectedIndex());
            pencere.gunlugeYaz("Enflasyon endeksi değişti: " + pencere.getPiyasa().getEndeksAdi());
            pencere.hepsiniYenile();
        } catch (IllegalArgumentException e) {
            Diyalog.hata(this, "Endeks seçilemedi", e.getMessage());
        }
    }

    public void yenile() {
        PiyasaVerisi piyasa = pencere.getPiyasa();
        endeksAciklamasi.setText(String.format(Locale.forLanguageTag("tr-TR"),
                "Beklenen aylık enflasyon: %%%.2f  (yıllık ~%%%.0f)",
                piyasa.getBeklenenAylikEnflasyon(), piyasa.yillikEnflasyonBeklentisi()));
        boolean otomatik = pencere.getKullanici().isOtomatikButce();
        butceDegeri.setText(ParaBicimi.tl(pencere.getKullanici().getAylikButce()) + " / ay");
        if (otomatik) {
            butceAciklamasi.setText("<html><div style='width:290px'>Otomatik: son 3 ayda hesabına gelen paranın "
                    + "%80'i. Böylece gelirinin en az %20'si birikime kalır.</div></html>");
        } else {
            butceAciklamasi.setText("<html><div style='width:290px'>Bütçeyi elle belirledin. Uyarılar ve birikim "
                    + "planı bu tutara göre hesaplanır.</div></html>");
        }
        // Zaten otomatikse "Otomatiğe Al" butonu gizlenir (Visible kısıtı)
        otomatikButonu.setVisible(!otomatik);
    }
}
