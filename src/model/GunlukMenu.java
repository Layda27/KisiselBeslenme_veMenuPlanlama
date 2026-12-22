package model;

import istisna.GecersizDegerException;
import veri.BesinDeposu;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;

/**
 * Bir günün bütün öğünleri.
 * Sorumlu: 4. Kişi (Öğün ve Menü)
 *
 * KRİTER 13 - Polymorphism: ArrayList<Ogun> içinde Kahvalti, OgleYemegi, ...
 *             nesneleri var. Hepsine "Ogun" olarak davranıyoruz ama
 *             kaloriPayi() çağrıldığında her biri KENDİ metodunu çalıştırıyor.
 * KRİTER 5, 12 - ArrayList + Kaydedilebilir/Hesaplanabilir interface'leri.
 */
public class GunlukMenu implements Hesaplanabilir, Kaydedilebilir {

    private ArrayList<Ogun> ogunler;
    private BesinDeposu depo; // dosyadan okurken besin adlarını bulmak için

    public GunlukMenu(BesinDeposu depo) {
        this.depo = depo;
        this.ogunler = new ArrayList<>();
        // KRİTER 13: Değişken tipi Ogun, nesne tipi alt sınıf
        ogunler.add(new Kahvalti());
        ogunler.add(new OgleYemegi());
        ogunler.add(new AraOgun());
        ogunler.add(new AksamYemegi());
    }

    public Ogun ogunGetir(int index) {
        return ogunler.get(index);
    }

    public ArrayList<Ogun> getOgunler() {
        return ogunler;
    }

    @Override
    public double toplamKalori() {
        double toplam = 0;
        for (Ogun o : ogunler) {
            toplam += o.toplamKalori();
        }
        return toplam;
    }

    @Override
    public double toplamProtein() {
        double toplam = 0;
        for (Ogun o : ogunler) {
            toplam += o.toplamProtein();
        }
        return toplam;
    }

    /** KRİTER 13: Polimorfizmin gösterildiği metot. */
    public String ozet(double gunlukHedef) {
        StringBuilder sb = new StringBuilder();
        for (Ogun o : ogunler) {
            // o.kaloriPayi() -> nesne hangi alt sınıfsa onun metodu çalışır
            sb.append(String.format("%-14s %5.0f / %5.0f kcal%n",
                    o.getAd(), o.toplamKalori(), o.hedefKalori(gunlukHedef)));
        }
        sb.append(String.format("TOPLAM: %.0f / %.0f kcal, protein %.1f g",
                toplamKalori(), gunlukHedef, toplamProtein()));
        return sb.toString();
    }

    public void temizle() {
        for (Ogun o : ogunler) o.temizle();
    }

    // Dosya biçimi: ogunIndex;besinAdi;gram
    @Override
    public void dosyayaKaydet(String dosyaYolu) throws IOException {
        try (PrintWriter pw = new PrintWriter(Files.newBufferedWriter(Paths.get(dosyaYolu), StandardCharsets.UTF_8))) {
            for (int i = 0; i < ogunler.size(); i++) {
                for (OgunKalemi k : ogunler.get(i).getKalemler()) {
                    pw.println(i + ";" + k.getBesin().getAd() + ";" + k.getGram());
                }
            }
        }
    }

    @Override
    public void dosyadanOku(String dosyaYolu) throws IOException {
        temizle();
        try (BufferedReader br = Files.newBufferedReader(Paths.get(dosyaYolu), StandardCharsets.UTF_8)) {
            String satir;
            while ((satir = br.readLine()) != null) {
                if (satir.isBlank()) continue;
                try {
                    String[] p = satir.split(";");
                    int index = Integer.parseInt(p[0]);
                    Besin b = depo.bul(p[1]);
                    ogunler.get(index).besinEkle(b, Double.parseDouble(p[2]));
                } catch (GecersizDegerException | RuntimeException e) {
                    System.err.println("Menü satırı atlandı: " + satir + " (" + e.getMessage() + ")");
                }
            }
        }
    }


    public boolean hedefeUygunMu(double hedef) {
        double fark = Math.abs(toplamKalori() - hedef);
        return fark <= hedef * 0.10;
    }

}
