package arayuz;

import istisna.GecersizDegerException;
import model.HaftalikPlan;
import model.HazirMenu;
import model.OgunKalemi;
import veri.BesinDeposu;
import veri.MenuDeposu;
import veri.Oturum;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;

/** Giriş yaptıktan sonraki ekran: solda gezinme, sağda seçili sayfa. */
public class UygulamaPaneli extends JPanel {

    private final Oturum oturum;
    private final JLabel bildirim = Tema.etiket(" ", Tema.kalin(13), Tema.ANA);
    private final Timer bildirimSaati = new Timer(3500, e -> bildirim.setText(" "));

    private final CardLayout kartlar = new CardLayout();
    private final JPanel sayfaAlani = new JPanel(kartlar);
    private final JPanel gezinme = Tema.dikey();
    private final ArrayList<Sayfa> sayfalar = new ArrayList<>();
    private final ArrayList<Dugme> dugmeler = new ArrayList<>();

    public UygulamaPaneli(AnaPencere pencere, Oturum oturum, BesinDeposu besinler, MenuDeposu hazirMenuler, String besinDosyasi) {
        super(new BorderLayout());
        this.oturum = oturum;
        setBackground(Tema.ZEMIN);
        bildirimSaati.setRepeats(false);

        gezinme.setOpaque(true);
        gezinme.setBackground(Tema.KART);
        gezinme.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, Tema.CIZGI),
                BorderFactory.createEmptyBorder(24, 16, 20, 16)));
        gezinme.setPreferredSize(new Dimension(204, 0));
        Logo logo = new Logo(34);
        logo.setAlignmentX(LEFT_ALIGNMENT);
        JPanel logoSatiri = new JPanel(new BorderLayout());
        logoSatiri.setOpaque(false);
        logoSatiri.setAlignmentX(LEFT_ALIGNMENT);
        logoSatiri.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 0));
        logoSatiri.add(logo, BorderLayout.WEST);
        logoSatiri.setMaximumSize(new Dimension(Integer.MAX_VALUE, logo.getPreferredSize().height)); // menüyü aşağı itmesin
        gezinme.add(logoSatiri);
        gezinme.add(Tema.bosluk(24));

        // KRİTER 13 - Polymorphism: hepsi Sayfa tipinde, yenile() her birinde farklı çalışır
        sayfaEkle("Haftalık menüm", new MenuPaneli(this, oturum, besinler, besinDosyasi));
        sayfaEkle("Menü önerileri", menuSayfasi("Menü önerileri", "Beğendiğini favorine al ya da doğrudan haftana ekle.",
                hazirMenuler, "Menü bulunamadı."));
        sayfaEkle("Favorilerim", menuSayfasi("Favorilerim", "Kalple işaretlediğin menüler, öğün öğün.",
                oturum.getFavoriler(), "Bu bölümde henüz favorin yok. Menü önerilerinden ya da haftalık menünden kalple ekleyebilirsin."));
        sayfaEkle("Alacaklarım", new AlacaklarPaneli(this, oturum, besinler));
        sayfaEkle("Profilim", new ProfilPaneli(this, oturum));

        gezinme.add(Box.createVerticalGlue());
        gezinme.add(genislet(new Dugme("Çıkış yap", Dugme.Tur.SADE, pencere::misafirEkraniniAc)));

        JPanel altSerit = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 8));
        altSerit.setBackground(Tema.ZEMIN);
        altSerit.add(bildirim);

        sayfaAlani.setBackground(Tema.ZEMIN);
        add(gezinme, BorderLayout.WEST);
        add(sayfaAlani, BorderLayout.CENTER);
        add(altSerit, BorderLayout.SOUTH);
        sayfayiAc(0);
    }

    private Sayfa menuSayfasi(String baslik, String aciklama, MenuDeposu menuler, String bosMesaji) {
        MenulerPaneli liste = new MenulerPaneli(menuler, oturum.getFavoriler()::iceriyorMu,
                this::favoriDegistir, this::menumeEkle, bosMesaji, 3);
        Sayfa sayfa = new Sayfa() {
            @Override public void yenile() { liste.yenile(); }
        };
        sayfa.add(Tema.baslik(baslik));
        sayfa.add(Tema.bosluk(4));
        sayfa.add(Tema.soluk(aciklama));
        sayfa.add(Tema.bosluk(20));
        sayfa.add(liste);
        sayfa.add(Box.createVerticalGlue());
        return sayfa;
    }

    private void sayfaEkle(String ad, Sayfa sayfa) {
        int sira = sayfalar.size();
        sayfalar.add(sayfa);
        sayfaAlani.add(Tema.kaydir(sayfa), String.valueOf(sira));
        Dugme d = genislet(new Dugme(ad, Dugme.Tur.SADE, () -> sayfayiAc(sira)));
        dugmeler.add(d);
        gezinme.add(d);
        gezinme.add(Tema.bosluk(4));
    }

    private static Dugme genislet(Dugme d) {
        d.setHorizontalAlignment(SwingConstants.LEFT);
        d.setBorder(BorderFactory.createEmptyBorder(11, 14, 11, 14));
        d.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        d.setAlignmentX(LEFT_ALIGNMENT);
        return d;
    }

    private void sayfayiAc(int sira) {
        for (int i = 0; i < dugmeler.size(); i++) dugmeler.get(i).setSecili(i == sira);
        sayfalar.get(sira).yenile();
        kartlar.show(sayfaAlani, String.valueOf(sira));
    }

    // ---------------- SAYFALARIN ORTAK İŞLERİ ----------------

    /** Değişikliği hemen dosyaya yazar ve altta kısa bir bilgi gösterir. */
    void kaydet(String mesaj) {
        try {
            oturum.kaydet();
            bildirim.setText(mesaj);
            bildirimSaati.restart();
        } catch (IOException e) {
            Tema.hataGoster(this, "Değişiklik kaydedilemedi: " + e.getMessage());
        }
    }

    void favoriDegistir(HazirMenu menu) {
        MenuDeposu favoriler = oturum.getFavoriler();
        if (favoriler.ekle(menu)) {
            kaydet(menu.getAd() + " favorilerine eklendi");
        } else {
            favoriler.sil(menu);
            kaydet(menu.getAd() + " favorilerinden çıkarıldı");
        }
    }

    /** Menüyü seçilen günün ilgili öğününe ekler. */
    private void menumeEkle(HazirMenu menu) {
        int sira = Pencere.gunSec(this, menu.getAd(), menu.getOgun(), oturum.getPlan());
        if (sira == -1) return;
        try {
            for (OgunKalemi k : menu.getKalemler()) {
                oturum.getPlan().gunGetir(sira).ogunGetir(menu.getOgun()).besinEkle(k.getBesin(), k.getGram());
            }
            kaydet(menu.getAd() + ", " + HaftalikPlan.GUNLER[sira] + " menüne eklendi");
        } catch (GecersizDegerException e) {
            Tema.hataGoster(this, e.getMessage());
        }
    }
}
