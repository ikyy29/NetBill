# NetBill

Aplikasi Desktop Sistem Billing Warnet berbasis Java Swing, OOP, Multi-threading, dan MySQL (JDBC) untuk Proyek Akhir Praktikum Pemrograman Berorientasi Objek (PBO).

## Struktur Folder

```text
NetBill/
├── database/               # File SQL skema database (warnet_db.sql)
├── docs/                   # Dokumentasi, diagram, screenshot & laporan
│   ├── diagrams/           # Foto/file diagram (Use Case, ERD, Class Diagram)
│   ├── screenshots/        # Screenshot GUI aplikasi untuk Bab III
│   ├── laporan/            # File laporan (.docx/.pdf) & bahan presentasi
│   └── README.md           # Panduan penamaan file dokumentasi
├── lib/                    # Library eksternal (mysql-connector-j-*.jar)
└── src/
    ├── config/
    │   └── DatabaseConnection.java   # Anggota 1
    ├── model/
    │   ├── UnitPc.java               # Anggota 1
    │   ├── PaketSewa.java            # Anggota 1 (Abstract) [Tahap 1 Stub]
    │   ├── SewaPerJam.java           # Anggota 1 (Rp10.000/jam)
    │   ├── PaketPagi.java            # Anggota 1 (8 jam)
    │   ├── PaketMalam.java           # Anggota 1 (8 jam)
    │   ├── Pelanggan.java            # Anggota 2 (Abstract)
    │   ├── PelangganUmum.java        # Anggota 2
    │   ├── MemberReguler.java        # Anggota 2
    │   ├── MemberVip.java            # Anggota 2
    │   └── Transaksi.java            # Anggota 3
    ├── kontrak/
    │   ├── TransaksiMember.java      # Anggota 2 (Interface)
    │   └── KontrolSesi.java          # Anggota 3 (Interface)
    ├── thread/
    │   └── BillingTimerThread.java   # Anggota 3 (Countdown Thread)
    ├── dao/
    │   ├── OperatorDao.java          # Anggota 1
    │   ├── UnitPcDao.java            # Anggota 1
    │   ├── MemberDao.java            # Anggota 2
    │   └── TransaksiDao.java         # Anggota 3
    ├── gui/
    │   ├── LoginDialog.java          # Anggota 1
    │   ├── MainFrame.java            # Anggota 1 [Tahap 1 Kerangka]
    │   ├── PanelUnitPc.java          # Anggota 1
    │   ├── PanelMember.java          # Anggota 2
    │   ├── PanelBilling.java         # Anggota 3
    │   └── PanelRiwayat.java         # Anggota 3
    └── Main.java                     # Anggota 1 [Tahap 1 Kerangka]
```

## Pembagian Tugas (Vertical Split)

- **Anggota 1** — Login, Frame Utama, Unit PC & Skema Paket Sewa (`fitur-paket-pc`)
- **Anggota 2** — Sistem Membership & Top Up Saldo (`fitur-member`)
- **Anggota 3** — Billing Sesi Aktif, Countdown Timer (Thread) & Riwayat (`fitur-billing`)

## Tahapan Pengerjaan

1. **Tahap 1 (Kontrak Kelas & DB):** Sepakati harga final Paket Pagi & Malam, buat & impor `database/warnet_db.sql` di Laragon, buat Use Case / ERD / draf Class Diagram di `docs/`, serta push kerangka awal ke `main`.
2. **Tahap 2 (Coding Paralel):** Masing-masing anggota bekerja di branch sendiri (`fitur-paket-pc`, `fitur-member`, `fitur-billing`) untuk menyelesaikan OOP, DAO, dan Panel Swing.
3. **Tahap 3 (Integrasi & Uji Demo):** Gabungkan seluruh branch ke `main`, integrasikan panel ke `MainFrame`, dan uji alur end-to-end dengan MySQL.
4. **Tahap 4 (Penyusunan Laporan):** Ambil screenshot GUI, sinkronkan Class Diagram dengan kode final, dan lengkapi laporan tugas besar.

## Cara Compile & Jalankan (CLI)

```powershell
javac -d bin -sourcepath src src/Main.java
java -cp "bin;lib/*" Main
```
