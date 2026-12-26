package arayuz;

import istisna.GecersizDegerException;
import model.Kullanici;
import model.Olcum;
import model.OlcumGecmisi;
import veri.Oturum;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;

/**
 * Profil: güncel değerler, haftalık ölçüm, grafik, geçmiş tablosu ve kişisel bilgiler.
 *
 * KRİTER 14 - Hata yakalama, KRİTER 15 - Arayüz tasarımı
 */
public class ProfilPaneli extends Sayfa {

    // STRICT: 31.02.2026 gibi olmayan günler kabul edilmesin
    private static final DateTimeFormatter TARIH = DateTimeFormatter.ofPattern("d.M.uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter TARIH_YAZI = DateTimeFormatter.ofPattern("dd.MM.uuuu");
    private static final String[] GRAFIKLER = {"Kilo", "Boy", "BMI"};

    private final UygulamaPaneli uygulama;
    private final Oturum oturum;

    private final JLabel baslik = Tema.baslik(" ");
    private final JPanel degerler = new JPanel(new GridLayout(1, 4, 14, 0));

    private final JTextField kilo = Tema.alan(new JTextField());
    private final JTextField boy = Tema.alan(new JTextField());
    private final JTextField tarih = Tema.alan(new JTextField());
    private final JLabel olcumUyarisi = Tema.etiket(" ", Tema.yazi(13), Tema.HATA);

    private final GrafikPaneli grafik = new GrafikPaneli();
    private final ArrayList<Dugme> grafikDugmeleri = new ArrayList<>();
    private int seciliGrafik;

    private final DefaultTableModel tabloModeli =
            new DefaultTableModel(new String[]{"Tarih", "Kilo", "Değişim", "Boy", "BMI"}, 0) {
                @Override public boolean isCellEditable(int satir, int sutun) { return false; }
            };
    private final JTable tablo = new JTable(tabloModeli);

    private final JTextField ad = Tema.alan(new JTextField());
    private final JTextField yas = Tema.alan(new JTextField());
    private final JTextField hedefKilo = Tema.alan(new JTextField());
    private final JComboBox<String> cinsiyet = Tema.secim(new JComboBox<>(HesapPaneli.CINSIYETLER));
    private final JComboBox<String> aktivite = Tema.secim(new JComboBox<>(HesapPaneli.AKTIVITELER));
    private final JComboBox<String> hedef = Tema.secim(new JComboBox<>(Kullanici.HEDEFLER));
    private final JLabel bilgiUyarisi = Tema.etiket(" ", Tema.yazi(13), Tema.HATA);

    public ProfilPaneli(UygulamaPaneli uygulama, Oturum oturum) {
        this.uygulama = uygulama;
        this.oturum = oturum;

        GirisFiltresi.ondalikli(kilo, "Kilo", 3, olcumUyarisi);
        GirisFiltresi.tamSayi(boy, "Boy", 3, olcumUyarisi);
        GirisFiltresi.tarih(tarih, olcumUyarisi);
        GirisFiltresi.isim(ad, "Ad", bilgiUyarisi);
        GirisFiltresi.tamSayi(yas, "Yaş", 3, bilgiUyarisi);
        GirisFiltresi.ondalikli(hedefKilo, "Hedef kilo", 3, bilgiUyarisi);

        degerler.setOpaque(false);
        degerler.setAlignmentX(LEFT_ALIGNMENT);

        add(baslik);
        add(Tema.bosluk(18));
        add(degerler);
        add(Tema.bosluk(16));
        add(ikiSutun(grafikKarti(), olcumKarti(), 2));
        add(Tema.bosluk(16));
        add(ikiSutun(gecmisKarti(), bilgiKarti(), 1));
        add(Tema.bosluk(16));
        add(Tema.soluk("Hesaplamalar Mifflin-St Jeor formülüne dayanır ve bilgi amaçlıdır; doktor ya da diyetisyen görüşünün yerini tutmaz."));
        add(Box.createVerticalGlue());
        bilgileriDoldur();
    }

    private JPanel ikiSutun(JComponent sol, JComponent sag, double solAgirlik) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        p.setAlignmentX(LEFT_ALIGNMENT);
        sol.setPreferredSize(new Dimension(10, sol.getPreferredSize().height)); // genişliği ağırlık belirlesin
        sag.setPreferredSize(new Dimension(10, sag.getPreferredSize().height));
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1;
        c.weightx = solAgirlik;
        p.add(sol, c);
        c.weightx = 1;
        c.insets = new Insets(0, 16, 0, 0);
        p.add(sag, c);
        return p;
    }

