package arayuz;

import istisna.GecersizDegerException;
import model.AlisverisListesi;
import model.GunlukMenu;
import model.HaftalikPlan;
import model.HazirMenu;
import model.Ogun;
import model.OgunKalemi;
import servis.MenuOnerici;
import veri.BesinDeposu;
import veri.Oturum;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Haftalık menü: üstte günler, altta seçili günün dört öğünü.
 *
 * KRİTER 14 - Hata yakalama, KRİTER 15 - Arayüz tasarımı
 */
public class MenuPaneli extends Sayfa {

    private final UygulamaPaneli uygulama;
    private final Oturum oturum;
    private final BesinDeposu besinler;
    private final String besinDosyasi;
    private final MenuOnerici onerici;

    private final ArrayList<Dugme> gunDugmeleri = new ArrayList<>();
    private final JPanel ogunler = new JPanel(new GridLayout(2, 2, 16, 16));
    private final JLabel hedefYazisi = Tema.metin(" ");
    private final HedefCubugu hedefCubugu = new HedefCubugu();
    private int seciliGun = LocalDate.now().getDayOfWeek().getValue() - 1; // bugün açık gelsin

    public MenuPaneli(UygulamaPaneli uygulama, Oturum oturum, BesinDeposu besinler, String besinDosyasi) {
        this.uygulama = uygulama;
        this.oturum = oturum;
        this.besinler = besinler;
        this.besinDosyasi = besinDosyasi;
        this.onerici = new MenuOnerici(besinler);

        add(Tema.iki(Tema.baslik("Haftalık menüm"), Tema.yatay(8,
                new Dugme("Haftayı otomatik doldur", Dugme.Tur.CERCEVE, this::haftayiDoldur),
                new Dugme("Haftayı alacaklarıma ekle", Dugme.Tur.DOLU, this::haftayiAlacaklaraEkle))));
        add(Tema.bosluk(20));
        add(gunSatiri());
        add(Tema.bosluk(16));
        add(gunOzeti());
        add(Tema.bosluk(16));
        ogunler.setOpaque(false);
        ogunler.setAlignmentX(LEFT_ALIGNMENT);
        add(ogunler);
        add(Box.createVerticalGlue());
    }

    private JPanel gunSatiri() {
        JPanel satir = new JPanel(new GridLayout(1, 7, 8, 0));
        satir.setOpaque(false);
        satir.setAlignmentX(LEFT_ALIGNMENT);
        for (int i = 0; i < HaftalikPlan.GUNLER.length; i++) {
            int gun = i;
            Dugme d = new Dugme("", Dugme.Tur.CERCEVE, () -> {
                seciliGun = gun;
                yenile();
            });
            gunDugmeleri.add(d);
            satir.add(d);
        }
        return satir;
    }

    private JPanel gunOzeti() {
        Kart kart = new Kart(new BorderLayout(20, 10), 16);
        kart.add(hedefYazisi, BorderLayout.CENTER);
        kart.add(Tema.yatay(4,
                new Dugme("Bu günü öner", Dugme.Tur.CERCEVE, this::gunuDoldur),
                new Dugme("Günü alacaklarıma ekle", Dugme.Tur.CERCEVE, this::gunuAlacaklaraEkle),
                new Dugme("Günü temizle", Dugme.Tur.SADE, this::gunuTemizle)), BorderLayout.EAST);
        kart.add(hedefCubugu, BorderLayout.SOUTH);
        return kart;
    }

    private GunlukMenu gun() { return oturum.getPlan().gunGetir(seciliGun); }
    private double hedef() { return oturum.getKullanici().gunlukKaloriIhtiyaci(); }

    @Override
    public void yenile() {
        for (int i = 0; i < gunDugmeleri.size(); i++) {
            double kalori = oturum.getPlan().gunGetir(i).toplamKalori();
            gunDugmeleri.get(i).setText("<html><center>" + HaftalikPlan.GUNLER[i] + "<br>"
                    + (kalori == 0 ? "boş" : String.format("%.0f kcal", kalori)) + "</center></html>");
            gunDugmeleri.get(i).setSecili(i == seciliGun);
        }
        hedefiGoster();
        ogunler.removeAll();
        for (int i = 0; i < gun().getOgunler().size(); i++) ogunler.add(ogunKarti(i));
        revalidate();
        repaint();
    }

