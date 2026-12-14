package com.birikio.ui;

import javax.swing.JTextField;
import javax.swing.text.AttributeSet;
import javax.swing.text.AbstractDocument;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.Dimension;
import java.awt.Font;

/**
 * Para tutarı yazılan metin kutusu. Yazarken binlik noktaları kendisi koyar: 30000 -> 30.000
 * Sadece rakam ve kuruş için tek virgül kabul eder (en fazla 2 hane): 1.250,50
 * Harf, eksi işareti gibi geçersiz karakterler hiç yazılamaz.
 */
public class TutarAlani extends JTextField {

    public TutarAlani(String yerTutucu) {
        putClientProperty("JTextField.placeholderText", yerTutucu);
        setFont(Tema.font(Font.PLAIN, 14f));
        setPreferredSize(new Dimension(220, 38));
        ((AbstractDocument) getDocument()).setDocumentFilter(new BinlikAyirici());
    }

    /** Noktaları atılmış metin: "1.250,50" -> "1250,50" (banka satırı biçimi). */
    public String getTemizMetin() {
        return getText().replace(".", "");
    }

    /**
     * Metni tutar biçimine çevirir: rakam dışındakileri atar, tam kısma binlik nokta koyar.
     * Örnekler: "30000" -> "30.000", "1250,5" -> "1.250,5", "12a3" -> "123"
     */
    public static String bicimle(String metin) {
        StringBuilder tamKisim = new StringBuilder();
        StringBuilder kurus = new StringBuilder();
        boolean virgulVar = false;

        for (int i = 0; i < metin.length(); i++) {
            char karakter = metin.charAt(i);
            if (Character.isDigit(karakter)) {
                if (!virgulVar) {
                    tamKisim.append(karakter);
                } else if (kurus.length() < 2) {
                    kurus.append(karakter);
                }
            } else if (karakter == ',' && !virgulVar) {
                virgulVar = true;
            }
            // Diğer karakterler (harf, nokta, eksi...) yok sayılır
        }

        // Baştaki gereksiz sıfırları sil: "007" -> "7"
        while (tamKisim.length() > 1 && tamKisim.charAt(0) == '0') {
            tamKisim.deleteCharAt(0);
        }

        // Sağdan her 3 hanede bir nokta koy
        StringBuilder sonuc = new StringBuilder();
        for (int i = 0; i < tamKisim.length(); i++) {
            int sagdakiHane = tamKisim.length() - i;
            if (i > 0 && sagdakiHane % 3 == 0) {
                sonuc.append('.');
            }
            sonuc.append(tamKisim.charAt(i));
        }
        if (virgulVar) {
            sonuc.append(',').append(kurus);
        }
        return sonuc.toString();
    }

    /** Her değişiklikte metnin tamamını yeniden biçimlendiren filtre. */
    private static class BinlikAyirici extends DocumentFilter {

        @Override
        public void insertString(FilterBypass fb, int konum, String metin, AttributeSet ozellik)
                throws BadLocationException {
            replace(fb, konum, 0, metin, ozellik);
        }

        @Override
        public void remove(FilterBypass fb, int konum, int uzunluk) throws BadLocationException {
            replace(fb, konum, uzunluk, "", null);
        }

        @Override
        public void replace(FilterBypass fb, int konum, int uzunluk, String metin, AttributeSet ozellik)
                throws BadLocationException {
            String eski = fb.getDocument().getText(0, fb.getDocument().getLength());
            String eklenen = metin == null ? "" : metin;
            String yeni = eski.substring(0, konum) + eklenen + eski.substring(konum + uzunluk);
            fb.replace(0, fb.getDocument().getLength(), bicimle(yeni), ozellik);
        }
    }
}
