package arayuz;

import istisna.GecersizDegerException;
import model.Kullanici;

import javax.swing.*;
import java.awt.*;

/**
 * Kullanıcı profil ekranı.
 * Sorumlu: 5. Kişi (Arayüz)
 *
 * KRİTER 15 - Arayüz tasarımı
 * KRİTER 14 - Hata yakalama: Kutucuğa sayı yerine harf yazılırsa
 *             NumberFormatException, değer mantıksızsa GecersizDegerException yakalanır.
 * KRİTER 8  - Inheritance: JPanel'den türetildi.
 */
public class ProfilPaneli extends JPanel {

    private final Kullanici kullanici;
    private final Runnable profilDegisti; // Profil kaydedilince menü ekranını haberdar etmek için

    private final JTextField adAlani = new JTextField(15);
    private final JTextField yasAlani = new JTextField(5);
    private final JTextField boyAlani = new JTextField(5);
    private final JTextField kiloAlani = new JTextField(5);
    private final JComboBox<String> cinsiyetKutusu = new JComboBox<>(new String[]{"Kadın", "Erkek"});
    private final JComboBox<String> aktiviteKutusu = new JComboBox<>(new String[]{
            "Hareketsiz (1.2)", "Az aktif (1.375)", "Orta aktif (1.55)", "Çok aktif (1.725)", "Sporcu (1.9)"});
    private static final double[] AKTIVITE_DEGERLERI = {1.2, 1.375, 1.55, 1.725, 1.9};
    private final JComboBox<String> hedefKutusu = new JComboBox<>(Kullanici.HEDEFLER);
    private final JLabel sonucEtiketi = new JLabel(" ");

    public ProfilPaneli(Kullanici kullanici, Runnable profilDegisti) {
        this.kullanici = kullanici;
        this.profilDegisti = profilDegisti;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        satirEkle(form, "Ad:", adAlani);
        satirEkle(form, "Yaş:", yasAlani);
        satirEkle(form, "Boy (cm):", boyAlani);
        satirEkle(form, "Kilo (kg):", kiloAlani);
        satirEkle(form, "Cinsiyet:", cinsiyetKutusu);
        satirEkle(form, "Aktivite:", aktiviteKutusu);
        satirEkle(form, "Hedef:", hedefKutusu);

        JButton kaydetButonu = new JButton("Kaydet ve Hesapla");
        kaydetButonu.addActionListener(e -> kaydet());

        sonucEtiketi.setFont(sonucEtiketi.getFont().deriveFont(Font.BOLD, 14f));

        JPanel alt = new JPanel(new BorderLayout(5, 5));
        alt.add(kaydetButonu, BorderLayout.NORTH);
        alt.add(sonucEtiketi, BorderLayout.CENTER);

        add(new JLabel("Profil Bilgileri", SwingConstants.CENTER), BorderLayout.NORTH);
        JPanel ortala = new JPanel(new FlowLayout(FlowLayout.CENTER));
        form.setPreferredSize(new Dimension(420, 300));
        ortala.add(form);
        add(ortala, BorderLayout.CENTER);
        add(alt, BorderLayout.SOUTH);

        formuDoldur();
        sonucuGoster();
    }

    /** Aynı iki satırı 7 kez yazmamak için metot (KRİTER 3 - Kod akışı). */
    private void satirEkle(JPanel panel, String etiket, JComponent bilesen) {
        panel.add(new JLabel(etiket));
        panel.add(bilesen);
    }

    public void formuDoldur() {
        adAlani.setText(kullanici.getAd());
        yasAlani.setText(String.valueOf(kullanici.getYas()));
        boyAlani.setText(String.valueOf((int) kullanici.getBoy()));
        kiloAlani.setText(String.valueOf(kullanici.getKilo()));
        cinsiyetKutusu.setSelectedIndex(kullanici.getCinsiyet() == 'K' ? 0 : 1);
        for (int i = 0; i < AKTIVITE_DEGERLERI.length; i++) {
            if (AKTIVITE_DEGERLERI[i] == kullanici.getAktiviteKatsayisi()) aktiviteKutusu.setSelectedIndex(i);
        }
        hedefKutusu.setSelectedItem(kullanici.getHedef());
    }

    private void kaydet() {
        try {
            kullanici.setAd(adAlani.getText());
            kullanici.setYas(Integer.parseInt(yasAlani.getText().trim()));
            kullanici.setBoy(Double.parseDouble(boyAlani.getText().trim().replace(',', '.')));
            kullanici.setKilo(Double.parseDouble(kiloAlani.getText().trim().replace(',', '.')));
            kullanici.setCinsiyet(cinsiyetKutusu.getSelectedIndex() == 0 ? 'K' : 'E');
            kullanici.setAktiviteKatsayisi(AKTIVITE_DEGERLERI[aktiviteKutusu.getSelectedIndex()]);
            kullanici.setHedef((String) hedefKutusu.getSelectedItem());
            sonucuGoster();
            profilDegisti.run();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Yaş, boy ve kilo alanlarına sayı girin.",
                    "Hatalı giriş", JOptionPane.WARNING_MESSAGE);
        } catch (GecersizDegerException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Geçersiz değer", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void sonucuGoster() {
        sonucEtiketi.setText(String.format("<html>BMI: %.1f (%s)<br>Günlük kalori hedefi: %.0f kcal</html>",
                kullanici.bmiHesapla(), kullanici.bmiDurumu(), kullanici.gunlukKaloriIhtiyaci()));
    }
}
