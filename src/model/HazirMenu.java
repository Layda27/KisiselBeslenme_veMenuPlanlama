package model;

import java.util.ArrayList;

/**
 * Tek bir öğünlük, isimli menü. Hem ana sayfadaki sağlıklı öneriler
 * hem de kullanıcının favorileri bu sınıfla tutulur.
 *
 * KRİTER 5, 12 - ArrayList ve Hesaplanabilir interface'i
 */
public class HazirMenu implements Hesaplanabilir {

    /** GunlukMenu'deki öğün sırasıyla aynı. */
    public static final String[] OGUNLER = {"Kahvaltı", "Öğle Yemeği", "Ara Öğün", "Akşam Yemeği"};

    private final String ad;
    private final int ogun;        // OGUNLER dizisindeki sıra
    private final String aciklama;
    private final String resim;    // veri/resimler içindeki dosya adı (uzantısız)
    private final ArrayList<OgunKalemi> kalemler;

    public HazirMenu(String ad, int ogun, String aciklama, String resim, ArrayList<OgunKalemi> kalemler) {
        this.ad = ad;
        this.ogun = ogun;
        this.aciklama = aciklama;
        this.resim = resim;
        this.kalemler = new ArrayList<>(kalemler);
    }

    @Override
    public double toplamKalori() {
        return Hesaplanabilir.topla(kalemler, Hesaplanabilir::toplamKalori);
    }

    @Override
    public double toplamProtein() {
        return Hesaplanabilir.topla(kalemler, Hesaplanabilir::toplamProtein);
    }

    /** Aynı öğünde aynı isimli menü aynı menü sayılır. */
    public boolean ayni(HazirMenu diger) {
        return ogun == diger.ogun && ad.equalsIgnoreCase(diger.ad);
    }

    public String getAd() { return ad; }
    public int getOgun() { return ogun; }
    public String getOgunAdi() { return OGUNLER[ogun]; }
    public String getAciklama() { return aciklama; }
    public String getResim() { return resim; }
    public ArrayList<OgunKalemi> getKalemler() { return new ArrayList<>(kalemler); }
}
