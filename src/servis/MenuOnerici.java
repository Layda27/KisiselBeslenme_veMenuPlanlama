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
 * Sorumlu: 4. Kişi (Öğün ve Menü)
 *
 * Basit mantık: Her öğün için uygun kategorilerden rastgele besin seçip
 * öğünün hedef kalorisine yaklaşana kadar ekler.
 * TODO (4. Kişi): Algoritmayı geliştirin (protein dengesi, aynı besini tekrar etmeme vb.)
 */
public class MenuOnerici {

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
        while (ogun.toplamKalori() < hedef * 0.95 && ogun.getKalemler().size() < ogun.onerilenBesinSayisi() && deneme < 20) {
            Besin b = adaylar.get(rastgele.nextInt(adaylar.size()));
            deneme++;
            if (ogun.iceriyorMu(b)) continue;
            double kalan = hedef - ogun.toplamKalori();
            // Kalan kaloriyi doldurmak için gereken gram, en fazla 200 g
            double gram = Math.min(200, Math.max(30, kalan / b.getKalori() * 100));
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
