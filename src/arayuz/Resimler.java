package arayuz;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Besin ve menü fotoğraflarını veri/resimler klasöründen okur.
 * Dosya adı besinin adından üretilir: "Tavuk göğsü (ızgara)" -> tavuk-gogsu-izgara.jpg
 */
public final class Resimler {

    private static final String KLASOR = "veri/resimler/";
    private static final String[] UZANTILAR = {".jpg", ".png"};
    private static final Map<String, BufferedImage> onbellek = new HashMap<>();

    private Resimler() { }

    /** Türkçe harfleri ve boşlukları dosya adına uygun hale getirir. */
    static String dosyaAdi(String besinAdi) {
        String s = besinAdi.toLowerCase(Locale.forLanguageTag("tr-TR"));
        String[][] harfler = {{"ç", "c"}, {"ğ", "g"}, {"ı", "i"}, {"ö", "o"}, {"ş", "s"}, {"ü", "u"}, {"â", "a"}, {"î", "i"}};
        for (String[] h : harfler) s = s.replace(h[0], h[1]);
        return s.replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
    }

    /**
     * Resmi verilen ölçüye kırparak sığdırır. Retina ekranda net dursun diye iki kat büyük hazırlanır.
     * @return resim yoksa ya da bozuksa null
     */
    static BufferedImage getir(String ad, int genislik, int yukseklik) {
        String anahtar = ad + "|" + genislik + "x" + yukseklik;
        if (!onbellek.containsKey(anahtar)) onbellek.put(anahtar, oku(ad, genislik * 2, yukseklik * 2));
        return onbellek.get(anahtar);
    }

    private static BufferedImage oku(String ad, int w, int h) {
        for (String uzanti : UZANTILAR) {
            File dosya = new File(KLASOR + ad + uzanti);
            if (!dosya.exists()) continue;
            try {
                BufferedImage asil = ImageIO.read(dosya);
                if (asil != null) return kirp(asil, w, h);
            } catch (IOException e) { // KRİTER 14: resim bozuksa program çökmez, yerine renkli kutu çizilir
                System.err.println("Resim okunamadı: " + dosya);
            }
        }
        return null;
    }

    private static BufferedImage kirp(BufferedImage asil, int w, int h) {
        double oran = Math.max((double) w / asil.getWidth(), (double) h / asil.getHeight());
        // Çok küçültülen resim pürüzlü olmasın diye yarıya indire indire küçültülür
        while (oran < 0.5) {
            asil = ciz(asil, asil.getWidth() / 2, asil.getHeight() / 2, 0, 0, asil.getWidth() / 2, asil.getHeight() / 2);
            oran *= 2;
        }
        int yw = (int) Math.ceil(asil.getWidth() * oran), yh = (int) Math.ceil(asil.getHeight() * oran);
        return ciz(asil, w, h, (w - yw) / 2, (h - yh) / 2, yw, yh);
    }

    private static BufferedImage ciz(BufferedImage asil, int w, int h, int x, int y, int cw, int ch) {
        BufferedImage yeni = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = yeni.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, w, h);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.drawImage(asil, x, y, cw, ch, null);
        g.dispose();
        return yeni;
    }

    /** Kullanıcının seçtiği fotoğrafı besinin resmi yapar. */
    static void kaydet(String besinAdi, File secilen) throws IOException {
        BufferedImage asil = ImageIO.read(secilen);
        if (asil == null) throw new IOException("Bu dosya okunamadı. JPG ya da PNG seçin.");
        new File(KLASOR).mkdirs();
        String ad = dosyaAdi(besinAdi);
        if (!ImageIO.write(kirp(asil, 500, 375), "jpg", new File(KLASOR + ad + ".jpg"))) {
            throw new IOException("Resim kaydedilemedi");
        }
        onbellek.keySet().removeIf(k -> k.startsWith(ad + "|"));
    }
}
