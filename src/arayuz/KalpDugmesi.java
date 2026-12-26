package arayuz;

import java.awt.*;
import java.awt.geom.Path2D;
import javax.swing.*;

/** Favoriye ekleme düğmesi: boş kalp eklenmedi, dolu kalp eklendi. */
public class KalpDugmesi extends JButton {

    private boolean dolu;

    public KalpDugmesi(boolean dolu, Runnable is) {
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setPreferredSize(new Dimension(34, 34));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setDolu(dolu);
        addActionListener(e -> is.run());
    }

    public void setDolu(boolean dolu) {
        this.dolu = dolu;
        String yazi = dolu ? "Favorilerden çıkar" : "Favorilere ekle";
        setToolTipText(yazi);
        getAccessibleContext().setAccessibleName(yazi);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.yumusak(g);
        int b = Math.min(getWidth(), getHeight()) - 1;
        g2.translate((getWidth() - b) / 2.0, (getHeight() - b) / 2.0);
        g2.setColor(Color.WHITE);
        g2.fillOval(0, 0, b, b);
        g2.setColor(isFocusOwner() || getModel().isRollover() ? Tema.VURGU : Tema.CIZGI);
        g2.drawOval(0, 0, b, b);
        double s = b / 34.0;
        Path2D kalp = new Path2D.Double();
        kalp.moveTo(17 * s, 25 * s);
        kalp.curveTo(4 * s, 16 * s, 9 * s, 7 * s, 17 * s, 13 * s);
        kalp.curveTo(25 * s, 7 * s, 30 * s, 16 * s, 17 * s, 25 * s);
        g2.setColor(Tema.VURGU);
        g2.setStroke(new BasicStroke(1.6f));
        if (dolu) g2.fill(kalp);
        g2.draw(kalp);
        g2.dispose();
    }
}
