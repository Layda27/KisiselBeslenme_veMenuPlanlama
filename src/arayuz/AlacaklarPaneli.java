package arayuz;

import model.Alacak;
import model.AlacakListesi;
import model.AlisverisListesi;
import model.Besin;
import veri.BesinDeposu;
import veri.Oturum;

import javax.swing.*;
import java.awt.*;

/** Kullanıcının alışveriş listesi. */
public class AlacaklarPaneli extends Sayfa {

    private final UygulamaPaneli uygulama;
    private final Oturum oturum;
    private final JTextField urun = Tema.alan(new JTextField());
    private final JTextField gram = Tema.alan(new JTextField());
    private final JComboBox<String> besinKutusu = Tema.secim(new JComboBox<>());
    private final JLabel uyari = Tema.etiket(" ", Tema.yazi(13), Tema.HATA);
    private final JLabel ozet = Tema.soluk(" ");
    private final Kart liste = new Kart(new BorderLayout(), 10);
    private final BesinDeposu besinler;
    private boolean dolduruluyor;

    public AlacaklarPaneli(UygulamaPaneli uygulama, Oturum oturum, BesinDeposu besinler) {
        this.uygulama = uygulama;
        this.oturum = oturum;
        this.besinler = besinler;

        GirisFiltresi.besinAdi(urun, "Ürün", uyari);
        GirisFiltresi.tamSayi(gram, "Gram", 5, uyari);
        urun.addActionListener(e -> ekle());
        gram.addActionListener(e -> ekle());
        besinKutusu.addActionListener(e -> {
            if (!dolduruluyor && besinKutusu.getSelectedIndex() > 0) urun.setText((String) besinKutusu.getSelectedItem());
        });

        add(Tema.iki(Tema.baslik("Alacaklarım"),
                new Dugme("Haftalık menümden oluştur", Dugme.Tur.DOLU, this::menudenOlustur)));
        add(Tema.bosluk(4));
        add(ozet);
        add(Tema.bosluk(18));
        add(eklemeKarti());
        add(Tema.bosluk(16));
        add(liste);
        add(Tema.bosluk(12));
        add(Tema.yatay(6,
                new Dugme("Alınanları kaldır", Dugme.Tur.CERCEVE, () -> {
                    oturum.getAlacaklar().alinanlariSil();
                    degisti("Alınanlar listeden kaldırıldı");
                }),
                new Dugme("Listeyi boşalt", Dugme.Tur.SADE, this::bosalt)));
        add(Box.createVerticalGlue());
    }

    private Kart eklemeKarti() {
        JPanel alanlar = new JPanel(new GridLayout(1, 3, 12, 0));
        alanlar.setOpaque(false);
        alanlar.add(Tema.formAlani("Besinlerden seç", besinKutusu));
        alanlar.add(Tema.formAlani("Ürün (istediğini yazabilirsin)", urun));
        alanlar.add(Tema.formAlani("Gram (isteğe bağlı)", gram));
        JPanel dugme = new JPanel(new BorderLayout());
        dugme.setOpaque(false);
        dugme.add(new Dugme("Ekle", Dugme.Tur.DOLU, this::ekle), BorderLayout.SOUTH);
        Kart kart = new Kart(new BorderLayout(12, 8), 18);
        kart.add(alanlar, BorderLayout.CENTER);
        kart.add(dugme, BorderLayout.EAST);
        kart.add(uyari, BorderLayout.SOUTH);
        return kart;
    }

    @Override
    public void yenile() {
        dolduruluyor = true;
        besinKutusu.removeAllItems();
        besinKutusu.addItem("Seç...");
        for (Besin b : besinler.tumBesinler()) besinKutusu.addItem(b.getAd());
        dolduruluyor = false;

        AlacakListesi alacaklar = oturum.getAlacaklar();
        int kalan = alacaklar.kalanSayisi(), toplam = alacaklar.getAlacaklar().size();
        ozet.setText(toplam == 0 ? "Listen boş. Menünden oluşturabilir ya da aşağıdan ekleyebilirsin."
                : kalan == 0 ? "Hepsi tamam, alınacak bir şey kalmadı."
                : kalan + " ürün alınacak, " + (toplam - kalan) + " ürün alındı.");

        JPanel satirlar = Tema.dikey();
        for (Alacak a : alacaklar.getAlacaklar()) satirlar.add(satir(a));
        liste.removeAll();
        liste.add(satirlar);
        liste.setVisible(toplam > 0);
        revalidate();
        repaint();
    }

