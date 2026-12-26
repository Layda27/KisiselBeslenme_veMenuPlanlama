package model;

/**
 * Bir öğündeki tek bir satır: "150 g yulaf" gibi.
 * KRİTER 12 - Hesaplanabilir interface'ini uygular.
 */
public class OgunKalemi implements Hesaplanabilir {

    private final Besin besin;
    private final double gram;

    public OgunKalemi(Besin besin, double gram) {
        this.besin = besin;
        this.gram = gram;
    }

    @Override
    public double toplamKalori() {
        return besin.kaloriHesapla(gram);
    }

    @Override
    public double toplamProtein() {
        return besin.proteinHesapla(gram);
    }

    public Besin getBesin() { return besin; }
    public double getGram() { return gram; }

    @Override
    public String toString() {
        return String.format("%s - %.0f g (%.0f kcal)", besin.getAd(), gram, toplamKalori());
    }
}
