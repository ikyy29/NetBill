package model;

public abstract class PaketSewa {

    protected String namaPaket;
    protected double tarif;
    protected int durasiJam;

    public PaketSewa(String namaPaket, double tarif, int durasiJam) {
        this.namaPaket = namaPaket;
        this.tarif = tarif;
        this.durasiJam = durasiJam;
    }

    public String getNamaPaket() {
        return namaPaket;
    }

    public void setNamaPaket(String namaPaket) {
        this.namaPaket = namaPaket;
    }

    public double getTarif() {
        return tarif;
    }

    public void setTarif(double tarif) {
        this.tarif = tarif;
    }

    public int getDurasiJam() {
        return durasiJam;
    }

    public void setDurasiJam(int durasiJam) {
        this.durasiJam = durasiJam;
    }

    public abstract double hitungBiaya(int jam);

    public abstract String getDeskripsi();
}
