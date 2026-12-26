package arayuz;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.Path2D;
import java.util.Arrays;
import java.util.List;

/**
 * Uygulamanın renkleri, yazı tipleri ve ortak görünümlü bileşenleri.
 * Görünüm tek yerden değişsin diye bütün ekranlar bunu kullanır (KRİTER 3 - Kod akışı).
 */
public final class Tema {

    static final Color ZEMIN = new Color(0xF6F5F0);
    static final Color KART = Color.WHITE;
    static final Color YAZI = new Color(0x1F2B26);
    static final Color SOLUK = new Color(0x66736D);
    static final Color CIZGI = new Color(0xDFDDD3);
    static final Color ANA = new Color(0x1E5B47);
    static final Color ANA_ACIK = new Color(0xE3EEE8);
    static final Color VURGU = new Color(0xB9502B);
    static final Color HATA = new Color(0xB3261E);

    private static final String YAZI_TIPI = bul("Avenir Next", "Helvetica Neue", "Segoe UI", "Noto Sans", "DejaVu Sans");
    private static final String BASLIK_TIPI = bul("Georgia", "Noto Serif", "DejaVu Serif");

    private Tema() { }

    private static String bul(String... adaylar) {
        List<String> yuklu = Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        for (String a : adaylar) if (yuklu.contains(a)) return a;
        return Font.SANS_SERIF;
    }

    static Font yazi(int boyut) { return new Font(YAZI_TIPI, Font.PLAIN, boyut); }
    static Font kalin(int boyut) { return new Font(YAZI_TIPI, Font.BOLD, boyut); }
    static Font baslikYazisi(int boyut) { return new Font(BASLIK_TIPI, Font.PLAIN, boyut); }

    static Graphics2D yumusak(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        return g2;
    }

    // ---------------- YAZILAR ----------------

    static JLabel etiket(String metin, Font font, Color renk) {
        JLabel l = new JLabel(metin);
        l.setFont(font);
        l.setForeground(renk);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    static JLabel baslik(String metin) { return etiket(metin, baslikYazisi(28), YAZI); }
    static JLabel altBaslik(String metin) { return etiket(metin, kalin(16), YAZI); }
    static JLabel metin(String metin) { return etiket(metin, yazi(14), YAZI); }
    static JLabel soluk(String metin) { return etiket(metin, yazi(13), SOLUK); }

    /** Verilen genişlikte alt satıra kayan yazı. */
    static JLabel paragraf(String metin, int genislik, Font font, Color renk) {
        return etiket("<html><div style='width:" + genislik + "px'>" + metin + "</div></html>", font, renk);
    }

    // ---------------- KUTULAR ----------------

    static <T extends JTextComponent> T alan(T alan) {
        alan.setFont(yazi(14));
        alan.setForeground(YAZI);
        alan.setBackground(KART);
        alan.setCaretColor(ANA);
        alan.setBorder(alanCercevesi(CIZGI));
        alan.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { alan.setBorder(alanCercevesi(ANA)); }
            @Override public void focusLost(FocusEvent e) { alan.setBorder(alanCercevesi(CIZGI)); }
        });
        return alan;
    }

    private static Border alanCercevesi(Color renk) {
        return BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(renk, 1), new EmptyBorder(8, 10, 8, 10));
    }

    static <T> JComboBox<T> secim(JComboBox<T> kutu) {
        kutu.setUI(new BasicComboBoxUI() {
            @Override protected JButton createArrowButton() {
                JButton ok = new JButton() {
                    @Override protected void paintComponent(Graphics g) {
                        Graphics2D g2 = yumusak(g);
                        g2.setColor(KART);
                        g2.fillRect(0, 0, getWidth(), getHeight());
                        g2.setColor(SOLUK);
                        g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        int x = getWidth() / 2, y = getHeight() / 2;
                        Path2D p = new Path2D.Double();
                        p.moveTo(x - 4, y - 2);
                        p.lineTo(x, y + 2);
                        p.lineTo(x + 4, y - 2);
                        g2.draw(p);
                        g2.dispose();
                    }
                };
                ok.setBorder(null);
                return ok;
            }
            @Override public void paintCurrentValueBackground(Graphics g, Rectangle r, boolean odak) {
                g.setColor(KART);
                g.fillRect(r.x, r.y, r.width, r.height);
            }
        });
        kutu.setFont(yazi(14));
        kutu.setForeground(YAZI);
        kutu.setBackground(KART);
        kutu.setBorder(BorderFactory.createLineBorder(CIZGI, 1));
        kutu.setMaximumRowCount(12);
        kutu.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> liste, Object deger, int sira, boolean secili, boolean odak) {
                super.getListCellRendererComponent(liste, deger, sira, secili, odak);
                setBorder(new EmptyBorder(7, 10, 7, 10));
                setBackground(secili && sira >= 0 ? ANA_ACIK : KART);
                setForeground(YAZI);
                return this;
            }
        });
        return kutu;
    }

    // ---------------- DÜZEN ----------------

    static JPanel dikey(Component... parcalar) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (Component c : parcalar) p.add(c);
        return p;
    }

    static JPanel yatay(int aralik, Component... parcalar) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, aralik, 0));
        p.setBorder(new EmptyBorder(0, -aralik, 0, 0)); // ilk parça sola tam yaslansın
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (Component c : parcalar) p.add(c);
        return p;
    }

    /** Solda ve sağda birer parça olan satır. */
    static JPanel iki(Component sol, Component sag) {
        JPanel p = new JPanel(new BorderLayout(16, 0));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (sol != null) p.add(sol, BorderLayout.CENTER);
        if (sag != null) p.add(sag, BorderLayout.EAST);
        return p;
    }

    static Component bosluk(int yukseklik) { return Box.createVerticalStrut(yukseklik); }

    /** Etiketi üstünde duran form alanı. */
    static JPanel formAlani(String etiket, JComponent alan) {
        JPanel p = new JPanel(new BorderLayout(0, 5));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel l = etiket(etiket, kalin(12), SOLUK);
        l.setLabelFor(alan);
        p.add(l, BorderLayout.NORTH);
        p.add(alan, BorderLayout.CENTER);
        return p;
    }

    static JScrollPane kaydir(Component icerik) {
        JScrollPane s = new JScrollPane(icerik, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        s.setBorder(BorderFactory.createEmptyBorder());
        s.setOpaque(false);
        s.getViewport().setOpaque(false);
        s.getVerticalScrollBar().setUnitIncrement(18);
        s.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        s.getVerticalScrollBar().setUI(new BasicScrollBarUI() {
            @Override protected JButton createDecreaseButton(int yon) { return bosButon(); }
            @Override protected JButton createIncreaseButton(int yon) { return bosButon(); }
            private JButton bosButon() {
                JButton b = new JButton();
                b.setPreferredSize(new Dimension(0, 0));
                return b;
            }
            @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) { }
            @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
                Graphics2D g2 = yumusak(g);
                g2.setColor(new Color(0xC4C6BD));
                g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 6, 6);
                g2.dispose();
            }
        });
        s.getVerticalScrollBar().setOpaque(false);
        return s;
    }

    static void hataGoster(Component sahip, String mesaj) {
        Pencere.uyari(sahip, mesaj);
    }
}
