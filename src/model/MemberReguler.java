package model;

import kontrak.TransaksiMember;

public class MemberReguler extends Pelanggan implements TransaksiMember {

    private String noHp;
    private double saldo;
    private int poin;

    public MemberReguler(int id, String nama, String noHp, double saldo, int poin) {
        super(id, nama);
        this.noHp = noHp;
        this.saldo = saldo;
        this.poin = poin;
    }

    public String getNoHp() { return noHp; }
    public void setNoHp(String noHp) { this.noHp = noHp; }
    public double getSaldo() { return saldo; }
    public int getPoin() { return poin; }

    @Override
    public void topUpSaldo(double jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah top up harus lebih dari 0.");
        }
        saldo += jumlah;
    }

    @Override
    public boolean potongSaldo(double jumlah) {
        if (jumlah <= 0 || jumlah > saldo) {
            return false;
        }
        saldo -= jumlah;
        return true;
    }

    @Override
    public String getJenis() { return "Reguler"; }

    // diskon 5%
    @Override
    public double getPersenDiskon() { return 0.05; }

    // poin 1 setiap Rp10.000
    @Override
    public int hitungPoin(double totalBayar) {
        return (int) (totalBayar / 10000);
    }
}
