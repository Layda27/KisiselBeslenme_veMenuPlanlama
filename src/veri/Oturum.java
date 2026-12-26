package veri;

import model.AlacakListesi;
import model.HaftalikPlan;
import model.Kaydedilebilir;
import model.Kullanici;
import model.OlcumGecmisi;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * Giriş yapmış kullanıcının bütün verileri: profil, ölçümler, haftalık menü,
 * alacaklar ve favoriler. Her kullanıcının dosyaları kendi klasöründe durur.
 */
public class Oturum {

    private static final String[] DOSYALAR = {"profil.txt", "olcumler.csv", "haftalik_menu.csv", "alacaklar.csv", "favoriler.csv"};

    private final String klasor;
    private final Kullanici kullanici;
    private final OlcumGecmisi olcumler = new OlcumGecmisi();
    private final HaftalikPlan plan;
    private final AlacakListesi alacaklar = new AlacakListesi();
    private final MenuDeposu favoriler;

    public Oturum(String klasor, Kullanici kullanici, BesinDeposu besinler) {
        this.klasor = klasor;
        this.kullanici = kullanici;
        this.plan = new HaftalikPlan(besinler);
        this.favoriler = new MenuDeposu(besinler);
    }

    /** KRİTER 13 - Polymorphism: beş farklı sınıf, tek interface tipiyle aynı döngüde. */
    private Kaydedilebilir[] veriler() {
        return new Kaydedilebilir[]{kullanici, olcumler, plan, alacaklar, favoriler};
    }

    public void yukle() throws IOException {
        Kaydedilebilir[] veriler = veriler();
        for (int i = 0; i < veriler.length; i++) {
            String yol = klasor + "/" + DOSYALAR[i];
            if (Files.exists(Paths.get(yol))) veriler[i].dosyadanOku(yol);
        }
    }

    public void kaydet() throws IOException {
        Files.createDirectories(Paths.get(klasor));
        Kaydedilebilir[] veriler = veriler();
        for (int i = 0; i < veriler.length; i++) veriler[i].dosyayaKaydet(klasor + "/" + DOSYALAR[i]);
    }

    public Kullanici getKullanici() { return kullanici; }
    public OlcumGecmisi getOlcumler() { return olcumler; }
    public HaftalikPlan getPlan() { return plan; }
    public AlacakListesi getAlacaklar() { return alacaklar; }
    public MenuDeposu getFavoriler() { return favoriler; }
}
