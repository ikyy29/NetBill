package model;

public abstract class Pelanggan {

    private int id;
    private String nama;

    protected Pelanggan(int id, String nama) {
        this.id = id;
        this.nama = nama;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public abstract String getJenis();

    public abstract double getPersenDiskon();

    public abstract int hitungPoin(double totalBayar);

    public double hitungBiayaAkhir(double biaya) {
        return biaya * (1 - getPersenDiskon());
    }

    @Override
    public String toString() {
        return nama + " (" + getJenis() + ")";
    }
}