    // ---------------- KARTLAR ----------------

    private Kart grafikKarti() {
        JPanel sekmeler = Tema.yatay(6);
        for (int i = 0; i < GRAFIKLER.length; i++) {
            int sira = i;
            Dugme d = new Dugme(GRAFIKLER[i], Dugme.Tur.CERCEVE, () -> {
                seciliGrafik = sira;
                grafigiGuncelle();
            });
            grafikDugmeleri.add(d);
            sekmeler.add(d);
        }
        Kart kart = new Kart(new BorderLayout(0, 12), 18);
        kart.add(Tema.iki(Tema.altBaslik("Haftalık değişim"), sekmeler), BorderLayout.NORTH);
        kart.add(grafik, BorderLayout.CENTER);
        return kart;
    }

    private Kart olcumKarti() {
        kilo.addActionListener(e -> olcumEkle());
        Kart kart = new Kart(new BorderLayout(), 18);
        kart.add(Tema.dikey(
                Tema.altBaslik("Bu haftanın ölçümü"), Tema.bosluk(4),
                Tema.soluk("Haftada bir ölçüm tutulur."), Tema.bosluk(14),
                Tema.formAlani("Kilo (kg)", kilo), Tema.bosluk(10),
                Tema.formAlani("Boy (cm)", boy), Tema.bosluk(10),
                Tema.formAlani("Tarih (gün.ay.yıl)", tarih), Tema.bosluk(8),
                olcumUyarisi, Tema.bosluk(8),
                new Dugme("Ölçümü kaydet", Dugme.Tur.DOLU, this::olcumEkle)), BorderLayout.NORTH);
        return kart;
    }

    private Kart gecmisKarti() {
        tablo.setRowHeight(34);
        tablo.setFont(Tema.yazi(14));
        tablo.setForeground(Tema.YAZI);
        tablo.setShowVerticalLines(false);
        tablo.setGridColor(new Color(0xEBEAE3));
        tablo.setSelectionBackground(Tema.ANA_ACIK);
        tablo.setSelectionForeground(Tema.YAZI);
        tablo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablo.setFillsViewportHeight(true);
        tablo.getTableHeader().setReorderingAllowed(false);
        tablo.getTableHeader().setDefaultRenderer(hucre(Tema.kalin(12), Tema.SOLUK));
        for (int i = 0; i < tablo.getColumnCount(); i++) tablo.getColumnModel().getColumn(i).setCellRenderer(hucre(Tema.yazi(14), Tema.YAZI));

        tablo.getColumnModel().getColumn(0).setPreferredWidth(110);
        tablo.getTableHeader().setPreferredSize(new Dimension(0, 30));

        JScrollPane kaydirma = Tema.kaydir(tablo);
        kaydirma.addHierarchyListener(e -> kaydirma.setBorder(BorderFactory.createEmptyBorder())); // JTable kendi çerçevesini koymasın
        kaydirma.setPreferredSize(new Dimension(300, 250));
        Kart kart = new Kart(new BorderLayout(0, 12), 18);
        kart.add(Tema.iki(Tema.altBaslik("Ölçüm geçmişi"),
                new Dugme("Seçili ölçümü sil", Dugme.Tur.SADE, this::olcumSil)), BorderLayout.NORTH);
        kart.add(kaydirma, BorderLayout.CENTER);
        return kart;
    }

