package model;

/**
 * Akşam yemeği. Günlük kalorinin %30'u.
 * Sorumlu: 4. Kişi (Öğün ve Menü)
 *
 * KRİTER 8  - Inheritance: Ogun sınıfından türetildi (extends).
 * KRİTER 10 - Overriding: kaloriPayi() ve toString() eziliyor.
 */
public class AksamYemegi extends Ogun {

    // KRİTER 6 - Constructor: super(...) ile atanın constructor'ı çağrılıyor
    public AksamYemegi() {
        super("Akşam Yemeği");
    }

    @Override
    public double kaloriPayi() {
        return 0.30;
    }

    @Override
    public int onerilenBesinSayisi() {
        return 3;
    }
    @Override
    public String toString() {
        return "[Akşam] " + super.toString();
    }
}
