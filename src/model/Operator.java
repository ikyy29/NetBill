package model;

/**
 * Model data operator/petugas warnet (tanpa menyimpan password demi keamanan).
 * Dikerjakan oleh: Anggota 1
 */
public class Operator {

    private final int idOperator;
    private final String username;
    private final String nama;

    public Operator(int idOperator, String username, String nama) {
        this.idOperator = idOperator;
        this.username = username;
        this.nama = nama;
    }

    public int getIdOperator() {
        return idOperator;
    }

    public String getUsername() {
        return username;
    }

    public String getNama() {
        return nama;
    }
}
