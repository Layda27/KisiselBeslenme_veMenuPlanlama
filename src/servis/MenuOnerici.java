package servis;

import istisna.GecersizDegerException;
import model.Besin;
import model.GunlukMenu;
import model.Ogun;
import veri.BesinDeposu;

import java.util.ArrayList;
import java.util.Random;

/**
 * Kullanıcının hedef kalorisine göre otomatik menü önerir.
 *
 * Basit mantık: Her öğün için uygun kategorilerden rastgele besin seçip
 * öğünün hedef kalorisine yaklaşana kadar ekler.
 * Aynı öğünde aynı besin iki kez önerilmez.
 */
public class MenuOnerici {

    private static final double EN_AZ_GRAM = 30;
    private static final double EN_COK_GRAM = 300;
    /** Yüksek kalorili hedeflere ulaşabilmek için önerilen sayının üstüne eklenebilecek besin. */
    private static final int EK_BESIN = 2;
    private static final int EN_COK_DENEME = 50;

    private BesinDeposu depo;
    private Random rastgele;

    public MenuOnerici(BesinDeposu depo) {
        this.depo = depo;
        this.rastgele = new Random();
    }

    public void menuOner(GunlukMenu menu, double gunlukKalori) {
        menu.temizle();
        for (Ogun ogun : menu.getOgunler()) {
            // KRİTER 13: hedefKalori() içinde her öğünün kendi kaloriPayi() çalışır
            ogunDoldur(ogun, ogun.hedefKalori(gunlukKalori), uygunKategoriler(ogun));
        }
    }

    /** Hangi öğüne hangi kategoriler uygun? */
    private String[] uygunKategoriler(Ogun ogun) {
        switch (ogun.getAd()) {
            case "Kahvaltı":  return new String[]{"Kahvaltılık", "Süt Ürünü", "Meyve"};
            case "Ara Öğün":  return new String[]{"Meyve", "Atıştırmalık", "Süt Ürünü"};
            default:          return new String[]{"Et", "Sebze", "Tahıl", "Baklagil"};
        }
    }

    /** Tekrar eden döngüyü tek bir metoda topladık (KRİTER 3 - Kod akışı). */
    private void ogunDoldur(Ogun ogun, double hedef, String[] kategoriler) {
        ArrayList<Besin> adaylar = new ArrayList<>();
        for (String k : kategoriler) {
            adaylar.addAll(depo.kategoriyeGore(k));
        }
        if (adaylar.isEmpty()) return;

        int deneme = 0;

        // KRİTER 13 - Polymorphism
        while (ogun.toplamKalori() < hedef * 0.95
                && ogun.getKalemler().size() < ogun.onerilenBesinSayisi() + EK_BESIN
                && deneme < EN_COK_DENEME) {
            Besin b = adaylar.get(rastgele.nextInt(adaylar.size()));
            deneme++;
            if (ogun.iceriyorMu(b)) continue;
            // Kalan kalori, eklenecek besinlere paylaştırılır; öğün tek besinden oluşmasın
            int kalanBesin = Math.max(1, ogun.onerilenBesinSayisi() - ogun.getKalemler().size());
            double kalan = (hedef - ogun.toplamKalori()) / kalanBesin;
            // Bu besinin payına düşen kalori için gereken gram, en az 30, en fazla 300 g
            double gram = Math.min(EN_COK_GRAM, Math.max(EN_AZ_GRAM, kalan / b.getKalori() * 100));
            gram = Math.round(gram / 10.0) * 10; // 10'un katına yuvarla

            // Hedefi %10'dan fazla aşacaksa bu besini atla, başkasını dene
            if (ogun.toplamKalori() + b.kaloriHesapla(gram) > hedef * 1.10) {
                continue;
            }
            try {
                ogun.besinEkle(b, gram);
            } catch (GecersizDegerException e) {
                System.err.println(e.getMessage());
            }
        }
    }
}
