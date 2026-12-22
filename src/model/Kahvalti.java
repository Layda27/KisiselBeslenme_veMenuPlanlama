package model;

/**
 * Kahvaltı öğünü. Günlük kalorinin %25'i.
 * Sorumlu: 4. Kişi (Öğün ve Menü)
 *
 * KRİTER 8  - Inheritance: Ogun sınıfından türetildi (extends).
 * KRİTER 10 - Overriding: kaloriPayi() ve toString() eziliyor.
 */
public class Kahvalti extends Ogun {

    // KRİTER 6 - Constructor: super(...) ile atanın constructor'ı çağrılıyor
    public Kahvalti() {
        super("Kahvaltı");
    }

    @Override
    public double kaloriPayi() {
        return 0.25;
    }

    @Override
    public int onerilenBesinSayisi() {
        return 4;
    }

    @Override
    public String toString() {
        return "[Sabah] " + super.toString();
    }
}
