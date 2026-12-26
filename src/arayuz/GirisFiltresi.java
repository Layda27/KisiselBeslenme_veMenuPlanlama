package arayuz;

import javax.swing.*;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

/**
 * Yazı kutularına yanlış karakter girilmesini daha yazarken engeller.
 *
 * Nasıl çalışır: Kutuya bir şey yazılınca, yeni metin kurala (regex) uyuyorsa
 * kabul edilir; uymuyorsa kutu değişmez ve kırmızı uyarı gösterilir.
 *
 * KRİTER 8  - Inheritance: Java'nın DocumentFilter sınıfından türetildi.
 * KRİTER 10 - Overriding: insertString ve replace metotları yeniden yazıldı.
 * KRİTER 14 - Hatalı giriş kontrolü.
 */
public class GirisFiltresi extends DocumentFilter {

    // \p{L}: her dilden harf (ç, ğ, ı, ö, ş, ü dahil)
    private static final String ISIM_KURALI = "[\\p{L}\\p{M} .'’-]{0,40}";
    // Besin adında rakam ve parantez olabilir, ama ; olamaz: dosyada alanları ; ayırıyor
    private static final String BESIN_KURALI = "[\\p{L}\\p{M}\\d .,'’()%-]{0,40}";

    private final String kural;
    private final String uyari;
    private final JLabel uyariEtiketi;
    private final Timer gizleyici; // uyarıyı birkaç saniye sonra siler

    private GirisFiltresi(String kural, String uyari, JLabel uyariEtiketi) {
        this.kural = kural;
        this.uyari = uyari;
        this.uyariEtiketi = uyariEtiketi;
        this.gizleyici = new Timer(4000, e -> uyariyiGizle());
        this.gizleyici.setRepeats(false);
    }

    /** Sadece harf yazılabilir. */
    public static void isim(JTextField alan, String alanAdi, JLabel uyariEtiketi) {
        ekle(alan, ISIM_KURALI, alanAdi + " alanına sadece harf yazılabilir (en fazla 40 karakter).", uyariEtiketi);
    }

    /** Harf, rakam ve parantez yazılabilir: "Pilav (pişmiş)". */
    public static void besinAdi(JTextField alan, String alanAdi, JLabel uyariEtiketi) {
        ekle(alan, BESIN_KURALI, alanAdi + " alanına bu karakter yazılamaz (en fazla 40 karakter).", uyariEtiketi);
    }

    /** E-postada geçebilen karakterler; adresin tamamı üye olurken HesapDeposu'nda denetlenir. */
    public static void eposta(JTextField alan, JLabel uyariEtiketi) {
        ekle(alan, "[A-Za-z0-9._%+@-]{0,60}",
                "E-postada Türkçe harf ve boşluk olmaz (örnek: ad.soyad@mail.com).", uyariEtiketi);
    }

    /** Gün.ay.yıl: 26.12.2026 */
    public static void tarih(JTextField alan, JLabel uyariEtiketi) {
        ekle(alan, "[0-9.]{0,10}", "Tarih alanına gün.ay.yıl yazın (örnek: 26.12.2026).", uyariEtiketi);
    }

    /** Sadece tam sayı yazılabilir. */
    public static void tamSayi(JTextField alan, String alanAdi, int basamak, JLabel uyariEtiketi) {
        ekle(alan, "\\d{0," + basamak + "}",
                alanAdi + " alanına sadece rakam yazılabilir (en fazla " + basamak + " basamak).", uyariEtiketi);
    }

    /** Ondalıklı sayı yazılabilir: 65 veya 65,5 */
    public static void ondalikli(JTextField alan, String alanAdi, int basamak, JLabel uyariEtiketi) {
        ekle(alan, "(\\d{1," + basamak + "}([.,]\\d{0,2})?)?",
                alanAdi + " alanına sadece sayı yazılabilir (en fazla " + basamak + " basamak, örnek: 65,5).", uyariEtiketi);
    }

    /** Kutudaki yazıyı sayıya çevirir; 65,5 ve 65.5 yazımlarının ikisini de kabul eder. */
    static double sayiOku(JTextField alan) {
        return Double.parseDouble(alan.getText().trim().replace(',', '.'));
    }

    private static void ekle(JTextField alan, String kural, String uyari, JLabel uyariEtiketi) {
        ((AbstractDocument) alan.getDocument()).setDocumentFilter(new GirisFiltresi(kural, uyari, uyariEtiketi));
    }

    // KRİTER 10 - Overriding
    @Override
    public void insertString(FilterBypass fb, int konum, String metin, AttributeSet a) throws BadLocationException {
        replace(fb, konum, 0, metin, a);
    }

    // KRİTER 10 - Overriding: yazma ve yapıştırma buradan geçer
    @Override
    public void replace(FilterBypass fb, int konum, int silinen, String metin, AttributeSet a) throws BadLocationException {
        String eski = fb.getDocument().getText(0, fb.getDocument().getLength());
        String eklenen = (metin == null) ? "" : metin;
        String yeni = eski.substring(0, konum) + eklenen + eski.substring(konum + silinen);
        if (yeni.matches(kural)) {
            super.replace(fb, konum, silinen, metin, a);
        } else {
            uyariEtiketi.setText(uyari);
            uyariEtiketi.getToolkit().beep();
            gizleyici.restart();
        }
    }

    private void uyariyiGizle() {
        // Bu sırada başka bir alan uyarı verdiyse onunkini silme
        if (uyariEtiketi.getText().equals(uyari)) uyariEtiketi.setText(" ");
    }
}
