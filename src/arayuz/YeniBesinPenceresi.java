package arayuz;

import istisna.GecersizDegerException;
import model.Besin;
import veri.BesinDeposu;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;

/**
 * Listeye yeni besin eklemek için açılan küçük pencere.
 *
 * KRİTER 8  - Inheritance: Pencere'den (o da JDialog'dan) türetildi.
 * KRİTER 14 - Hata yakalama: boş alan, mantıksız değer ve dosya hataları.
 * KRİTER 15 - Arayüz tasarımı
 */
public class YeniBesinPenceresi extends Pencere {

    private final BesinDeposu depo;
    private final String besinDosyasi;

    private final JTextField adAlani = Tema.alan(new JTextField(15));
    private final JComboBox<String> kategoriKutusu = Tema.secim(new JComboBox<>());
    private final JTextField kaloriAlani = Tema.alan(new JTextField(5));
    private final JTextField proteinAlani = Tema.alan(new JTextField(5));
    private final JTextField karbonhidratAlani = Tema.alan(new JTextField(5));
    private final JTextField yagAlani = Tema.alan(new JTextField(5));
    private final JLabel uyariEtiketi = new JLabel(" ");

    public YeniBesinPenceresi(Window sahip, BesinDeposu depo, String besinDosyasi) {
        super(sahip, "Yeni besin ekle");
        this.depo = depo;
        this.besinDosyasi = besinDosyasi;
        for (String k : depo.kategoriler()) kategoriKutusu.addItem(k);

        JPanel form = new JPanel(new GridLayout(0, 2, 14, 14));
        form.setOpaque(false);
        form.setAlignmentX(LEFT_ALIGNMENT);
        form.add(Tema.formAlani("Besin adı", adAlani));
        form.add(Tema.formAlani("Kategori", kategoriKutusu));
        form.add(Tema.formAlani("Kalori (kcal)", kaloriAlani));
        form.add(Tema.formAlani("Protein (g)", proteinAlani));
        form.add(Tema.formAlani("Karbonhidrat (g)", karbonhidratAlani));
        form.add(Tema.formAlani("Yağ (g)", yagAlani));

        uyariEtiketi.setForeground(Tema.HATA);
        uyariEtiketi.setFont(Tema.yazi(13));
        GirisFiltresi.besinAdi(adAlani, "Ad", uyariEtiketi);
        GirisFiltresi.ondalikli(kaloriAlani, "Kalori", 3, uyariEtiketi);
        GirisFiltresi.ondalikli(proteinAlani, "Protein", 3, uyariEtiketi);
        GirisFiltresi.ondalikli(karbonhidratAlani, "Karbonhidrat", 3, uyariEtiketi);
        GirisFiltresi.ondalikli(yagAlani, "Yağ", 3, uyariEtiketi);

        uyariEtiketi.setAlignmentX(LEFT_ALIGNMENT);
        icerikKoy(Tema.dikey(Tema.soluk("Değerler 100 gram içindir."), Tema.bosluk(14), form, Tema.bosluk(10), uyariEtiketi));
        dugmeleriKoy(new Dugme("Vazgeç", Dugme.Tur.SADE, this::dispose), new Dugme("Kaydet", Dugme.Tur.DOLU, this::kaydet));
        pack();
        setSize(Math.max(getWidth(), 580), getHeight()); // uyarı yazısı sığsın
    }

    private void kaydet() {
        try {
            Besin yeni = besinOlustur();
            if (!depo.ekle(yeni)) {
                hataGoster("Bu isimde bir besin zaten var.");
                return;
            }
            depo.sirala();
            depo.dosyayaKaydet(besinDosyasi); // program kapanıp açılınca da listede kalsın
            if (Pencere.onayla(this, yeni.getAd() + " eklendi", "Listede güzel dursun diye bir fotoğraf da seçmek ister misin?", "Fotoğraf seç")) {
                BesinSecPenceresi.resimSec(this, yeni.getAd());
            }
            dispose();
        } catch (NumberFormatException e) {
            hataGoster("Besin değerleri boş bırakılamaz, sayı girin.");
        } catch (GecersizDegerException e) {
            hataGoster(e.getMessage());
        } catch (IOException e) {
            hataGoster("Besin listeye eklendi ama dosyaya yazılamadı: " + e.getMessage());
            dispose();
        }
    }

    /** Kutulardaki yazılardan Besin nesnesi oluşturur, mantıksız değerlerde hata fırlatır. */
    private Besin besinOlustur() throws GecersizDegerException {
        String ad = adAlani.getText().trim();
        if (ad.isEmpty()) throw new GecersizDegerException("Besin adı boş olamaz");

        double kalori = GirisFiltresi.sayiOku(kaloriAlani);
        double protein = GirisFiltresi.sayiOku(proteinAlani);
        double karbonhidrat = GirisFiltresi.sayiOku(karbonhidratAlani);
        double yag = GirisFiltresi.sayiOku(yagAlani);
        if (kalori > 900) {
            throw new GecersizDegerException("100 g besin en fazla 900 kcal olabilir"); // saf yağ: 100 g x 9 kcal
        }
        if (protein + karbonhidrat + yag > 100) {
            throw new GecersizDegerException("Protein, karbonhidrat ve yağın toplamı 100 gramı geçemez");
        }
        return new Besin(ad, (String) kategoriKutusu.getSelectedItem(), kalori, protein, karbonhidrat, yag);
    }

    private void hataGoster(String mesaj) {
        Tema.hataGoster(this, mesaj);
    }
}
