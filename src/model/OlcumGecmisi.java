package model;


import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Haftalık kilo ve boy ölçümleri; profildeki grafik ve tablo buradan beslenir.
 *
 * KRİTER 5  - ArrayList ve dosya
 * KRİTER 12 - Kaydedilebilir interface'ini uygular
 */
public class OlcumGecmisi implements Kaydedilebilir {

    private final ArrayList<Olcum> olcumler = new ArrayList<>(); // her zaman eskiden yeniye sıralı

    /**
     * Haftada tek ölçüm tutulur: aynı haftaya ikinci kez girilirse eskisinin yerine geçer.
     * @return var olan ölçüm güncellendiyse true
     */
    public boolean ekle(Olcum yeni) {
        boolean guncellendi = olcumler.removeIf(o -> o.ayniHafta(yeni.getTarih()));
        olcumler.add(yeni);
        olcumler.sort((a, b) -> a.getTarih().compareTo(b.getTarih()));
        return guncellendi;
    }

    public void sil(int index) {
        if (index >= 0 && index < olcumler.size()) olcumler.remove(index);
    }

    public Olcum sonOlcum() {
        return olcumler.isEmpty() ? null : olcumler.get(olcumler.size() - 1);
    }

    /** İlk ölçümden bu yana kilo farkı (eksi: verildi, artı: alındı). */
    public double toplamDegisim() {
        if (olcumler.size() < 2) return 0;
        return sonOlcum().getKilo() - olcumler.get(0).getKilo();
    }

    public ArrayList<Olcum> getOlcumler() {
        return new ArrayList<>(olcumler);
    }

    // Dosya biçimi: 2026-12-26;65.0;170.0
    @Override
    public void dosyayaKaydet(String dosyaYolu) throws IOException {
        ArrayList<String> satirlar = new ArrayList<>();
        for (Olcum o : olcumler) satirlar.add(o.getTarih() + ";" + o.getKilo() + ";" + o.getBoy());
        MetinDosyasi.yaz(dosyaYolu, satirlar);
    }

    @Override
    public void dosyadanOku(String dosyaYolu) throws IOException {
        olcumler.clear();
        MetinDosyasi.oku(dosyaYolu, satir -> {
            String[] p = satir.split(";");
            ekle(new Olcum(LocalDate.parse(p[0]), Double.parseDouble(p[1]), Double.parseDouble(p[2])));
        });
    }
}
