package arayuz;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

/** Köşeleri yuvarlatılmış fotoğraf. Resim yoksa besinin baş harfini gösterir. */
public class ResimKutusu extends JComponent {

    private final int genislik, yukseklik, kose;
    private String ad;      // dosya adı
    private String harf;
    private BufferedImage hazir; // son çizilen hali; her boyamada yeniden hazırlanmasın
    private String hazirAd;

    public ResimKutusu(String dosya, String yazi, int genislik, int yukseklik, int kose) {
        this.genislik = genislik;
        this.yukseklik = yukseklik;
        this.kose = kose;
        degistir(dosya, yazi);
        setPreferredSize(new Dimension(genislik, yukseklik));
        setMinimumSize(getPreferredSize());
        setAlignmentX(LEFT_ALIGNMENT);
    }

    static ResimKutusu besin(String besinAdi, int boyut) {
        return new ResimKutusu(Resimler.dosyaAdi(besinAdi), besinAdi, boyut, boyut, 10);
    }

    final void degistir(String dosya, String yazi) {
        ad = dosya;
        hazir = null;
        harf = yazi.isEmpty() ? "" : yazi.substring(0, 1);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.yumusak(g);
        int w = Math.max(getWidth(), 1), h = Math.max(getHeight(), 1);
        BufferedImage resim = Resimler.getir(ad, genislik, yukseklik);
        if (resim != null) {
            g2.drawImage(yuvarlat(resim, w, h), 0, 0, w, h, null);
        } else {
            g2.setColor(Tema.ANA_ACIK);
            g2.fillRoundRect(0, 0, w, h, kose, kose);
            g2.setColor(Tema.ANA);
            g2.setFont(Tema.baslikYazisi(Math.min(h / 2, 40)));
            FontMetrics m = g2.getFontMetrics();
            g2.drawString(harf, (w - m.stringWidth(harf)) / 2, (h - m.getHeight()) / 2 + m.getAscent());
        }
        g2.dispose();
    }

    /** Resmi kutuya kırparak sığdırır ve köşelerini yuvarlar. Retina ekran için iki kat büyük hazırlanır. */
    private BufferedImage yuvarlat(BufferedImage resim, int w, int h) {
        if (hazir != null && hazirAd.equals(ad) && hazir.getWidth() == w * 2 && hazir.getHeight() == h * 2) return hazir;
        BufferedImage yeni = new BufferedImage(w * 2, h * 2, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = Tema.yumusak(yeni.createGraphics());
        g.fillRoundRect(0, 0, w * 2, h * 2, kose * 2, kose * 2);
        g.setComposite(AlphaComposite.SrcIn); // yalnızca yuvarlak alanın içi boyansın
        // Kutu büyürse resim esnetilmez, taşan kenarları kırpılır
        double oran = Math.max(w * 2.0 / resim.getWidth(), h * 2.0 / resim.getHeight());
        int rw = (int) Math.ceil(resim.getWidth() * oran), rh = (int) Math.ceil(resim.getHeight() * oran);
        g.drawImage(resim, w - rw / 2, h - rh / 2, rw, rh, null);
        g.dispose();
        hazir = yeni;
        hazirAd = ad;
        return hazir;
    }
}
