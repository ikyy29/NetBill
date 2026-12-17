package model;


public class MemberVip extends MemberReguler {

    public MemberVip(int id, String nama, String noHp, double saldo, int poin) {
        super(id, nama, noHp, saldo, poin);
    }

    @Override
    public String getJenis() { return "VIP"; }

    // diskon 10%
    @Override
    public double getPersenDiskon() { return 0.10; }

    // poin dua kali lipat
    @Override
    public int hitungPoin(double totalBayar) {
        return super.hitungPoin(totalBayar) * 2;
    }
}
