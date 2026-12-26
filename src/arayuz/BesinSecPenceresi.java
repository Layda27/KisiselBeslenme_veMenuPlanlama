package arayuz;

import model.Besin;
import veri.BesinDeposu;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.Locale;
import java.util.function.BiPredicate;

/** Öğüne besin eklemek için açılan, fotoğraflı ve aramalı liste. */
public class BesinSecPenceresi extends Pencere {

    private static final String TUM_KATEGORILER = "Tüm kategoriler";

    private final BesinDeposu besinler;
    private final String besinDosyasi;
    private final BiPredicate<Besin, Double> ekle; // eklendiyse true döner

    private final JTextField arama = Tema.alan(new JTextField());
    private final JComboBox<String> kategori = Tema.secim(new JComboBox<>());
    private final DefaultListModel<Besin> model = new DefaultListModel<>();
    private final JList<Besin> liste = new JList<>(model);
    private final JTextField gram = Tema.alan(new JTextField("100", 6));
    private final JLabel uyari = Tema.etiket(" ", Tema.yazi(13), Tema.HATA);

    public BesinSecPenceresi(Window sahip, String ogun, BesinDeposu besinler, String besinDosyasi,
                             BiPredicate<Besin, Double> ekle) {
        super(sahip, ogun + " için besin seç");
        this.besinler = besinler;
        this.besinDosyasi = besinDosyasi;
        this.ekle = ekle;

        kategori.addItem(TUM_KATEGORILER);
        for (String k : besinler.kategoriler()) kategori.addItem(k);
        kategori.addActionListener(e -> listele());
        arama.getDocument().addDocumentListener(new DocumentListener() { // yazdıkça süzülür
            @Override public void insertUpdate(DocumentEvent e) { listele(); }
            @Override public void removeUpdate(DocumentEvent e) { listele(); }
            @Override public void changedUpdate(DocumentEvent e) { listele(); }
        });
        GirisFiltresi.ondalikli(gram, "Gram", 4, uyari);
        gram.addActionListener(e -> ekle());

        liste.setCellRenderer(new BesinSatiri());
        liste.setFixedCellHeight(64);
        liste.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel ust = new JPanel(new GridLayout(1, 2, 12, 0));
        ust.setOpaque(false);
        ust.add(Tema.formAlani("Ara", arama));
        ust.add(Tema.formAlani("Kategori", kategori));

        JPanel gramSatiri = new JPanel(new BorderLayout(12, 0));
        gramSatiri.setOpaque(false);
        gramSatiri.setAlignmentX(LEFT_ALIGNMENT);
        gramSatiri.add(Tema.metin("Miktar (gram)"), BorderLayout.WEST);
        gramSatiri.add(gram, BorderLayout.CENTER);
        gramSatiri.add(new Dugme("Öğüne ekle", Dugme.Tur.DOLU, this::ekle), BorderLayout.EAST);
        JPanel alt = Tema.dikey(uyari, Tema.bosluk(6), gramSatiri, Tema.bosluk(12), Tema.iki(
                Tema.yatay(4,
                        new Dugme("Yeni besin", Dugme.Tur.CERCEVE, this::yeniBesin),
                        new Dugme("Fotoğrafını değiştir", Dugme.Tur.SADE, this::resimDegistir)),
                new Dugme("Bitti", Dugme.Tur.CERCEVE, this::dispose)));

        JScrollPane kaydirma = Tema.kaydir(liste);
        kaydirma.setBorder(BorderFactory.createLineBorder(Tema.CIZGI));
        JPanel icerik = new JPanel(new BorderLayout(0, 14));
        icerik.setOpaque(false);
        icerik.add(ust, BorderLayout.NORTH);
        icerik.add(kaydirma, BorderLayout.CENTER);
        icerik.add(alt, BorderLayout.SOUTH);
        icerikKoy(icerik);
        setSize(580, 700);
        listele();
    }

    private void listele() {
        Object secilen = kategori.getSelectedItem();
        model.clear();
        for (Besin b : besinler.ara(arama.getText().trim())) {
            if (TUM_KATEGORILER.equals(secilen) || b.getKategori().equals(secilen)) model.addElement(b);
        }
    }

    private void ekle() {
        Besin secili = liste.getSelectedValue();
        if (secili == null) {
            uyari.setText("Önce listeden bir besin seç.");
            return;
        }
        try {
            if (ekle.test(secili, GirisFiltresi.sayiOku(gram))) {
                uyari.setText(" ");
                baslikYaz(secili.getAd() + " eklendi");
            }
        } catch (NumberFormatException e) { // KRİTER 14
            uyari.setText("Miktar alanı boş bırakılamaz.");
        }
    }

    private void yeniBesin() {
        new YeniBesinPenceresi(this, besinler, besinDosyasi).ac();
        listele();
    }

    private void resimDegistir() {
        Besin secili = liste.getSelectedValue();
        if (secili == null) {
            uyari.setText("Önce fotoğrafı değişecek besini seç.");
            return;
        }
        if (resimSec(this, secili.getAd())) liste.repaint();
    }

    /** Dosya seçtirip besinin fotoğrafı yapar. */
    static boolean resimSec(Dialog sahip, String besinAdi) {
        // FileDialog, işletim sisteminin kendi dosya penceresini açar (Mac'te Finder görünümü)
        FileDialog secici = new FileDialog(sahip, "Fotoğraf seç", FileDialog.LOAD);
        secici.setFilenameFilter((klasor, ad) -> ad.toLowerCase(Locale.ROOT).matches(".*\\.(jpg|jpeg|png)"));
        secici.setVisible(true);
        if (secici.getFile() == null) return false;
        try {
            Resimler.kaydet(besinAdi, new File(secici.getDirectory(), secici.getFile()));
            return true;
        } catch (IOException e) {
            Tema.hataGoster(sahip, e.getMessage());
            return false;
        }
    }

    /** Listedeki tek satır. KRİTER 10 - Overriding: satırın nasıl çizileceğini kendimiz belirliyoruz. */
    private static class BesinSatiri implements ListCellRenderer<Besin> {
        private final JPanel satir = new JPanel(new BorderLayout(14, 0));
        private final ResimKutusu resim = new ResimKutusu("", "", 48, 48, 10);
        private final JLabel ad = Tema.metin("");
        private final JLabel bilgi = Tema.soluk("");

        BesinSatiri() {
            satir.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
            satir.add(resim, BorderLayout.WEST);
            JPanel yazi = new JPanel(new GridLayout(2, 1));
            yazi.setOpaque(false);
            yazi.add(ad);
            yazi.add(bilgi);
            satir.add(yazi, BorderLayout.CENTER);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Besin> l, Besin b, int sira, boolean secili, boolean odak) {
            resim.degistir(Resimler.dosyaAdi(b.getAd()), b.getAd());
            ad.setText(b.getAd());
            bilgi.setText(String.format("100 g: %.0f kcal, protein %.0f, karbonhidrat %.0f, yağ %.0f g",
                    b.getKalori(), b.getProtein(), b.getKarbonhidrat(), b.getYag()));
            satir.setBackground(secili ? Tema.ANA_ACIK : Tema.KART);
            return satir;
        }
    }
}
