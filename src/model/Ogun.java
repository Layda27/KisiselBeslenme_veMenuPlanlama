package model;

import istisna.GecersizDegerException;

import java.util.ArrayList;

/**
 * Bütün öğünlerin ortak atası.
 * Sorumlu: 4. Kişi (Öğün ve Menü)
 *
 * KRİTER 11 - Abstract Class: Ogun'dan doğrudan nesne oluşturulamaz,
 *             sadece Kahvalti, OgleYemegi, AksamYemegi, AraOgun oluşturulur.
 * KRİTER 12 - Interface: Hesaplanabilir'i uygular.
 * KRİTER 5  - ArrayList: Öğündeki besinler ArrayList'te tutulur.
 */
public abstract class Ogun implements Hesaplanabilir {

    // protected: alt sınıflar erişebilsin
    protected String ad;
    protected ArrayList<OgunKalemi> kalemler;

    public Ogun(String ad) {
        this.ad = ad;
        this.kalemler = new ArrayList<>();
    }

    /**
     * Öğünün günlük kalorinin yüzde kaçını oluşturacağı.
     * KRİTER 11: Abstract metot, her alt sınıf kendine göre yazmak ZORUNDA.
     * KRİTER 10: Alt sınıflarda override ediliyor.
     */
    public abstract double kaloriPayi();

    public abstract int onerilenBesinSayisi();


    /** Günlük ihtiyaca göre bu öğün için hedef kalori. */
    public double hedefKalori(double gunlukKalori) {
        return gunlukKalori * kaloriPayi();
    }

    // KRİTER 9 - Overloading: Gram verilmezse 100 g eklenir
    public void besinEkle(Besin besin) throws GecersizDegerException {
        besinEkle(besin, 100);
    }

    // KRİTER 9 - Overloading: Gram verilen hali
    public void besinEkle(Besin besin, double gram) throws GecersizDegerException {
        if (besin == null) {
            throw new GecersizDegerException("Besin seçilmedi");
        }
        if (gram <= 0 || gram > 2000) {
            throw new GecersizDegerException("Gram 0 ile 2000 arasında olmalı: " + gram);
        }
        kalemler.add(new OgunKalemi(besin, gram));
    }

    public void besinCikar(int index) {
        if (index >= 0 && index < kalemler.size()) {
            kalemler.remove(index);
        }
    }

    public void temizle() {
        kalemler.clear();
    }
    // Aynı öğünde aynı besinin tekrarını engellemek için
    public boolean iceriyorMu(Besin besin) {
        for (OgunKalemi k : kalemler) {
            if (k.getBesin() == besin) return true;
        }
        return false;
    }

    // KRİTER 12: Interface metotlarının gövdesi
    @Override
    public double toplamKalori() {
        double toplam = 0;
        for (OgunKalemi k : kalemler) {
            toplam += k.kalori();
        }
        return toplam;
    }

    @Override
    public double toplamProtein() {
        double toplam = 0;
        for (OgunKalemi k : kalemler) {
            toplam += k.protein();
        }
        return toplam;
    }

    public String getAd() { return ad; }

    public ArrayList<OgunKalemi> getKalemler() { return kalemler; }

    @Override
    public String toString() {
        return String.format("%s (%.0f kcal)", ad, toplamKalori());
    }
}
