package model;
import istisna.GecersizDegerException;

public class Kullanici {

    // Kullanıcı bilgileri
    private String ad;
    private int yas;
    private double kilo;
    private double boy;
    private String cinsiyet;
    private double aktiviteKatsayisi;
    private String hedef;

    // İsteğe bağlı hedef kilo
    private double hedefKilo = -1;


    // CONSTRUCTOR
    public Kullanici(String ad, int yas, double kilo, double boy,
                     String cinsiyet, double aktiviteKatsayisi, String hedef)
            throws GecersizDegerException {

        setAd(ad);
        setYas(yas);
        setKilo(kilo);
        setBoy(boy);
        setCinsiyet(cinsiyet);
        setAktiviteKatsayisi(aktiviteKatsayisi);
        setHedef(hedef);
    }


    // ENCAPSULATION - SETTER METOTLARI

    public void setAd(String ad) throws GecersizDegerException {

        if (ad == null || ad.trim().isEmpty()) {
            throw new GecersizDegerException(
                    "Ad alanı boş bırakılamaz."
            );
        }

        this.ad = ad.trim();
    }


    public void setYas(int yas) throws GecersizDegerException {

        if (yas < 10 || yas > 100) {
            throw new GecersizDegerException(
                    "Yaş 10 ile 100 arasında olmalıdır."
            );
        }

        this.yas = yas;
    }


    public void setKilo(double kilo) throws GecersizDegerException {

        if (!Double.isFinite(kilo) || kilo < 30 || kilo > 300) {
            throw new GecersizDegerException(
                    "Kilo 30 ile 300 arasında olmalıdır."
            );
        }

        this.kilo = kilo;
    }


    public void setBoy(double boy) throws GecersizDegerException {

        if (!Double.isFinite(boy) || boy < 100 || boy > 250) {
            throw new GecersizDegerException(
                    "Boy 100 ile 250 cm arasında olmalıdır."
            );
        }

        this.boy = boy;
    }


    public void setCinsiyet(String cinsiyet)
            throws GecersizDegerException {

        if (cinsiyet == null ||
                (!cinsiyet.equalsIgnoreCase("Erkek") &&
                        !cinsiyet.equalsIgnoreCase("Kadın"))) {

            throw new GecersizDegerException(
                    "Cinsiyet Erkek veya Kadın olmalıdır."
            );
        }

        this.cinsiyet = cinsiyet;
    }


    public void setAktiviteKatsayisi(double katsayi)
            throws GecersizDegerException {

        if (!Double.isFinite(katsayi) ||
                katsayi < 1.2 || katsayi > 1.9) {

            throw new GecersizDegerException(
                    "Aktivite katsayısı 1.2 ile 1.9 arasında olmalıdır."
            );
        }

        this.aktiviteKatsayisi = katsayi;
    }


    public void setHedef(String hedef) throws GecersizDegerException {

        if (hedef == null ||
                (!hedef.equalsIgnoreCase("Kilo Ver") &&
                        !hedef.equalsIgnoreCase("Kilo Al") &&
                        !hedef.equalsIgnoreCase("Koru"))) {

            throw new GecersizDegerException(
                    "Hedef Kilo Ver, Kilo Al veya Koru olmalıdır."
            );
        }

        this.hedef = hedef;
    }


    // İSTEĞE BAĞLI HEDEF KİLO

    public void setHedefKilo(double hedefKilo)
            throws GecersizDegerException {

        if (!Double.isFinite(hedefKilo) ||
                hedefKilo < 30 || hedefKilo > 300) {

            throw new GecersizDegerException(
                    "Hedef kilo 30 ile 300 arasında olmalıdır."
            );
        }

        this.hedefKilo = hedefKilo;
    }


    // OVERLOADING - BMI HESAPLAMA
    public double bmiHesapla() throws GecersizDegerException {
        return bmiHesapla(kilo);
    }




