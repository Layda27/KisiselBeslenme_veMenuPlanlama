package model;

import istisna.GecersizDegerException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * Uygulamayı kullanan kişinin profili, kalori ve makro hesapları.
 *
 * KRİTER 7  - Encapsulation: Alanlar private. Setter'lar değeri kontrol eder,
 *             geçersizse GecersizDegerException fırlatır.
 * KRİTER 9  - Overloading: bmiHesapla() ve gunlukKaloriIhtiyaci() iki farklı şekilde çağrılabilir.
 * KRİTER 12 - Interface: Kaydedilebilir'i uygular (profil dosyaya yazılıp okunur).
 * KRİTER 14 - Hata yakalama.
 */
public class Kullanici implements Kaydedilebilir {

    public static final String[] HEDEFLER = {"Kilo Ver", "Koru", "Kilo Al"};

    /** Hesap ne çıkarsa çıksın önerilen kalori bunun altına inmez. */
    private static final double EN_AZ_KALORI = 1200;

    private String ad;
    private int yas;
    private double boy;               // cm
    private double kilo;              // kg
    private char cinsiyet;            // 'K' veya 'E'
    private double aktiviteKatsayisi; // 1.2 (hareketsiz) - 1.9 (çok aktif)
    private String hedef;             // HEDEFLER dizisindeki değerlerden biri
    private double hedefKilo = -1;    // isteğe bağlı; -1 = belirlenmedi

    // KRİTER 6 - Varsayılan constructor (dosyadan okurken kullanılır)
    public Kullanici() {
        this.ad = "Misafir";
        this.yas = 20;
        this.boy = 170;
        this.kilo = 65;
        this.cinsiyet = 'K';
        this.aktiviteKatsayisi = 1.375;
        this.hedef = "Koru";
    }

    // KRİTER 6 + 9 - Parametreli constructor (overloading)
    public Kullanici(String ad, int yas, double boy, double kilo, char cinsiyet,
                     double aktiviteKatsayisi, String hedef) throws GecersizDegerException {
        setAd(ad);
        setYas(yas);
        setBoy(boy);
        setKilo(kilo);
        setCinsiyet(cinsiyet);
        setAktiviteKatsayisi(aktiviteKatsayisi);
        setHedef(hedef);
    }

    // ---------------- BMI ----------------

    /** KRİTER 9 - Overloading: Kullanıcının kendi kilosuyla. */
    public double bmiHesapla() {
        return bmiFormulu(kilo);
    }

    /** KRİTER 9 - Overloading: "Şu kiloda olsam BMI'm kaç olurdu?" */
    public double bmiHesapla(double kiloDegeri) throws GecersizDegerException {
        kiloKontrol(kiloDegeri);
        return bmiFormulu(kiloDegeri);
    }

    /** Vücut kitle indeksi: kilo / (boy(m))^2 */
    private double bmiFormulu(double kiloDegeri) {
        double boyMetre = boy / 100.0;
        return kiloDegeri / (boyMetre * boyMetre);
    }

    public String bmiDurumu() {
        double bmi = bmiHesapla();
        if (bmi < 18.5) return "Zayıf";
        if (bmi < 25) return "Normal";
        if (bmi < 30) return "Fazla kilolu";
        return "Obez";
    }

    // ---------------- KALORİ ----------------

    /** Bazal metabolizma hızı (Mifflin-St Jeor formülü) */
    public double bazalMetabolizmaHizi() {
        return bazalMetabolizmaHizi(kilo);
    }

    private double bazalMetabolizmaHizi(double kiloDegeri) {
        double temel = 10 * kiloDegeri + 6.25 * boy - 5 * yas;
        return (cinsiyet == 'E') ? temel + 5 : temel - 161;
    }

    /** KRİTER 9 - Overloading: Kullanıcının kendi kilosuyla. Hedef (ver/koru/al) hesaba katılır. */
    public double gunlukKaloriIhtiyaci() {
        return hedefeGoreAyarla(bazalMetabolizmaHizi() * aktiviteKatsayisi);
    }

    /** KRİTER 9 - Overloading: Farklı bir kilo denemek için. */
    public double gunlukKaloriIhtiyaci(double kiloDegeri) throws GecersizDegerException {
        kiloKontrol(kiloDegeri);
        return hedefeGoreAyarla(bazalMetabolizmaHizi(kiloDegeri) * aktiviteKatsayisi);
    }

    private double hedefeGoreAyarla(double kalori) {
        // 18 yaş altında büyüme sürdüğü için kalori açığı uygulanmaz
        if (hedef.equals("Kilo Ver") && yas >= 18) kalori -= 500;
        if (hedef.equals("Kilo Al")) kalori += 300;
        return Math.max(EN_AZ_KALORI, kalori);
    }

    // ---------------- MAKROLAR ----------------

    /** Kalorinin protein, karbonhidrat ve yağ arasındaki payı (toplamı 1). */
    private double[] makroOranlari() {
        switch (hedef) {
            case "Kilo Ver": return new double[]{0.30, 0.40, 0.30};
            case "Kilo Al":  return new double[]{0.25, 0.50, 0.25};
            default:         return new double[]{0.20, 0.50, 0.30};
        }
    }

    /** Gram. 1 g protein = 4 kcal */
    public double gunlukProteinIhtiyaci() {
        return gunlukKaloriIhtiyaci() * makroOranlari()[0] / 4;
    }

    /** Gram. 1 g karbonhidrat = 4 kcal */
    public double gunlukKarbonhidratIhtiyaci() {
        return gunlukKaloriIhtiyaci() * makroOranlari()[1] / 4;
    }

    /** Gram. 1 g yağ = 9 kcal */
    public double gunlukYagIhtiyaci() {
        return gunlukKaloriIhtiyaci() * makroOranlari()[2] / 9;
    }

