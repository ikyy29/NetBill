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

    public abstract double hitungBiaya(int jam);
}
