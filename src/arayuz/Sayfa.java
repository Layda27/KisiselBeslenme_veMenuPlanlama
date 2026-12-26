package arayuz;

import javax.swing.*;
import java.awt.*;

/**
 * Uygulamadaki sayfaların ortak atası: kaydırılabilir, kenar boşluklu panel.
 * KRİTER 11 - Abstract class: yenile() metodunu her sayfa kendine göre yazar.
 */
public abstract class Sayfa extends JPanel implements Scrollable {

    protected Sayfa() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Tema.ZEMIN);
        setBorder(BorderFactory.createEmptyBorder(28, 32, 32, 32));
    }

    /** Veriler değişince ya da sayfa açılınca çağrılır. */
    public abstract void yenile();

    /** Genişliği pencereye uysun, yalnızca aşağı doğru kaysın. */
    @Override public boolean getScrollableTracksViewportWidth() { return true; }
    @Override public boolean getScrollableTracksViewportHeight() { return false; }
    @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
    @Override public int getScrollableUnitIncrement(Rectangle r, int yon, int d) { return 18; }
    @Override public int getScrollableBlockIncrement(Rectangle r, int yon, int d) { return r.height - 40; }
}
