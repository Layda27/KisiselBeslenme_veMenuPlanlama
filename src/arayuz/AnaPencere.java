package arayuz;

import model.GunlukMenu;
import model.Kullanici;
import veri.BesinDeposu;

import javax.swing.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;

/**
 * Uygulamanın ana penceresi: sekmeler halinde Profil ve Menü ekranları.
 * Sorumlu: 5. Kişi (Arayüz)
 *
 * KRİTER 8  - Inheritance: JFrame'den türetildi.
 * KRİTER 15 - Arayüz tasarımı
 */
public class AnaPencere extends JFrame {

    public AnaPencere(BesinDeposu depo, Kullanici kullanici, GunlukMenu menu,
                      String profilDosyasi, String menuDosyasi) {
        super("Kişisel Beslenme ve Menü Planlama");

        MenuPaneli menuPaneli = new MenuPaneli(depo, menu, kullanici, menuDosyasi);
        ProfilPaneli profilPaneli = new ProfilPaneli(kullanici, menuPaneli::menuyuGoster);

        JTabbedPane sekmeler = new JTabbedPane();
        sekmeler.addTab("Profilim", profilPaneli);
        sekmeler.addTab("Günlük Menü", menuPaneli);
        add(sekmeler);

        // Pencere kapanırken profili kaydet
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                try {
                    kullanici.dosyayaKaydet(profilDosyasi);
                } catch (IOException ex) {
                    System.err.println("Profil kaydedilemedi: " + ex.getMessage());
                }
                System.exit(0);
            }
        });

        setSize(1000, 560);
        setLocationRelativeTo(null);
    }
}
