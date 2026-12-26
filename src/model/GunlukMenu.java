package model;

import java.util.ArrayList;

/**
 * Bir günün bütün öğünleri.
 *
 * KRİTER 13 - Polymorphism: ArrayList<Ogun> içinde Kahvalti, OgleYemegi, ...
 *             nesneleri var. Hepsine "Ogun" olarak davranıyoruz ama
 *             kaloriPayi() çağrıldığında her biri KENDİ metodunu çalıştırıyor.
 * KRİTER 5, 12 - ArrayList ve Hesaplanabilir interface'i.
 */
public class GunlukMenu implements Hesaplanabilir {

    private ArrayList<Ogun> ogunler;

    public GunlukMenu() {
        this.ogunler = new ArrayList<>();
        // KRİTER 13: Değişken tipi Ogun, nesne tipi alt sınıf
        ogunler.add(new Kahvalti());
        ogunler.add(new OgleYemegi());
        ogunler.add(new AraOgun());
        ogunler.add(new AksamYemegi());
    }

    public Ogun ogunGetir(int index) {
        return ogunler.get(index);
    }

    public ArrayList<Ogun> getOgunler() {
        return ogunler;
    }

    @Override
    public double toplamKalori() {
        return Hesaplanabilir.topla(ogunler, Hesaplanabilir::toplamKalori);
    }

    @Override
    public double toplamProtein() {
        return Hesaplanabilir.topla(ogunler, Hesaplanabilir::toplamProtein);
    }

    public void temizle() {
        for (Ogun o : ogunler) o.temizle();
    }

    /** Menünün toplamı hedefin en fazla %10 altında ya da üstündeyse true. */
    public boolean hedefeUygunMu(double hedef) {
        double fark = Math.abs(toplamKalori() - hedef);
        return fark <= hedef * 0.10;
    }
}
