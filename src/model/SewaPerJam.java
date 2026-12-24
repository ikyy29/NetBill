package model;

public class SewaPerJam extends PaketSewa {

    public static final double TARIF = 10000;

    public SewaPerJam() {
        super("Per Jam", TARIF, 1);
    }

    @Override
    public double hitungBiaya(int jam) {
        if (jam <= 0) {
            return 0;
        }
        return tarif * jam;
    }
}
