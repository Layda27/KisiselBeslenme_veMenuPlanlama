package arayuz;

import javax.swing.*;
import java.awt.*;

/** Uygulamanın kendi çizdiği buton. KRİTER 8 - Inheritance, KRİTER 10 - Overriding (paintComponent). */
public class Dugme extends JButton {

    enum Tur { DOLU, CERCEVE, SADE }

    private final Tur tur;
    private boolean secili;

    public Dugme(String yazi, Tur tur, Runnable is) {
        super(yazi);
        this.tur = tur;
        setFont(Tema.kalin(13));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(9, tur == Tur.SADE ? 8 : 16, 9, tur == Tur.SADE ? 8 : 16));
        setForeground(tur == Tur.DOLU ? Color.WHITE : Tema.ANA);
        addActionListener(e -> is.run());
    }

    /** Sekme gibi kullanılan butonlarda seçili olanı belirginleştirir. */
    public void setSecili(boolean secili) {
        this.secili = secili;
        setForeground(secili || tur == Tur.DOLU ? Color.WHITE : Tema.ANA);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.yumusak(g);
        boolean ustunde = getModel().isRollover() && isEnabled();
        int w = getWidth(), h = getHeight();
        if (tur == Tur.DOLU || secili) {
            g2.setColor(ustunde ? Tema.ANA.darker() : Tema.ANA);
            g2.fillRoundRect(0, 0, w, h, 10, 10);
        } else {
            if (ustunde) {
                g2.setColor(Tema.ANA_ACIK);
                g2.fillRoundRect(0, 0, w, h, 10, 10);
            }
            if (tur == Tur.CERCEVE) {
                g2.setColor(Tema.CIZGI);
                g2.drawRoundRect(0, 0, w - 1, h - 1, 10, 10);
            }
        }
        if (isFocusOwner()) { // klavyeyle gezenler nerede olduğunu görsün
            g2.setColor(tur == Tur.DOLU || secili ? Tema.ANA_ACIK : Tema.ANA);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(2, 2, w - 5, h - 5, 8, 8);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
