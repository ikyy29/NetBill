package model;

public class PelangganUmum extends Pelanggan {

    public PelangganUmum(String nama) {
        super(0, nama);
    }

    @Override
    public String getJenis() {return "Umum";}

    @Override
    public double getPersenDiskon() {return 0;}

    @Override
    public int hitungPoin(double totalBayar) {return 0;}
}
