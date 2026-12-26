package model;

/** "Alacaklarım" listesindeki tek satır. */
public class Alacak {

    private final String ad;
    private double gram;     // 0: miktar belirtilmedi
    private boolean alindi;

    public Alacak(String ad, double gram, boolean alindi) {
        this.ad = ad;
        this.gram = gram;
        this.alindi = alindi;
    }

    public void gramEkle(double miktar) { gram += miktar; }

    /** 1400 -> "1,4 kg", 250 -> "250 g", 0 -> "" */
    public String miktarYazisi() {
        if (gram <= 0) return "";
        if (gram >= 1000) return String.format("%.1f kg", gram / 1000);
        return String.format("%.0f g", gram);
    }

    public String getAd() { return ad; }
    public double getGram() { return gram; }
    public boolean isAlindi() { return alindi; }
    public void setAlindi(boolean alindi) { this.alindi = alindi; }
}
