package arayuz;

import javax.swing.*;
import java.awt.*;

/** Köşeleri yuvarlatılmış, ince çerçeveli beyaz kutu. */
public class Kart extends JPanel {

    public Kart(LayoutManager duzen, int icBosluk) {
        super(duzen);
        setOpaque(false);
        setBackground(Tema.KART);
        setAlignmentX(Component.LEFT_ALIGNMENT);
        setBorder(BorderFactory.createEmptyBorder(icBosluk, icBosluk, icBosluk, icBosluk));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.yumusak(g);
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
        g2.setColor(Tema.CIZGI);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
        g2.dispose();
        super.paintComponent(g);
    }
}
