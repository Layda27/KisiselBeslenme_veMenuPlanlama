package arayuz;

import model.Olcum;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Locale;
import java.util.function.ToDoubleFunction;

/**
 * Ölçümlerin çizgi grafiği. Hazır kütüphane kullanılmadı, Graphics2D ile çiziliyor.
 * KRİTER 10 - Overriding: paintComponent
 */
public class GrafikPaneli extends JComponent {

    private static final DateTimeFormatter GUN = DateTimeFormatter.ofPattern("d MMM", Locale.forLanguageTag("tr-TR"));
    private static final int SOL = 48, SAG = 56, UST = 20, ALT = 30;

    private ArrayList<Olcum> olcumler = new ArrayList<>();
    private ToDoubleFunction<Olcum> deger = Olcum::getKilo;
    private String birim = "kg";
    private double hedef = -1; // -1: hedef çizgisi yok
    private int uzerinde = -1;

    public GrafikPaneli() {
        setPreferredSize(new Dimension(500, 260));
        setAlignmentX(LEFT_ALIGNMENT);
        MouseAdapter fare = new MouseAdapter() {
            @Override public void mouseMoved(MouseEvent e) { noktaBul(e.getX()); }
            @Override public void mouseExited(MouseEvent e) { noktaBul(-1000); }
        };
        addMouseMotionListener(fare);
        addMouseListener(fare);
    }

    public void goster(ArrayList<Olcum> olcumler, ToDoubleFunction<Olcum> deger, String birim, double hedef) {
        this.olcumler = olcumler;
        this.deger = deger;
        this.birim = birim;
        this.hedef = hedef;
        this.uzerinde = -1;
        repaint();
    }

    private void noktaBul(int fareX) {
        int yakin = -1;
        for (int i = 0; i < olcumler.size(); i++) {
            double uzaklik = Math.abs(x(i) - fareX);
            if (uzaklik < 24 && (yakin == -1 || uzaklik < Math.abs(x(yakin) - fareX))) yakin = i;
        }
        if (yakin != uzerinde) {
            uzerinde = yakin;
            repaint();
        }
    }

    /** Noktalar tarihe göre yerleşir; atlanan hafta grafikte boşluk olarak görünür. */
    private double x(int i) {
        double genislik = getWidth() - SOL - SAG;
        long toplam = ChronoUnit.DAYS.between(olcumler.get(0).getTarih(), olcumler.get(olcumler.size() - 1).getTarih());
        if (toplam == 0) return SOL + genislik / 2;
        return SOL + genislik * ChronoUnit.DAYS.between(olcumler.get(0).getTarih(), olcumler.get(i).getTarih()) / toplam;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.yumusak(g);
        g2.setFont(Tema.yazi(12));
        if (olcumler.isEmpty()) {
            g2.setColor(Tema.SOLUK);
            g2.drawString("Henüz ölçüm yok. İlk ölçümünü eklediğinde grafik burada oluşur.", 8, getHeight() / 2);
            g2.dispose();
            return;
        }

        double enAz = Double.MAX_VALUE, enCok = -Double.MAX_VALUE;
        for (Olcum o : olcumler) {
            enAz = Math.min(enAz, deger.applyAsDouble(o));
            enCok = Math.max(enCok, deger.applyAsDouble(o));
        }
        if (hedef > 0) {
            enAz = Math.min(enAz, hedef);
            enCok = Math.max(enCok, hedef);
        }
        double adim = adim(Math.max(enCok - enAz, 2));
        double alt = Math.floor((enAz - adim * 0.2) / adim) * adim;
        double ust = Math.ceil((enCok + adim * 0.2) / adim) * adim;
        double yukseklik = getHeight() - UST - ALT;
        FontMetrics m = g2.getFontMetrics();

        for (double v = alt; v <= ust + adim / 100; v += adim) {
            int y = (int) y(v, alt, ust, yukseklik);
            g2.setColor(new Color(0xEBEAE3));
            g2.drawLine(SOL, y, getWidth() - SAG, y);
            g2.setColor(Tema.SOLUK);
            String yazi = String.format(adim < 1 ? "%.1f" : "%.0f", v);
            g2.drawString(yazi, SOL - 10 - m.stringWidth(yazi), y + 4);
        }

        if (hedef > 0) {
            int y = (int) y(hedef, alt, ust, yukseklik);
            g2.setColor(Tema.VURGU);
            g2.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 1, new float[]{5, 5}, 0));
            g2.drawLine(SOL, y, getWidth() - SAG, y);
            g2.drawString("hedef", getWidth() - SAG + 8, y + 4);
        }

        Path2D cizgi = new Path2D.Double();
        double sonEtiket = -1000;
        for (int i = 0; i < olcumler.size(); i++) {
            double px = x(i), py = y(deger.applyAsDouble(olcumler.get(i)), alt, ust, yukseklik);
            if (i == 0) cizgi.moveTo(px, py);
            else cizgi.lineTo(px, py);
            if (px - sonEtiket > 58) { // tarih yazıları üst üste binmesin
                String t = GUN.format(olcumler.get(i).getTarih());
                g2.setColor(Tema.SOLUK);
                g2.drawString(t, (int) px - m.stringWidth(t) / 2, getHeight() - 8);
                sonEtiket = px;
            }
        }
        g2.setColor(Tema.ANA);
        g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(cizgi);
        for (int i = 0; i < olcumler.size(); i++) {
            double px = x(i), py = y(deger.applyAsDouble(olcumler.get(i)), alt, ust, yukseklik);
            int r = i == uzerinde ? 6 : 4;
            g2.setColor(Color.WHITE);
            g2.fillOval((int) px - r - 1, (int) py - r - 1, 2 * r + 2, 2 * r + 2);
            g2.setColor(Tema.ANA);
            g2.fillOval((int) px - r, (int) py - r, 2 * r, 2 * r);
        }
        etiketCiz(g2, uzerinde == -1 ? olcumler.size() - 1 : uzerinde, alt, ust, yukseklik);
        g2.dispose();
    }

    /** Son ölçümün, fare bir noktanın üstündeyse o ölçümün değeri. */
    private void etiketCiz(Graphics2D g2, int i, double alt, double ust, double yukseklik) {
        Olcum o = olcumler.get(i);
        String yazi = (uzerinde == -1 ? "" : GUN.format(o.getTarih()) + ": ")
                + String.format("%.1f %s", deger.applyAsDouble(o), birim).trim();
        g2.setFont(Tema.kalin(13));
        int w = g2.getFontMetrics().stringWidth(yazi) + 16;
        int px = (int) Math.max(SOL, Math.min(x(i) - w / 2.0, getWidth() - w - 2));
        int py = (int) y(deger.applyAsDouble(o), alt, ust, yukseklik) - 36;
        if (py < 0) py += 48;
        g2.setColor(Tema.YAZI);
        g2.fillRoundRect(px, py, w, 24, 8, 8);
        g2.setColor(Color.WHITE);
        g2.drawString(yazi, px + 8, py + 17);
    }

    private double y(double v, double alt, double ust, double yukseklik) {
        return UST + yukseklik * (1 - (v - alt) / (ust - alt));
    }

    /** Eksendeki sayılar 1, 2, 5 gibi yuvarlak adımlarla ilerlesin. */
    private static double adim(double aralik) {
        double ham = aralik / 4, us = Math.pow(10, Math.floor(Math.log10(ham)));
        for (double k : new double[]{1, 2, 5}) if (ham <= k * us) return k * us;
        return 10 * us;
    }
}