    private void hedefiGoster() {
        double toplam = gun().toplamKalori(), hedef = hedef();
        String durum;
        if (toplam == 0) durum = "bu gün henüz boş";
        else if (gun().hedefeUygunMu(hedef)) durum = "hedefine uygun";
        else if (toplam < hedef) durum = String.format("hedefinin %.0f kcal altında", hedef - toplam);
        else durum = String.format("hedefinin %.0f kcal üstünde", toplam - hedef);
        hedefYazisi.setText(String.format("<html><b>%.0f / %.0f kcal</b>, %s. Protein %.0f g.</html>",
                toplam, hedef, durum, gun().toplamProtein()));
        hedefCubugu.goster(toplam / hedef, toplam <= hedef * 1.10);
    }

    // ---------------- ÖĞÜN KARTLARI ----------------

    private Kart ogunKarti(int sira) {
        Ogun ogun = gun().ogunGetir(sira);
        HazirMenu buOgun = ogunuMenuyeCevir(sira, "");

        JPanel ust = Tema.iki(Tema.dikey(Tema.altBaslik(ogun.getAd()),
                        Tema.soluk(String.format("%.0f / %.0f kcal", ogun.toplamKalori(), ogun.hedefKalori(hedef())))),
                ogun.getKalemler().isEmpty() ? null : new KalpDugmesi(false, () -> ogunuFavorile(sira)));

        JPanel liste = Tema.dikey();
        for (int i = 0; i < buOgun.getKalemler().size(); i++) {
            liste.add(kalemSatiri(ogun, i));
            liste.add(Tema.bosluk(8));
        }
        if (buOgun.getKalemler().isEmpty()) liste.add(Tema.soluk("Bu öğünde henüz besin yok."));

        JPanel alt = Tema.yatay(6, new Dugme("Besin ekle", Dugme.Tur.CERCEVE, () -> besinSec(ogun)));
        if (!ogun.getKalemler().isEmpty()) {
            alt.add(new Dugme("Hepsini alacaklarıma ekle", Dugme.Tur.SADE, () -> {
                for (OgunKalemi k : ogun.getKalemler()) oturum.getAlacaklar().ekle(k);
                uygulama.kaydet(ogun.getAd() + " alacaklarına eklendi");
            }));
        }

        Kart kart = new Kart(new BorderLayout(0, 14), 18);
        kart.add(ust, BorderLayout.NORTH);
        JPanel yukari = new JPanel(new BorderLayout()); // satırlar aşağı doğru esnemesin
        yukari.setOpaque(false);
        yukari.add(liste, BorderLayout.NORTH);
        kart.add(yukari, BorderLayout.CENTER);
        kart.add(alt, BorderLayout.SOUTH);
        return kart;
    }

    private JPanel kalemSatiri(Ogun ogun, int index) {
        OgunKalemi kalem = ogun.getKalemler().get(index);
        return Tema.iki(MenuKarti.besinSatiri(kalem), Tema.yatay(0,
                new Dugme("Alacaklara", Dugme.Tur.SADE, () -> {
                    oturum.getAlacaklar().ekle(kalem); // KRİTER 9 - Overloading: tek besin alan hali
                    uygulama.kaydet(kalem.getBesin().getAd() + " alacaklarına eklendi");
                }),
                new Dugme("Sil", Dugme.Tur.SADE, () -> {
                    ogun.besinCikar(index);
                    degisti(kalem.getBesin().getAd() + " menüden çıkarıldı");
                })));
    }

    private void besinSec(Ogun ogun) {
        Window sahip = SwingUtilities.getWindowAncestor(this);
        new BesinSecPenceresi(sahip, ogun.getAd(), besinler, besinDosyasi, (besin, gram) -> {
            try {
                ogun.besinEkle(besin, gram);
                degisti(besin.getAd() + " eklendi");
                return true;
            } catch (GecersizDegerException e) {
                Tema.hataGoster(this, e.getMessage());
                return false;
            }
        }).ac();
        yenile(); // pencerede yeni resim seçilmiş olabilir
    }

