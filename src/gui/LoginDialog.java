package gui;

import dao.OperatorDao;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.event.KeyEvent;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import model.Operator;

/**
 * Dialog login modal untuk autentikasi operator warnet sebelum membuka MainFrame.
 * Dikerjakan oleh: Anggota 1
 */
public class LoginDialog extends JDialog {

    private final OperatorDao operatorDao = new OperatorDao();

    private final JTextField txtUsername = new JTextField(20);
    private final JPasswordField txtPassword = new JPasswordField(20);
    private final JButton btnLogin = new JButton("Login");
    private final JButton btnBatal = new JButton("Batal");

    private Operator authenticatedOperator = null;

    public LoginDialog() {
        this(null);
    }

    public LoginDialog(Frame parent) {
        super(parent, "Login Operator - NetBill", true);
        initComponents(parent);
    }

    private void initComponents(Frame parent) {
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel utama = new JPanel(new BorderLayout(10, 12));
        utama.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        // Bagian judul
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 2));
        JLabel lblJudul = new JLabel("NetBill - Login Operator");
        lblJudul.setFont(lblJudul.getFont().deriveFont(Font.BOLD, 16f));
        JLabel lblSub = new JLabel("Masukkan username dan password petugas warnet.");
        header.add(lblJudul);
        header.add(lblSub);

        // Bagian form input
        JPanel isian = new JPanel(new GridLayout(2, 2, 8, 8));
        isian.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Autentikasi"),
                BorderFactory.createEmptyBorder(8, 10, 10, 10)));
        isian.add(new JLabel("Username"));
        isian.add(txtUsername);
        isian.add(new JLabel("Password"));
        isian.add(txtPassword);

        // Bagian tombol
        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panelTombol.add(btnLogin);
        panelTombol.add(btnBatal);

        btnLogin.addActionListener(e -> prosesLogin());
        btnBatal.addActionListener(e -> {
            authenticatedOperator = null;
            dispose();
        });

        // Tombol Enter langsung memicu Login; Escape menutup dialog
        getRootPane().setDefaultButton(btnLogin);
        getRootPane().registerKeyboardAction(
                e -> {
                    authenticatedOperator = null;
                    dispose();
                },
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        utama.add(header, BorderLayout.NORTH);
        utama.add(isian, BorderLayout.CENTER);
        utama.add(panelTombol, BorderLayout.SOUTH);

        setContentPane(utama);
        pack();
        setLocationRelativeTo(parent);
    }

    private void prosesLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Username tidak boleh kosong.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            txtUsername.requestFocusInWindow();
            return;
        }
        if (password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Password tidak boleh kosong.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            txtPassword.requestFocusInWindow();
            return;
        }

        try {
            Operator operator = operatorDao.login(username, password);
            if (operator == null) {
                JOptionPane.showMessageDialog(this,
                        "Username atau password salah.",
                        "Login Gagal", JOptionPane.ERROR_MESSAGE);
                txtPassword.setText("");
                txtPassword.requestFocusInWindow();
                return;
            }

            authenticatedOperator = operator;
            txtPassword.setText("");
            dispose();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Gagal terhubung ke database:\n" + e.getMessage(),
                    "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    public Operator getAuthenticatedOperator() {
        return authenticatedOperator;
    }

    public boolean isLoginBerhasil() {
        return authenticatedOperator != null;
    }
}
