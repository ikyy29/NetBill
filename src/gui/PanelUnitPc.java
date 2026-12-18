package gui;

import dao.UnitPcDao;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import model.UnitPc;

/**
 * Panel Swing untuk monitoring status dan pengelolaan CRUD data Unit PC warnet.
 * Dikerjakan oleh: Anggota 1
 */
public class PanelUnitPc extends JPanel {

    private final UnitPcDao unitPcDao = new UnitPcDao();

    private final JLabel lblTotal = new JLabel("Total PC: 0");
    private final JLabel lblTersedia = new JLabel("Tersedia: 0");
    private final JLabel lblDigunakan = new JLabel("Digunakan: 0");
    private final JLabel lblMaintenance = new JLabel("Maintenance: 0");

    private final JTextField txtNomorPc = new JTextField(16);
    private final JTextField txtSpesifikasi = new JTextField(30);
    private final JComboBox<String> cmbStatus = new JComboBox<>(new String[]{
        UnitPc.STATUS_TERSEDIA,
        UnitPc.STATUS_DIGUNAKAN,
        UnitPc.STATUS_MAINTENANCE
    });

    private final DefaultTableModel modelTabel = new DefaultTableModel(
            new String[]{"Nomor PC", "Spesifikasi", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(modelTabel);

    private List<UnitPc> daftarPc = new ArrayList<>();
    private String nomorPcTerpilih = null;

    public PanelUnitPc() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel panelAtas = new JPanel(new BorderLayout(8, 8));
        panelAtas.add(buatPanelRingkasan(), BorderLayout.NORTH);
        panelAtas.add(buatForm(), BorderLayout.CENTER);

        add(panelAtas, BorderLayout.NORTH);
        add(buatPanelTabel(), BorderLayout.CENTER);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getColumnModel().getColumn(0).setPreferredWidth(110);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(480);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(140);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariTabel();
            }
        });

        muatData();
    }

    private JPanel buatPanelRingkasan() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Ringkasan Status Unit PC"));

        Font fontTebal = lblTotal.getFont().deriveFont(Font.BOLD, 13f);
        lblTotal.setFont(fontTebal);

        lblTersedia.setFont(fontTebal);
        lblTersedia.setForeground(new Color(22, 128, 60));

        lblDigunakan.setFont(fontTebal);
        lblDigunakan.setForeground(new Color(180, 95, 6));

        lblMaintenance.setFont(fontTebal);
        lblMaintenance.setForeground(new Color(185, 28, 28));

        panel.add(lblTotal);
        panel.add(lblTersedia);
        panel.add(lblDigunakan);
        panel.add(lblMaintenance);
        return panel;
    }

    private JPanel buatForm() {
        JPanel isian = new JPanel(new GridLayout(3, 2, 8, 6));
        txtNomorPc.setToolTipText("Contoh: PC-01 (maksimal 10 karakter)");
        txtSpesifikasi.setToolTipText("Contoh: Intel i5 Gen 12, RAM 16GB, RTX 3060");

        isian.add(new JLabel("Nomor PC"));
        isian.add(txtNomorPc);
        isian.add(new JLabel("Spesifikasi"));
        isian.add(txtSpesifikasi);
        isian.add(new JLabel("Status"));
        isian.add(cmbStatus);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        tombol.add(buatTombol("Tambah", this::tambah));
        tombol.add(buatTombol("Ubah", this::ubah));
        tombol.add(buatTombol("Hapus", this::hapus));
        tombol.add(buatTombol("Bersihkan", this::bersihkan));
        tombol.add(buatTombol("Refresh", this::muatData));

        JPanel bungkus = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bungkus.add(isian);

        JPanel form = new JPanel(new BorderLayout(5, 5));
        form.setBorder(BorderFactory.createTitledBorder("Data Unit PC"));
        form.add(bungkus, BorderLayout.CENTER);
        form.add(tombol, BorderLayout.SOUTH);
        return form;
    }

    private JScrollPane buatPanelTabel() {
        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBorder(BorderFactory.createTitledBorder("Daftar Unit PC"));
        return scroll;
    }

    private JButton buatTombol(String teks, Runnable aksi) {
        JButton btn = new JButton(teks);
        btn.addActionListener(e -> aksi.run());
        return btn;
    }

    public void muatData() {
        try {
            daftarPc = unitPcDao.getAll();
            modelTabel.setRowCount(0);

            int tersedia = 0;
            int digunakan = 0;
            int maintenance = 0;

            for (UnitPc pc : daftarPc) {
                modelTabel.addRow(new Object[]{
                    pc.getNomorPc(),
                    pc.getSpesifikasi(),
                    pc.getStatus()
                });

                if (UnitPc.STATUS_TERSEDIA.equalsIgnoreCase(pc.getStatus())) {
                    tersedia++;
                } else if (UnitPc.STATUS_DIGUNAKAN.equalsIgnoreCase(pc.getStatus())) {
                    digunakan++;
                } else if (UnitPc.STATUS_MAINTENANCE.equalsIgnoreCase(pc.getStatus())) {
                    maintenance++;
                }
            }

            lblTotal.setText("Total PC: " + daftarPc.size());
            lblTersedia.setText("Tersedia: " + tersedia);
            lblDigunakan.setText("Digunakan: " + digunakan);
            lblMaintenance.setText("Maintenance: " + maintenance);
        } catch (SQLException e) {
            peringatan("Gagal memuat data unit PC: " + e.getMessage());
        }
    }

    public void refreshData() {
        muatData();
    }

    private void tambah() {
        if (nomorPcTerpilih != null) {
            peringatan("Mode ubah sedang aktif untuk " + nomorPcTerpilih
                    + ".\nKlik 'Bersihkan' terlebih dahulu untuk menambah unit PC baru.");
            return;
        }
        if (!inputValid()) {
            return;
        }

        String nomorPc = txtNomorPc.getText().trim().toUpperCase();
        String spesifikasi = txtSpesifikasi.getText().trim();
        String status = (String) cmbStatus.getSelectedItem();

        try {
            unitPcDao.insert(new UnitPc(nomorPc, spesifikasi, status));
            bersihkan();
            muatData();
            info("Unit PC " + nomorPc + " berhasil ditambahkan.");
        } catch (SQLIntegrityConstraintViolationException e) {
            peringatan("Nomor PC '" + nomorPc + "' sudah terdaftar. Gunakan nomor PC lain.");
        } catch (SQLException | IllegalArgumentException e) {
            peringatan("Gagal menambah unit PC: " + e.getMessage());
        }
    }

    private void ubah() {
        UnitPc pc = pcTerpilih();
        if (pc == null || !inputValid()) {
            return;
        }

        String nomorPc = pc.getNomorPc();
        String spesifikasi = txtSpesifikasi.getText().trim();
        String status = (String) cmbStatus.getSelectedItem();

        try {
            boolean berhasil = unitPcDao.update(new UnitPc(nomorPc, spesifikasi, status));
            if (!berhasil) {
                peringatan("Data unit PC " + nomorPc + " tidak ditemukan di database.");
                return;
            }
            bersihkan();
            muatData();
            info("Data unit PC " + nomorPc + " berhasil diperbarui.");
        } catch (SQLException | IllegalArgumentException e) {
            peringatan("Gagal mengubah unit PC: " + e.getMessage());
        }
    }

    private void hapus() {
        UnitPc pc = pcTerpilih();
        if (pc == null) {
            return;
        }

        int jawab = JOptionPane.showConfirmDialog(this,
                "Hapus unit PC " + pc.getNomorPc() + " (" + pc.getSpesifikasi() + ")?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            unitPcDao.delete(pc.getNomorPc());
            bersihkan();
            muatData();
            info("Unit PC " + pc.getNomorPc() + " berhasil dihapus.");
        } catch (SQLIntegrityConstraintViolationException e) {
            peringatan("Unit PC '" + pc.getNomorPc()
                    + "' tidak dapat dihapus karena masih dipakai pada riwayat transaksi.");
        } catch (SQLException | IllegalArgumentException e) {
            peringatan("Gagal menghapus unit PC: " + e.getMessage());
        }
    }

    private boolean inputValid() {
        String nomorPc = txtNomorPc.getText().trim();
        String spesifikasi = txtSpesifikasi.getText().trim();

        if (nomorPc.isEmpty() || nomorPc.length() > 10) {
            peringatan("Nomor PC wajib diisi (maksimal 10 karakter, contoh: PC-01).");
            txtNomorPc.requestFocusInWindow();
            return false;
        }
        if (spesifikasi.isEmpty() || spesifikasi.length() > 100) {
            peringatan("Spesifikasi PC wajib diisi (maksimal 100 karakter).");
            txtSpesifikasi.requestFocusInWindow();
            return false;
        }
        return true;
    }

    private UnitPc pcTerpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0 || baris >= daftarPc.size()) {
            peringatan("Pilih unit PC pada tabel terlebih dahulu.");
            return null;
        }
        return daftarPc.get(baris);
    }

    private void isiFormDariTabel() {
        int baris = tabel.getSelectedRow();
        if (baris >= 0 && baris < daftarPc.size()) {
            UnitPc pc = daftarPc.get(baris);
            nomorPcTerpilih = pc.getNomorPc();
            txtNomorPc.setText(pc.getNomorPc());
            txtNomorPc.setEditable(false);
            txtSpesifikasi.setText(pc.getSpesifikasi());
            cmbStatus.setSelectedItem(pc.getStatus());
        }
    }

    private void bersihkan() {
        nomorPcTerpilih = null;
        txtNomorPc.setText("");
        txtNomorPc.setEditable(true);
        txtSpesifikasi.setText("");
        cmbStatus.setSelectedIndex(0);
        tabel.clearSelection();
        txtNomorPc.requestFocusInWindow();
    }

    private void info(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    private void peringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }
}