    private HazirMenu ogunuMenuyeCevir(int sira, String ad) {
        ArrayList<OgunKalemi> kalemler = gun().ogunGetir(sira).getKalemler();
        String resim = kalemler.isEmpty() ? "" : Resimler.dosyaAdi(kalemler.get(0).getBesin().getAd());
        return new HazirMenu(ad, sira, "Kendi hazırladığım menü", resim, kalemler);
    }

    /** Öğüne isim sorar ve favorilere ekler. */
    private void ogunuFavorile(int sira) {
        JTextField adAlani = Tema.alan(new JTextField(22));
        JLabel uyari = Tema.etiket(" ", Tema.yazi(13), Tema.HATA);
        GirisFiltresi.besinAdi(adAlani, "Menü adı", uyari);
        JPanel form = Tema.dikey(Tema.formAlani("Bu menüye bir ad ver", adAlani), Tema.bosluk(6), uyari);
        form.setPreferredSize(new Dimension(420, form.getPreferredSize().height));
        while (Pencere.icerikGoster(this, "Favorilere ekle", form, "Kaydet", true)) {
            String ad = adAlani.getText().trim();
            if (ad.isEmpty()) {
                uyari.setText("Menü adı boş olamaz.");
            } else if (oturum.getFavoriler().ekle(ogunuMenuyeCevir(sira, ad))) {
                uygulama.kaydet(ad + " favorilerine eklendi");
                return;
            } else {
                uyari.setText("Bu öğünde aynı isimde bir favorin var.");
            }
        }
    }

    // ---------------- GÜN VE HAFTA İŞLERİ ----------------

    private void degisti(String mesaj) {
        yenile();
        uygulama.kaydet(mesaj);
    }

    private boolean onayla(String soru) {
        return Pencere.onayla(this, "Emin misin?", soru, "Devam et");
    }

    private void gunuDoldur() {
        if (gun().toplamKalori() > 0 && !onayla("Bu günün menüsü silinip yeni bir öneri hazırlanacak.")) return;
        onerici.menuOner(gun(), hedef());
        degisti(HaftalikPlan.GUNLER[seciliGun] + " için menü önerildi");
    }

    private void haftayiDoldur() {
        if (oturum.getPlan().toplamKalori() > 0
                && !onayla("Haftadaki bütün menüler silinip yeniden doldurulacak.")) return;
        oturum.getPlan().otomatikDoldur(onerici, hedef());
        degisti("Yedi günün menüsü hazır");
    }

    private void gunuTemizle() {
        if (gun().toplamKalori() == 0 || !onayla("Bu günün bütün öğünleri silinecek.")) return;
        gun().temizle();
        degisti(HaftalikPlan.GUNLER[seciliGun] + " temizlendi");
    }

    private void gunuAlacaklaraEkle() {
        AlisverisListesi liste = new AlisverisListesi();
        liste.olustur(gun()); // KRİTER 9 - Overloading: günlük menü alan hali
        alacaklaraEkle(liste, "Bu gün boş, önce besin ekle.");
    }

    private void haftayiAlacaklaraEkle() {
        AlisverisListesi liste = new AlisverisListesi();
        liste.olustur(oturum.getPlan()); // KRİTER 9 - Overloading: haftalık plan alan hali
        alacaklaraEkle(liste, "Haftan boş, önce menünü hazırla.");
    }

    private void alacaklaraEkle(AlisverisListesi liste, String bosMesaji) {
        if (liste.getKalemler().isEmpty()) {
            Tema.hataGoster(this, bosMesaji);
            return;
        }
        oturum.getAlacaklar().ekle(liste);
        uygulama.kaydet(liste.getKalemler().size() + " besin alacaklarına eklendi");
    }

    /** Günün kalorisinin hedefe oranını gösteren ince çubuk. */
    private static class HedefCubugu extends JComponent {
        private double oran;
        private boolean uygun;

        HedefCubugu() { setPreferredSize(new Dimension(100, 8)); }

        void goster(double oran, boolean uygun) {
            this.oran = Math.min(1, oran);
            this.uygun = uygun;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.yumusak(g);
            g2.setColor(Tema.ANA_ACIK);
            g2.fillRoundRect(0, 0, getWidth(), 8, 8, 8);
            g2.setColor(uygun ? Tema.ANA : Tema.VURGU);
            g2.fillRoundRect(0, 0, (int) (getWidth() * oran), 8, 8, 8);
            g2.dispose();
        }
    }
}
