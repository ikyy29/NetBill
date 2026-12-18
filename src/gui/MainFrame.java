package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import model.Operator;

/**
 * Frame utama aplikasi NetBill yang menampung header operator dan tab panel dari seluruh modul.
 * Dikerjakan oleh: Anggota 1
 */
public class MainFrame extends JFrame {

    private final Operator operatorAktif;
    private JTabbedPane tabbedPane;

    public MainFrame() {
        this(null);
    }

    public MainFrame(Operator operatorAktif) {
        this.operatorAktif = operatorAktif;
        initComponents();
    }

    private void initComponents() {
        setTitle("NetBill - Sistem Billing Warnet");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setPreferredSize(new Dimension(1050, 680));
        setLayout(new BorderLayout());

        add(buatHeaderBar(), BorderLayout.NORTH);

        tabbedPane = new JTabbedPane();
        PanelUnitPc panelUnitPc = new PanelUnitPc();
        PanelMember panelMember = new PanelMember();
        PanelRiwayat panelRiwayat = new PanelRiwayat();
        PanelBilling panelBilling = new PanelBilling(panelRiwayat);

        tabbedPane.addTab("Unit PC", panelUnitPc);
        tabbedPane.addTab("Membership", panelMember);
        tabbedPane.addTab("Billing Aktif", panelBilling);
        tabbedPane.addTab("Riwayat Transaksi", panelRiwayat);

        tabbedPane.addChangeListener(e -> {
            if (tabbedPane.getSelectedComponent() == panelUnitPc) {
                panelUnitPc.muatData();
            } else if (tabbedPane.getSelectedComponent() == panelMember) {
                panelMember.muatData();
            } else if (tabbedPane.getSelectedComponent() == panelRiwayat) {
                panelRiwayat.muatData();
            }
        });

        add(tabbedPane, BorderLayout.CENTER);
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel buatHeaderBar() {
        JPanel header = new JPanel(new BorderLayout(10, 0));
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(203, 213, 225)),
                BorderFactory.createEmptyBorder(8, 14, 8, 14)));

        JLabel lblAplikasi = new JLabel("NetBill — Sistem Billing Warnet");
        lblAplikasi.setFont(lblAplikasi.getFont().deriveFont(Font.BOLD, 15f));

        String infoOperator = (operatorAktif != null)
                ? "Operator: " + operatorAktif.getNama() + " (" + operatorAktif.getUsername() + ")"
                : "Operator: -";
        JLabel lblOperator = new JLabel(infoOperator);
        lblOperator.setFont(lblOperator.getFont().deriveFont(Font.PLAIN, 13f));

        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> prosesLogout());

        JPanel panelKanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        panelKanan.setOpaque(false);
        panelKanan.add(lblOperator);
        panelKanan.add(btnLogout);

        header.add(lblAplikasi, BorderLayout.WEST);
        header.add(panelKanan, BorderLayout.EAST);
        return header;
    }

    private void prosesLogout() {
        int jawab = JOptionPane.showConfirmDialog(this,
                "Apakah Anda yakin ingin logout?",
                "Konfirmasi Logout", JOptionPane.YES_NO_OPTION);
        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }

        dispose();
        SwingUtilities.invokeLater(() -> {
            LoginDialog loginDialog = new LoginDialog(null);
            loginDialog.setVisible(true);

            Operator operatorBaru = loginDialog.getAuthenticatedOperator();
            if (operatorBaru != null) {
                MainFrame frameBaru = new MainFrame(operatorBaru);
                frameBaru.setVisible(true);
            } else {
                System.exit(0);
            }
        });
    }

    public Operator getOperatorAktif() {
        return operatorAktif;
    }

    public JTabbedPane getTabbedPane() {
        return tabbedPane;
    }
}
