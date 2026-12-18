package model;

/**
 * Model data unit PC warnet yang dipetakan ke tabel unit_pc.
 * Dikerjakan oleh: Anggota 1
 */
public class UnitPc {

    public static final String STATUS_TERSEDIA = "Tersedia";
    public static final String STATUS_DIGUNAKAN = "Digunakan";
    public static final String STATUS_MAINTENANCE = "Maintenance";

    private String nomorPc;
    private String spesifikasi;
    private String status;

    public UnitPc() {
        this.status = STATUS_TERSEDIA;
    }

    public UnitPc(String nomorPc, String spesifikasi, String status) {
        this.nomorPc = nomorPc;
        this.spesifikasi = spesifikasi;
        this.status = status;
    }

    public String getNomorPc() {
        return nomorPc;
    }

    public void setNomorPc(String nomorPc) {
        this.nomorPc = nomorPc;
    }

    public String getSpesifikasi() {
        return spesifikasi;
    }

    public void setSpesifikasi(String spesifikasi) {
        this.spesifikasi = spesifikasi;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        String nomor = (nomorPc != null && !nomorPc.isEmpty()) ? nomorPc : "-";
        String st = (status != null && !status.isEmpty()) ? status : "-";
        return nomor + " (" + st + ")";
    }
}
