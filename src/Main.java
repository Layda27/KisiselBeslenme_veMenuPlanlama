import arayuz.AnaPencere;
import model.AlisverisListesi;
import model.HaftalikPlan;
import model.HazirMenu;
import model.Kaydedilebilir;
import model.Kullanici;
import servis.MenuOnerici;
import servis.OrnekProfil;
import veri.BesinDeposu;
import veri.HesapDeposu;
import veri.MenuDeposu;

import javax.swing.*;
import java.io.IOException;

/**
 * Programın başlangıç noktası.
 *
 * Çalıştırma:
 *   java -cp out Main            -> arayüzü açar
 *   java -cp out Main --konsol   -> arayüzsüz kısa bir test çıktısı verir
 */
public class Main {

    private static final String BESIN_DOSYASI = "veri/besinler.csv";
    private static final String MENU_DOSYASI = "veri/hazir_menuler.csv";
    private static final String KULLANICI_KLASORU = "veri/kullanicilar";

    public static void main(String[] args) {
        BesinDeposu besinler = new BesinDeposu();
        MenuDeposu hazirMenuler = new MenuDeposu(besinler);
        oku(besinler, BESIN_DOSYASI);
        oku(hazirMenuler, MENU_DOSYASI);

        if (args.length > 0 && args[0].equals("--konsol")) {
            konsolDemo(besinler, hazirMenuler);
            return;
        }

        SwingUtilities.invokeLater(() -> {
            try {
                HesapDeposu hesaplar = new HesapDeposu(KULLANICI_KLASORU);
                new OrnekProfil(hesaplar, besinler, hazirMenuler).yoksaOlustur();
                new AnaPencere(besinler, hazirMenuler, hesaplar, BESIN_DOSYASI).setVisible(true);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null, "Kullanıcı bilgileri okunamadı: " + e.getMessage(),
                        "Hata", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    /**
     * Parametre tipi interface: BesinDeposu da MenuDeposu da buraya gönderilebilir
     * (KRİTER 13 - Polymorphism). Dosya yoksa program çökmez (KRİTER 14).
     */
    private static void oku(Kaydedilebilir nesne, String yol) {
        try {
            nesne.dosyadanOku(yol);
        } catch (IOException e) {
            System.err.println("Dosya okunamadı: " + e.getMessage());
        }
    }

    private static void konsolDemo(BesinDeposu besinler, MenuDeposu hazirMenuler) {
        Kullanici kullanici = new Kullanici();
        System.out.printf("Besin: %d, hazır menü: %d%n", besinler.boyut(), hazirMenuler.tumMenuler().size());
        System.out.printf("Kullanıcı: %s, BMI %.1f (%s), günlük hedef %.0f kcal%n", kullanici.getAd(),
                kullanici.bmiHesapla(), kullanici.bmiDurumu(), kullanici.gunlukKaloriIhtiyaci());
        for (HazirMenu m : hazirMenuler.tumMenuler()) {
            System.out.printf("  %-12s %-28s %4.0f kcal%n", m.getOgunAdi(), m.getAd(), m.toplamKalori());
        }

        HaftalikPlan plan = new HaftalikPlan(besinler);
        plan.otomatikDoldur(new MenuOnerici(besinler), kullanici.gunlukKaloriIhtiyaci());
        System.out.printf("Haftalık toplam %.0f kcal, günlük ortalama %.0f kcal%n",
                plan.toplamKalori(), plan.gunlukOrtalamaKalori());
        AlisverisListesi liste = new AlisverisListesi();
        liste.olustur(plan);
        System.out.println("Haftalık alışveriş listesi:\n" + liste);
    }
}
