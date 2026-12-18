package gui;

import dao.MemberDao;
import dao.TransaksiDao;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import kontrak.KontrolSesi;
import model.MemberReguler;
import model.PaketSewa;
import model.Pelanggan;
import model.PelangganUmum;
import model.Transaksi;
import thread.BillingTimerThread;

public class PanelBilling extends JPanel {

    private static final double TARIF_PER_JAM = 10000;
    private static final double TARIF_PAKET_PAGI = 50000;
    private static final double TARIF_PAKET_MALAM = 50000;

    private final TransaksiDao transaksiDao = new TransaksiDao();
    private final MemberDao memberDao = new MemberDao();
    private final PanelRiwayat panelRiwayat;
    private final NumberFormat rupiah =
            NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));

    private final JComboBox<String> cmbPc = new JComboBox<>(new String[]{
        "PC-01", "PC-02", "PC-03", "PC-04", "PC-05",
        "PC-06", "PC-07", "PC-08", "PC-09", "PC-10"
    });
    private final JComboBox<String> cmbPaket = new JComboBox<>(
            new String[]{"Per Jam", "Paket Pagi", "Paket Malam"});
    private final JSpinner spnDurasi = new JSpinner(new SpinnerNumberModel(1, 1, 24, 1));
    private final JComboBox<String> cmbTipe = new JComboBox<>(new String[]{"Umum", "Member"});
    private final JTextField txtIdMember = new JTextField(10);
    private final JButton btnCekMember = new JButton("Cek");
    private final JTextField txtNama = new JTextField(18);
    private final JLabel lblEstimasi = new JLabel("Rp10.000,00");
    private final JCheckBox chkModeDemo =
            new JCheckBox("Mode Percepatan Demo (1 detik = 10 menit)");

    private final JSpinner spnTambahJam = new JSpinner(new SpinnerNumberModel(1, 1, 12, 1));

    private final DefaultTableModel modelTabel = new DefaultTableModel(
            new String[]{"No. PC", "Pelanggan", "Jenis", "Paket",
                "Durasi", "Sisa Waktu", "Total Bayar"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(modelTabel);

    // Menyimpan thread timer untuk setiap PC yang sedang aktif
    private final Map<String, BillingTimerThread> sesiAktif = new LinkedHashMap<>();
    private MemberReguler memberTerpilih = null;

    public PanelBilling() {
        this(null);
    }

    public PanelBilling(PanelRiwayat panelRiwayat) {
        this.panelRiwayat = panelRiwayat;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(buatForm(), BorderLayout.NORTH);
        add(buatPanelTabel(), BorderLayout.CENTER);
        add(buatPanelKontrol(), BorderLayout.SOUTH);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        aturKondisiInput();
        hitungEstimasi();
    }

    private JPanel buatForm() {
        JPanel isian = new JPanel(new GridLayout(4, 4, 8, 6));

        isian.add(new JLabel("Nomor PC"));
        isian.add(cmbPc);
        isian.add(new JLabel("Tipe Pelanggan"));
        isian.add(cmbTipe);

        isian.add(new JLabel("Jenis Paket"));
        isian.add(cmbPaket);
        isian.add(new JLabel("ID Member"));
        JPanel panelMember = new JPanel(new BorderLayout(4, 0));
        panelMember.add(txtIdMember, BorderLayout.CENTER);
        panelMember.add(btnCekMember, BorderLayout.EAST);
        isian.add(panelMember);

        isian.add(new JLabel("Durasi (Jam)"));
        isian.add(spnDurasi);
        isian.add(new JLabel("Nama Pelanggan"));
        isian.add(txtNama);

        isian.add(new JLabel("Estimasi Bayar"));
        isian.add(lblEstimasi);
        isian.add(new JLabel("Simulasi Timer"));
        isian.add(chkModeDemo);

        cmbPaket.addActionListener(e -> {
            aturKondisiInput();
            hitungEstimasi();
        });
        spnDurasi.addChangeListener(e -> hitungEstimasi());
        cmbTipe.addActionListener(e -> {
            memberTerpilih = null;
            txtNama.setText("");
            aturKondisiInput();
            hitungEstimasi();
        });
        btnCekMember.addActionListener(e -> cekMember());
        chkModeDemo.addActionListener(e -> ubahModeDemoSemuaSesi());

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tombol.add(buatTombol("Mulai Sesi", this::mulaiSesi));
        tombol.add(buatTombol("Bersihkan", this::bersihkanForm));

        JPanel form = new JPanel(new BorderLayout(5, 5));
        form.setBorder(BorderFactory.createTitledBorder("Mulai Sesi Billing"));
        form.add(isian, BorderLayout.CENTER);
        form.add(tombol, BorderLayout.SOUTH);
        return form;
    }

    private JScrollPane buatPanelTabel() {
        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBorder(BorderFactory.createTitledBorder("Daftar Sesi PC Aktif"));
        return scroll;
    }

    private JPanel buatPanelKontrol() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.add(new JLabel("Tambah Jam:"));
        panel.add(spnTambahJam);
        panel.add(buatTombol("Tambah Waktu", this::tambahWaktuSesi));
        panel.add(buatTombol("Akhiri Sesi", this::akhiriSesiTerpilih));
        return panel;
    }

    private JButton buatTombol(String teks, Runnable aksi) {
        JButton btn = new JButton(teks);
        btn.addActionListener(e -> aksi.run());
        return btn;
    }

    private void aturKondisiInput() {
        String paket = (String) cmbPaket.getSelectedItem();
        if ("Per Jam".equals(paket)) {
            spnDurasi.setEnabled(true);
        } else {
            spnDurasi.setValue(8);
            spnDurasi.setEnabled(false);
        }

        boolean isMember = "Member".equals(cmbTipe.getSelectedItem());
        txtIdMember.setEnabled(isMember);
        btnCekMember.setEnabled(isMember);
        txtNama.setEditable(!isMember);
        if (!isMember) {
            txtIdMember.setText("");
        }
    }

    private PaketSewa buatObjekPaket(String jenisPaket, int jam) {
        if ("Paket Pagi".equals(jenisPaket)) {
            return new PaketSewa("Paket Pagi", TARIF_PAKET_PAGI, 8) {
                @Override
                public double hitungBiaya(int totalJam) {
                    return totalJam <= 8 ? tarif : tarif + (totalJam - 8) * TARIF_PER_JAM;
                }

                @Override
                public String getDeskripsi() {
                    return "Paket Pagi 8 Jam";
                }
            };
        }
        if ("Paket Malam".equals(jenisPaket)) {
            return new PaketSewa("Paket Malam", TARIF_PAKET_MALAM, 8) {
                @Override
                public double hitungBiaya(int totalJam) {
                    return totalJam <= 8 ? tarif : tarif + (totalJam - 8) * TARIF_PER_JAM;
                }

                @Override
                public String getDeskripsi() {
                    return "Paket Malam 8 Jam";
                }
            };
        }
        return new PaketSewa("Per Jam", TARIF_PER_JAM, jam) {
            @Override
            public double hitungBiaya(int totalJam) {
                return tarif * totalJam;
            }

            @Override
            public String getDeskripsi() {
                return "Sewa Per Jam";
            }
        };
    }

    private void hitungEstimasi() {
        int jam = (Integer) spnDurasi.getValue();
        PaketSewa paket = buatObjekPaket((String) cmbPaket.getSelectedItem(), jam);
        double biaya = paket.hitungBiaya(jam);

        if ("Member".equals(cmbTipe.getSelectedItem()) && memberTerpilih != null) {
            biaya = memberTerpilih.hitungBiayaAkhir(biaya);
        }
        lblEstimasi.setText(rupiah.format(biaya));
    }

    private boolean cekMember() {
        String teksId = txtIdMember.getText().trim();
        if (!teksId.matches("\\d+")) {
            peringatan("ID Member harus berupa angka.");
            return false;
        }
        try {
            MemberReguler m = memberDao.cariById(Integer.parseInt(teksId));
            if (m == null) {
                memberTerpilih = null;
                txtNama.setText("");
                peringatan("ID Member tidak ditemukan.");
                return false;
            }
            memberTerpilih = m;
            txtNama.setText(m.getNama());
            hitungEstimasi();
            info("Member ditemukan: " + m.getNama() + " (" + m.getJenis()
                    + ")\nSaldo: " + rupiah.format(m.getSaldo()));
            return true;
        } catch (SQLException e) {
            peringatan("Gagal mencari member: " + e.getMessage());
            return false;
        }
    }

    private void mulaiSesi() {
        String nomorPc = (String) cmbPc.getSelectedItem();
        if (sesiAktif.containsKey(nomorPc)) {
            peringatan(nomorPc + " sedang digunakan. Pilih PC lain.");
            return;
        }

        Pelanggan pelanggan;
        if ("Member".equals(cmbTipe.getSelectedItem())) {
            if (memberTerpilih == null || !String.valueOf(memberTerpilih.getId())
                    .equals(txtIdMember.getText().trim())) {
                if (!cekMember()) {
                    return;
                }
            }
            for (BillingTimerThread aktif : sesiAktif.values()) {
                Integer idAktif = aktif.getTransaksi().getIdMember();
                if (idAktif != null && idAktif == memberTerpilih.getId()) {
                    peringatan("Member ini sedang memiliki sesi aktif di "
                            + aktif.getTransaksi().getNomorPc() + ".");
                    return;
                }
            }
            pelanggan = memberTerpilih;
        } else {
            String nama = txtNama.getText().trim();
            if (nama.isEmpty()) {
                nama = "Pelanggan Umum";
            }
            pelanggan = new PelangganUmum(nama);
        }

        int jam = (Integer) spnDurasi.getValue();
        PaketSewa paket = buatObjekPaket((String) cmbPaket.getSelectedItem(), jam);
        Transaksi transaksi = new Transaksi(nomorPc, paket, pelanggan, jam);

        if (pelanggan instanceof MemberReguler) {
            MemberReguler m = (MemberReguler) pelanggan;
            if (m.getSaldo() < transaksi.getTotalBayar()) {
                peringatan("Saldo member tidak cukup.\nSaldo: " + rupiah.format(m.getSaldo())
                        + "\nBiaya: " + rupiah.format(transaksi.getTotalBayar()));
                return;
            }
        }

        BillingTimerThread thread = new BillingTimerThread(
                transaksi,
                chkModeDemo.isSelected(),
                new BillingTimerThread.TimerListener() {
                    @Override
                    public void saatTick(String sisaWaktu) {
                        perbaruiBarisTabel(transaksi, sisaWaktu);
                    }

                    @Override
                    public void saatSelesai(boolean waktuHabis) {
                        selesaikanDanSimpan(transaksi, waktuHabis);
                    }
                }
        );

        sesiAktif.put(nomorPc, thread);
        modelTabel.addRow(new Object[]{
            transaksi.getNomorPc(),
            transaksi.getNamaPelanggan(),
            pelanggan.getJenis(),
            transaksi.getJenisPaket(),
            transaksi.getDurasiJam() + " jam",
            thread.getSisaWaktuTeks(),
            rupiah.format(transaksi.getTotalBayar())
        });

        // Menjalankan sesi melalui interface KontrolSesi
        KontrolSesi kontrol = thread;
        kontrol.mulaiSesi();
        bersihkanForm();
    }

    private void tambahWaktuSesi() {
        BillingTimerThread thread = ambilSesiTerpilih();
        if (thread == null) {
            return;
        }

        int tambahan = (Integer) spnTambahJam.getValue();
        Transaksi t = thread.getTransaksi();

        // Cek kecukupan saldo jika pelanggan adalah member
        if (t.getPelanggan() instanceof MemberReguler) {
            MemberReguler m = (MemberReguler) t.getPelanggan();
            double biayaBaru = m.hitungBiayaAkhir(
                    t.getPaketSewa().hitungBiaya(t.getDurasiJam() + tambahan));
            if (m.getSaldo() < biayaBaru) {
                peringatan("Saldo member tidak cukup untuk tambah waktu.");
                return;
            }
        }

        KontrolSesi kontrol = thread;
        kontrol.tambahWaktu(tambahan);
    }

    private void akhiriSesiTerpilih() {
        BillingTimerThread thread = ambilSesiTerpilih();
        if (thread == null) {
            return;
        }

        Transaksi t = thread.getTransaksi();
        int jawab = JOptionPane.showConfirmDialog(this,
                "Akhiri sesi " + t.getNomorPc() + " (" + t.getNamaPelanggan() + ")?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (jawab == JOptionPane.YES_OPTION) {
            KontrolSesi kontrol = thread;
            kontrol.akhiriSesi();
        }
    }

    private void selesaikanDanSimpan(Transaksi transaksi, boolean waktuHabis) {
        sesiAktif.remove(transaksi.getNomorPc());
        hapusBarisTabel(transaksi.getNomorPc());

        String keterangan = waktuHabis ? "Waktu sewa telah habis." : "Sesi diakhiri operator.";
        try {
            transaksiDao.simpan(transaksi);
            if (panelRiwayat != null) {
                panelRiwayat.muatData();
            }
            info(keterangan
                    + "\nPC: " + transaksi.getNomorPc()
                    + "\nPelanggan: " + transaksi.getNamaPelanggan()
                    + "\nTotal Bayar: " + rupiah.format(transaksi.getTotalBayar())
                    + "\nTransaksi berhasil disimpan ke database.");
        } catch (SQLException e) {
            peringatan(keterangan + "\nNamun gagal menyimpan ke database: " + e.getMessage());
        }
    }

    private void perbaruiBarisTabel(Transaksi t, String sisaWaktu) {
        for (int i = 0; i < modelTabel.getRowCount(); i++) {
            if (t.getNomorPc().equals(modelTabel.getValueAt(i, 0))) {
                modelTabel.setValueAt(t.getDurasiJam() + " jam", i, 4);
                modelTabel.setValueAt(sisaWaktu, i, 5);
                modelTabel.setValueAt(rupiah.format(t.getTotalBayar()), i, 6);
                return;
            }
        }
    }

    private void hapusBarisTabel(String nomorPc) {
        for (int i = 0; i < modelTabel.getRowCount(); i++) {
            if (nomorPc.equals(modelTabel.getValueAt(i, 0))) {
                modelTabel.removeRow(i);
                return;
            }
        }
    }

    private BillingTimerThread ambilSesiTerpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            peringatan("Pilih sesi aktif pada tabel terlebih dahulu.");
            return null;
        }
        String nomorPc = (String) modelTabel.getValueAt(baris, 0);
        return sesiAktif.get(nomorPc);
    }

    private void ubahModeDemoSemuaSesi() {
        boolean aktif = chkModeDemo.isSelected();
        for (BillingTimerThread thread : sesiAktif.values()) {
            thread.setModeDemo(aktif);
        }
    }

    private void bersihkanForm() {
        cmbPaket.setSelectedIndex(0);
        spnDurasi.setValue(1);
        cmbTipe.setSelectedIndex(0);
        txtIdMember.setText("");
        txtNama.setText("");
        memberTerpilih = null;
        aturKondisiInput();
        hitungEstimasi();
    }

    private void info(String pesan) {
        JOptionPane.showMessageDialog(this, pesan);
    }

    private void peringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }
}
