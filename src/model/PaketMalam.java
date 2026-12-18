package model;

/**
 * Skema sewa Paket Malam dengan durasi 8 jam dan tarif Rp50.000.
 * Jika durasi melebihi 8 jam, kelebihan jam dihitung dengan tarif per jam (Rp10.000/jam).
 * Dikerjakan oleh: Anggota 1
 */
public class PaketMalam extends PaketSewa {

    public static final double TARIF = 50000;
    public static final int DURASI_JAM = 8;

    public PaketMalam() {
        super("Paket Malam", TARIF, DURASI_JAM);
    }

    public PaketMalam(double tarif) {
        super("Paket Malam", tarif, DURASI_JAM);
    }

    @Override
    public double hitungBiaya(int jam) {
        if (jam <= durasiJam) {
            return tarif;
        }
        return tarif + (jam - durasiJam) * SewaPerJam.TARIF;
    }

    @Override
    public String getDeskripsi() {
        return "Paket Malam 8 Jam (Rp50.000)";
    }
}
