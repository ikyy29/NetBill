package kontrak;

public interface TransaksiMember {

    // Menambah saldo. Jumlah harus lebih dari 0
    void topUpSaldo(double jumlah);

    // Memotong saldo
    boolean potongSaldo(double jumlah);
}