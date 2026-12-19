package model;

import servis.MenuOnerici;
import veri.BesinDeposu;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;

/**
 * Bir haftalık (7 günlük) yemek planı. Her gün için ayrı bir GunlukMenu tutar,
 * haftayı otomatik doldurur, haftalık kalori/protein toplamını hesaplar ve
 * planı dosyaya kaydedip geri okuyabilir.
 * Sorumlu: 2. Kişi (Dokümantasyon ve Haftalık Plan)
 *
 * KRİTER 5  - ArrayList: 7 günlük menü ArrayList<GunlukMenu> içinde tutulur.
 * KRİTER 12 - Interface: Hesaplanabilir ve Kaydedilebilir uygulanır.
 */
public class HaftalikPlan implements Hesaplanabilir, Kaydedilebilir { // KRİTER 12 - Interface

    public static final String[] GUNLER = {
            "Pazartesi",
            "Salı",
            "Çarşamba",
            "Perşembe",
            "Cuma",
            "Cumartesi",
            "Pazar"
    };

    // KRİTER 7 - Encapsulation: Alanlar private, dışarıdan doğrudan değiştirilemez.
    private ArrayList<GunlukMenu> gunler; // KRİTER 5 - ArrayList
    private BesinDeposu depo;             // dosyadan okurken yeni günler oluşturmak için

    // KRİTER 6 - Constructor
    public HaftalikPlan(BesinDeposu depo) {
        if (depo == null) {
            throw new IllegalArgumentException("Besin deposu boş olamaz");
        }
        this.depo = depo;
        this.gunler = yeniHafta();
    }

    /**
     * 7 tane BİRBİRİNDEN BAĞIMSIZ GunlukMenu oluşturur. Hepsi aynı depoyu kullanır.
     * Constructor ve dosyadanOku aynı kodu kullansın diye tek metoda alındı
     * (KRİTER 3 - Kod akışı).
     */
    private ArrayList<GunlukMenu> yeniHafta() {
        ArrayList<GunlukMenu> liste = new ArrayList<>();
        for (int i = 0; i < GUNLER.length; i++) {
            liste.add(new GunlukMenu(depo)); // her gün için yeni nesne
        }
        return liste;
    }

    /**
     * İstenen günün menüsünü döndürür: 0 = Pazartesi ... 6 = Pazar.
     * KRİTER 7: Bütün liste yerine yalnızca tek bir gün dışarı verilir.
     */
    public GunlukMenu gunGetir(int index) {
        if (index < 0 || index >= gunler.size()) {
            throw new IndexOutOfBoundsException("Gün numarası 0 ile 6 arasında olmalı: " + index);
        }
        return gunler.get(index);
    }

    /**
     * Bütün haftayı 4. kişinin MenuOnerici sınıfıyla doldurur.
     * menuOner() her günü zaten kendisi temizlediği için burada ayrıca
     * temizlemeye gerek yok; tekrar çağrılınca eski öğünler birikmez.
     */
    public void otomatikDoldur(MenuOnerici onerici, double gunlukKalori) {
        // KRİTER 14 - Hata yakalama: Geçersiz değerde plan bozulmadan önce durulur.
        if (onerici == null) {
            throw new IllegalArgumentException("Menü önerici boş olamaz");
        }
        if (!Double.isFinite(gunlukKalori) || gunlukKalori <= 0) {
            throw new IllegalArgumentException("Günlük kalori pozitif bir sayı olmalı: " + gunlukKalori);
        }
        for (GunlukMenu gun : gunler) {
            onerici.menuOner(gun, gunlukKalori); // var olan algoritma yeniden kullanılıyor
        }
    }

    // KRİTER 10 - Overriding + KRİTER 12: Hesaplanabilir interface'inin metodu
    @Override
    public double toplamKalori() {
        double toplam = 0;
        for (GunlukMenu gun : gunler) {
            toplam += gun.toplamKalori(); // her gün kendi toplamını hesaplıyor
        }
        return toplam;
    }

    // KRİTER 10 - Overriding + KRİTER 12: Hesaplanabilir interface'inin metodu
    @Override
    public double toplamProtein() {
        double toplam = 0;
        for (GunlukMenu gun : gunler) {
            toplam += gun.toplamProtein();
        }
        return toplam;
    }

    /** Haftalık toplam kalori / 7. Boş günler de ortalamaya dahildir. */
    public double gunlukOrtalamaKalori() {
        return toplamKalori() / gunler.size();
    }

    // ---------------- DOSYA İŞLEMLERİ ----------------

    /**
     * Bir günün dosya yolunu üretir: klasor/hafta_0.txt ... klasor/hafta_6.txt
     * Paths.get() işletim sistemine uygun ayırıcıyı (/ veya \) kendisi kullanır.
     */
    private String gunDosyasi(String klasor, int index) {
        return Paths.get(klasor, "hafta_" + index + ".txt").toString();
    }

    /**
     * Haftalık planı kaydeder. DİKKAT: dosyaYolu bir KLASÖRDÜR, tek bir dosya değil.
     * Örnek: "veri" verilirse veri/hafta_0.txt ... veri/hafta_6.txt yazılır.
     * Klasör yoksa oluşturulur. Her gün GunlukMenu.dosyayaKaydet ile yazılır.
     */
    // KRİTER 10 - Overriding + KRİTER 12: Kaydedilebilir interface'inin metodu
    @Override
    public void dosyayaKaydet(String dosyaYolu) throws IOException { // KRİTER 5 - Dosya sistemi
        Files.createDirectories(Paths.get(dosyaYolu));
        for (int i = 0; i < gunler.size(); i++) {
            gunler.get(i).dosyayaKaydet(gunDosyasi(dosyaYolu, i));
        }
    }

    /**
     * Haftalık planı dosyaYolu klasöründeki hafta_0.txt ... hafta_6.txt dosyalarından okur.
     * Önce 7 YENİ günlük menüye okunur; yedisi de başarıyla okunursa plan değiştirilir.
     * Bir dosya eksik veya okunamazsa IOException fırlatılır ve mevcut plan bozulmaz.
     * Not: Okumadan sonra günleri gunGetir(...) ile yeniden alın; eski GunlukMenu
     * referansları artık plana ait değildir.
     */
    // KRİTER 10 - Overriding + KRİTER 12: Kaydedilebilir interface'inin metodu
    @Override
    public void dosyadanOku(String dosyaYolu) throws IOException { // KRİTER 14 - throws ile bildirim
        ArrayList<GunlukMenu> okunanGunler = yeniHafta();
        for (int i = 0; i < okunanGunler.size(); i++) {
            okunanGunler.get(i).dosyadanOku(gunDosyasi(dosyaYolu, i));
        }
        gunler = okunanGunler; // buraya ancak 7 dosyanın hepsi okunduysa gelinir
    }
}
