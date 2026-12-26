package veri;

import istisna.GecersizDegerException;
import model.Kaydedilebilir;
import model.MetinDosyasi;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Locale;

/**
 * Üye olma ve giriş işlemleri.
 *
 * Şifreler dosyaya OLDUĞU GİBİ YAZILMAZ. Her şifre rastgele bir "tuz" ile karıştırılıp
 * geri çevrilemeyen bir özete (PBKDF2) dönüştürülür; girişte özetler karşılaştırılır.
 *
 * KRİTER 5, 12 - ArrayList, dosya ve Kaydedilebilir interface'i
 */
public class HesapDeposu implements Kaydedilebilir {

    private static final int TEKRAR = 120_000;
    private static final int OZET_BIT = 256;

    private final String klasor;
    private final ArrayList<String[]> hesaplar = new ArrayList<>(); // {e-posta, tuz, özet}

    public HesapDeposu(String klasor) throws IOException {
        this.klasor = klasor;
        Files.createDirectories(Paths.get(klasor));
        if (Files.exists(Paths.get(dosya()))) dosyadanOku(dosya());
    }

    private String dosya() { return klasor + "/hesaplar.txt"; }

    /** Kullanıcının profil, menü ve liste dosyalarının durduğu klasör. */
    public String kullaniciKlasoru(String eposta) {
        return klasor + "/" + duzelt(eposta);
    }

    public void uyeOl(String eposta, char[] sifre) throws GecersizDegerException, IOException {
        String ad = duzelt(eposta);
        epostaKontrol(ad);
        sifreKontrol(sifre);
        byte[] tuz = new byte[16];
        new SecureRandom().nextBytes(tuz);
        hesaplar.add(new String[]{ad, Base64.getEncoder().encodeToString(tuz), ozet(sifre, tuz)});
        dosyayaKaydet(dosya());
    }

    public boolean varMi(String eposta) {
        return bul(duzelt(eposta)) != null;
    }

    public boolean girisDogruMu(String eposta, char[] sifre) {
        String[] hesap = bul(duzelt(eposta));
        if (hesap == null) return false;
        String girilen = ozet(sifre, Base64.getDecoder().decode(hesap[1]));
        return MessageDigest.isEqual(girilen.getBytes(StandardCharsets.UTF_8), hesap[2].getBytes(StandardCharsets.UTF_8));
    }

    public void epostaKontrol(String eposta) throws GecersizDegerException {
        String ad = duzelt(eposta);
        if (!ad.matches("[a-z0-9][a-z0-9._%+-]*@[a-z0-9-]+(\\.[a-z0-9-]+)*\\.[a-z]{2,}")) {
            throw new GecersizDegerException("Geçerli bir e-posta yaz (örnek: ad.soyad@mail.com)");
        }
        if (bul(ad) != null) throw new GecersizDegerException("Bu e-postayla açılmış bir hesap var, giriş yapmayı dene");
    }

    public static void sifreKontrol(char[] sifre) throws GecersizDegerException {
        boolean harf = false, rakam = false;
        for (char c : sifre) {
            if (Character.isLetter(c)) harf = true;
            if (Character.isDigit(c)) rakam = true;
        }
        if (sifre.length < 8 || !harf || !rakam) {
            throw new GecersizDegerException("Şifre en az 8 karakter olmalı, harf ve rakam içermeli");
        }
    }

    private String[] bul(String ad) {
        for (String[] h : hesaplar) if (h[0].equals(ad)) return h;
        return null;
    }

    private static String duzelt(String ad) {
        return ad.trim().toLowerCase(Locale.ROOT);
    }

    private static String ozet(char[] sifre, byte[] tuz) {
        try {
            PBEKeySpec ayar = new PBEKeySpec(sifre, tuz, TEKRAR, OZET_BIT);
            byte[] sonuc = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(ayar).getEncoded();
            return Base64.getEncoder().encodeToString(sonuc);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Şifre özeti hesaplanamadı", e);
        }
    }

    @Override
    public void dosyayaKaydet(String dosyaYolu) throws IOException {
        ArrayList<String> satirlar = new ArrayList<>();
        for (String[] h : hesaplar) satirlar.add(String.join(";", h));
        MetinDosyasi.yaz(dosyaYolu, satirlar);
    }

    @Override
    public void dosyadanOku(String dosyaYolu) throws IOException {
        hesaplar.clear();
        MetinDosyasi.oku(dosyaYolu, satir -> {
            String[] p = satir.split(";");
            if (p.length == 3) hesaplar.add(p);
        });
    }
}
