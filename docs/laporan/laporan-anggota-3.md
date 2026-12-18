# Draf Laporan Tugas Besar NetBill — Bagian Anggota 3

Dokumen ini berisi materi laporan yang menjadi tanggung jawab **Anggota 3** (kecuali Bab 2.3 Class Diagram):
- **Bab II — 2.4 Deskripsi Class (Modul Anggota 3)**
- **Bab III — Penjelasan & Kode Multi-threading serta GUI (Panel Billing & Panel Riwayat)**
- **Bagian Akhir — Daftar Isi & Urutan Penggabungan Kode ke Lampiran**

---

## BAB II — PERANCANGAN SISTEM

### 2.4 Deskripsi Class (Modul Anggota 3)

Modul Anggota 3 menangani proses billing sesi aktif, penghitung waktu mundur (*countdown timer*) menggunakan *multi-threading*, penyimpanan transaksi ke database MySQL, serta tampilan riwayat pendapatan.

| No | Nama Class / Interface | Package | Fungsi Utama | Method Penting |
| :-: | :--- | :--- | :--- | :--- |
| 1 | `KontrolSesi` | `kontrak` | Interface kontrak untuk mengontrol jalannya sesi billing PC. | `mulaiSesi()`, `tambahWaktu(int)`, `akhiriSesi()` |
| 2 | `Transaksi` | `model` | Menggabungkan objek `PaketSewa` dan `Pelanggan` untuk menghitung total bayar setelah diskon serta poin member. | `hitungTotalBayar()`, `tambahJam(int)`, `hitungPoinDidapat()` |
| 3 | `BillingTimerThread` | `thread` | Turunan `Thread` yang mengimplementasikan `KontrolSesi` untuk menghitung mundur sisa waktu sewa di latar belakang tanpa membuat GUI macet (*freeze*). | `mulaiSesi()`, `tambahWaktu(int)`, `akhiriSesi()`, `run()`, `formatWaktu(int)` |
| 4 | `TransaksiDao` | `dao` | Menyimpan transaksi selesai ke tabel `transaksi` di MySQL (sekaligus memotong saldo & menambah poin member), memuat riwayat, dan menghitung total pendapatan. | `simpan(Transaksi)`, `muatRiwayat(String)`, `hitungTotalPendapatan()` |
| 5 | `PanelBilling` | `gui` | Panel Swing untuk memilih nomor PC, jenis paket (`Per Jam`, `Paket Pagi`, `Paket Malam`), pelanggan (`Umum` / `Member`), melihat tabel countdown aktif, dan mengontrol sesi. | `mulaiSesi()`, `tambahWaktuSesi()`, `akhiriSesiTerpilih()`, `cekMember()` |
| 6 | `PanelRiwayat` | `gui` | Panel Swing untuk menampilkan tabel riwayat transaksi yang sudah selesai, filter berdasarkan jenis paket, dan label total pendapatan. | `muatData()` |

---

## BAB III — IMPLEMENTASI DAN PENGUJIAN

### 3.1 Implementasi Multi-threading (`KontrolSesi` & `BillingTimerThread`)

Pada sistem billing warnet, beberapa PC dapat disewa secara bersamaan. Jika hitung mundur waktu dijalankan langsung di thread utama tampilan (*Event Dispatch Thread* / EDT) menggunakan `Thread.sleep(1000)`, maka jendela aplikasi akan membeku (*freeze*) dan tombol tidak bisa diklik sampai waktu habis.

Untuk mencegah masalah tersebut, setiap PC yang aktif dijalankan pada objek **`BillingTimerThread`** sendiri (`extends Thread implements KontrolSesi`):

1. **Hitung Mundur di Background Thread (`run()`):**
   Perulangan `while (berjalan && getSisaDetik() > 0)` berjalan setiap 1 detik (`Thread.sleep(1000)`).
