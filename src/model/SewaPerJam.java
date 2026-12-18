package model;

/**
 * Skema sewa PC per jam dengan tarif Rp10.000/jam.
 * Dikerjakan oleh: Anggota 1
 */
public class SewaPerJam extends PaketSewa {

    public static final double TARIF = 10000;

    public SewaPerJam() {
        super("Per Jam", TARIF, 1);
    }

    public SewaPerJam(int durasiJam) {
        super("Per Jam", TARIF, Math.max(durasiJam, 1));
    }

    @Override
    public double hitungBiaya(int jam) {
        if (jam <= 0) {
            return 0;
        }
        return tarif * jam;
    }

    @Override
    public String getDeskripsi() {
        return "Sewa Per Jam (Rp10.000/jam)";
    }
}
