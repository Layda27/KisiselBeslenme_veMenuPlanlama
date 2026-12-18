package istisna;

/**
 * Kendi yazdığımız hata (exception) sınıfı.
 * Sorumlu: 3. Kişi (Kullanıcı ve Hesaplamalar)
 *
 * KRİTER 14 - Hata Yakalama: Geçersiz bir değer girildiğinde (negatif kilo,
 * sıfır gram vb.) bu hatayı fırlatıyoruz, arayüzde try-catch ile yakalıyoruz.
 * KRİTER 8 - Inheritance: Java'nın Exception sınıfından türetildi.
 */
public class GecersizDegerException extends Exception {

    // KRİTER 6 - Constructor
    public GecersizDegerException(String mesaj) {
        super(mesaj);
    }
}
