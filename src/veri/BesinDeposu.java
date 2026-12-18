package veri;

import model.Besin;
import model.Kaydedilebilir;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Locale;

/**
 * Bütün besinleri tutan depo.
 * Sorumlu: 2. Kişi (Besin ve Dosya İşlemleri)
 *
 * KRİTER 5  - Veriler ArrayList'te tutulur ve dosyaya kaydedilir.
 * KRİTER 12 - Kaydedilebilir interface'ini uygular.
 * KRİTER 14 - Dosya okurken hatalı satırlar try-catch ile atlanır.
 */
public class BesinDeposu implements Kaydedilebilir {

    private ArrayList<Besin> besinler;

    public BesinDeposu() {
        besinler = new ArrayList<>();
    }

    /**
     * Besini depoya ekler.
     * @return eklendiyse true; besin boşsa ya da aynı isimde besin zaten varsa false
     */
    public boolean ekle(Besin besin) {
        if (besin == null || bul(besin.getAd()) != null) {
            return false;
        }
        besinler.add(besin);
        return true;
    }

    /** Besinleri Türkçe alfabeye göre sıralar (ç, ğ, ı, ö, ş, ü doğru yerde olsun diye Collator). */
    public void sirala() {
        Collator tr = Collator.getInstance(Locale.forLanguageTag("tr-TR"));
        besinler.sort((a, b) -> tr.compare(a.getAd(), b.getAd()));
    }

    public boolean sil(String ad) {
        Besin b = bul(ad);
        return b != null && besinler.remove(b);
    }

    /** Adı tam eşleşen besini döndürür, yoksa null. */
    public Besin bul(String ad) {
        for (Besin b : besinler) {
            if (b.getAd().equalsIgnoreCase(ad)) return b;
        }
        return null;
    }

    /** Adında aranan kelime geçen besinler. */
    public ArrayList<Besin> ara(String kelime) {
        ArrayList<Besin> sonuc = new ArrayList<>();
        String k = kelime.toLowerCase();
        for (Besin b : besinler) {
            if (b.getAd().toLowerCase().contains(k)) sonuc.add(b);
        }
        return sonuc;
    }

    public ArrayList<Besin> kategoriyeGore(String kategori) {
        ArrayList<Besin> sonuc = new ArrayList<>();
        for (Besin b : besinler) {
            if (b.getKategori().equalsIgnoreCase(kategori)) sonuc.add(b);
        }
        return sonuc;
    }

    /** Kalorisi [min, max] aralığında olan besinler (100 g için). */
    public ArrayList<Besin> kaloriAraliginda(double min, double max) {
        ArrayList<Besin> sonuc = new ArrayList<>();
        for (Besin b : besinler) {
            if (b.getKalori() >= min && b.getKalori() <= max) sonuc.add(b);
        }
        return sonuc;
    }

    public ArrayList<String> kategoriler() {
        ArrayList<String> liste = new ArrayList<>();
        for (Besin b : besinler) {
            if (!liste.contains(b.getKategori())) liste.add(b.getKategori());
        }
        return liste;
    }

    public ArrayList<Besin> tumBesinler() {
        return besinler;
    }

    public int boyut() {
        return besinler.size();
    }

    @Override
    public void dosyayaKaydet(String dosyaYolu) throws IOException {
        try (PrintWriter pw = new PrintWriter(Files.newBufferedWriter(Paths.get(dosyaYolu), StandardCharsets.UTF_8))) {
            pw.println("# ad;kategori;kalori;protein;karbonhidrat;yag  (100 g için)");
            for (Besin b : besinler) {
                pw.println(b.csvSatiri());
            }
        }
    }

    @Override
    public void dosyadanOku(String dosyaYolu) throws IOException {
        besinler.clear();
        try (BufferedReader br = Files.newBufferedReader(Paths.get(dosyaYolu), StandardCharsets.UTF_8)) {
            String satir;
            int satirNo = 0;
            while ((satir = br.readLine()) != null) {
                satirNo++;
                if (satir.isBlank() || satir.startsWith("#")) continue;
                try {
                    ekle(Besin.csvSatirindanOlustur(satir));
                } catch (IllegalArgumentException e) { // NumberFormatException da bunun alt sınıfı
                    System.err.println("Satır " + satirNo + " atlandı: " + e.getMessage());
                }
            }
        }
        sirala();
    }
}
