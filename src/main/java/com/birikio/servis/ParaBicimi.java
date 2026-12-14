package com.birikio.servis;

import java.text.NumberFormat;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Tutarları ve ayları Türkçe biçimde yazdırmak için yardımcı metotlar. */
public class ParaBicimi {

    private static final Locale TR = Locale.forLanguageTag("tr-TR");
    private static final DateTimeFormatter AY_FORMATI = DateTimeFormatter.ofPattern("MMMM yyyy", TR);

    private ParaBicimi() {
        // Yardımcı sınıf: nesnesi oluşturulmaz
    }

    /** 12345.6 -> "12.346 TL" */
    public static String tl(double tutar) {
        NumberFormat bicim = NumberFormat.getNumberInstance(TR);
        bicim.setMaximumFractionDigits(0);
        return bicim.format(tutar) + " TL";
    }

    /** 312.4 -> "312,40 TL" */
    public static String tlKurus(double tutar) {
        NumberFormat bicim = NumberFormat.getNumberInstance(TR);
        bicim.setMinimumFractionDigits(2);
        bicim.setMaximumFractionDigits(2);
        return bicim.format(tutar) + " TL";
    }

    /** 2027-01 -> "Ocak 2027" */
    public static String ay(YearMonth ay) {
        String metin = ay.format(AY_FORMATI);
        return metin.substring(0, 1).toUpperCase(TR) + metin.substring(1);
    }
}
