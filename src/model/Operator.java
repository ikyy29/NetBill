package model;

/**
 * Model data operator/petugas warnet (tanpa menyimpan password demi keamanan).
 * Dikerjakan oleh: Anggota 1
 */
public class Operator {

    private int idOperator;
    private String username;
    private String nama;
    private String role;

    public Operator() {
        this.role = "Operator";
    }

    public Operator(int idOperator, String username, String nama) {
        this(idOperator, username, nama, "Operator");
    }

    public Operator(int idOperator, String username, String nama, String role) {
        this.idOperator = idOperator;
        this.username = username;
        this.nama = nama;
        this.role = role;
    }

    public int getIdOperator() {
        return idOperator;
    }

    public void setIdOperator(int idOperator) {
        this.idOperator = idOperator;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    @Override
    public String toString() {
        if (role != null && !role.isEmpty()) {
            return nama + " (" + username + " - " + role + ")";
        }
        return nama + " (" + username + ")";
    }
}
