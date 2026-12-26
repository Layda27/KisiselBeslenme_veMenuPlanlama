package model;

import java.io.IOException;
import java.util.ArrayList;

/**
 * Kullanıcının kendi alışveriş listesi (Alacaklarım).
 *
 * KRİTER 5  - ArrayList ve dosya
 * KRİTER 9  - Overloading: ekle(...) metodunun üç hali var
 * KRİTER 12 - Kaydedilebilir interface'ini uygular
 */
public class AlacakListesi implements Kaydedilebilir {

    private final ArrayList<Alacak> alacaklar = new ArrayList<>();

    /** KRİTER 9 - Overloading: Ürün listede varsa gramı artırır, yoksa yeni satır açar. */
    public void ekle(String ad, double gram) {
        for (Alacak a : alacaklar) {
            // Alınmış ürün yeniden gerekiyorsa yeni satır açılır
            if (!a.isAlindi() && a.getAd().equalsIgnoreCase(ad)) {
                a.gramEkle(gram);
                return;
            }
        }
        alacaklar.add(new Alacak(ad, gram, false));
    }

    /** KRİTER 9 - Overloading: Menüdeki tek bir besin. */
    public void ekle(OgunKalemi kalem) {
        ekle(kalem.getBesin().getAd(), kalem.getGram());
    }

    /** KRİTER 9 - Overloading: Günlük ya da haftalık menüden çıkarılan bütün liste. */
    public void ekle(AlisverisListesi liste) {
        for (OgunKalemi k : liste.getKalemler()) ekle(k);
    }

    public void sil(Alacak alacak) { alacaklar.remove(alacak); }
    public void alinanlariSil() { alacaklar.removeIf(Alacak::isAlindi); }
    public void temizle() { alacaklar.clear(); }

    public int kalanSayisi() {
        int sayi = 0;
        for (Alacak a : alacaklar) if (!a.isAlindi()) sayi++;
        return sayi;
    }

    public ArrayList<Alacak> getAlacaklar() { return new ArrayList<>(alacaklar); }

    // Dosya biçimi: ad;gram;alindi
    @Override
    public void dosyayaKaydet(String dosyaYolu) throws IOException {
        ArrayList<String> satirlar = new ArrayList<>();
        for (Alacak a : alacaklar) satirlar.add(a.getAd() + ";" + a.getGram() + ";" + a.isAlindi());
        MetinDosyasi.yaz(dosyaYolu, satirlar);
    }

    @Override
    public void dosyadanOku(String dosyaYolu) throws IOException {
        alacaklar.clear();
        MetinDosyasi.oku(dosyaYolu, satir -> {
            String[] p = satir.split(";");
            alacaklar.add(new Alacak(p[0], Double.parseDouble(p[1]), Boolean.parseBoolean(p[2])));
        });
    }
}
