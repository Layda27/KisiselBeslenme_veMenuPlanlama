package arayuz;

import veri.BesinDeposu;
import veri.HesapDeposu;
import veri.MenuDeposu;
import veri.Oturum;

import javax.swing.*;
import java.awt.*;

/**
 * Programın penceresi. Üç ekran arasında geçiş yapar:
 * misafir ana sayfası, giriş / üyelik ve uygulamanın kendisi.
 *
 * KRİTER 8 - Inheritance: JFrame'den türetildi. KRİTER 15 - Arayüz tasarımı
 */
public class AnaPencere extends JFrame {

    private final BesinDeposu besinler;
    private final MenuDeposu hazirMenuler;
    private final HesapDeposu hesaplar;
    private final String besinDosyasi;

    public AnaPencere(BesinDeposu besinler, MenuDeposu hazirMenuler, HesapDeposu hesaplar, String besinDosyasi) {
        super("NutriMy - Kişisel Beslenme ve Menü Planlama");
        this.besinler = besinler;
        this.hazirMenuler = hazirMenuler;
        this.hesaplar = hesaplar;
        this.besinDosyasi = besinDosyasi;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // her değişiklik anında kaydedildiği için çıkışta iş yok
        setIconImage(Logo.simge(128));
        if (Taskbar.isTaskbarSupported() && Taskbar.getTaskbar().isSupported(Taskbar.Feature.ICON_IMAGE)) {
            Taskbar.getTaskbar().setIconImage(Logo.simge(512)); // Mac'te Dock simgesi
        }
        setMinimumSize(new Dimension(1140, 720));
        setSize(1280, 820);
        setLocationRelativeTo(null);
        misafirEkraniniAc();
    }

    public void misafirEkraniniAc() {
        goster(new KarsilamaPaneli(this, hazirMenuler));
    }

    /** @param mesaj başlığın altında gösterilecek açıklama, yoksa boş */
    public void hesapEkraniniAc(boolean uyelik, String mesaj) {
        goster(new HesapPaneli(this, hesaplar, besinler, uyelik, mesaj));
    }

    public void oturumuAc(Oturum oturum) {
        goster(new UygulamaPaneli(this, oturum, besinler, hazirMenuler, besinDosyasi));
    }

    private void goster(JPanel ekran) {
        setContentPane(ekran);
        ekran.setFocusable(true);
        SwingUtilities.invokeLater(ekran::requestFocusInWindow);
        revalidate();
        repaint();
    }
}
