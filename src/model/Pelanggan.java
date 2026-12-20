package model;

public abstract class Pelanggan {

    private final int id;
    private final String nama;

    protected Pelanggan(int id, String nama) {
        this.id = id;
        this.nama = nama;
    }

    public int getId() { return id; }
    public String getNama() { return nama; }

    public abstract String getJenis();

    public abstract double getPersenDiskon();

    public abstract int hitungPoin(double totalBayar);

    public double hitungBiayaAkhir(double biaya) {
        return biaya * (1 - getPersenDiskon());
    }
}
