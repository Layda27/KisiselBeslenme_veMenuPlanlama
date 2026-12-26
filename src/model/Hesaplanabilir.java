package model;

import java.util.List;
import java.util.function.ToDoubleFunction;

/**
 * Kalorisi ve proteini hesaplanabilen her şey bu interface'i uygular:
 * OgunKalemi, Ogun, GunlukMenu, HaftalikPlan ve HazirMenu.
 *
 * KRİTER 12 - Interface
 */
public interface Hesaplanabilir {

    double toplamKalori();

    double toplamProtein();

    /**
     * Listedeki her nesnenin değerini toplar.
     * KRİTER 3  - Toplama döngüsü yalnızca burada yazılıdır; öğün, gün, hafta ve hazır menü bunu çağırır.
     * KRİTER 13 - Polymorphism: Liste hangi sınıfın nesnelerini tutarsa o sınıfın metodu çalışır.
     *
     * @param deger hangi değer toplanacak: Hesaplanabilir::toplamKalori ya da Hesaplanabilir::toplamProtein
     */
    static double topla(List<? extends Hesaplanabilir> liste, ToDoubleFunction<Hesaplanabilir> deger) {
        double toplam = 0;
        for (Hesaplanabilir h : liste) toplam += deger.applyAsDouble(h);
        return toplam;
    }
}
