package model;

import java.io.IOException;

/**
 * Dosyaya kaydedilip dosyadan okunabilen sınıflar bu interface'i uygular
 * (BesinDeposu, GunlukMenu).
 * Sorumlu: 2. Kişi (Besin ve Dosya İşlemleri)
 *
 * KRİTER 12 - Interface
 * KRİTER 5  - Verilerin dosya sisteminde saklanması
 */
public interface Kaydedilebilir {

    void dosyayaKaydet(String dosyaYolu) throws IOException;

    void dosyadanOku(String dosyaYolu) throws IOException;
}
