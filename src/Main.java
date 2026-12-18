import arayuz.AnaPencere;
import model.GunlukMenu;
import model.Kaydedilebilir;
import model.Kullanici;
import servis.MenuOnerici;
import veri.BesinDeposu;

import javax.swing.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * Programın başlangıç noktası.
 * Sorumlu: 1. Kişi (Proje Lideri)
 *
 * Çalıştırma:
 *   java -cp out Main            -> arayüzü açar
 *   java -cp out Main --konsol   -> arayüzsüz kısa bir test çıktısı verir
 */
public class Main {

    private static final String BESIN_DOSYASI = "veri/besinler.csv";
    private static final String PROFIL_DOSYASI = "veri/profil.txt";
    private static final String MENU_DOSYASI = "veri/menu.txt";

    public static void main(String[] args) {
        BesinDeposu depo = new BesinDeposu();
        Kullanici kullanici = new Kullanici();
        GunlukMenu menu = new GunlukMenu(depo);

        // KRİTER 14: Dosyalar yoksa veya bozuksa program çökmez
        try {
            depo.dosyadanOku(BESIN_DOSYASI);
        } catch (IOException e) {
            System.err.println("Besin dosyası okunamadı: " + e.getMessage());
        }
        dosyaVarsaOku(kullanici, PROFIL_DOSYASI);
        dosyaVarsaOku(menu, MENU_DOSYASI);

        if (args.length > 0 && args[0].equals("--konsol")) {
            konsolDemo(depo, kullanici, menu);
            return;
        }

        SwingUtilities.invokeLater(() ->
                new AnaPencere(depo, kullanici, menu, PROFIL_DOSYASI, MENU_DOSYASI).setVisible(true));
    }

    /**
     * Dosya varsa okur, yoksa sessizce geçer. Profil ve menü için aynı kodu
     * iki kez yazmamak için tek metoda topladık (KRİTER 3 - Kod akışı).
     * Parametre tipi interface: Kullanici da GunlukMenu da buraya gönderilebilir
     * (KRİTER 13 - Polymorphism).
     */
    private static void dosyaVarsaOku(Kaydedilebilir nesne, String yol) {
        if (!Files.exists(Paths.get(yol))) return;
        try {
            nesne.dosyadanOku(yol);
        } catch (IOException e) {
            System.err.println(yol + " okunamadı: " + e.getMessage());
        }
    }

    private static void konsolDemo(BesinDeposu depo, Kullanici kullanici, GunlukMenu menu) {
        System.out.println("Yüklenen besin sayısı: " + depo.boyut());
        System.out.printf("Kullanıcı: %s, BMI %.1f (%s), günlük hedef %.0f kcal%n",
                kullanici.getAd(), kullanici.bmiHesapla(), kullanici.bmiDurumu(),
                kullanici.gunlukKaloriIhtiyaci());
        new MenuOnerici(depo).menuOner(menu, kullanici.gunlukKaloriIhtiyaci());
        System.out.println(menu.ozet(kullanici.gunlukKaloriIhtiyaci()));
    }
}
