package model;

import istisna.GecersizDegerException;

import java.time.LocalDate;
import java.time.temporal.IsoFields;

/** Kullanıcının bir haftaya ait kilo ve boy ölçümü. KRİTER 7 - Encapsulation: alanlar private. */
public class Olcum {

    private final LocalDate tarih;
    private final double kilo; // kg
    private final double boy;  // cm

    public Olcum(LocalDate tarih, double kilo, double boy) throws GecersizDegerException {
        if (tarih == null || tarih.isAfter(LocalDate.now())) {
            throw new GecersizDegerException("Ölçüm tarihi bugünden ileri olamaz");
        }
        Kullanici.kiloKontrol(kilo);
        Kullanici.boyKontrol(boy);
        this.tarih = tarih;
        this.kilo = kilo;
        this.boy = boy;
    }

    public double bmi() {
        double metre = boy / 100.0;
        return kilo / (metre * metre);
    }

    /** İki ölçüm aynı takvim haftasında mı? (Pazartesi - Pazar) */
    public boolean ayniHafta(LocalDate diger) {
        return tarih.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR) == diger.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR)
                && tarih.get(IsoFields.WEEK_BASED_YEAR) == diger.get(IsoFields.WEEK_BASED_YEAR);
    }

    public LocalDate getTarih() { return tarih; }
    public double getKilo() { return kilo; }
    public double getBoy() { return boy; }
}
