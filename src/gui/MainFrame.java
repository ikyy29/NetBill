package gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;

/**
 * Frame utama aplikasi NetBill yang menampung tab panel dari seluruh modul.
 * Tahap 1 Kerangka Awal - Dikerjakan oleh: Anggota 1
 */
public class MainFrame extends JFrame {

    private JTabbedPane tabbedPane;

    public MainFrame() {
        initComponents();
    }

    private void initComponents() {
        setTitle("NetBill - Sistem Billing Warnet");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setPreferredSize(new Dimension(1000, 650));
        setLayout(new BorderLayout());

        tabbedPane = new JTabbedPane();
        PanelMember panelMember = new PanelMember();
        PanelRiwayat panelRiwayat = new PanelRiwayat();
        PanelBilling panelBilling = new PanelBilling(panelRiwayat);

        tabbedPane.addTab("Unit PC", createPlaceholderPanel("Panel Unit PC (Anggota 1)"));
        tabbedPane.addTab("Membership", panelMember);
        tabbedPane.addTab("Billing Aktif", panelBilling);
        tabbedPane.addTab("Riwayat Transaksi", panelRiwayat);

        tabbedPane.addChangeListener(e -> {
            if (tabbedPane.getSelectedComponent() == panelMember) {
                panelMember.muatData();
            } else if (tabbedPane.getSelectedComponent() == panelRiwayat) {
                panelRiwayat.muatData();
            }
        });

        add(tabbedPane, BorderLayout.CENTER);
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel createPlaceholderPanel(String text) {
        JPanel panel = new JPanel(new BorderLayout());
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        panel.add(label, BorderLayout.CENTER);
        return panel;
    }

    public JTabbedPane getTabbedPane() {
        return tabbedPane;
    }
}
