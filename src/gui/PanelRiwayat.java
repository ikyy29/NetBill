package gui;

import dao.TransaksiDao;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import model.Transaksi;

public class PanelRiwayat extends JPanel {

    private final TransaksiDao transaksiDao = new TransaksiDao();
    private final NumberFormat rupiah =
            NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
    private final DateTimeFormatter formatWaktu =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private final JComboBox<String> cmbFilter = new JComboBox<>(
            new String[]{"Semua", "Per Jam", "Paket Pagi", "Paket Malam"});
    private final JLabel lblTotalPendapatan = new JLabel("Total Pendapatan: Rp0,00");

    private final DefaultTableModel modelTabel = new DefaultTableModel(
            new String[]{"ID", "No. PC", "Pelanggan", "ID Member", "Jenis Paket",
                "Durasi", "Total Bayar", "Waktu Mulai", "Waktu Selesai"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(modelTabel);

    public PanelRiwayat() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(buatPanelAtas(), BorderLayout.NORTH);
        add(buatPanelTabel(), BorderLayout.CENTER);
        add(buatPanelBawah(), BorderLayout.SOUTH);

        muatData(false);
    }

    private JPanel buatPanelAtas() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.add(new JLabel("Filter Paket:"));
        panel.add(cmbFilter);

        JButton btnMuat = new JButton("Muat Ulang");
        btnMuat.addActionListener(e -> muatData(true));
        panel.add(btnMuat);

        cmbFilter.addActionListener(e -> muatData(true));
        return panel;
    }

    private JScrollPane buatPanelTabel() {
        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBorder(BorderFactory.createTitledBorder("Riwayat Transaksi"));
        return scroll;
    }

    private JPanel buatPanelBawah() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        lblTotalPendapatan.setFont(lblTotalPendapatan.getFont().deriveFont(Font.BOLD, 14f));
        panel.add(lblTotalPendapatan);
        return panel;
    }

    public void muatData() {
        muatData(false);
    }

    private void muatData(boolean tampilkanPesanError) {
        try {
            String filter = (String) cmbFilter.getSelectedItem();
            List<Transaksi> daftar = transaksiDao.muatRiwayat(filter);

            modelTabel.setRowCount(0);
            for (Transaksi t : daftar) {
                String teksMember = (t.getIdMember() == null) ? "-" : String.valueOf(t.getIdMember());
                String mulai = (t.getWaktuMulai() == null) ? "-" : t.getWaktuMulai().format(formatWaktu);
                String selesai = (t.getWaktuSelesai() == null) ? "-" : t.getWaktuSelesai().format(formatWaktu);

                modelTabel.addRow(new Object[]{
                    t.getIdTransaksi(),
                    t.getNomorPc(),
                    t.getNamaPelanggan(),
                    teksMember,
                    t.getJenisPaket(),
                    t.getDurasiJam() + " jam",
                    rupiah.format(t.getTotalBayar()),
                    mulai,
                    selesai
                });
            }

            double total = transaksiDao.hitungTotalPendapatan();
            lblTotalPendapatan.setText("Total Pendapatan: " + rupiah.format(total));
        } catch (SQLException e) {
            if (tampilkanPesanError) {
                JOptionPane.showMessageDialog(this,
                        "Gagal memuat riwayat: " + e.getMessage(),
                        "Peringatan", JOptionPane.WARNING_MESSAGE);
            }
        }
    }
}
