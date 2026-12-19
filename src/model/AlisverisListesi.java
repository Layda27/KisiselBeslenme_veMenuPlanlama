package model;

import java.util.ArrayList;

/**
 * Bir günlük menüden veya haftalık plandan birleşik bir alışveriş listesi çıkarır.
 * Aynı besin birden fazla yerde geçiyorsa gramları toplanır:
 * "Tavuk göğsü - 450 g" gibi tek satır olur.
 * Sorumlu: 2. Kişi (Dokümantasyon ve Haftalık Plan)
 *
 * KRİTER 5 - ArrayList: Liste satırları ArrayList<OgunKalemi> içinde tutulur.
 * KRİTER 9 - Overloading: olustur(GunlukMenu) ve olustur(HaftalikPlan).
 */
public class AlisverisListesi {

    // KRİTER 7 - Encapsulation: Liste private, dışarıya sadece kopyası verilir.
    private ArrayList<OgunKalemi> kalemler; // KRİTER 5 - ArrayList

    // KRİTER 6 - Constructor
    public AlisverisListesi() {
        kalemler = new ArrayList<>();
    }

    /** Tek bir günün menüsünden yeni bir alışveriş listesi oluşturur. */
    public void olustur(GunlukMenu menu) { // KRİTER 9 - Overloading
        if (menu == null) {
            throw new IllegalArgumentException("Günlük menü boş olamaz");
        }
        kalemler.clear(); // önceki sonuç silinir, miktarlar ikiye katlanmaz
        menuEkle(menu);
    }

    /** Bütün haftanın (7 günün) menüsünden yeni bir alışveriş listesi oluşturur. */
    public void olustur(HaftalikPlan plan) { // KRİTER 9 - Overloading
        if (plan == null) {
            throw new IllegalArgumentException("Haftalık plan boş olamaz");
        }
        kalemler.clear(); // sadece bir kez temizlenir, günler arasında değil
        for (int i = 0; i < HaftalikPlan.GUNLER.length; i++) {
            menuEkle(plan.gunGetir(i));
        }
    }

    /**
     * Bir günlük menünün bütün öğünlerini ve besinlerini listeye ekler.
     * Her iki olustur metodu da bunu kullanır (KRİTER 3 - Kod akışı).
     */
    private void menuEkle(GunlukMenu menu) {
        for (Ogun ogun : menu.getOgunler()) {
            for (OgunKalemi kalem : ogun.getKalemler()) {
                topla(kalem.getBesin(), kalem.getGram());
            }
        }
    }

    /**
     * Besin listede zaten varsa gramını artırır, yoksa yeni satır ekler.
     * Besinler, BesinDeposu.bul() ile aynı şekilde adlarına göre
     * (büyük/küçük harf farkı gözetmeden) karşılaştırılır.
     */
    private void topla(Besin besin, double gram) {
        for (int i = 0; i < kalemler.size(); i++) {
            OgunKalemi mevcut = kalemler.get(i);
            if (mevcut.getBesin().getAd().equalsIgnoreCase(besin.getAd())) {
                // OgunKalemi'nde setGram yok: aynı sıraya yeni toplamla yeni nesne konur
                kalemler.set(i, new OgunKalemi(mevcut.getBesin(), mevcut.getGram() + gram));
                return;
            }
        }
        // İlk kez görülen besin: menüdeki nesne değil, YENİ bir OgunKalemi eklenir
        kalemler.add(new OgunKalemi(besin, gram));
    }

    /**
     * Listenin bir kopyasını döndürür (KRİTER 7). Dönen listeye ekleme/silme
     * yapmak bu sınıfın kendi listesini değiştirmez. (Kopya yüzeyseldir:
     * içindeki Besin nesneleri yine aynı nesnelerdir.)
     */
    public ArrayList<OgunKalemi> getKalemler() {
        return new ArrayList<>(kalemler);
    }
}
