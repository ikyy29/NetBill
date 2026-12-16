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
        // Placeholder tab sebelum panel masing-masing anggota diintegrasikan pada Tahap 3
        tabbedPane.addTab("Unit PC", createPlaceholderPanel("Panel Unit PC (Anggota 1)"));
        tabbedPane.addTab("Membership", createPlaceholderPanel("Panel Member & Top Up (Anggota 2)"));
        tabbedPane.addTab("Billing Aktif", createPlaceholderPanel("Panel Billing & Timer (Anggota 3)"));
        tabbedPane.addTab("Riwayat Transaksi", createPlaceholderPanel("Panel Riwayat (Anggota 3)"));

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
