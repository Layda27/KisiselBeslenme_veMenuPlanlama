package arayuz;

import model.GunlukMenu;
import model.HaftalikPlan;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;

/**
 * Uygulamanın kendi tasarladığı açılır pencere: köşeleri yuvarlak, arkası karartılmış.
 * Soru, uyarı ve seçim pencerelerinin hepsi buradan açılır (KRİTER 3 - Kod akışı).
 *
 * KRİTER 8 - Inheritance: JDialog'dan türetildi; BesinSecPenceresi ve YeniBesinPenceresi de bundan türer.
 */
public class Pencere extends JDialog {

    private final JLabel baslikYazisi;
    private final JPanel govde = new JPanel(new BorderLayout(0, 18));
    private Point basilan; // pencere başlıktan sürüklenirken kullanılır

    public Pencere(Component sahip, String baslik) {
        super(sahip instanceof Window ? (Window) sahip : SwingUtilities.getWindowAncestor(sahip),
                baslik, ModalityType.APPLICATION_MODAL);
        setUndecorated(true);
        boolean saydam = getGraphicsConfiguration().getDevice()
                .isWindowTranslucencySupported(GraphicsDevice.WindowTranslucency.PERPIXEL_TRANSLUCENT);
        if (saydam) setBackground(new Color(0, 0, 0, 0)); // köşelerin dışı görünmesin

        baslikYazisi = Tema.etiket(baslik, Tema.baslikYazisi(22), Tema.YAZI);
        JPanel ust = Tema.iki(baslikYazisi, new KapatDugmesi(this::dispose));
        MouseAdapter surukle = new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) { basilan = e.getPoint(); }
            @Override public void mouseDragged(MouseEvent e) {
                setLocation(getX() + e.getX() - basilan.x, getY() + e.getY() - basilan.y);
            }
        };
        ust.addMouseListener(surukle);
        ust.addMouseMotionListener(surukle);

        govde.setOpaque(false);
        Kart kart = new Kart(new BorderLayout(0, 14), 24);
        kart.add(ust, BorderLayout.NORTH);
        kart.add(govde, BorderLayout.CENTER);
        setContentPane(kart);
        if (!saydam) kart.setOpaque(true);

        // Esc ile kapanır
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    protected void baslikYaz(String baslik) { baslikYazisi.setText(baslik); }

    protected void icerikKoy(JComponent icerik) { govde.add(icerik, BorderLayout.CENTER); }

    /** Sağ alta dizilen düğmeler; sonuncusu Enter ile de çalışır. */
    protected void dugmeleriKoy(Dugme... dugmeler) {
        JPanel satir = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        satir.setOpaque(false);
        for (Dugme d : dugmeler) satir.add(d);
        govde.add(satir, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(dugmeler[dugmeler.length - 1]);
    }

    /** Pencereyi ortalar, açıkken arkadaki ekranı karartır. */
    protected void ac() {
        if (getWidth() == 0) pack();
        setLocationRelativeTo(getOwner());
        JRootPane arka = getOwner() instanceof RootPaneContainer ? ((RootPaneContainer) getOwner()).getRootPane() : null;
        Component eskiCam = arka == null ? null : arka.getGlassPane();
        if (arka != null) {
            Karartma karartma = new Karartma(getOwner() instanceof Pencere ? 14 : 0);
            arka.setGlassPane(karartma);
            karartma.setVisible(true);
        }
        addWindowListener(new WindowAdapter() {
            @Override public void windowOpened(WindowEvent e) {
                // İlk düğme seçiliymiş gibi görünmesin; yazı kutusu varsa odak onda kalır
                if (getFocusOwner() instanceof JButton) getContentPane().requestFocusInWindow();
            }
        });
        getContentPane().setFocusable(true);
        try {
            setVisible(true); // pencere kapanana kadar burada bekler
        } finally {
            if (arka != null) {
                arka.getGlassPane().setVisible(false);
                arka.setGlassPane(eskiCam);
            }
        }
    }

    // ---------------- HAZIR PENCERELER ----------------

    static void uyari(Component sahip, String mesaj) {
        icerikGoster(sahip, "Bir dakika", mesajYazisi(mesaj), "Tamam", false);
    }

    /** @return onay düğmesine basıldıysa true */
    static boolean onayla(Component sahip, String baslik, String soru, String onayYazisi) {
        return icerikGoster(sahip, baslik, mesajYazisi(soru), onayYazisi, true);
    }

    static boolean icerikGoster(Component sahip, String baslik, JComponent icerik, String onayYazisi, boolean vazgecVar) {
        Pencere p = new Pencere(sahip, baslik);
        boolean[] onaylandi = {false};
        Dugme onay = new Dugme(onayYazisi, Dugme.Tur.DOLU, () -> {
            onaylandi[0] = true;
            p.dispose();
        });
        p.icerikKoy(icerik);
        if (vazgecVar) p.dugmeleriKoy(new Dugme("Vazgeç", Dugme.Tur.SADE, p::dispose), onay);
        else p.dugmeleriKoy(onay);
        p.ac();
        return onaylandi[0];
    }

    /** @return seçilen düğmenin sırası, pencere kapatıldıysa -1 */
    static int secenekSor(Component sahip, String baslik, String soru, String... secenekler) {
        Pencere p = new Pencere(sahip, baslik);
        int[] secilen = {-1};
        Dugme[] dugmeler = new Dugme[secenekler.length];
        for (int i = 0; i < secenekler.length; i++) {
            int sira = i;
            dugmeler[i] = new Dugme(secenekler[i], i == secenekler.length - 1 ? Dugme.Tur.DOLU : Dugme.Tur.CERCEVE, () -> {
                secilen[0] = sira;
                p.dispose();
            });
        }
        p.icerikKoy(mesajYazisi(soru));
        p.dugmeleriKoy(dugmeler);
        p.ac();
        return secilen[0];
    }

    /** Haftanın günlerini kartlar halinde gösterir. @return seçilen gün (0 = Pazartesi), seçilmediyse -1 */
    static int gunSec(Component sahip, String baslik, int ogun, HaftalikPlan plan) {
        Pencere p = new Pencere(sahip, baslik);
        int[] secilen = {-1};
        int bugun = LocalDate.now().getDayOfWeek().getValue() - 1;
        JPanel gunler = new JPanel(new GridLayout(0, 4, 10, 10));
        gunler.setOpaque(false);
        gunler.setAlignmentX(LEFT_ALIGNMENT);
        for (int i = 0; i < HaftalikPlan.GUNLER.length; i++) {
            int sira = i;
            GunlukMenu gun = plan.gunGetir(i);
            double kalori = gun.ogunGetir(ogun).toplamKalori();
            Dugme d = new Dugme("<html><center>" + HaftalikPlan.GUNLER[i] + "<br>" + (i == bugun ? "bugün, " : "")
                    + (kalori == 0 ? "boş" : String.format("%.0f kcal", kalori)) + "</center></html>",
                    Dugme.Tur.CERCEVE, () -> {
                secilen[0] = sira;
                p.dispose();
            });
            d.setPreferredSize(new Dimension(168, 62));
            gunler.add(d);
        }
        p.icerikKoy(Tema.dikey(Tema.soluk("Hangi güne ekleyelim? Kaloriler o günün aynı öğününde şu an ne olduğunu gösterir."), Tema.bosluk(14), gunler));
        p.ac();
        return secilen[0];
    }

    private static JLabel mesajYazisi(String mesaj) {
        return Tema.paragraf(mesaj, 300, Tema.yazi(15), Tema.YAZI);
    }

    // ---------------- YARDIMCI ÇİZİMLER ----------------

    private static class Karartma extends JComponent {
        private final int kose;

        Karartma(int kose) {
            this.kose = kose;
            addMouseListener(new MouseAdapter() { }); // arkadaki düğmelere basılmasın
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.yumusak(g);
            g2.setColor(new Color(20, 35, 28, 110));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), kose, kose);
            g2.dispose();
        }
    }

    private static class KapatDugmesi extends JButton {
        KapatDugmesi(Runnable is) {
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setFocusable(false); // Esc zaten kapatıyor
            setPreferredSize(new Dimension(30, 30));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            getAccessibleContext().setAccessibleName("Kapat");
            addActionListener(e -> is.run());
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.yumusak(g);
            if (getModel().isRollover()) {
                g2.setColor(Tema.ANA_ACIK);
                g2.fillOval(0, 0, 29, 29);
            }
            g2.setColor(Tema.SOLUK);
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(10, 10, 19, 19);
            g2.drawLine(19, 10, 10, 19);
            g2.dispose();
        }
    }
}
