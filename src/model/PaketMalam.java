package model;

public class PaketMalam extends PaketSewa {

    public static final double TARIF = 50000;
    public static final int DURASI_JAM = 8;

    public PaketMalam() {
        super("Paket Malam", TARIF, DURASI_JAM);
    }

    @Override
    public double hitungBiaya(int jam) {
        if (jam <= durasiJam) {
            return tarif;
        }
        return tarif + (jam - durasiJam) * SewaPerJam.TARIF;
    }
}