    public double bmiHesapla(double kiloDegeri)
            throws GecersizDegerException {

        if (!Double.isFinite(kiloDegeri) ||
                kiloDegeri < 30 || kiloDegeri > 300) {

            throw new GecersizDegerException(
                    "Hesaplama için kilo 30 ile 300 arasında olmalıdır."
            );
        }

        double boyMetre = boy / 100.0;

        return kiloDegeri / (boyMetre * boyMetre);
    }


    // BAZAL METABOLİZMA HIZI

    public double bazalMetabolizmaHizi() {

        return bazalMetabolizmaHizi(kilo);
    }


    private double bazalMetabolizmaHizi(double kiloDegeri) {

        double sonuc = 10 * kiloDegeri + 6.25 * boy - 5 * yas;

        if (cinsiyet.equalsIgnoreCase("Erkek")) {
            return sonuc + 5;
        } else {
            return sonuc - 161;
        }
    }


    // OVERLOADING - GÜNLÜK KALORİ İHTİYACI

    public double gunlukKaloriIhtiyaci() throws GecersizDegerException {
        return gunlukKaloriIhtiyaci(kilo);
    }



    public double gunlukKaloriIhtiyaci(double kiloDegeri)
            throws GecersizDegerException {

        if (!Double.isFinite(kiloDegeri) ||
                kiloDegeri < 30 || kiloDegeri > 300) {

            throw new GecersizDegerException(
                    "Hesaplama için kilo 30 ile 300 arasında olmalıdır."
            );
        }

        return bazalMetabolizmaHizi(kiloDegeri) * aktiviteKatsayisi;
    }


    // HEDEFE GÖRE KALORİ HESAPLAMA

    public double hedefKalori() throws GecersizDegerException {

        double kalori = gunlukKaloriIhtiyaci();

        if (hedef.equalsIgnoreCase("Kilo Ver")) {
            return kalori - 500;
        }

        else if (hedef.equalsIgnoreCase("Kilo Al")) {
            return kalori + 300;
        }

        return kalori;
    }


    // MAKRO BESİN ORANLARI

    private double[] makroOranlari() {

        if (hedef.equalsIgnoreCase("Kilo Ver")) {
            return new double[]{0.30, 0.40, 0.30};
        }

        else if (hedef.equalsIgnoreCase("Kilo Al")) {
            return new double[]{0.25, 0.50, 0.25};
        }

        return new double[]{0.20, 0.50, 0.30};
    }


    // GÜNLÜK PROTEİN İHTİYACI (GRAM)

    public double gunlukProteinIhtiyaci() throws GecersizDegerException {

        return hedefKalori() * makroOranlari()[0] / 4;
    }


    // GÜNLÜK KARBONHİDRAT İHTİYACI (GRAM)

    public double gunlukKarbonhidratIhtiyaci() throws GecersizDegerException {

        return hedefKalori() * makroOranlari()[1] / 4;
    }


    // GÜNLÜK YAĞ İHTİYACI (GRAM)

    public double gunlukYagIhtiyaci() throws GecersizDegerException {
        return hedefKalori() * makroOranlari()[2] / 9;
    }


    // HEDEF KİLO HESAPLAMALARI

    public double hedefeKalanKilo() {

        if (hedefKilo == -1) {
            return 0;
        }

        return Math.abs(kilo - hedefKilo);
    }


    public int tahminiHafta() {

        if (hedefKilo == -1) {
            return 0;
        }

        return (int) Math.ceil(hedefeKalanKilo() / 0.5);
    }


    public boolean hedefKiloBelirlenmisMi() {

        return hedefKilo != -1;
    }


    // GETTER METOTLARI

    public String getAd() {
        return ad;
    }


    public int getYas() {
        return yas;
    }


    public double getKilo() {
        return kilo;
    }


    public double getBoy() {
        return boy;
    }


    public String getCinsiyet() {
        return cinsiyet;
    }


    public double getAktiviteKatsayisi() {
        return aktiviteKatsayisi;
    }


    public String getHedef() {
        return hedef;
    }


    public double getHedefKilo() {
        return hedefKilo;
    }

}