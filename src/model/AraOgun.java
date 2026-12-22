package model;

/**
 * Ara öğün. Günlük kalorinin %10'u.
 * Sorumlu: 4. Kişi (Öğün ve Menü)
 *
 * KRİTER 8  - Inheritance: Ogun sınıfından türetildi (extends).
 * KRİTER 10 - Overriding: kaloriPayi() ve toString() eziliyor.
 */
public class AraOgun extends Ogun {

    // KRİTER 6 - Constructor: super(...) ile atanın constructor'ı çağrılıyor
    public AraOgun() {
        super("Ara Öğün");
    }

    @Override
    public double kaloriPayi() {
        return 0.10;
    }

    @Override
    public int onerilenBesinSayisi() {
        return 2;
    }

    @Override
    public String toString() {
        return "[Ara] " + super.toString();
    }
}
