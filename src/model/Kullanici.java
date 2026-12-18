package model;

import istisna.GecersizDegerException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * Uygulamayı kullanan kişinin profili ve kalori hesapları.
 * Sorumlu: 3. Kişi (Kullanıcı ve Hesaplamalar)
 *
 * KRİTER 7  - Encapsulation: Alanlar private. Setter'lar değeri kontrol eder,
 *             geçersizse GecersizDegerException fırlatır.
 * KRİTER 9  - Overloading: gunlukKaloriIhtiyaci() iki farklı şekilde çağrılabilir.
 * KRİTER 14 - Hata yakalama.
 */
public class Kullanici implements Kaydedilebilir {

    private String ad;
    private int yas;
    private double boy;          // cm
    private double kilo;         // kg
    private char cinsiyet;       // 'K' veya 'E'
    private double aktiviteKatsayisi; // 1.2 (hareketsiz) - 1.9 (çok aktif)
    private String hedef;        // "Kilo Ver", "Koru", "Kilo Al"

    public static final String[] HEDEFLER = {"Kilo Ver", "Koru", "Kilo Al"};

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

    // ---------------- HESAPLAMALAR ----------------

    /** Vücut kitle indeksi: kilo / (boy(m))^2 */
    public double bmiHesapla() {
        double boyMetre = boy / 100.0;
        return kilo / (boyMetre * boyMetre);
    }

    public String bmiDurumu() {
        double bmi = bmiHesapla();
        if (bmi < 18.5) return "Zayıf";
        if (bmi < 25) return "Normal";
        if (bmi < 30) return "Fazla kilolu";
        return "Obez";
    }

    /** Bazal metabolizma hızı (Mifflin-St Jeor formülü) */
    public double bmrHesapla() {
        double temel = 10 * kilo + 6.25 * boy - 5 * yas;
        return (cinsiyet == 'E') ? temel + 5 : temel - 161;
    }

    /** KRİTER 9 - Overloading: Kullanıcının kendi aktivite katsayısı ve hedefiyle. */
    public double gunlukKaloriIhtiyaci() {
        return gunlukKaloriIhtiyaci(aktiviteKatsayisi);
    }

    /** KRİTER 9 - Overloading: Farklı bir aktivite seviyesi denemek için. */
    public double gunlukKaloriIhtiyaci(double aktivite) {
        double tdee = bmrHesapla() * aktivite;
        switch (hedef) {
            case "Kilo Ver": return tdee - 500;
            case "Kilo Al":  return tdee + 300;
            default:         return tdee;
        }
    }

    // ---------------- DOSYA (KRİTER 5, 12) ----------------

    @Override
    public void dosyayaKaydet(String dosyaYolu) throws IOException {
        try (PrintWriter pw = new PrintWriter(Files.newBufferedWriter(Paths.get(dosyaYolu), StandardCharsets.UTF_8))) {
            pw.println(ad + ";" + yas + ";" + boy + ";" + kilo + ";" + cinsiyet + ";" + aktiviteKatsayisi + ";" + hedef);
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
            } catch (GecersizDegerException | RuntimeException e) {
                // KRİTER 14: Dosya bozuksa programı çökertmek yerine anlamlı bir hata veriyoruz
                throw new IOException("Profil dosyası bozuk: " + e.getMessage());
            }
        }
    }

    // ---------------- GETTER / SETTER (KRİTER 7) ----------------

    public String getAd() { return ad; }
    public void setAd(String ad) throws GecersizDegerException {
        if (ad == null || ad.trim().isEmpty()) throw new GecersizDegerException("Ad boş olamaz");
        this.ad = ad.trim();
    }

    public int getYas() { return yas; }
    public void setYas(int yas) throws GecersizDegerException {
        if (yas < 10 || yas > 100) throw new GecersizDegerException("Yaş 10-100 arasında olmalı");
        this.yas = yas;
    }

    public double getBoy() { return boy; }
    public void setBoy(double boy) throws GecersizDegerException {
        if (boy < 100 || boy > 250) throw new GecersizDegerException("Boy 100-250 cm arasında olmalı");
        this.boy = boy;
    }

    public double getKilo() { return kilo; }
    public void setKilo(double kilo) throws GecersizDegerException {
        if (kilo < 30 || kilo > 300) throw new GecersizDegerException("Kilo 30-300 kg arasında olmalı");
        this.kilo = kilo;
    }

    public char getCinsiyet() { return cinsiyet; }
    public void setCinsiyet(char cinsiyet) throws GecersizDegerException {
        if (cinsiyet != 'K' && cinsiyet != 'E') throw new GecersizDegerException("Cinsiyet K veya E olmalı");
        this.cinsiyet = cinsiyet;
    }

    public double getAktiviteKatsayisi() { return aktiviteKatsayisi; }
    public void setAktiviteKatsayisi(double a) throws GecersizDegerException {
        if (a < 1.2 || a > 1.9) throw new GecersizDegerException("Aktivite katsayısı 1.2-1.9 arasında olmalı");
        this.aktiviteKatsayisi = a;
    }

    public String getHedef() { return hedef; }
    public void setHedef(String hedef) throws GecersizDegerException {
        for (String h : HEDEFLER) {
            if (h.equals(hedef)) { this.hedef = hedef; return; }
        }
        throw new GecersizDegerException("Geçersiz hedef: " + hedef);
    }
}
