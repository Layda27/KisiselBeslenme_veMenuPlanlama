package arayuz;

import veri.MenuDeposu;

import javax.swing.*;
import java.awt.*;

/** Üye olmadan da görülebilen ana sayfa: kapak, sağlıklı menüler ve öneriler. */
public class KarsilamaPaneli extends JPanel {

    public KarsilamaPaneli(AnaPencere pencere, MenuDeposu hazirMenuler) {
        super(new BorderLayout());
        setBackground(Tema.ZEMIN);

        JPanel ust = Tema.iki(Tema.yatay(0, new Logo(34)), Tema.yatay(8,
                new Dugme("Giriş yap", Dugme.Tur.SADE, () -> pencere.hesapEkraniniAc(false, "")),
                new Dugme("Üye ol", Dugme.Tur.DOLU, () -> pencere.hesapEkraniniAc(true, ""))));
        ust.setOpaque(true);
        ust.setBackground(Tema.KART);
        ust.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.CIZGI),
                BorderFactory.createEmptyBorder(12, 32, 12, 32)));

        Sayfa icerik = new Sayfa() {
            @Override public void yenile() { }
        };
        icerik.add(kapak(pencere));
        icerik.add(Tema.bosluk(36));
        icerik.add(Tema.etiket("Sağlıklı menü önerileri", Tema.baslikYazisi(24), Tema.YAZI));
        icerik.add(Tema.bosluk(4));
        icerik.add(Tema.soluk("Üye olmadan göz atabilirsin. Beğendiğini kendi haftana eklemek için hesap açman yeterli."));
        icerik.add(Tema.bosluk(18));
        icerik.add(new MenulerPaneli(hazirMenuler, m -> false,
                m -> pencere.hesapEkraniniAc(true, "Menüleri favorilerine eklemek için üye ol ya da giriş yap."),
                m -> pencere.hesapEkraniniAc(true, "Bu menüyü haftana eklemek için üye ol ya da giriş yap."),
                "Menü bulunamadı.", 4));
        icerik.add(Tema.bosluk(10));
        icerik.add(Tema.etiket("Günlük küçük alışkanlıklar", Tema.baslikYazisi(24), Tema.YAZI));
        icerik.add(Tema.bosluk(16));
        icerik.add(oneriler());
        icerik.add(Tema.bosluk(24));
        icerik.add(Tema.soluk("Bu uygulama bilgi amaçlıdır, doktor ya da diyetisyen görüşünün yerini tutmaz."));

        add(ust, BorderLayout.NORTH);
        add(Tema.kaydir(icerik), BorderLayout.CENTER);
    }

    private JPanel kapak(AnaPencere pencere) {
        JPanel yazi = Tema.dikey(
                Tema.paragraf("Haftanı planla, ne yiyeceğini dert etme", 330, Tema.baslikYazisi(38), Tema.YAZI),
                Tema.bosluk(14),
                Tema.paragraf("Sana uygun kaloriyi hesapla, yedi günlük menünü hazırla, alışveriş listeni çıkar "
                        + "ve kilonu haftadan haftaya takip et.", 320, Tema.yazi(16), Tema.SOLUK),
                Tema.bosluk(24),
                Tema.yatay(10,
                        new Dugme("Ücretsiz üye ol", Dugme.Tur.DOLU, () -> pencere.hesapEkraniniAc(true, "")),
                        new Dugme("Hesabım var", Dugme.Tur.CERCEVE, () -> pencere.hesapEkraniniAc(false, ""))));
        JPanel ortala = new JPanel(new GridBagLayout());
        ortala.setOpaque(false);
        ortala.add(yazi);

        JPanel kapak = new JPanel(new GridLayout(1, 2, 32, 0));
        kapak.setOpaque(false);
        kapak.setAlignmentX(LEFT_ALIGNMENT);
        kapak.add(ortala);
        kapak.add(new ResimKutusu("kapak", "NutriMy", 580, 360, 18));
        return kapak;
    }

    private JPanel oneriler() {
        String[][] metinler = {
                {"Su içmeyi unutma", "En az 2 litre su sindirimi kolaylaştırır, cildi korur ve zihinsel odaklanmayı arttırır."},
                {"Öğünleri atlama", "Kısa vadede kilo vermeye yardımcı olmasına rağmen ciddi sağlık problemlerine yol açabilir."},
                {"Yemeği yavaş ye", "Böylece sindirimi kolaylaştırır ve tokluk hissini arttırırsın."},
                {"Tabağının yarısı sebze ve meyve", "Kalan yarıyı tahıl ve proteine ayırmak, porsiyonu tartmadan dengelemenin kolay yoludur."},
                {"Alışverişe listeyle çık", "Haftalık menünden çıkan liste, hem israfı hem de plansız atıştırmalıkları azaltır."},
                {"Haftada bir ölç, her gün değil", "Kilo gün içinde bile değişir. Haftada bir, aynı saatte tartılmak gidişatı daha iyi gösterir."}};
        JPanel satir = new JPanel(new GridLayout(2, 3, 16, 16));
        satir.setOpaque(false);
        satir.setAlignmentX(LEFT_ALIGNMENT);
        for (String[] m : metinler) {
            Kart kart = new Kart(new BorderLayout(0, 8), 20);
            kart.add(Tema.altBaslik(m[0]), BorderLayout.NORTH);
            kart.add(Tema.paragraf(m[1], 230, Tema.yazi(14), Tema.SOLUK), BorderLayout.CENTER);
            satir.add(kart);
        }
        return satir;
    }
}
