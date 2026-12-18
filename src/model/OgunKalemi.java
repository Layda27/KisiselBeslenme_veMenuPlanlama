package model;

/**
 * Bir öğündeki tek bir satır: "150 g yulaf" gibi.
 * Sorumlu: 4. Kişi (Öğün ve Menü)
 */
public class OgunKalemi {

    private Besin besin;
    private double gram;

    public OgunKalemi(Besin besin, double gram) {
        this.besin = besin;
        this.gram = gram;
    }

    public double kalori() {
        return besin.kaloriHesapla(gram);
    }

    public double protein() {
        return besin.proteinHesapla(gram);
    }

    public Besin getBesin() { return besin; }
    public double getGram() { return gram; }

    @Override
    public String toString() {
        return String.format("%s - %.0f g (%.0f kcal)", besin.getAd(), gram, kalori());
    }
}
