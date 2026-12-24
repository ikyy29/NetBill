package gui;

import dao.MemberDao;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import kontrak.TransaksiMember;
import model.MemberReguler;

public class PanelMember extends JPanel {

    private static final int MINIMAL_TOP_UP = 10000;

    private final MemberDao memberDao = new MemberDao();
    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));

    private final JTextField txtNama = new JTextField(20);
    private final JTextField txtNoHp = new JTextField(20);
    private final JComboBox<String> cmbJenis = new JComboBox<>(new String[] { "Reguler", "VIP" });
    private final JTextField txtCari = new JTextField(20);

    private final DefaultTableModel modelTabel = new DefaultTableModel(
            new String[] { "ID", "Nama", "No. HP", "Jenis", "Saldo", "Poin" }, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(modelTabel);
    private List<MemberReguler> daftarTampil = new ArrayList<>();

    public PanelMember() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(buatForm(), BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(buatPanelBawah(), BorderLayout.SOUTH);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getSelectionModel().addListSelectionListener(e -> isiFormDariTabel());
        muatData();
    }

    private JPanel buatForm() {
        JPanel isian = new JPanel(new GridLayout(3, 2, 5, 5));
        isian.add(new JLabel("Nama"));
        isian.add(txtNama);
        isian.add(new JLabel("No. HP"));
        isian.add(txtNoHp);
        isian.add(new JLabel("Jenis Member"));
        isian.add(cmbJenis);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tombol.add(tombol("Daftar", this::daftar));
        tombol.add(tombol("Ubah", this::ubah));
        tombol.add(tombol("Hapus", this::hapus));
        tombol.add(tombol("Bersihkan", this::bersihkan));

        JPanel form = new JPanel(new BorderLayout(5, 5));
        form.setBorder(BorderFactory.createTitledBorder("Data Member"));
        JPanel bungkus = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bungkus.add(isian);
        form.add(bungkus, BorderLayout.CENTER);
        form.add(tombol, BorderLayout.SOUTH);
        return form;
    }

    private JPanel buatPanelBawah() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.add(new JLabel("Cari ID / Nama"));
        panel.add(txtCari);
        panel.add(tombol("Cari", this::muatData));
        panel.add(tombol("Tampilkan Semua", () -> {
            txtCari.setText("");
            muatData();
        }));
        panel.add(tombol("Top Up Saldo", this::topUp));
        txtCari.addActionListener(e -> muatData());
        return panel;
    }

    private JButton tombol(String teks, Runnable aksi) {
        JButton button = new JButton(teks);
        button.addActionListener(e -> aksi.run());
        return button;
    }

    public void muatData() {
        try {
            daftarTampil = memberDao.cari(txtCari.getText().trim());
            modelTabel.setRowCount(0);
            for (MemberReguler m : daftarTampil) {
                modelTabel.addRow(new Object[] { m.getId(), m.getNama(), m.getNoHp(),
                        m.getJenis(), rupiah.format(m.getSaldo()), m.getPoin() });
            }
        } catch (SQLException e) {
            tampilkanError("Gagal memuat data: " + e.getMessage());
        }
    }

    private void daftar() {
        if (!inputValid()) {
            return;
        }
        try {
            int id = memberDao.tambah(txtNama.getText().trim(), txtNoHp.getText().trim(),
                    (String) cmbJenis.getSelectedItem());
            bersihkan();
            txtCari.setText("");
            muatData();
            info("Member berhasil didaftarkan dengan ID " + id + ".");
        } catch (SQLException e) {
            tampilkanError("Gagal mendaftar: " + e.getMessage());
        }
    }

    private void ubah() {
        MemberReguler m = memberTerpilih();
        if (m == null || !inputValid()) {
            return;
        }
        try {
            memberDao.ubah(m.getId(), txtNama.getText().trim(), txtNoHp.getText().trim(),
                    (String) cmbJenis.getSelectedItem());
            bersihkan();
            muatData();
            info("Data member diperbarui.");
        } catch (SQLException e) {
            tampilkanError("Gagal mengubah: " + e.getMessage());
        }
    }

    private void hapus() {
        MemberReguler m = memberTerpilih();
        if (m == null) {
            return;
        }
        int jawab = JOptionPane.showConfirmDialog(this,
                "Hapus member " + m.getNama() + "? Sisa saldo: " + rupiah.format(m.getSaldo()),
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            memberDao.hapus(m.getId());
            bersihkan();
            muatData();
        } catch (SQLIntegrityConstraintViolationException e) {
            tampilkanError("Member sudah memiliki riwayat transaksi sehingga tidak bisa dihapus.");
        } catch (SQLException e) {
            tampilkanError("Gagal menghapus: " + e.getMessage());
        }
    }

    private void topUp() {
        MemberReguler m = memberTerpilih();
        if (m == null) {
            return;
        }
        String input = JOptionPane.showInputDialog(this,
                "Member: " + m.getNama()
                        + "\nSaldo saat ini: " + rupiah.format(m.getSaldo())
                        + "\nNominal top up (minimal " + rupiah.format(MINIMAL_TOP_UP) + "):",
                "Top Up Saldo", JOptionPane.QUESTION_MESSAGE);
        if (input == null) {
            return;
        }
        // Menerima "50000" atau "50.000"
        String angka = input.trim();
        if (!angka.matches("\\d{1,9}|\\d{1,3}(\\.\\d{3}){1,2}")) {
            tampilkanError("Nominal harus berupa angka, contoh: 50000 atau 50.000.");
            return;
        }
        int jumlah = Integer.parseInt(angka.replace(".", ""));
        if (jumlah < MINIMAL_TOP_UP) {
            tampilkanError("Minimal top up " + rupiah.format(MINIMAL_TOP_UP) + ".");
            return;
        }
        try {
            memberDao.topUpSaldo(m.getId(), jumlah);
            TransaksiMember akunMember = m;
            akunMember.topUpSaldo(jumlah);
            muatData();
            info("Top up berhasil. Saldo sekarang: " + rupiah.format(m.getSaldo()));
        } catch (SQLException e) {
            tampilkanError("Top up gagal: " + e.getMessage());
        }
    }

    private boolean inputValid() {
        if (txtNama.getText().trim().isEmpty() || txtNama.getText().trim().length() > 100) {
            tampilkanError("Nama wajib diisi (maksimal 100 karakter).");
            return false;
        }
        if (!txtNoHp.getText().trim().matches("\\d{10,15}")) {
            tampilkanError("No. HP harus 10-15 digit angka.");
            return false;
        }
        return true;
    }

    private MemberReguler memberTerpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            tampilkanError("Pilih member pada tabel terlebih dahulu.");
            return null;
        }
        return daftarTampil.get(baris);
    }

    private void isiFormDariTabel() {
        int baris = tabel.getSelectedRow();
        if (baris >= 0) {
            MemberReguler m = daftarTampil.get(baris);
            txtNama.setText(m.getNama());
            txtNoHp.setText(m.getNoHp());
            cmbJenis.setSelectedItem(m.getJenis());
        }
    }

    private void bersihkan() {
        txtNama.setText("");
        txtNoHp.setText("");
        cmbJenis.setSelectedIndex(0);
        tabel.clearSelection();
    }

    private void info(String pesan) {
        JOptionPane.showMessageDialog(this, pesan);
    }

    private void tampilkanError(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }
}
