package model;

import servis.MenuOnerici;
import veri.BesinDeposu;

import java.io.IOException;
import java.util.ArrayList;

/**
 * Pazartesiden pazara 7 günlük menü planı.
 *
 * KRİTER 5  - ArrayList: 7 GunlukMenu nesnesi ArrayList içinde tutulur.
 * KRİTER 12 - Interface: Hesaplanabilir'i uygular (Ogun ve GunlukMenu gibi).
 */
public class HaftalikPlan implements Hesaplanabilir, Kaydedilebilir { // KRİTER 12 - Interface

    // Gün isimleri; arayüz tarafı da bu diziyi kullanabilir
    public static final String[] GUNLER =
            {"Pazartesi", "Salı", "Çarşamba", "Perşembe", "Cuma", "Cumartesi", "Pazar"};

    private final BesinDeposu depo;
    private ArrayList<GunlukMenu> gunler; // KRİTER 5 - ArrayList

    // KRİTER 6 - Constructor: her gün için ayrı bir GunlukMenu oluşturulur
    public HaftalikPlan(BesinDeposu depo) {
        this.depo = depo;
        this.gunler = new ArrayList<>();
        for (int i = 0; i < GUNLER.length; i++) {
            gunler.add(new GunlukMenu());
        }
    }

    /** index: 0 = Pazartesi, 6 = Pazar */
    public GunlukMenu gunGetir(int index) {
        if (index < 0 || index >= gunler.size()) {
            throw new IllegalArgumentException("Gün numarası 0 ile 6 arasında olmalı: " + index);
        }
        return gunler.get(index);
    }

    /**
     * MenuOnerici sınıfıyla 7 günü de otomatik doldurur.
     * menuOner her günün eski menüsünü kendisi temizler.
     */
    public void otomatikDoldur(MenuOnerici onerici, double gunlukKalori) {
        if (onerici == null) {
            throw new IllegalArgumentException("Menü önerici boş olamaz");
        }
        for (GunlukMenu gun : gunler) {
            onerici.menuOner(gun, gunlukKalori);
        }
    }

    // KRİTER 12: Interface metotlarının gövdesi
    @Override
    public double toplamKalori() {
        return Hesaplanabilir.topla(gunler, Hesaplanabilir::toplamKalori);
    }

    @Override
    public double toplamProtein() {
        return Hesaplanabilir.topla(gunler, Hesaplanabilir::toplamProtein);
    }

    // Dosya biçimi: gün;öğün;besin;gram
    @Override
    public void dosyayaKaydet(String dosyaYolu) throws IOException {
        ArrayList<String> satirlar = new ArrayList<>();
        for (int g = 0; g < gunler.size(); g++) {
            ArrayList<Ogun> ogunler = gunler.get(g).getOgunler();
            for (int o = 0; o < ogunler.size(); o++) {
                for (OgunKalemi k : ogunler.get(o).getKalemler()) {
                    satirlar.add(g + ";" + o + ";" + k.getBesin().getAd() + ";" + k.getGram());
                }
            }
        }
        MetinDosyasi.yaz(dosyaYolu, satirlar);
    }

    @Override
    public void dosyadanOku(String dosyaYolu) throws IOException {
        for (GunlukMenu gun : gunler) gun.temizle();
        MetinDosyasi.oku(dosyaYolu, satir -> {
            String[] p = satir.split(";");
            gunGetir(Integer.parseInt(p[0])).ogunGetir(Integer.parseInt(p[1]))
                    .besinEkle(depo.bul(p[2]), Double.parseDouble(p[3]));
        });
    }

    /** Haftanın toplam kalorisinin gün sayısına bölümü. */
    public double gunlukOrtalamaKalori() {
        return toplamKalori() / gunler.size();
    }
}
