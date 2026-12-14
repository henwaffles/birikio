package com.birikio.ui;

import com.birikio.model.Kullanici;
import com.birikio.servis.KullaniciServisi;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;

/**
 * Giriş ve kayıt ekranı.
 * Güvenlik: 3 hatalı girişten sonra giriş butonu 15 saniye kilitlenir.
 */
public class GirisEkrani extends JFrame {

    private static final int MAKS_HATALI_GIRIS = 3;
    private static final int KILIT_SURESI_MS = 15000;
    private static final int GENISLIK = 340;

    private final KullaniciServisi kullaniciServisi = new KullaniciServisi();
    private final JTextField kullaniciAdiAlani = new JTextField();
    private final JPasswordField sifreAlani = new JPasswordField();
    private final JButton girisButonu = Tema.anaButon("Giriş Yap");
    private final JButton kayitButonu = Tema.ikincilButon("Kayıt Ol");
    private final JLabel durumYazisi = Tema.griYazi(" ");
    private int hataliGirisSayisi = 0;

    public GirisEkrani() {
        super("Birikio");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(560, 720);
        setLocationRelativeTo(null);
        Tema.modernBaslikCubugu(this);

        // Kart ortada dursun diye GridBagLayout
        JPanel arka = new JPanel(new GridBagLayout());
        arka.setBackground(Tema.ARKA);

        Kart kart = new Kart(null);
        kart.setLayout(new BoxLayout(kart, BoxLayout.Y_AXIS));
        kart.setBorder(BorderFactory.createEmptyBorder(36, 36, 30, 36));

        JLabel logo = Tema.etiket("Birikio", 40f, Font.BOLD, Tema.YESIL);
        JLabel slogan = Tema.griYazi("Ne kadar biriktirebileceğini gösteren finans asistanı");
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        slogan.setAlignmentX(Component.LEFT_ALIGNMENT);
        kart.add(logo);
        kart.add(Box.createVerticalStrut(4));
        kart.add(slogan);
        kart.add(Box.createVerticalStrut(30));

        kullaniciAdiAlani.putClientProperty("JTextField.placeholderText", "kullanıcı adın");
        sifreAlani.putClientProperty("JTextField.placeholderText", "en az 6 karakter");
        kart.add(alan("Kullanıcı adı", kullaniciAdiAlani));
        kart.add(Box.createVerticalStrut(14));
        kart.add(alan("Şifre", sifreAlani));
        kart.add(Box.createVerticalStrut(24));

        JPanel butonlar = Tema.panel(new GridLayout(1, 2, 12, 0));
        butonlar.setAlignmentX(Component.LEFT_ALIGNMENT);
        butonlar.setMaximumSize(new Dimension(GENISLIK, 42));
        butonlar.setPreferredSize(new Dimension(GENISLIK, 42));
        butonlar.add(girisButonu);
        butonlar.add(kayitButonu);
        kart.add(butonlar);
        kart.add(Box.createVerticalStrut(16));
        durumYazisi.setAlignmentX(Component.LEFT_ALIGNMENT);
        kart.add(durumYazisi);
        kart.add(Box.createVerticalStrut(10));
        JLabel guvenlik = Tema.griYazi("Verilerin bu bilgisayardan çıkmaz. Şifren şifrelenerek saklanır.");
        guvenlik.setFont(Tema.font(Font.PLAIN, 11.5f));
        guvenlik.setAlignmentX(Component.LEFT_ALIGNMENT);
        kart.add(guvenlik);

        arka.add(kart);
        setContentPane(arka);
        getRootPane().setDefaultButton(girisButonu);

        // Buton olayları (ActionListener): butona tıklanınca hangi metot çalışacak?
        girisButonu.addActionListener(e -> girisYap());
        kayitButonu.addActionListener(e -> kayitOl());
    }

    private JPanel alan(String baslik, JTextField alan) {
        JPanel panel = Tema.panel(new BorderLayout(0, 6));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(GENISLIK, 66));
        panel.setPreferredSize(new Dimension(GENISLIK, 66));
        panel.add(Tema.griYazi(baslik), BorderLayout.NORTH);
        alan.setFont(Tema.font(Font.PLAIN, 14f));
        panel.add(alan, BorderLayout.CENTER);
        return panel;
    }

    private void girisYap() {
        String ad = kullaniciAdiAlani.getText();
        String sifre = new String(sifreAlani.getPassword());
        if (ad.isBlank() || sifre.isEmpty()) {
            hataGoster("Kullanıcı adı ve şifre boş bırakılamaz.");
            return;
        }
        try {
            Kullanici kullanici = kullaniciServisi.girisYap(ad, sifre);
            if (kullanici == null) {
                hataliGirisSayisi++;
                if (hataliGirisSayisi >= MAKS_HATALI_GIRIS) {
                    girisiKilitle();
                } else {
                    hataGoster("Kullanıcı adı veya şifre hatalı. Kalan deneme: "
                            + (MAKS_HATALI_GIRIS - hataliGirisSayisi));
                }
                return;
            }
            uygulamayiAc(kullanici);
        } catch (IllegalStateException ex) {
            hataGoster(ex.getMessage());
        }
    }

    private void kayitOl() {
        try {
            Kullanici kullanici = kullaniciServisi.kayitOl(
                    kullaniciAdiAlani.getText(), new String(sifreAlani.getPassword()));
            Diyalog.bilgi(this, "Kayıt başarılı", "Hoş geldin, " + kullanici.getKullaniciAdi()
                    + "! Banka hareketlerin yükleniyor. Aylık bütçen, hesabına gelen paraya göre otomatik "
                    + "hesaplanacak; istersen Ayarlar'dan değiştirebilirsin.");
            uygulamayiAc(kullanici);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            // Hatalı girişte program çökmez; kullanıcıya ne yanlış olduğu söylenir
            hataGoster(ex.getMessage());
        }
    }

    /** 3 hatalı denemeden sonra giriş butonunu belirli süre kilitler (kaba kuvvet saldırısına karşı). */
    private void girisiKilitle() {
        girisButonu.setEnabled(false);
        hataGoster("3 hatalı deneme. Giriş 15 saniye kilitlendi.");
        Timer kilitZamanlayici = new Timer(KILIT_SURESI_MS, e -> {
            girisButonu.setEnabled(true);
            hataliGirisSayisi = 0;
            durumYazisi.setText("Tekrar deneyebilirsin.");
            durumYazisi.setForeground(Tema.GRI);
        });
        kilitZamanlayici.setRepeats(false);
        kilitZamanlayici.start();
    }

    private void hataGoster(String mesaj) {
        durumYazisi.setText(mesaj);
        durumYazisi.setForeground(Tema.KIRMIZI);
    }

    private void uygulamayiAc(Kullanici kullanici) {
        dispose();
        new AnaPencere(kullanici).setVisible(true);
    }
}
