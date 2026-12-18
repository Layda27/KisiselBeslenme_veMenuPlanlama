# Kişisel Beslenme ve Menü Planlama (NYP Projesi)

## Çalıştırma

**JDK:** Herkes **JDK 25** kullanıyor. IntelliJ → File → Project Structure → Project → SDK → Download JDK →
Version 25, Vendor Eclipse Temurin (M serisi Mac: aarch64). Language level: 25. Maven kullanılmıyor.

**IntelliJ IDEA:** File → Open → bu klasörü seçin. `src` klasörüne sağ tıklayın → *Mark Directory as → Sources Root*.
`Main.java` dosyasını çalıştırın. Working directory proje klasörü olmalı (`veri/besinler.csv` buradan okunuyor).

**Terminal:**
```bash
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out Main            # arayüz
java -cp out Main --konsol   # arayüzsüz hızlı test
```

## Klasör yapısı ve sorumlular

```
src/
  Main.java                                                  -> 1. Kişi
  model/  Besin, Kaydedilebilir                              -> 1. Kişi
          HaftalikPlan, AlisverisListesi (eklenecek)         -> 2. Kişi
          Kullanici                                          -> 3. Kişi
          Ogun (abstract), Kahvalti, OgleYemegi, AksamYemegi,
          AraOgun, OgunKalemi, GunlukMenu, Hesaplanabilir    -> 4. Kişi
  veri/   BesinDeposu                                        -> 1. Kişi
  servis/ MenuOnerici                                        -> 4. Kişi
  istisna/GecersizDegerException                             -> 3. Kişi
  arayuz/ AnaPencere, ProfilPaneli, MenuPaneli               -> 5. Kişi
veri/besinler.csv   -> besin veritabanı, 64 besin (1. Kişi)
docs/               -> UML ve use case diyagramları (2. Kişi günceller)
```

## Kriter → kodda nerede?

| Kriter | Dosya |
|---|---|
| 4. En az 5 sınıf | 18 sınıf/interface |
| 5. ArrayList / Dosya | `BesinDeposu`, `GunlukMenu`, `Ogun`, `Kullanici` (dosyaya yazma/okuma) |
| 6. Constructor | Her sınıf; `Besin`'de 3 tane, `Ogun` alt sınıflarında `super(...)` |
| 7. Encapsulation | `Besin`, `Kullanici` (private alan + doğrulamalı setter) |
| 8. Inheritance | `Kahvalti extends Ogun`, `GecersizDegerException extends Exception`, `AnaPencere extends JFrame` |
| 9. Overloading | `Besin` constructor'ları, `besinEkle(...)`, `kaloriHesapla(...)`, `gunlukKaloriIhtiyaci(...)` |
| 10. Overriding | `kaloriPayi()`, `toString()` |
| 11. Abstract class | `Ogun` |
| 12. Interface | `Hesaplanabilir`, `Kaydedilebilir` |
| 13. Polymorphism | `GunlukMenu.ozet()` ve `MenuOnerici.menuOner()` içindeki `ArrayList<Ogun>` döngüleri |
| 14. Hata yakalama | `GecersizDegerException`, dosya okumada `try-catch`, arayüzde `NumberFormatException` |
| 15. Arayüz | `arayuz` paketi (Swing) |

Kodda her kavramın yanında `// KRİTER X` yorumu var. Sunumda hocaya bunlardan gösterin.

## Yapılacaklar (TODO)

Ayrıntılar ve öncelikler `NYP_Gorev_Dagilimi_v2.pdf` dosyasında.

- **1. Kişi (lider + veri):** ~~`besinler.csv` 60+~~ ✓ · ~~`ekle` → boolean~~ ✓ · ~~`sirala`, `kaloriAraliginda`~~ ✓ · ~~`Main` dosyaVarsaOku~~ ✓ · PR inceleme, birleştirme (24 Ara), yükleme (29 Ara).
- **2. Kişi (doküman + haftalık plan):** Doküman, UML güncellemesi, slaytlar, `HaftalikPlan`, `AlisverisListesi`.
- **3. Kişi:** Makro hesapları, `bmiHesapla(double)` overloading, sınır değer testleri.
- **4. Kişi:** Tekrar eden besini engelle (`iceriyorMu`), `onerilenBesinSayisi()`, `hedefeUygunMu()`.
- **5. Kişi:** Seçili besini silme, hatalı giriş testleri, "Yeni Besin Ekle" penceresi (`ekle` artık true/false döndürüyor), ekran görüntüleri.
- **Herkes:** Kendi kodunu ve en az bir başkasının kodunu sunumda anlatabilecek kadar öğren.