    // ---------------- HEDEF KİLO (isteğe bağlı) ----------------

    public boolean hedefKiloBelirlenmisMi() {
        return hedefKilo != -1;
    }

    public double hedefeKalanKilo() {
        if (!hedefKiloBelirlenmisMi()) return 0;
        return Math.abs(kilo - hedefKilo);
    }

    /** Haftada yarım kilo varsayımıyla tahmini süre. */
    public int tahminiHafta() {
        return (int) Math.ceil(hedefeKalanKilo() / 0.5);
    }

    // ---------------- DOSYA (KRİTER 5, 12) ----------------

    @Override
    public void dosyayaKaydet(String dosyaYolu) throws IOException {
        try (PrintWriter pw = new PrintWriter(Files.newBufferedWriter(Paths.get(dosyaYolu), StandardCharsets.UTF_8))) {
            pw.println(ad + ";" + yas + ";" + boy + ";" + kilo + ";" + cinsiyet + ";" + aktiviteKatsayisi + ";" + hedef + ";" + hedefKilo);
        }
    }

    @Override
    public void dosyadanOku(String dosyaYolu) throws IOException {
        try (BufferedReader br = Files.newBufferedReader(Paths.get(dosyaYolu), StandardCharsets.UTF_8)) {
            String satir = br.readLine();
            if (satir == null) return;
            String[] p = satir.split(";");
            try {
                setAd(p[0]);
                setYas(Integer.parseInt(p[1]));
                setBoy(Double.parseDouble(p[2]));
                setKilo(Double.parseDouble(p[3]));
                setCinsiyet(p[4].charAt(0));
                setAktiviteKatsayisi(Double.parseDouble(p[5]));
                setHedef(p[6]);
                hedefKilo = p.length > 7 ? Double.parseDouble(p[7]) : -1;
            } catch (GecersizDegerException | RuntimeException e) {
                // KRİTER 14: Dosya bozuksa programı çökertmek yerine anlamlı bir hata veriyoruz
                throw new IOException("Profil dosyası bozuk: " + e.getMessage());
            }
        }
    }

    // ---------------- GETTER / SETTER (KRİTER 7) ----------------

    /** Kilo sınırı üç yerde gerekiyor; kontrolü tek metotta topladık (KRİTER 3). */
    static void kiloKontrol(double deger) throws GecersizDegerException {
        // isFinite: "NaN" yazılırsa < ve > karşılaştırmaları onu yakalayamaz
        if (!Double.isFinite(deger) || deger < 30 || deger > 300) {
            throw new GecersizDegerException("Kilo 30-300 kg arasında olmalı");
        }
    }

    static void boyKontrol(double deger) throws GecersizDegerException {
        if (!Double.isFinite(deger) || deger < 100 || deger > 250) {
            throw new GecersizDegerException("Boy 100-250 cm arasında olmalı");
        }
    }

    public String getAd() { return ad; }
    public void setAd(String ad) throws GecersizDegerException {
        if (ad == null || ad.trim().isEmpty()) throw new GecersizDegerException("Ad boş olamaz");
        // \p{L}: her dilden harf (ç, ğ, ı, ö, ş, ü dahil); rakam ve ; gibi işaretler kabul edilmez
        if (!ad.trim().matches("[\\p{L}\\p{M} .'’-]+")) throw new GecersizDegerException("Ad sadece harflerden oluşmalı");
        this.ad = ad.trim();
    }

    public int getYas() { return yas; }
    public void setYas(int yas) throws GecersizDegerException {
        if (yas < 10 || yas > 100) throw new GecersizDegerException("Yaş 10-100 arasında olmalı");
        this.yas = yas;
    }

    public double getBoy() { return boy; }
    public void setBoy(double boy) throws GecersizDegerException {
        boyKontrol(boy);
        this.boy = boy;
    }

    public double getKilo() { return kilo; }
    public void setKilo(double kilo) throws GecersizDegerException {
        kiloKontrol(kilo);
        this.kilo = kilo;
    }

    public char getCinsiyet() { return cinsiyet; }
    public void setCinsiyet(char cinsiyet) throws GecersizDegerException {
        if (cinsiyet != 'K' && cinsiyet != 'E') throw new GecersizDegerException("Cinsiyet K veya E olmalı");
        this.cinsiyet = cinsiyet;
    }

    public double getAktiviteKatsayisi() { return aktiviteKatsayisi; }
    public void setAktiviteKatsayisi(double katsayi) throws GecersizDegerException {
        if (!Double.isFinite(katsayi) || katsayi < 1.2 || katsayi > 1.9) {
            throw new GecersizDegerException("Aktivite katsayısı 1.2-1.9 arasında olmalı");
        }
        this.aktiviteKatsayisi = katsayi;
    }

    public String getHedef() { return hedef; }
    public void setHedef(String hedef) throws GecersizDegerException {
        for (String h : HEDEFLER) {
            if (h.equals(hedef)) { this.hedef = hedef; return; }
        }
        throw new GecersizDegerException("Geçersiz hedef: " + hedef);
    }

    public double getHedefKilo() { return hedefKilo; }
    public void setHedefKilo(double hedefKilo) throws GecersizDegerException {
        kiloKontrol(hedefKilo);
        if (bmiFormulu(hedefKilo) < 18.5) {
            throw new GecersizDegerException(String.format(
                    "Bu boy için hedef kilo en az %.0f kg olmalı (sağlıklı BMI alt sınırı 18,5)", Math.ceil(18.5 * boy * boy / 10000)));
        }
        this.hedefKilo = hedefKilo;
    }

    public void hedefKiloyuKaldir() { hedefKilo = -1; }
}
