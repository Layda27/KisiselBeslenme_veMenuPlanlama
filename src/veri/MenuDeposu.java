package veri;

import model.Besin;
import model.HazirMenu;
import model.Kaydedilebilir;
import model.MetinDosyasi;
import model.OgunKalemi;

import java.io.IOException;
import java.util.ArrayList;

/**
 * İsimli menülerin listesi. İki yerde kullanılır:
 * hazır sağlıklı menüler (veri/hazir_menuler.csv) ve kullanıcının favorileri.
 *
 * KRİTER 5, 12 - ArrayList, dosya ve Kaydedilebilir interface'i
 */
public class MenuDeposu implements Kaydedilebilir {

    private final BesinDeposu besinler;
    private final ArrayList<HazirMenu> menuler = new ArrayList<>();

    public MenuDeposu(BesinDeposu besinler) {
        this.besinler = besinler;
    }

    public boolean iceriyorMu(HazirMenu menu) {
        for (HazirMenu m : menuler) if (m.ayni(menu)) return true;
        return false;
    }

    /** @return eklendiyse true, aynı öğünde aynı isimde menü varsa false */
    public boolean ekle(HazirMenu menu) {
        if (iceriyorMu(menu)) return false;
        menuler.add(menu);
        return true;
    }

    public void sil(HazirMenu menu) {
        menuler.removeIf(m -> m.ayni(menu));
    }

    public ArrayList<HazirMenu> oguneGore(int ogun) {
        ArrayList<HazirMenu> sonuc = new ArrayList<>();
        for (HazirMenu m : menuler) if (m.getOgun() == ogun) sonuc.add(m);
        return sonuc;
    }

    public ArrayList<HazirMenu> tumMenuler() { return new ArrayList<>(menuler); }

    // Dosya biçimi: ad;ogun;aciklama;resim;besin=gram|besin=gram
    @Override
    public void dosyayaKaydet(String dosyaYolu) throws IOException {
        ArrayList<String> satirlar = new ArrayList<>();
        for (HazirMenu m : menuler) {
            ArrayList<String> kalemler = new ArrayList<>();
            for (OgunKalemi k : m.getKalemler()) kalemler.add(k.getBesin().getAd() + "=" + k.getGram());
            satirlar.add(m.getAd() + ";" + m.getOgun() + ";" + m.getAciklama() + ";" + m.getResim()
                    + ";" + String.join("|", kalemler));
        }
        MetinDosyasi.yaz(dosyaYolu, satirlar);
    }

    @Override
    public void dosyadanOku(String dosyaYolu) throws IOException {
        menuler.clear();
        MetinDosyasi.oku(dosyaYolu, satir -> {
            String[] p = satir.split(";");
            int ogun = Integer.parseInt(p[1]);
            if (ogun < 0 || ogun >= HazirMenu.OGUNLER.length) throw new IllegalArgumentException("öğün numarası hatalı");
            ekle(new HazirMenu(p[0], ogun, p[2], p[3], kalemleriOku(p[4])));
        });
    }

    /** "Elma=150|Ceviz=15" yazısını öğün kalemlerine çevirir. */
    private ArrayList<OgunKalemi> kalemleriOku(String metin) {
        ArrayList<OgunKalemi> kalemler = new ArrayList<>();
        for (String parca : metin.split("\\|")) {
            String[] k = parca.split("=");
            Besin b = besinler.bul(k[0]);
            if (b == null) throw new IllegalArgumentException("besin bulunamadı: " + k[0]);
            kalemler.add(new OgunKalemi(b, Double.parseDouble(k[1])));
        }
        return kalemler;
    }
}
