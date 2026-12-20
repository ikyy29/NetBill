package model;

/**
 * Model data unit PC warnet yang dipetakan ke tabel unit_pc.
 * Dikerjakan oleh: Anggota 1
 */
public class UnitPc {

    public static final String STATUS_TERSEDIA = "Tersedia";
    public static final String STATUS_DIGUNAKAN = "Digunakan";
    public static final String STATUS_MAINTENANCE = "Maintenance";

    private final String nomorPc;
    private final String spesifikasi;
    private final String status;

    public UnitPc(String nomorPc, String spesifikasi, String status) {
        this.nomorPc = nomorPc;
        this.spesifikasi = spesifikasi;
        this.status = status;
    }

    public String getNomorPc() {
        return nomorPc;
    }

    public String getSpesifikasi() {
        return spesifikasi;
    }

    public String getStatus() {
        return status;
    }
}
