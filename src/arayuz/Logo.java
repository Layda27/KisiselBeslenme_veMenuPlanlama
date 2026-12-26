package arayuz;

import javax.swing.*;
import java.awt.*;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;

/**
 * NutriMy logosu. Harfler bilerek üst üste bindirilir; kesişen yerler koyu renkle boyanır,
 * i harfinin noktası yaprak olarak çizilir. Resim dosyası değil, tamamen kodla çizilir.
 */
public class Logo extends JComponent {

    private static final String YAZI = "nutr\u0131my"; // noktasız ı: noktanın yerine yaprak geliyor
    private static final int YAPRAK_SIRASI = 4;
    private static final int MY_BASI = 5;
    private static final double BINME = 0.10;      // harflerin birbirine binme payı (yazı boyutuna göre)
    private static final double EN_COK_BINME = 0.3; // dar harfler (ı, r, t) kaybolmasın: genişliğinin en çok bu kadarı örtülür

    private static final Color YESIL = new Color(0x2F8F63);
    private static final Color YESIL_KESISIM = new Color(0x134A35);
    private static final Color TURUNCU = new Color(0xE07A45);
    private static final Color TURUNCU_KESISIM = new Color(0x9C3F18);
    private static final Color YAPRAK = new Color(0x8CBF3F);

    private final Shape[] harfler = new Shape[YAZI.length()];
    private final Path2D yaprak;
    private final Rectangle2D sinir;

    public Logo(int boyut) {
        Font font = Tema.kalin(boyut);
        FontRenderContext frc = new FontRenderContext(null, true, true);
        double x = 0, oncekiGenislik = 0;
        Rectangle2D toplam = null;
        for (int i = 0; i < YAZI.length(); i++) {
            GlyphVector g = font.createGlyphVector(frc, YAZI.substring(i, i + 1));
            Rectangle2D r = g.getOutline().getBounds2D();
            if (i > 0) x -= Math.min(boyut * BINME, EN_COK_BINME * Math.min(oncekiGenislik, r.getWidth()));
            harfler[i] = AffineTransform.getTranslateInstance(x - r.getX(), 0).createTransformedShape(g.getOutline());
            toplam = toplam == null ? harfler[i].getBounds2D() : toplam.createUnion(harfler[i].getBounds2D());
            x += r.getWidth();
            oncekiGenislik = r.getWidth();
        }
        Rectangle2D i = harfler[YAPRAK_SIRASI].getBounds2D();
        yaprak = yaprakCiz(i.getCenterX() - boyut * 0.02, i.getY() - boyut * 0.05, boyut * 0.34);
        sinir = toplam.createUnion(yaprak.getBounds2D());
        setPreferredSize(new Dimension((int) Math.ceil(sinir.getWidth()) + 2, (int) Math.ceil(sinir.getHeight()) + 2));
        setMinimumSize(getPreferredSize());
        setMaximumSize(getPreferredSize());
        setAlignmentX(LEFT_ALIGNMENT);
        setToolTipText("NutriMy");
    }

    /** Sapı (x, y) noktasında olan, sağ yukarı bakan yaprak. */
    private static Path2D yaprakCiz(double x, double y, double b) {
        Path2D p = new Path2D.Double();
        p.moveTo(x, y);
        p.curveTo(x - b * 0.15, y - b * 0.75, x + b * 0.45, y - b * 0.95, x + b, y - b * 0.95);
        p.curveTo(x + b * 0.95, y - b * 0.30, x + b * 0.60, y + b * 0.10, x, y);
        return p;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.yumusak(g);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.translate(-sinir.getX() + 1, (getHeight() - sinir.getHeight()) / 2 - sinir.getY());
        ciz(g2);
        g2.dispose();
    }

    private void ciz(Graphics2D g2) {
        for (int i = 0; i < harfler.length; i++) {
            g2.setColor(i < MY_BASI ? YESIL : TURUNCU);
            g2.fill(harfler[i]);
        }
        for (int i = 1; i < harfler.length; i++) { // yan yana iki harfin kesişimi
            Area kesisim = new Area(harfler[i - 1]);
            kesisim.intersect(new Area(harfler[i]));
            g2.setColor(i < MY_BASI ? YESIL_KESISIM : TURUNCU_KESISIM);
            g2.fill(kesisim);
        }
        g2.setColor(YAPRAK);
        g2.fill(yaprak);
    }

    /** Pencere ve Dock simgesi: yeşil zeminde üst üste binen n ve m. */
    static BufferedImage simge(int boyut) {
        BufferedImage resim = new BufferedImage(boyut, boyut, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = Tema.yumusak(resim.createGraphics());
        int pay = boyut / 12, ic = boyut - 2 * pay;
        g.setColor(new Color(0xF3F7EE));
        g.fillRoundRect(pay, pay, ic, ic, ic / 2, ic / 2);
        Font font = Tema.kalin((int) (boyut * 0.52));
        Shape n = font.createGlyphVector(g.getFontRenderContext(), "n").getOutline();
        Shape m = font.createGlyphVector(g.getFontRenderContext(), "m").getOutline();
        double bin = boyut * 0.09, gen = n.getBounds2D().getWidth() + m.getBounds2D().getWidth() - bin;
        double x = (boyut - gen) / 2, y = boyut * 0.68;
        n = AffineTransform.getTranslateInstance(x - n.getBounds2D().getX(), y).createTransformedShape(n);
        m = AffineTransform.getTranslateInstance(x + n.getBounds2D().getWidth() - bin - m.getBounds2D().getX(), y).createTransformedShape(m);
        g.setColor(YESIL);
        g.fill(n);
        g.setColor(TURUNCU);
        g.fill(m);
        Area kesisim = new Area(n);
        kesisim.intersect(new Area(m));
        g.setColor(YESIL_KESISIM);
        g.fill(kesisim);
        g.setColor(YAPRAK);
        g.fill(yaprakCiz(boyut * 0.46, boyut * 0.34, boyut * 0.17));
        g.dispose();
        return resim;
    }
}