    private static DefaultTableCellRenderer hucre(Font font, Color renk) {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean secili, boolean odak, int satir, int sutun) {
                super.getTableCellRendererComponent(t, v, secili, false, satir, sutun);
                setFont(font);
                setForeground(renk);
                if (!secili) setBackground(Tema.KART);
                setHorizontalAlignment(sutun == 0 ? LEFT : RIGHT);
                setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
                return this;
            }
        };
    }

    private Kart bilgiKarti() {
        JPanel alanlar = new JPanel(new GridLayout(0, 2, 12, 12));
        alanlar.setOpaque(false);
        alanlar.setAlignmentX(LEFT_ALIGNMENT);
        alanlar.add(Tema.formAlani("Ad soyad", ad));
        alanlar.add(Tema.formAlani("Yaş", yas));
        alanlar.add(Tema.formAlani("Cinsiyet", cinsiyet));
        alanlar.add(Tema.formAlani("Günlük hareket", aktivite));
        alanlar.add(Tema.formAlani("Hedef", hedef));
        alanlar.add(Tema.formAlani("Hedef kilo (isteğe bağlı)", hedefKilo));
        Kart kart = new Kart(new BorderLayout(), 18);
        kart.add(Tema.dikey(Tema.altBaslik("Kişisel bilgiler"), Tema.bosluk(14), alanlar, Tema.bosluk(8), bilgiUyarisi,
                Tema.bosluk(8), new Dugme("Bilgileri kaydet", Dugme.Tur.DOLU, this::bilgileriKaydet)), BorderLayout.NORTH);
        return kart;
    }

    // ---------------- EKRANI YENİLEME ----------------

    private void bilgileriDoldur() {
        Kullanici k = oturum.getKullanici();
        ad.setText(k.getAd());
        yas.setText(String.valueOf(k.getYas()));
        cinsiyet.setSelectedIndex(k.getCinsiyet() == 'K' ? 0 : 1);
        for (int i = 0; i < HesapPaneli.AKTIVITE_DEGERLERI.length; i++) {
            if (HesapPaneli.AKTIVITE_DEGERLERI[i] == k.getAktiviteKatsayisi()) aktivite.setSelectedIndex(i);
        }
        hedef.setSelectedItem(k.getHedef());
        hedefKilo.setText(k.hedefKiloBelirlenmisMi() ? String.format("%.1f", k.getHedefKilo()) : "");
        boy.setText(String.format("%.0f", k.getBoy()));
        tarih.setText(TARIH_YAZI.format(LocalDate.now()));
    }

    @Override
    public void yenile() {
        Kullanici k = oturum.getKullanici();
        OlcumGecmisi gecmis = oturum.getOlcumler();
        baslik.setText("Merhaba, " + k.getAd());

        degerler.removeAll();
        double degisim = gecmis.toplamDegisim();
        degerEkle(String.format("%.1f kg", k.getKilo()), "Güncel kilo",
                gecmis.getOlcumler().size() < 2 ? "İlk ölçümün" : String.format("Başlangıçtan beri %+.1f kg", degisim));
        degerEkle(String.format("%.1f", k.bmiHesapla()), "BMI", k.bmiDurumu());
        degerEkle(String.format("%.0f kcal", k.gunlukKaloriIhtiyaci()), "Günlük kalori hedefi", "Hedef: " + k.getHedef().toLowerCase());
        degerEkle(String.format("%.0f / %.0f / %.0f g", k.gunlukProteinIhtiyaci(), k.gunlukKarbonhidratIhtiyaci(), k.gunlukYagIhtiyaci()),
                "Protein / karbonhidrat / yağ", k.hedefKiloBelirlenmisMi()
                        ? String.format("Hedefe %.1f kg, yaklaşık %d hafta", k.hedefeKalanKilo(), k.tahminiHafta()) : "Günlük dağılım");

        tabloyuGuncelle(gecmis.getOlcumler());
        grafigiGuncelle();
        revalidate();
        repaint();
    }

    private void degerEkle(String deger, String ad, String not) {
        Kart kart = new Kart(new BorderLayout(), 16);
        kart.add(Tema.dikey(Tema.soluk(ad), Tema.bosluk(6), Tema.etiket(deger, Tema.kalin(20), Tema.YAZI),
                Tema.bosluk(4), Tema.soluk(not)));
        degerler.add(kart);
    }

    /** En yeni ölçüm en üstte. */
    private void tabloyuGuncelle(ArrayList<Olcum> liste) {
        tabloModeli.setRowCount(0);
        for (int i = liste.size() - 1; i >= 0; i--) {
            Olcum o = liste.get(i);
            String fark = i == 0 ? "" : String.format("%+.1f", o.getKilo() - liste.get(i - 1).getKilo());
            tabloModeli.addRow(new Object[]{TARIH_YAZI.format(o.getTarih()), String.format("%.1f kg", o.getKilo()), fark,
                    String.format("%.0f cm", o.getBoy()), String.format("%.1f", o.bmi())});
        }
    }

    private void grafigiGuncelle() {
        for (int i = 0; i < grafikDugmeleri.size(); i++) grafikDugmeleri.get(i).setSecili(i == seciliGrafik);
        ArrayList<Olcum> liste = oturum.getOlcumler().getOlcumler();
        switch (seciliGrafik) {
            case 1:  grafik.goster(liste, Olcum::getBoy, "cm", -1); break;
            case 2:  grafik.goster(liste, Olcum::bmi, "", -1); break;
            default: grafik.goster(liste, Olcum::getKilo, "kg", oturum.getKullanici().getHedefKilo());
        }
    }

    // ---------------- KAYDETME ----------------

    private void olcumEkle() {
        try {
            Olcum yeni = new Olcum(LocalDate.parse(tarih.getText().trim(), TARIH), GirisFiltresi.sayiOku(kilo), GirisFiltresi.sayiOku(boy));
            boolean guncellendi = oturum.getOlcumler().ekle(yeni);
            guncelOlcumuProfileYaz();
            kilo.setText("");
            olcumUyarisi.setText(" ");
            yenile();
            uygulama.kaydet(guncellendi ? "O haftanın ölçümü güncellendi" : "Ölçüm eklendi, grafik güncellendi");
        } catch (DateTimeParseException e) {
            olcumUyarisi.setText("Tarihi gün.ay.yıl olarak yaz.");
        } catch (NumberFormatException e) {
            olcumUyarisi.setText("Kilo ve boy alanlarını doldur.");
        } catch (GecersizDegerException e) {
            olcumUyarisi.setText(e.getMessage());
        }
    }

    /** Kalori hesabı her zaman en son tarihli ölçümü kullanır. */
    private void guncelOlcumuProfileYaz() throws GecersizDegerException {
        Olcum son = oturum.getOlcumler().sonOlcum();
        oturum.getKullanici().setKilo(son.getKilo());
        oturum.getKullanici().setBoy(son.getBoy());
    }

    private void olcumSil() {
        int satir = tablo.getSelectedRow();
        OlcumGecmisi gecmis = oturum.getOlcumler();
        if (satir == -1) {
            Tema.hataGoster(this, "Önce tablodan silinecek ölçümü seç.");
            return;
        }
        if (gecmis.getOlcumler().size() == 1) {
            Tema.hataGoster(this, "Son kalan ölçüm silinemez; aynı haftaya yeni ölçüm girerek düzeltebilirsin.");
            return;
        }
        gecmis.sil(gecmis.getOlcumler().size() - 1 - satir); // tablo yeniden eskiye sıralı
        try {
            guncelOlcumuProfileYaz();
        } catch (GecersizDegerException e) {
            Tema.hataGoster(this, e.getMessage());
        }
        yenile();
        uygulama.kaydet("Ölçüm silindi");
    }

    private void bilgileriKaydet() {
        Kullanici k = oturum.getKullanici();
        try {
            // Önce bir kopyada denenir; bir alan hatalıysa profil yarım değişmez
            Kullanici yeni = new Kullanici(ad.getText(), Integer.parseInt(yas.getText()), k.getBoy(), k.getKilo(),
                    cinsiyet.getSelectedIndex() == 0 ? 'K' : 'E',
                    HesapPaneli.AKTIVITE_DEGERLERI[aktivite.getSelectedIndex()], (String) hedef.getSelectedItem());
            boolean hedefVar = !hedefKilo.getText().isEmpty();
            if (hedefVar) yeni.setHedefKilo(GirisFiltresi.sayiOku(hedefKilo));

            k.setAd(yeni.getAd());
            k.setYas(yeni.getYas());
            k.setCinsiyet(yeni.getCinsiyet());
            k.setAktiviteKatsayisi(yeni.getAktiviteKatsayisi());
            k.setHedef(yeni.getHedef());
            if (hedefVar) k.setHedefKilo(yeni.getHedefKilo());
            else k.hedefKiloyuKaldir();
            bilgiUyarisi.setText(" ");
            yenile();
            uygulama.kaydet("Bilgilerin kaydedildi");
        } catch (NumberFormatException e) {
            bilgiUyarisi.setText("Yaş alanını doldur, hedef kiloyu sayı olarak yaz.");
        } catch (GecersizDegerException e) {
            bilgiUyarisi.setText(e.getMessage());
        }
    }
}