    private JPanel satir(Alacak a) {
        JCheckBox kutu = new JCheckBox();
        kutu.setIcon(new OnayIsareti());
        kutu.setOpaque(false);
        kutu.setSelected(a.isAlindi());
        kutu.getAccessibleContext().setAccessibleName(a.getAd() + " alındı");
        kutu.addActionListener(e -> {
            a.setAlindi(kutu.isSelected());
            degisti(a.getAd() + (a.isAlindi() ? " alındı" : " yeniden listede"));
        });
        JLabel ad = Tema.etiket(a.isAlindi() ? "<html><strike>" + a.getAd() + "</strike></html>" : a.getAd(),
                Tema.yazi(15), a.isAlindi() ? Tema.SOLUK : Tema.YAZI);

        JPanel sol = Tema.yatay(12, kutu, ResimKutusu.besin(a.getAd(), 40), ad);
        JPanel sag = Tema.yatay(12, Tema.etiket(a.miktarYazisi(), Tema.kalin(14), Tema.YAZI),
                new Dugme("Sil", Dugme.Tur.SADE, () -> {
                    oturum.getAlacaklar().sil(a);
                    degisti(a.getAd() + " listeden silindi");
                }));
        JPanel satir = Tema.iki(sol, sag);
        satir.setBorder(BorderFactory.createEmptyBorder(7, 10, 7, 10));
        satir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        return satir;
    }

    private void degisti(String mesaj) {
        yenile();
        uygulama.kaydet(mesaj);
    }

    private void ekle() {
        String ad = urun.getText().trim();
        if (ad.isEmpty()) {
            uyari.setText("Ürün adını yaz ya da besinlerden seç.");
            return;
        }
        double miktar = gram.getText().isEmpty() ? 0 : Double.parseDouble(gram.getText()); // filtre yalnızca rakama izin verir
        oturum.getAlacaklar().ekle(ad, miktar);
        urun.setText("");
        gram.setText("");
        uyari.setText(" ");
        degisti(ad + " listene eklendi");
    }

    private void menudenOlustur() {
        AlisverisListesi menuden = new AlisverisListesi();
        menuden.olustur(oturum.getPlan());
        if (menuden.getKalemler().isEmpty()) {
            Tema.hataGoster(this, "Haftalık menün boş. Önce menünü hazırla.");
            return;
        }
        if (!oturum.getAlacaklar().getAlacaklar().isEmpty()) {
            int secim = Pencere.secenekSor(this, "Listende zaten ürünler var",
                    "Menündeki besinleri var olan listenin üstüne ekleyebilir ya da listeyi baştan oluşturabilirsin.",
                    "Üstüne ekle", "Baştan oluştur");
            if (secim == -1) return;
            if (secim == 1) oturum.getAlacaklar().temizle();
        }
        oturum.getAlacaklar().ekle(menuden);
        degisti("Haftalık menündeki besinler listene eklendi");
    }

    private void bosalt() {
        if (oturum.getAlacaklar().getAlacaklar().isEmpty()) return;
        if (!Pencere.onayla(this, "Emin misin?", "Listedeki bütün ürünler silinecek.", "Listeyi boşalt")) return;
        oturum.getAlacaklar().temizle();
        degisti("Listen boşaltıldı");
    }

    /** İşaret kutusunu uygulamanın renkleriyle çizer. */
    private static class OnayIsareti implements Icon {
        @Override public int getIconWidth() { return 22; }
        @Override public int getIconHeight() { return 22; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = Tema.yumusak(g);
            g2.translate(x, y);
            boolean secili = ((JCheckBox) c).isSelected();
            g2.setColor(secili ? Tema.ANA : Tema.KART);
            g2.fillRoundRect(1, 1, 19, 19, 7, 7);
            g2.setColor(secili || c.isFocusOwner() ? Tema.ANA : new Color(0xB9BDB3));
            g2.drawRoundRect(1, 1, 19, 19, 7, 7);
            if (secili) {
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawPolyline(new int[]{6, 9, 15}, new int[]{11, 14, 7}, 3);
            }
            g2.dispose();
        }
    }
}
