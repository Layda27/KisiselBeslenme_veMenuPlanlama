package arayuz;

import istisna.GecersizDegerException;
import model.Kullanici;
import model.Olcum;
import veri.BesinDeposu;
import veri.HesapDeposu;
import veri.Oturum;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.time.LocalDate;
import java.util.Arrays;

/**
 * Giriş yapma ve üye olma ekranı.
 * KRİTER 14 - Yanlış karakter yazarken, mantıksız değer ise kaydederken yakalanır.
 */
public class HesapPaneli extends JPanel {

    static final String[] CINSIYETLER = {"Kadın", "Erkek"};
    static final String[] AKTIVITELER = {"Hareketsiz", "Az aktif", "Orta aktif", "Çok aktif", "Sporcu"};
    static final double[] AKTIVITE_DEGERLERI = {1.2, 1.375, 1.55, 1.725, 1.9};

    private final AnaPencere pencere;
    private final HesapDeposu hesaplar;
    private final BesinDeposu besinler;
    private final boolean uyelik;
    private final JLabel uyari = Tema.etiket(" ", Tema.yazi(13), Tema.HATA);

    private final JTextField eposta = Tema.alan(new JTextField());
    private final JPasswordField sifre = Tema.alan(new JPasswordField());
    private final JPasswordField sifreTekrar = Tema.alan(new JPasswordField());
    private final JTextField ad = Tema.alan(new JTextField());
    private final JTextField yas = Tema.alan(new JTextField());
    private final JTextField boy = Tema.alan(new JTextField());
    private final JTextField kilo = Tema.alan(new JTextField());
    private final JComboBox<String> cinsiyet = Tema.secim(new JComboBox<>(CINSIYETLER));
    private final JComboBox<String> aktivite = Tema.secim(new JComboBox<>(AKTIVITELER));
    private final JComboBox<String> hedef = Tema.secim(new JComboBox<>(Kullanici.HEDEFLER));

    public HesapPaneli(AnaPencere pencere, HesapDeposu hesaplar, BesinDeposu besinler, boolean uyelik, String mesaj) {
        super(new GridLayout(1, 2));
        this.pencere = pencere;
        this.hesaplar = hesaplar;
        this.besinler = besinler;
        this.uyelik = uyelik;
        setBackground(Tema.ZEMIN);

        GirisFiltresi.eposta(eposta, uyari);
        GirisFiltresi.isim(ad, "Ad", uyari);
        GirisFiltresi.tamSayi(yas, "Yaş", 3, uyari);
        GirisFiltresi.tamSayi(boy, "Boy", 3, uyari);
        GirisFiltresi.ondalikli(kilo, "Kilo", 3, uyari);
        hedef.setSelectedItem("Koru");
        aktivite.setSelectedIndex(1);

        JPanel form = uyelik ? uyelikFormu(mesaj) : girisFormu(mesaj);
        JPanel ortala = new JPanel(new GridBagLayout());
        ortala.setBackground(Tema.ZEMIN);
        ortala.add(form);
        add(ortala);
        add(new ResimKutusu("kapak", "NutriMy", 620, 780, 0));
    }

    private JPanel girisFormu(String mesaj) {
        sifre.addActionListener(e -> girisYap());
        JPanel form = Tema.dikey(
                new Dugme("← Ana sayfa", Dugme.Tur.SADE, pencere::misafirEkraniniAc), Tema.bosluk(18),
                Tema.baslik("Tekrar hoş geldin"), Tema.bosluk(6),
                Tema.soluk(mesaj.isEmpty() ? "Menün ve listelerin seni bekliyor." : mesaj), Tema.bosluk(24),
                Tema.formAlani("E-posta", eposta), Tema.bosluk(14),
                Tema.formAlani("Şifre", sifre), Tema.bosluk(8),
                uyari, Tema.bosluk(8),
                new Dugme("Giriş yap", Dugme.Tur.DOLU, this::girisYap), Tema.bosluk(18),
                Tema.yatay(4, Tema.soluk("Hesabın yok mu?"),
                        new Dugme("Üye ol", Dugme.Tur.SADE, () -> pencere.hesapEkraniniAc(true, ""))));
        form.setPreferredSize(new Dimension(420, form.getPreferredSize().height + 10));
        return form;
    }

