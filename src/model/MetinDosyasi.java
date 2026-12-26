package model;

import istisna.GecersizDegerException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

/**
 * Metin dosyalarını satır satır okuma ve yazma işi.
 * KRİTER 3 - Okuma döngüsü ve hata yakalama her sınıfta tekrar yazılmasın diye burada toplandı.
 */
public final class MetinDosyasi {

    /** Tek bir satırla ne yapılacağını, dosyayı okuyan sınıf belirler. */
    public interface SatirIsleyici {
        void isle(String satir) throws GecersizDegerException;
    }

    private MetinDosyasi() { }

    /**
     * Boş satırları ve # ile başlayan açıklamaları geçer.
     * KRİTER 14 - Hata yakalama: Bozuk satır programı durdurmaz, bildirilip atlanır.
     */
    public static void oku(String dosyaYolu, SatirIsleyici isleyici) throws IOException {
        for (String satir : Files.readAllLines(Paths.get(dosyaYolu), StandardCharsets.UTF_8)) {
            if (satir.isBlank() || satir.startsWith("#")) continue;
            try {
                isleyici.isle(satir);
            } catch (GecersizDegerException | RuntimeException e) {
                System.err.println(dosyaYolu + " satırı atlandı: " + satir + " (" + e.getMessage() + ")");
            }
        }
    }

    public static void yaz(String dosyaYolu, List<String> satirlar) throws IOException {
        Files.write(Paths.get(dosyaYolu), satirlar, StandardCharsets.UTF_8);
    }
}
