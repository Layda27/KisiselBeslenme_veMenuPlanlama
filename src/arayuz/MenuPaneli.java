package arayuz;

import istisna.GecersizDegerException;
import model.Besin;
import model.GunlukMenu;
import model.Kullanici;
import model.Ogun;
import model.OgunKalemi;
import servis.MenuOnerici;
import veri.BesinDeposu;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;

/**
 * Besin arama + günlük menü oluşturma ekranı.
 * Sorumlu: 5. Kişi (Arayüz)
 *
 * KRİTER 15 - Arayüz tasarımı
 * KRİTER 14 - Hata yakalama
 */
public class MenuPaneli extends JPanel {

    private final BesinDeposu depo;
    private final GunlukMenu menu;
    private final Kullanici kullanici;
    private final MenuOnerici onerici;
    private final String menuDosyasi;

    private final JTextField aramaAlani = new JTextField(12);
    private final DefaultListModel<Besin> besinListeModeli = new DefaultListModel<>();
    private final JList<Besin> besinListesi = new JList<>(besinListeModeli);
    private final JComboBox<String> ogunKutusu = new JComboBox<>();
    private final JTextField gramAlani = new JTextField("100", 5);
    private final JTextArea menuAlani = new JTextArea();

    public MenuPaneli(BesinDeposu depo, GunlukMenu menu, Kullanici kullanici, String menuDosyasi) {
        this.depo = depo;
        this.menu = menu;
        this.kullanici = kullanici;
        this.menuDosyasi = menuDosyasi;
        this.onerici = new MenuOnerici(depo);

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ---- Sol: besin arama ----
        JPanel sol = new JPanel(new BorderLayout(5, 5));
        JPanel aramaSatiri = new JPanel(new FlowLayout(FlowLayout.LEFT));
        aramaSatiri.add(new JLabel("Ara:"));
        aramaSatiri.add(aramaAlani);
        aramaAlani.addActionListener(e -> listeyiGuncelle());
        JButton araButonu = new JButton("Ara");
        araButonu.addActionListener(e -> listeyiGuncelle());
        aramaSatiri.add(araButonu);
        sol.add(aramaSatiri, BorderLayout.NORTH);
        sol.add(new JScrollPane(besinListesi), BorderLayout.CENTER);
        sol.setPreferredSize(new Dimension(300, 400));

        // ---- Orta: ekleme kontrolleri ----
        for (Ogun o : menu.getOgunler()) ogunKutusu.addItem(o.getAd());
        JPanel kontroller = new JPanel(new GridLayout(0, 1, 5, 5));
        kontroller.add(new JLabel("Öğün:"));
        kontroller.add(ogunKutusu);
        kontroller.add(new JLabel("Gram:"));
        kontroller.add(gramAlani);
        kontroller.add(buton("Menüye Ekle →", this::besinEkle));
        kontroller.add(buton("Otomatik Öner", this::otomatikOner));
        kontroller.add(buton("Menüyü Temizle", this::temizle));
        kontroller.add(buton("Menüyü Kaydet", this::kaydet));
        JPanel orta = new JPanel(new BorderLayout());
        orta.add(kontroller, BorderLayout.NORTH);

        // ---- Sağ: menü görünümü ----
        menuAlani.setEditable(false);
        menuAlani.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        add(sol, BorderLayout.WEST);
        add(orta, BorderLayout.CENTER);
        add(new JScrollPane(menuAlani), BorderLayout.EAST);
        ((JScrollPane) getComponent(2)).setPreferredSize(new Dimension(420, 400));

        listeyiGuncelle();
        menuyuGoster();
    }

    /** Buton oluşturmayı tek yerde topladık (KRİTER 3). */
    private JButton buton(String yazi, Runnable is) {
        JButton b = new JButton(yazi);
        b.addActionListener(e -> is.run());
        return b;
    }

    private void listeyiGuncelle() {
        besinListeModeli.clear();
        ArrayList<Besin> sonuc = depo.ara(aramaAlani.getText().trim());
        for (Besin b : sonuc) besinListeModeli.addElement(b);
    }

    private void besinEkle() {
        try {
            double gram = Double.parseDouble(gramAlani.getText().trim().replace(',', '.'));
            Ogun secili = menu.ogunGetir(ogunKutusu.getSelectedIndex());
            secili.besinEkle(besinListesi.getSelectedValue(), gram);
            menuyuGoster();
        } catch (NumberFormatException e) {
            hataGoster("Gram alanına sayı girin.");
        } catch (GecersizDegerException e) {
            hataGoster(e.getMessage());
        }
    }

    private void otomatikOner() {
        onerici.menuOner(menu, kullanici.gunlukKaloriIhtiyaci());
        menuyuGoster();
    }

    private void temizle() {
        menu.temizle();
        menuyuGoster();
    }

    private void kaydet() {
        try {
            menu.dosyayaKaydet(menuDosyasi);
            JOptionPane.showMessageDialog(this, "Menü kaydedildi: " + menuDosyasi);
        } catch (IOException e) {
            hataGoster("Menü kaydedilemedi: " + e.getMessage());
        }
    }

    private void hataGoster(String mesaj) {
        JOptionPane.showMessageDialog(this, mesaj, "Hata", JOptionPane.WARNING_MESSAGE);
    }

    /** Profil değişince AnaPencere bu metodu çağırır. */
    public void menuyuGoster() {
        StringBuilder sb = new StringBuilder();
        for (Ogun o : menu.getOgunler()) {
            sb.append("== ").append(o.getAd()).append(" ==\n");
            for (OgunKalemi k : o.getKalemler()) sb.append("  • ").append(k).append('\n');
            sb.append('\n');
        }
        sb.append("------------------------------------------\n");
        sb.append(menu.ozet(kullanici.gunlukKaloriIhtiyaci()));
        menuAlani.setText(sb.toString());
    }
}
