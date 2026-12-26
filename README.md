# NutriMy - Kişisel Beslenme ve Menü Planlama (NYP Projesi)

## Çalıştırma

**JDK:** Herkes **JDK 25** kullanıyor. IntelliJ → File → Project Structure → Project → SDK → Download JDK →
Version 25, Vendor Eclipse Temurin (M serisi Mac: aarch64). Language level: 25. Maven kullanılmıyor.

**IntelliJ IDEA:** File → Open → bu klasörü seçin. `src` klasörüne sağ tıklayın → *Mark Directory as → Sources Root*.
`Main.java` dosyasını çalıştırın. Working directory proje klasörü olmalı (`veri/` klasörü buradan okunuyor).

**Terminal:**
```bash
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out Main            # arayüz
java -cp out Main --konsol   # arayüzsüz hızlı test
```

**Fotoğraflar:** Bir kez `sh veri/resimler/indir.sh` çalıştırın. Fotoğraflar Wikimedia Commons'tan iner;
sahipleri ve lisansları `veri/resimler/kaynaklar.txt` dosyasındadır.

## Uygulamada neler var?

- **Misafir ana sayfası:** Üye olmadan 16 sağlıklı menü önerisi, öğün sekmeleriyle
- **Üyelik ve giriş:** Şifreler PBKDF2 özetiyle saklanır, düz yazı olarak tutulmaz
- **Haftalık menüm:** 7 gün x 4 öğün, otomatik öneri, besin ekleme ve silme
- **Favorilerim:** Hazır ya da kendi hazırladığın öğünler, öğün öğün
- **Alacaklarım:** Menüden tek besin, öğün, gün ya da hafta olarak liste oluşturma
- **Profilim:** Haftalık kilo ve boy ölçümü, grafik, geçmiş tablosu, kalori ve makro hedefi

## Klasör yapısı

```
src/
  Main.java
  model/   Besin, Ogun ve 4 alt sınıfı, OgunKalemi, GunlukMenu, HaftalikPlan, AlisverisListesi,
           Kullanici, Olcum, OlcumGecmisi, HazirMenu, Alacak, AlacakListesi,
           MetinDosyasi, Hesaplanabilir, Kaydedilebilir (interface)
  veri/    BesinDeposu, MenuDeposu, HesapDeposu, Oturum
  servis/  MenuOnerici, OrnekProfil
  istisna/ GecersizDegerException
  arayuz/  AnaPencere, KarsilamaPaneli, HesapPaneli, UygulamaPaneli, Sayfa (abstract), MenuPaneli,
           MenulerPaneli, AlacaklarPaneli, ProfilPaneli, GrafikPaneli, BesinSecPenceresi,
           YeniBesinPenceresi, Pencere, Logo, GirisFiltresi, Resimler ve ortak görünüm sınıfları (Tema, Dugme, Kart...)
veri/
  besinler.csv, hazir_menuler.csv, resimler/
  kullanicilar/   her üyenin kendi dosyaları (GitHub'a gönderilmez)
docs/      UML ve use case diyagramları
```

## Kriter -> kodda nerede?

| Kriter | Dosya |
|---|---|
| 3. Kod akışı | `Hesaplanabilir.topla(...)`: bütün toplama işleri tek döngüde; `MetinDosyasi`: dosya okuma ve yazma tek yerde |
| 4. En az 5 sınıf | Bütün paketler |
| 5. ArrayList / Dosya | `BesinDeposu`, `MenuDeposu`, `OlcumGecmisi`, `AlacakListesi`, `HaftalikPlan` |
| 6. Constructor | `Besin` (3 tane), `Kullanici` (2 tane), `Ogun` alt sınıflarında `super(...)` |
| 7. Encapsulation | `Kullanici`, `Besin`, `Olcum` |
| 8. Inheritance | `Kahvalti extends Ogun`, `MenuPaneli extends Sayfa`, `AnaPencere extends JFrame`, `GirisFiltresi extends DocumentFilter` |
| 9. Overloading | `AlacakListesi.ekle(...)`, `AlisverisListesi.olustur(...)`, `bmiHesapla(...)`, `besinEkle(...)` |
| 10. Overriding | `kaloriPayi()`, `toString()`, `yenile()`, `paintComponent(...)` |
| 11. Abstract class | `Ogun`, `Sayfa` |
| 12. Interface | `Hesaplanabilir`, `Kaydedilebilir` |
| 13. Polymorphism | `Hesaplanabilir.topla(...)`, `Oturum.veriler()` döngüsü, `UygulamaPaneli` sayfa listesi, `MenuOnerici.menuOner()` |
| 14. Hata yakalama | `GirisFiltresi` (yazarken), `GecersizDegerException` (kaydederken), `MetinDosyasi.oku(...)` içinde `try-catch` |
| 15. Arayüz | `arayuz` paketi (Swing) |
