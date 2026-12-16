package model;

/**
 * Abstract class dasar untuk seluruh skema paket sewa PC (Per Jam, Paket Pagi, Paket Malam).
 * Tahap 1 Stub - Dikerjakan oleh: Anggota 1
 */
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

    /**
     * Menghitung total biaya sewa berdasarkan jumlah jam atau tarif paket.
     *
     * @param jam jumlah jam sewa (digunakan pada sewa per jam)
     * @return total biaya sebelum diskon
     */
    public abstract double hitungBiaya(int jam);

    /**
     * Mengembalikan deskripsi singkat skema paket.
     *
     * @return deskripsi paket
     */
    public abstract String getDeskripsi();
}
