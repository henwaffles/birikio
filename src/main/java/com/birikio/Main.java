package com.birikio;

import com.birikio.ui.GirisEkrani;
import com.birikio.ui.Tema;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.themes.FlatMacDarkLaf;

import javax.swing.SwingUtilities;
import java.util.Collections;

/** Uygulamanın başlangıç noktası. */
public class Main {

    public static void main(String[] args) {
        // macOS: menü çubuğunda "Birikio" yazsın ve pencere başlığı koyu temada olsun
        System.setProperty("apple.awt.application.name", "Birikio");
        System.setProperty("apple.awt.application.appearance", "NSAppearanceNameDarkAqua");

        // Modern karanlık tema (FlatLaf) + Birikio'nun yeşil vurgu rengi
        FlatLaf.setGlobalExtraDefaults(Collections.singletonMap("@accentColor", "#3DDC97"));
        FlatMacDarkLaf.setup();
        Tema.uygula();

        // Swing arayüzü her zaman kendi iş parçacığında (EDT) başlatılır
        SwingUtilities.invokeLater(() -> new GirisEkrani().setVisible(true));
    }
}
