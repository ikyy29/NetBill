package model;

public class PaketPagi extends PaketSewa {

    public static final double TARIF = 50000;
    public static final int DURASI_JAM = 8;

    public PaketPagi() {
        super("Paket Pagi", TARIF, DURASI_JAM);
    }

    @Override
    public double hitungBiaya(int jam) {
        if (jam <= durasiJam) {
            return tarif;
        }
        return tarif + (jam - durasiJam) * SewaPerJam.TARIF;
    }
}