2. **Mode Percepatan Demo:**
   Saat kotak centang *Mode Percepatan Demo* diaktifkan (`modeDemo = true`), setiap 1 detik waktu nyata akan mengurangi `600` detik (10 menit waktu sewa), sehingga sesi 1 jam maupun paket 8 jam dapat diuji sampai selesai dengan cepat saat presentasi.
3. **Update GUI Aman dengan `SwingUtilities.invokeLater`:**
   Komponen Swing (`JTable`) tidak boleh diubah sembarangan dari thread luar. Oleh karena itu, pembaruan sisa waktu (`saatTick`) dan pemberitahuan sesi selesai (`saatSelesai`) dikirim kembali ke thread GUI melalui `SwingUtilities.invokeLater(...)`.

#### Kode `KontrolSesi.java`

```java
package kontrak;

public interface KontrolSesi {
    void mulaiSesi();
    void tambahWaktu(int tambahanJam);
    void akhiriSesi();
}
```

#### Kode Inti `BillingTimerThread.java`

```java
public class BillingTimerThread extends Thread implements KontrolSesi {

    public interface TimerListener {
        void saatTick(String sisaWaktu);
        void saatSelesai(boolean waktuHabis);
    }

    private final Transaksi transaksi;
    private final TimerListener listener;
    private int sisaDetik;
    private boolean berjalan = false;
    private boolean modeDemo = false;
    private boolean sudahSelesai = false;

    @Override
    public void run() {
        while (berjalan && getSisaDetik() > 0) {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                if (!berjalan) {
                    break;
                }
            }
            if (!berjalan) {
                break;
            }

            boolean habis;
            synchronized (this) {
                int pengurangan = modeDemo ? 600 : 1;
                sisaDetik = Math.max(0, sisaDetik - pengurangan);
                habis = (sisaDetik == 0);
            }

            updateTampilan();

            if (habis) {
                berjalan = false;
                selesaikanSesi(true);
                break;
            }
        }
    }

    private void updateTampilan() {
        if (listener == null) {
            return;
        }
        String teksWaktu = formatWaktu(getSisaDetik());
        SwingUtilities.invokeLater(() -> listener.saatTick(teksWaktu));
    }
}
```

---

### 3.2 Implementasi GUI Swing (`PanelBilling` & `PanelRiwayat`)

1. **`PanelBilling` (`src/gui/PanelBilling.java`):**
   - Bagian atas (`BorderLayout.NORTH`) berisi form pemilihan Nomor PC (`PC-01` s.d. `PC-10`), Jenis Paket (`Per Jam` Rp10.000/jam, `Paket Pagi` 8 jam Rp50.000, `Paket Malam` 8 jam Rp50.000), Tipe Pelanggan (`Umum` atau `Member` lengkap dengan tombol **Cek** ID Member ke database), estimasi biaya otomatis setelah diskon member, dan checkbox **Mode Percepatan Demo**.
   - Bagian tengah (`BorderLayout.CENTER`) menampilkan `JTable` daftar PC yang sedang aktif beserta kolom **Sisa Waktu** (`HH:mm:ss`) yang bergerak mundur secara *real-time*.
   - Bagian bawah (`BorderLayout.SOUTH`) menyediakan tombol **Tambah Waktu** dan **Akhiri Sesi** yang memanggil method pada interface `KontrolSesi`. Saat sesi berakhir, data disimpan melalui `TransaksiDao.simpan(transaksi)` dan saldo member otomatis terpotong.

   > **Tempat Screenshot Bab III:**
   > Sisipkan tangkapan layar tab **Billing Aktif** (`docs/screenshots/05-panel-billing.png`).

2. **`PanelRiwayat` (`src/gui/PanelRiwayat.java`):**
   - Bagian atas menyediakan dropdown **Filter Paket** (`Semua`, `Per Jam`, `Paket Pagi`, `Paket Malam`) dan tombol **Muat Ulang**.
   - Bagian tengah menampilkan `JTable` riwayat seluruh sesi yang telah tersimpan di tabel `transaksi` MySQL.
   - Bagian bawah menampilkan **Total Pendapatan** hasil penjumlahan `SUM(total_bayar)` dari `TransaksiDao.hitungTotalPendapatan()`.

   > **Tempat Screenshot Bab III:**
   > Sisipkan tangkapan layar tab **Riwayat Transaksi** (`docs/screenshots/06-panel-riwayat.png`).

