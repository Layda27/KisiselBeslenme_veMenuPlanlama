package servis;

import istisna.GecersizDegerException;
import model.AlisverisListesi;
import model.HazirMenu;
import model.Kullanici;
import model.Olcum;
import model.Ogun;
import model.OgunKalemi;
import veri.BesinDeposu;
import veri.HesapDeposu;
import veri.MenuDeposu;
import veri.Oturum;

import java.io.IOException;
import java.time.LocalDate;

/**
 * Sunumda ve ilk denemede kullanılacak dolu bir hesap oluşturur (hayali kişi, uydurma veriler).
 * Tarihler bugüne göre hesaplanır; program hangi gün açılırsa açılsın geçmiş güncel görünür.
 */
public class OrnekProfil {

    private static final String EPOSTA = "elif.demir@example.com";
    private static final String SIFRE = "Nutri2026";

    /** Eskiden yeniye haftalık kilolar: düz bir iniş değil, arada duraklamalar ve küçük artışlar var. */
    private static final double[] KILOLAR = {
            74.6, 74.1, 73.4, 73.6, 72.9, 72.3, 72.4, 71.7, 71.2, 71.5, 70.8, 70.3, 69.9, 69.4};

    private final HesapDeposu hesaplar;
    private final BesinDeposu besinler;
    private final MenuDeposu hazirMenuler;

    public OrnekProfil(HesapDeposu hesaplar, BesinDeposu besinler, MenuDeposu hazirMenuler) {
        this.hesaplar = hesaplar;
        this.besinler = besinler;
        this.hazirMenuler = hazirMenuler;
    }

    /** Hesap daha önce oluşturulduysa dokunmaz; kullanıcının demo hesabında yaptığı değişiklikler kaybolmaz. */
    public void yoksaOlustur() throws IOException {
        if (hesaplar.varMi(EPOSTA)) return;
        try {
            double sonKilo = KILOLAR[KILOLAR.length - 1];
            Kullanici elif = new Kullanici("Elif Demir", 27, 167, sonKilo, 'K', 1.55, "Kilo Ver");
            elif.setHedefKilo(64);

            Oturum oturum = new Oturum(hesaplar.kullaniciKlasoru(EPOSTA), elif, besinler);
            olcumleriEkle(oturum);
            menuyuDoldur(oturum);
            oturum.kaydet();
            hesaplar.uyeOl(EPOSTA, SIFRE.toCharArray()); // en son: veriler yazılamazsa yarım hesap kalmasın
        } catch (GecersizDegerException e) {
            throw new IOException("Örnek profil oluşturulamadı: " + e.getMessage(), e);
        }
    }

    private void olcumleriEkle(Oturum oturum) throws GecersizDegerException {
        for (int i = 0; i < KILOLAR.length; i++) {
            LocalDate tarih = LocalDate.now().minusWeeks(KILOLAR.length - 1 - i);
            oturum.getOlcumler().ekle(new Olcum(tarih, KILOLAR[i], 167));
        }
    }

    /** Her güne farklı bir kahvaltı, öğle, ara öğün ve akşam menüsü koyar. */
    private void menuyuDoldur(Oturum oturum) throws GecersizDegerException {
        for (int gun = 0; gun < 7; gun++) {
            for (int ogun = 0; ogun < HazirMenu.OGUNLER.length; ogun++) {
                var secenekler = hazirMenuler.oguneGore(ogun);
                if (secenekler.isEmpty()) continue;
                HazirMenu menu = secenekler.get((gun + ogun) % secenekler.size());
                Ogun hedefOgun = oturum.getPlan().gunGetir(gun).ogunGetir(ogun);
                // Porsiyonlar, kişinin o öğündeki kalori hedefine göre büyütülür ya da küçültülür
                double oran = hedefOgun.hedefKalori(oturum.getKullanici().gunlukKaloriIhtiyaci()) / menu.toplamKalori();
                for (OgunKalemi k : menu.getKalemler()) {
                    hedefOgun.besinEkle(k.getBesin(), Math.max(5, Math.round(k.getGram() * oran / 5) * 5));
                }
                if (gun == 0) oturum.getFavoriler().ekle(menu); // pazartesinin menüleri favorilerde
            }
        }
        AlisverisListesi liste = new AlisverisListesi();
        liste.olustur(oturum.getPlan().gunGetir(0));
        oturum.getAlacaklar().ekle(liste);
        for (int i = 0; i < 3 && i < oturum.getAlacaklar().getAlacaklar().size(); i++) {
            oturum.getAlacaklar().getAlacaklar().get(i).setAlindi(true);
        }
    }
}
