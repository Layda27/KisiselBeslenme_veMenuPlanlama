package model;

import servis.MenuOnerici;
import veri.BesinDeposu;

import java.util.ArrayList;

/**
 * Pazartesiden pazara 7 günlük menü planı.
 * Sorumlu: 2. Kişi (Dokümantasyon + Haftalık Plan)
 *
 * KRİTER 5  - ArrayList: 7 GunlukMenu nesnesi ArrayList içinde tutulur.
 * KRİTER 12 - Interface: Hesaplanabilir'i uygular (Ogun ve GunlukMenu gibi).
 */
public class HaftalikPlan implements Hesaplanabilir { // KRİTER 12 - Interface

    // Gün isimleri; arayüz tarafı da bu diziyi kullanabilir
    public static final String[] GUNLER =
            {"Pazartesi", "Salı", "Çarşamba", "Perşembe", "Cuma", "Cumartesi", "Pazar"};

    private ArrayList<GunlukMenu> gunler; // KRİTER 5 - ArrayList

    // KRİTER 6 - Constructor: her gün için ayrı bir GunlukMenu oluşturulur
    public HaftalikPlan(BesinDeposu depo) {
        this.gunler = new ArrayList<>();
        for (int i = 0; i < GUNLER.length; i++) {
            gunler.add(new GunlukMenu(depo));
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
     * 4. kişinin MenuOnerici sınıfıyla 7 günü de otomatik doldurur.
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
        double toplam = 0;
        for (GunlukMenu gun : gunler) {
            toplam += gun.toplamKalori();
        }
        return toplam;
    }

    @Override
    public double toplamProtein() {
        double toplam = 0;
        for (GunlukMenu gun : gunler) {
            toplam += gun.toplamProtein();
        }
        return toplam;
    }

    /** Haftanın toplam kalorisinin gün sayısına bölümü. */
    public double gunlukOrtalamaKalori() {
        return toplamKalori() / gunler.size();
    }
}
