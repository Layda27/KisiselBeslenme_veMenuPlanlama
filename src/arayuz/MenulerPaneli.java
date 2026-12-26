package arayuz;

import model.HazirMenu;
import veri.MenuDeposu;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.function.Consumer;
import java.util.function.Predicate;

/** Menü kartlarını öğün sekmeleriyle listeler. Misafir ana sayfası, Menüler ve Favorilerim aynı paneli kullanır. */
public class MenulerPaneli extends JPanel {

    private final MenuDeposu menuler;
    private final Predicate<HazirMenu> favoriMi;
    private final Consumer<HazirMenu> favoriyeBasildi;
    private final Consumer<HazirMenu> menumeEkle;
    private final String bosMesaji;
    private final int sutun;

    private final ArrayList<Dugme> sekmeler = new ArrayList<>();
    private final JPanel kartlar = Tema.dikey();
    private int seciliOgun = -1; // -1: hepsi

    public MenulerPaneli(MenuDeposu menuler, Predicate<HazirMenu> favoriMi, Consumer<HazirMenu> favoriyeBasildi,
                         Consumer<HazirMenu> menumeEkle, String bosMesaji, int sutun) {
        this.menuler = menuler;
        this.favoriMi = favoriMi;
        this.favoriyeBasildi = favoriyeBasildi;
        this.menumeEkle = menumeEkle;
        this.bosMesaji = bosMesaji;
        this.sutun = sutun;

        setLayout(new BorderLayout(0, 18));
        setOpaque(false);
        setAlignmentX(LEFT_ALIGNMENT);

        JPanel sekmeSatiri = Tema.yatay(8);
        sekmeEkle(sekmeSatiri, "Hepsi", -1);
        for (int i = 0; i < HazirMenu.OGUNLER.length; i++) sekmeEkle(sekmeSatiri, HazirMenu.OGUNLER[i], i);
        add(sekmeSatiri, BorderLayout.NORTH);
        add(kartlar, BorderLayout.CENTER);
        yenile();
    }

    private void sekmeEkle(JPanel satir, String yazi, int ogun) {
        Dugme d = new Dugme(yazi, Dugme.Tur.CERCEVE, () -> {
            seciliOgun = ogun;
            yenile();
        });
        sekmeler.add(d);
        satir.add(d);
    }

    public final void yenile() {
        for (int i = 0; i < sekmeler.size(); i++) sekmeler.get(i).setSecili(i - 1 == seciliOgun);
        kartlar.removeAll();
        for (int ogun = 0; ogun < HazirMenu.OGUNLER.length; ogun++) {
            if (seciliOgun != -1 && seciliOgun != ogun) continue;
            ArrayList<HazirMenu> liste = menuler.oguneGore(ogun);
            if (liste.isEmpty()) continue;
            kartlar.add(Tema.altBaslik(HazirMenu.OGUNLER[ogun]));
            kartlar.add(Tema.bosluk(10));
            kartlar.add(izgara(liste));
            kartlar.add(Tema.bosluk(26));
        }
        if (kartlar.getComponentCount() == 0) kartlar.add(Tema.metin(bosMesaji));
        revalidate();
        repaint();
    }

    private JPanel izgara(ArrayList<HazirMenu> liste) {
        JPanel izgara = new JPanel(new GridLayout(0, sutun, 16, 16));
        izgara.setOpaque(false);
        izgara.setAlignmentX(LEFT_ALIGNMENT);
        for (HazirMenu m : liste) {
            izgara.add(new MenuKarti(m, favoriMi.test(m), () -> {
                favoriyeBasildi.accept(m);
                yenile();
            }, () -> menumeEkle.accept(m)));
        }
        for (int i = liste.size(); i < sutun; i++) izgara.add(Box.createGlue()); // az kart olunca kartlar genişlemesin
        return izgara;
    }
}
