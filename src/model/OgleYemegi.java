package model;

/**
 * Öğle yemeği. Günlük kalorinin %35'i.
 * Sorumlu: 4. Kişi (Öğün ve Menü)
 *
 * KRİTER 8  - Inheritance: Ogun sınıfından türetildi (extends).
 * KRİTER 10 - Overriding: kaloriPayi() ve toString() eziliyor.
 */
public class OgleYemegi extends Ogun {

    // KRİTER 6 - Constructor: super(...) ile atanın constructor'ı çağrılıyor
    public OgleYemegi() {
        super("Öğle Yemeği");
    }

    @Override
    public double kaloriPayi() {
        return 0.35;
    }

    @Override
    public int onerilenBesinSayisi() {
        return 3;
    }

    @Override
    public String toString() {
        return "[Öğle] " + super.toString();
    }
}
