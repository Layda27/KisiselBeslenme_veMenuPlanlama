package model;

/**
 * Bir besini temsil eder. Değerler 100 gram içindir.
 * Sorumlu: 2. Kişi (Besin ve Dosya İşlemleri)
 *
 * KRİTER 7 - Encapsulation: Bütün alanlar private, erişim getter/setter ile.
 * KRİTER 6 - Constructor + KRİTER 9 - Overloading: 3 farklı constructor var.
 */
public class Besin {

    private String ad;
    private String kategori;      // Örn: Kahvaltılık, Et, Sebze, Meyve, Tahıl, Süt Ürünü, Atıştırmalık
    private double kalori;        // kcal / 100 g
    private double protein;       // g / 100 g
    private double karbonhidrat;  // g / 100 g
    private double yag;           // g / 100 g

    // KRİTER 6 + 9: Tam constructor
    public Besin(String ad, String kategori, double kalori, double protein, double karbonhidrat, double yag) {
        this.ad = ad;
        this.kategori = kategori;
        this.kalori = kalori;
        this.protein = protein;
        this.karbonhidrat = karbonhidrat;
        this.yag = yag;
    }

    // KRİTER 9 - Constructor overloading: Sadece ad, kategori ve kalori bilinirse
    public Besin(String ad, String kategori, double kalori) {
        this(ad, kategori, kalori, 0, 0, 0);
    }

    // KRİTER 9 - Constructor overloading: Sadece ad ve kalori bilinirse
    public Besin(String ad, double kalori) {
        this(ad, "Diğer", kalori);
    }

    /** Verilen gram kadar besinin kalorisini hesaplar. */
    public double kaloriHesapla(double gram) {
        return kalori * gram / 100.0;
    }

    /** KRİTER 9 - Metot overloading: Parametresiz hali 1 porsiyon (100 g) kabul eder. */
    public double kaloriHesapla() {
        return kaloriHesapla(100);
    }

    public double proteinHesapla(double gram) {
        return protein * gram / 100.0;
    }

    /** Dosyaya yazmak için tek satırlık metin üretir: ad;kategori;kalori;protein;karbonhidrat;yag */
    public String csvSatiri() {
        return ad + ";" + kategori + ";" + kalori + ";" + protein + ";" + karbonhidrat + ";" + yag;
    }

    /** Dosyadaki bir satırdan Besin nesnesi oluşturur. Satır bozuksa hata fırlatır. */
    public static Besin csvSatirindanOlustur(String satir) {
        String[] p = satir.split(";");
        if (p.length != 6) {
            throw new IllegalArgumentException("Hatalı satır: " + satir);
        }
        return new Besin(p[0].trim(), p[1].trim(),
                Double.parseDouble(p[2]), Double.parseDouble(p[3]),
                Double.parseDouble(p[4]), Double.parseDouble(p[5]));
    }

    // KRİTER 10 - Overriding: Object sınıfının toString metodunu eziyoruz.
    @Override
    public String toString() {
        return ad + " (" + (int) kalori + " kcal/100g)";
    }

    // ----- Getter / Setter (KRİTER 7) -----
    public String getAd() { return ad; }
    public void setAd(String ad) { this.ad = ad; }

    public String getKategori() { return kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }

    public double getKalori() { return kalori; }
    public void setKalori(double kalori) {
        if (kalori < 0) throw new IllegalArgumentException("Kalori negatif olamaz");
        this.kalori = kalori;
    }

    public double getProtein() { return protein; }
    public void setProtein(double protein) { this.protein = protein; }

    public double getKarbonhidrat() { return karbonhidrat; }
    public void setKarbonhidrat(double karbonhidrat) { this.karbonhidrat = karbonhidrat; }

    public double getYag() { return yag; }
    public void setYag(double yag) { this.yag = yag; }
}
