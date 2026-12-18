package model;

import java.time.LocalDateTime;

public class Transaksi {

    private int idTransaksi;
    private int idOperator = 1;
    private Integer idMember;
    private String namaPelanggan;
    private String nomorPc;
    private String jenisPaket;
    private int durasiJam;
    private double totalBayar;
    private LocalDateTime waktuMulai;
    private LocalDateTime waktuSelesai;

    // Objek OOP yang digabungkan saat sesi aktif
    private PaketSewa paketSewa;
    private Pelanggan pelanggan;

    // Constructor saat memulai sesi billing baru
    public Transaksi(String nomorPc, PaketSewa paketSewa, Pelanggan pelanggan, int durasiJam) {
        this.nomorPc = nomorPc;
        this.paketSewa = paketSewa;
        this.pelanggan = pelanggan;
        this.durasiJam = durasiJam;
        this.jenisPaket = paketSewa.getNamaPaket();
        this.namaPelanggan = pelanggan.getNama();
        this.idMember = (pelanggan.getId() > 0) ? pelanggan.getId() : null;
        this.waktuMulai = LocalDateTime.now();
        hitungTotalBayar();
    }

    // Constructor saat membaca data riwayat dari database MySQL
    public Transaksi(int idTransaksi, int idOperator, Integer idMember, String namaPelanggan,
                     String nomorPc, String jenisPaket, int durasiJam, double totalBayar,
                     LocalDateTime waktuMulai, LocalDateTime waktuSelesai) {
        this.idTransaksi = idTransaksi;
        this.idOperator = idOperator;
        this.idMember = idMember;
        this.namaPelanggan = namaPelanggan;
        this.nomorPc = nomorPc;
        this.jenisPaket = jenisPaket;
        this.durasiJam = durasiJam;
        this.totalBayar = totalBayar;
        this.waktuMulai = waktuMulai;
        this.waktuSelesai = waktuSelesai;
    }

    // Menghitung total biaya dari PaketSewa dikurangi diskon Pelanggan
    public void hitungTotalBayar() {
        if (paketSewa != null && pelanggan != null) {
            double biayaAwal = paketSewa.hitungBiaya(durasiJam);
            this.totalBayar = pelanggan.hitungBiayaAkhir(biayaAwal);
        }
    }

    // Menambah jam sewa dan menghitung ulang total bayar
    public void tambahJam(int tambahanJam) {
        this.durasiJam += tambahanJam;
        hitungTotalBayar();
    }

    // Menghitung poin member dari total pembayaran
    public int hitungPoinDidapat() {
        if (pelanggan == null) {
            return 0;
        }
        return pelanggan.hitungPoin(totalBayar);
    }

    public int getIdTransaksi() { return idTransaksi; }
    public void setIdTransaksi(int idTransaksi) { this.idTransaksi = idTransaksi; }

    public int getIdOperator() { return idOperator; }
    public void setIdOperator(int idOperator) { this.idOperator = idOperator; }

    public Integer getIdMember() { return idMember; }
    public String getNamaPelanggan() { return namaPelanggan; }
    public String getNomorPc() { return nomorPc; }
    public String getJenisPaket() { return jenisPaket; }
    public int getDurasiJam() { return durasiJam; }
    public double getTotalBayar() { return totalBayar; }

    public LocalDateTime getWaktuMulai() { return waktuMulai; }
    public LocalDateTime getWaktuSelesai() { return waktuSelesai; }
    public void setWaktuSelesai(LocalDateTime waktuSelesai) { this.waktuSelesai = waktuSelesai; }

    public PaketSewa getPaketSewa() { return paketSewa; }
    public Pelanggan getPelanggan() { return pelanggan; }
}
