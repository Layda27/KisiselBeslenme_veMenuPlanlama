package veri;

import model.Besin;
import model.Kaydedilebilir;
import model.MetinDosyasi;

import java.io.IOException;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Locale;

/**
 * Bütün besinleri tutan depo.
 *
 * KRİTER 5  - Veriler ArrayList'te tutulur ve dosyaya kaydedilir.
 * KRİTER 12 - Kaydedilebilir interface'ini uygular.
 * KRİTER 14 - Hatalı satırlar MetinDosyasi içindeki try-catch ile atlanır.
 */
public class BesinDeposu implements Kaydedilebilir {

    private static final Locale TR = Locale.forLanguageTag("tr-TR"); // I -> ı, İ -> i doğru çevrilsin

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
        Collator tr = Collator.getInstance(TR);
        besinler.sort((a, b) -> tr.compare(a.getAd(), b.getAd()));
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
        String k = kelime.toLowerCase(TR);
        for (Besin b : besinler) {
            if (b.getAd().toLowerCase(TR).contains(k)) sonuc.add(b);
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
        ArrayList<String> satirlar = new ArrayList<>();
        satirlar.add("# ad;kategori;kalori;protein;karbonhidrat;yag  (100 g için)");
        for (Besin b : besinler) satirlar.add(b.csvSatiri());
        MetinDosyasi.yaz(dosyaYolu, satirlar);
    }

    @Override
    public void dosyadanOku(String dosyaYolu) throws IOException {
        besinler.clear();
        MetinDosyasi.oku(dosyaYolu, satir -> ekle(Besin.csvSatirindanOlustur(satir)));
        sirala();
    }
}