#### Cuplikan Penyimpanan Transaksi & Potong Saldo Member (`TransaksiDao.java`)

```java
public void simpan(Transaksi t) throws SQLException {
    String sql = "INSERT INTO transaksi (id_operator, id_member, nama_pelanggan, nomor_pc, "
            + "jenis_paket, durasi_jam, total_bayar, waktu_mulai, waktu_selesai) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

    try (Connection c = DatabaseConnection.getConnection()) {
        c.setAutoCommit(false);
        try {
            if (t.getPelanggan() instanceof MemberReguler) {
                int poin = t.hitungPoinDidapat();
                boolean cukup = memberDao.potongSaldo(
                        c, t.getPelanggan().getId(), t.getTotalBayar(), poin);
                if (!cukup) {
                    throw new SQLException("Saldo member tidak mencukupi.");
                }
            }
            // Eksekusi PreparedStatement INSERT INTO transaksi ...
            c.commit();
        } catch (SQLException e) {
            c.rollback();
            throw e;
        }
    }
}
```

---

## BAGIAN AKHIR — KERANGKA DAFTAR ISI & LAMPIRAN

### Kerangka Daftar Isi Laporan

- **COVER** *(Anggota 1)*
- **LEMBAR PENGESAHAN** *(Anggota 1)*
- **DAFTAR ISI** *(Anggota 3)*
- **BAB I PENDAHULUAN**
  - 1.1 Latar Belakang *(Anggota 1)*
  - 1.2 Deskripsi Aplikasi *(Anggota 2)*
  - 1.3 Batasan Masalah *(Anggota 2)*
  - 1.4 Tujuan *(Anggota 1)*
- **BAB II PERANCANGAN SISTEM**
  - 2.1 Use Case Diagram *(Anggota 1)*
  - 2.2 Entity Relationship Diagram (ERD) *(Anggota 2)*
  - 2.3 Class Diagram Gabungan
  - 2.4 Deskripsi Class *(Anggota 1, 2, dan 3)*
- **BAB III IMPLEMENTASI DAN PENGUJIAN**
  - 3.1 Abstract Class & Inheritance *(Anggota 1)*
  - 3.2 Polymorphism & Interface *(Anggota 2)*
  - 3.3 Multi-threading & GUI Billing/Riwayat *(Anggota 3)*
  - 3.4 Koneksi Database JDBC & Pengujian Aplikasi *(Anggota 1, 2, dan 3)*
- **BAB IV PENUTUP**
  - 4.1 Kesimpulan *(Anggota 2)*
  - 4.2 Saran *(Anggota 2)*
- **DAFTAR PUSTAKA** *(Anggota 1)*
- **LAMPIRAN SOURCE CODE** *(Digabungkan oleh Anggota 3)*

### Urutan Penggabungan Seluruh Kode ke Lampiran

1. `database/warnet_db.sql`
2. `src/config/DatabaseConnection.java`
3. `src/model/` (`UnitPc.java`, `PaketSewa.java`, `SewaPerJam.java`, `PaketPagi.java`, `PaketMalam.java`, `Pelanggan.java`, `PelangganUmum.java`, `MemberReguler.java`, `MemberVip.java`, `Transaksi.java`)
4. `src/kontrak/` (`TransaksiMember.java`, `KontrolSesi.java`)
5. `src/thread/BillingTimerThread.java`
6. `src/dao/` (`OperatorDao.java`, `UnitPcDao.java`, `MemberDao.java`, `TransaksiDao.java`)
7. `src/gui/` (`LoginDialog.java`, `MainFrame.java`, `PanelUnitPc.java`, `PanelMember.java`, `PanelBilling.java`, `PanelRiwayat.java`)
8. `src/Main.java`
