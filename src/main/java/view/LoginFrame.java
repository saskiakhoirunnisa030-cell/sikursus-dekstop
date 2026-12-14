package view;

import dao.UserDAO;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.geom.Path2D;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.*;
import model.User;
import util.UserSession;

public class LoginFrame extends JFrame {
    // Palet warna: Ungu elegan dengan aksen Maroon (selaras dengan DashboardFrame)
    private static final Color COLOR_PLUM_DARK = new Color(136, 14, 79);
    private static final Color COLOR_MAROON_ACCENT = new Color(136, 14, 79);
    private static final Color COLOR_BG_SOFT_PURPLE = new Color(245, 238, 245);
    private static final Color COLOR_BORDER_PURPLE = new Color(216, 180, 200);
    private static final Color COLOR_TEXT_MUTED = new Color(110, 90, 105);

    private final UserDAO userDAO = new UserDAO();

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }

    private JTextField txtUsername;
    private JPasswordField pwdPassword;
    private JButton btnLogin;
    private JButton btnKeluar;
    private JLabel lblInfo;

    public LoginFrame() {
        initComponents();
        setLocationRelativeTo(null);
        getRootPane().setDefaultButton(btnLogin);
    }

    private void initComponents() {
        setTitle("Login - SIKURSUS Desktop");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(420, 340);
        setLayout(new BorderLayout());
        getContentPane().setBackground(COLOR_BG_SOFT_PURPLE);

        // Panel Utama dengan Padding
        JPanel panelMain = new JPanel();
        panelMain.setLayout(new BoxLayout(panelMain, BoxLayout.Y_AXIS));
        panelMain.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        panelMain.setBackground(COLOR_BG_SOFT_PURPLE);

        // 1. Judul Aplikasi
        JLabel lblTitle = new JLabel("SIKURSUS Desktop");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(COLOR_MAROON_ACCENT);
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelMain.add(lblTitle);
        panelMain.add(Box.createVerticalStrut(5));

        // Sub-judul
        JLabel lblSubTitle = new JLabel("Sistem Informasi Manajemen Kursus & Pelatihan");
        lblSubTitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSubTitle.setForeground(COLOR_TEXT_MUTED);
        lblSubTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelMain.add(lblSubTitle);
        panelMain.add(Box.createVerticalStrut(15));

        // Info Text ("Masukkan akun SIKURSUS")
        lblInfo = new JLabel("Masukkan akun SIKURSUS");
        lblInfo.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblInfo.setForeground(COLOR_PLUM_DARK);
        lblInfo.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelMain.add(lblInfo);
        panelMain.add(Box.createVerticalStrut(20));

        // Panel Form Input (Username & Password)
        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBackground(COLOR_BG_SOFT_PURPLE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Username Label & Textfield
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblUser.setForeground(COLOR_PLUM_DARK);
        panelForm.add(lblUser, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        txtUsername = new JTextField(20);
        txtUsername.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtUsername.setBackground(Color.WHITE);
        txtUsername.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDER_PURPLE),
                BorderFactory.createEmptyBorder(4, 6, 4, 6)
        ));
        panelForm.add(txtUsername, gbc);

        // Password Label & PasswordField (dengan ikon mata)
        gbc.gridx = 0; gbc.gridy = 2;
        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblPass.setForeground(COLOR_PLUM_DARK);
        panelForm.add(lblPass, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        pwdPassword = new JPasswordField(20);
        pwdPassword.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        pwdPassword.setBackground(Color.WHITE);
        pwdPassword.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDER_PURPLE),
                BorderFactory.createEmptyBorder(4, 6, 4, 6)
        ));
        panelForm.add(buatPasswordPanel(pwdPassword), gbc);

        panelForm.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelMain.add(panelForm);
        panelMain.add(Box.createVerticalStrut(20));

        // Panel Tombol (Login Ungu Plum, Keluar Maroon)
        JPanel panelButton = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        panelButton.setBackground(COLOR_BG_SOFT_PURPLE);

        btnLogin = new JButton("Login");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnLogin.setBackground(COLOR_PLUM_DARK);
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.setPreferredSize(new Dimension(90, 30));

        btnKeluar = new JButton("Keluar");
        btnKeluar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnKeluar.setBackground(COLOR_MAROON_ACCENT);
        btnKeluar.setForeground(Color.WHITE);
        btnKeluar.setFocusPainted(false);
        btnKeluar.setPreferredSize(new Dimension(90, 30));

        panelButton.add(btnLogin);
        panelButton.add(btnKeluar);
        panelButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelMain.add(panelButton);

        add(panelMain, BorderLayout.CENTER);

        // Event Listener Tombol
        btnLogin.addActionListener(this::btnLoginActionPerformed);
        btnKeluar.addActionListener(this::btnKeluarActionPerformed);
    }

    /** Membungkus JPasswordField dengan tombol ikon mata di sisi kanan. */
    private JPanel buatPasswordPanel(final JPasswordField field) {
        final char echoAsli = field.getEchoChar();
        // Simpan ukuran asli field (lengkap dengan border) agar tampilan tidak berubah
        final Dimension ukuranAsli = field.getPreferredSize();
        field.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));

        final JToggleButton btnMata = new JToggleButton(new EyeIcon(false, COLOR_TEXT_MUTED));
        btnMata.setSelectedIcon(new EyeIcon(true, COLOR_PLUM_DARK));
        btnMata.setToolTipText("Tampilkan password");
        btnMata.setFocusable(false);
        btnMata.setFocusPainted(false);
        btnMata.setBorderPainted(false);
        btnMata.setContentAreaFilled(false);
        btnMata.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnMata.setPreferredSize(new Dimension(36, 28));
        btnMata.addActionListener(e -> {
            boolean tampil = btnMata.isSelected();
            field.setEchoChar(tampil ? (char) 0 : echoAsli);
            btnMata.setToolTipText(tampil ? "Sembunyikan password" : "Tampilkan password");
        });

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createLineBorder(COLOR_BORDER_PURPLE));
        panel.add(field, BorderLayout.CENTER);
        panel.add(btnMata, BorderLayout.EAST);
        panel.setPreferredSize(ukuranAsli);
        return panel;
    }

    /** Ikon mata digambar dengan Java2D (dicoret = password sedang ditampilkan). */
    private static class EyeIcon implements Icon {
        private static final int W = 22;
        private static final int H = 16;
        private final boolean dicoret;
        private final Color warna;

        EyeIcon(boolean dicoret, Color warna) {
            this.dicoret = dicoret;
            this.warna = warna;
        }

        @Override public int getIconWidth() { return W; }
        @Override public int getIconHeight() { return H; }

        @Override
        public void paintIcon(Component c, Graphics g0, int x, int y) {
            Graphics2D g = (Graphics2D) g0.create();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(warna);
                g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                Path2D.Float mata = new Path2D.Float();
                mata.moveTo(x + 1, y + H / 2f);
                mata.quadTo(x + W / 2f, y - 5, x + W - 1, y + H / 2f);
                mata.quadTo(x + W / 2f, y + H + 5, x + 1, y + H / 2f);
                g.draw(mata);
                g.fillOval(x + W / 2 - 3, y + H / 2 - 3, 6, 6);

                if (dicoret) {
                    g.setColor(Color.WHITE);
                    g.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g.drawLine(x + 3, y + H - 1, x + W - 3, y + 1);
                    g.setColor(warna);
                    g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g.drawLine(x + 3, y + H - 1, x + W - 3, y + 1);
                }
            } finally {
                g.dispose();
            }
        }
    }

    private void btnLoginActionPerformed(ActionEvent evt) {
        String username = txtUsername.getText().trim();
        char[] password = pwdPassword.getPassword();

        if (username.isEmpty() || password.length == 0) {
            JOptionPane.showMessageDialog(this, "Username dan password wajib diisi.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        btnLogin.setEnabled(false);

        try {
            User user = userDAO.authenticate(username, password);
            if (user == null) {
                JOptionPane.showMessageDialog(this,
                        "Login gagal. Periksa username, password, atau status user.",
                        "Login Gagal",
                        JOptionPane.WARNING_MESSAGE);
                pwdPassword.setText("");
                pwdPassword.requestFocus();
                return;
            }

            UserSession.setCurrentUser(user);
            dispose();
            SwingUtilities.invokeLater(() -> new DashboardFrame().setVisible(true));

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Tidak dapat mengakses database: " + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(password, '\0');
            btnLogin.setEnabled(true);
            setCursor(Cursor.getDefaultCursor());
        }
    }

    private void btnKeluarActionPerformed(ActionEvent evt) {
        int pilihan = JOptionPane.showConfirmDialog(this, "Tutup aplikasi SIKURSUS?", "Konfirmasi Keluar", JOptionPane.YES_NO_OPTION);
        if (pilihan == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }
}