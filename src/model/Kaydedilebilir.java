package model;

import java.io.IOException;

/**
 * Dosyaya kaydedilip dosyadan okunabilen sınıflar bu interface'i uygular:
 * Kullanici, OlcumGecmisi, HaftalikPlan, AlacakListesi, BesinDeposu, MenuDeposu ve HesapDeposu.
 *
 * KRİTER 12 - Interface
 * KRİTER 5  - Verilerin dosya sisteminde saklanması
 */
public interface Kaydedilebilir {

    void dosyayaKaydet(String dosyaYolu) throws IOException;

    void dosyadanOku(String dosyaYolu) throws IOException;
}