    private JPanel uyelikFormu(String mesaj) {
        JPanel alanlar = new JPanel(new GridLayout(0, 2, 14, 12));
        alanlar.setOpaque(false);
        alanlar.setAlignmentX(LEFT_ALIGNMENT);
        alanlar.add(Tema.formAlani("Ad soyad", ad));
        alanlar.add(Tema.formAlani("E-posta", eposta));
        alanlar.add(Tema.formAlani("Şifre (8+ karakter, harf ve rakam)", sifre));
        alanlar.add(Tema.formAlani("Şifre tekrar", sifreTekrar));
        alanlar.add(Tema.formAlani("Yaş", yas));
        alanlar.add(Tema.formAlani("Cinsiyet", cinsiyet));
        alanlar.add(Tema.formAlani("Boy (cm)", boy));
        alanlar.add(Tema.formAlani("Kilo (kg)", kilo));
        alanlar.add(Tema.formAlani("Günlük hareket", aktivite));
        alanlar.add(Tema.formAlani("Hedefin", hedef));

        JPanel form = Tema.dikey(
                new Dugme("← Ana sayfa", Dugme.Tur.SADE, pencere::misafirEkraniniAc), Tema.bosluk(10),
                Tema.baslik("Hesabını oluştur"), Tema.bosluk(6),
                Tema.soluk(mesaj.isEmpty() ? "Günlük kalori hedefini bu bilgilerle hesaplıyoruz." : mesaj), Tema.bosluk(20),
                alanlar, Tema.bosluk(10),
                uyari, Tema.bosluk(8),
                new Dugme("Üye ol", Dugme.Tur.DOLU, this::uyeOl), Tema.bosluk(12),
                Tema.yatay(4, Tema.soluk("Zaten üye misin?"),
                        new Dugme("Giriş yap", Dugme.Tur.SADE, () -> pencere.hesapEkraniniAc(false, ""))));
        form.setPreferredSize(new Dimension(530, form.getPreferredSize().height + 10));
        return form;
    }

    private void girisYap() {
        char[] girilen = sifre.getPassword();
        try {
            if (!hesaplar.girisDogruMu(eposta.getText(), girilen)) {
                uyari.setText("E-posta ya da şifre hatalı.");
                return;
            }
            Oturum oturum = new Oturum(hesaplar.kullaniciKlasoru(eposta.getText()), new Kullanici(), besinler);
            oturum.yukle();
            pencere.oturumuAc(oturum);
        } catch (IOException e) {
            uyari.setText("Bilgilerin okunamadı: " + e.getMessage());
        } finally {
            Arrays.fill(girilen, ' '); // şifre bellekte açık kalmasın
        }
    }

    private void uyeOl() {
        char[] girilen = sifre.getPassword(), tekrar = sifreTekrar.getPassword();
        try {
            // Hesap ancak bütün bilgiler doğruysa açılır
            Kullanici yeni = new Kullanici(ad.getText(), Integer.parseInt(yas.getText()), GirisFiltresi.sayiOku(boy), GirisFiltresi.sayiOku(kilo),
                    cinsiyet.getSelectedIndex() == 0 ? 'K' : 'E',
                    AKTIVITE_DEGERLERI[aktivite.getSelectedIndex()], (String) hedef.getSelectedItem());
            if (!Arrays.equals(girilen, tekrar)) throw new GecersizDegerException("Şifreler birbirinin aynısı değil");
            hesaplar.uyeOl(eposta.getText(), girilen);

            Oturum oturum = new Oturum(hesaplar.kullaniciKlasoru(eposta.getText()), yeni, besinler);
            oturum.getOlcumler().ekle(new Olcum(LocalDate.now(), yeni.getKilo(), yeni.getBoy()));
            oturum.kaydet();
            pencere.oturumuAc(oturum);
        } catch (NumberFormatException e) {
            uyari.setText("Yaş, boy ve kilo alanlarını doldur.");
        } catch (GecersizDegerException e) {
            uyari.setText(e.getMessage());
        } catch (IOException e) {
            uyari.setText("Hesap kaydedilemedi: " + e.getMessage());
        } finally {
            Arrays.fill(girilen, ' ');
            Arrays.fill(tekrar, ' ');
        }
    }
}
