package model;

import java.util.ArrayList;

/**
 * Menüdeki besinleri toplayıp "Tavuk göğsü - 1400 g" gibi bir alışveriş listesi çıkarır.
 *
 * KRİTER 5 - ArrayList: Listedeki kalemler ArrayList içinde tutulur.
 * KRİTER 9 - Overloading: olustur(...) metodunun günlük menü ve haftalık plan için iki hali var.
 */
public class AlisverisListesi {

    private ArrayList<OgunKalemi> kalemler; // KRİTER 5 - ArrayList

    // KRİTER 6 - Constructor
    public AlisverisListesi() {
        this.kalemler = new ArrayList<>();
    }

    /** Tek bir günün alışveriş listesi. Önceki liste silinir. */
    public void olustur(GunlukMenu menu) { // KRİTER 9 - Overloading
        kalemler.clear(); // aynı nesnede tekrar çağrılırsa eski liste üstüne eklenmesin
        menuyuEkle(menu);
    }

    /** Bütün haftanın alışveriş listesi. Önceki liste silinir. */
    public void olustur(HaftalikPlan plan) { // KRİTER 9 - Overloading
        kalemler.clear(); // liste sadece bir kez, döngüden ÖNCE temizlenir
        if (plan == null) return;
        for (int i = 0; i < HaftalikPlan.GUNLER.length; i++) {
            // olustur(GunlukMenu) çağrılsaydı her gün listeyi sıfırlar, sadece Pazar kalırdı
            menuyuEkle(plan.gunGetir(i));
        }
    }

    /** Bir menüdeki bütün kalemleri listeye ekler; listeyi temizlemez (KRİTER 3 - Kod akışı). */
    private void menuyuEkle(GunlukMenu menu) {
        if (menu == null) return;
        for (Ogun ogun : menu.getOgunler()) {
            for (OgunKalemi k : ogun.getKalemler()) {
                topla(k.getBesin(), k.getGram());
            }
        }
    }

    /**
     * Besin listede varsa gramını artırır, yoksa yeni satır ekler.
     * Menüdeki OgunKalemi nesneleri değiştirilmez; listeye her zaman yeni nesne konur.
     */
    private void topla(Besin besin, double gram) {
        for (int i = 0; i < kalemler.size(); i++) {
            OgunKalemi k = kalemler.get(i);
            // BesinDeposu.bul ile aynı kural: ad büyük/küçük harfe bakmadan karşılaştırılır
            if (k.getBesin().getAd().equalsIgnoreCase(besin.getAd())) {
                kalemler.set(i, new OgunKalemi(k.getBesin(), k.getGram() + gram));
                return;
            }
        }
        kalemler.add(new OgunKalemi(besin, gram));
    }

    // KRİTER 10 - Overriding: her satır "Tavuk göğsü - 1400 g" biçiminde
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (OgunKalemi k : kalemler) {
            sb.append(String.format("%s - %.0f g%n", k.getBesin().getAd(), k.getGram()));
        }
        return sb.toString();
    }

    /** Listenin kopyasını döndürür; dışarıdan yapılan değişiklik listeyi bozmaz (KRİTER 7). */
    public ArrayList<OgunKalemi> getKalemler() {
        return new ArrayList<>(kalemler);
    }
}
