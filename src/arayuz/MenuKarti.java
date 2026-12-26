package arayuz;

import model.HazirMenu;
import model.OgunKalemi;

import javax.swing.*;
import java.awt.*;

/** Fotoğraflı menü kartı; ana sayfada, menüler sayfasında ve favorilerde kullanılır. */
public class MenuKarti extends Kart {

    private final HazirMenu menu;

    public MenuKarti(HazirMenu menu, boolean favori, Runnable favoriyeBasildi, Runnable menumeEkle) {
        super(new BorderLayout(), 1);
        this.menu = menu;

        ResimKutusu resim = new ResimKutusu(menu.getResim(), menu.getAd(), 280, 150, 14);
        resim.setLayout(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        resim.add(new KalpDugmesi(favori, favoriyeBasildi));

        JPanel bilgi = Tema.dikey(
                Tema.etiket(menu.getOgunAdi(), Tema.kalin(12), Tema.VURGU),
                Tema.bosluk(3),
                Tema.etiket(menu.getAd(), Tema.kalin(15), Tema.YAZI),
                Tema.bosluk(4),
                Tema.paragraf(menu.getAciklama(), 165, Tema.yazi(13), Tema.SOLUK),
                Tema.bosluk(8),
                Tema.etiket(String.format("%.0f kcal, %.0f g protein", menu.toplamKalori(), menu.toplamProtein()),
                        Tema.kalin(13), Tema.YAZI));
        bilgi.setBorder(BorderFactory.createEmptyBorder(12, 14, 8, 14));

        JPanel dugmeler = Tema.yatay(6,
                new Dugme("Menüme ekle", Dugme.Tur.CERCEVE, menumeEkle),
                new Dugme("İçindekiler", Dugme.Tur.SADE, this::icindekileriGoster));
        dugmeler.setBorder(BorderFactory.createEmptyBorder(0, 8, 14, 8));

        add(resim, BorderLayout.NORTH);
        add(bilgi, BorderLayout.CENTER);
        add(dugmeler, BorderLayout.SOUTH);
    }

    private void icindekileriGoster() {
        JPanel liste = Tema.dikey();
        for (OgunKalemi k : menu.getKalemler()) {
            liste.add(besinSatiri(k));
            liste.add(Tema.bosluk(8));
        }
        liste.add(Tema.bosluk(4));
        liste.add(Tema.etiket(String.format("Toplam %.0f kcal, %.0f g protein", menu.toplamKalori(), menu.toplamProtein()),
                Tema.kalin(14), Tema.YAZI));
        liste.setPreferredSize(new Dimension(380, liste.getPreferredSize().height));
        Pencere.icerikGoster(this, menu.getAd(), liste, "Kapat", false);
    }

    /** Küçük resim, besin adı ve miktarı. Haftalık menü de bu satırı kullanır. */
    static JPanel besinSatiri(OgunKalemi k) {
        JPanel yazi = Tema.dikey(
                Tema.etiket(k.getBesin().getAd(), Tema.yazi(14), Tema.YAZI),
                Tema.soluk(String.format("%.0f g, %.0f kcal", k.getGram(), k.toplamKalori())));
        JPanel satir = new JPanel(new BorderLayout(12, 0));
        satir.setOpaque(false);
        satir.setAlignmentX(LEFT_ALIGNMENT);
        satir.add(ResimKutusu.besin(k.getBesin().getAd(), 42), BorderLayout.WEST);
        satir.add(yazi, BorderLayout.CENTER);
        return satir;
    }
}
