package view;

import dao.UserDAO;
import java.awt.*;
import java.awt.geom.Path2D;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import model.User;
import model.UserProfile;
import util.ImageUtil;
import util.ProfileValidator;
import util.UserSession;

/**
 * UAS I - Halaman "Profil Saya".
 * Data diambil langsung dari session user yang sedang login (tanpa memilih dari tabel).
 * Bagian A: Edit Profil. Bagian B: Ganti Password.
 */
public class ProfilFrame extends JFrame {
    // Palet warna (selaras dengan DashboardFrame & LoginFrame)
    private static final Color COLOR_PLUM_DARK = new Color(136, 14, 79);
    private static final Color COLOR_MAROON_ACCENT = new Color(136, 14, 79);
    private static final Color COLOR_BG_SOFT_PURPLE = new Color(245, 238, 245);
    private static final Color COLOR_BORDER_PURPLE = new Color(216, 180, 200);
    private static final Color COLOR_TEXT_MUTED = new Color(110, 90, 105);
    private static final Color COLOR_READONLY_BG = new Color(236, 231, 242);
    private static final int UKURAN_PREVIEW = 150;

    private final UserDAO userDAO = new UserDAO();
    private UserProfile profil;

    // Informasi akun (read-only)
    private JTextField txtUsername;
    private JTextField txtRole;
    private JTextField txtStatus;

    // Data profil (editable)
    private JTextField txtNama;
    private JTextField txtEmail;
    private JTextField txtNoHp;
    private JLabel lblFoto;
    private JButton btnPilihFoto;
    private JButton btnHapusFoto;
    private JButton btnSimpan;

    // Ganti password
    private JPasswordField pwdLama;
    private JPasswordField pwdBaru;
    private JPasswordField pwdKonfirmasi;
    private JButton btnUbahPassword;

    // Foto yang sedang ditampilkan (belum tentu sudah disimpan ke database)
    private byte[] fotoSaatIni;

    public ProfilFrame() {
        this(true);
    }

    /** Konstruktor internal; muatDariDatabase=false dipakai untuk pengujian tampilan. */
    ProfilFrame(boolean muatDariDatabase) {
        initComponents();
        setLocationRelativeTo(null);
        if (muatDariDatabase) {
            muatProfilDariSession();
        }
    }

    // ------------------------------------------------------------------
    //  Tampilan
    // ------------------------------------------------------------------
    private void initComponents() {
        setTitle("Profil Saya - SIKURSUS Desktop");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(800, 640);
        setMinimumSize(new Dimension(760, 620));
        setLayout(new BorderLayout());
        getContentPane().setBackground(COLOR_BG_SOFT_PURPLE);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(COLOR_BG_SOFT_PURPLE);
        root.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        // Judul
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(COLOR_BG_SOFT_PURPLE);
        JLabel lblTitle = new JLabel("Profil Saya");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(COLOR_MAROON_ACCENT);
        JLabel lblSub = new JLabel("Kelola data profil dan password akun yang sedang login");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(COLOR_TEXT_MUTED);
        header.add(lblTitle);
        header.add(Box.createVerticalStrut(3));
        header.add(lblSub);
        root.add(header, BorderLayout.NORTH);

        // Isi: kartu profil (atas) + kartu password (bawah)
        JPanel body = new JPanel(new GridBagLayout());
        body.setBackground(COLOR_BG_SOFT_PURPLE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1;
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weighty = 1;
        gbc.insets = new Insets(0, 0, 12, 0);
        body.add(buatKartuProfil(), gbc);
        gbc.gridy = 1;
        gbc.weighty = 0;
        gbc.insets = new Insets(0, 0, 0, 0);
        body.add(buatKartuPassword(), gbc);
        root.add(body, BorderLayout.CENTER);

        add(root, BorderLayout.CENTER);
    }

    /** Bagian A: foto + username/role/status + nama/email/no. HP + tombol Simpan Perubahan. */
    private JPanel buatKartuProfil() {
        JPanel card = buatKartu("Bagian A - Edit Profil");
        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.anchor = GridBagConstraints.NORTHWEST;

        // Kolom kiri: foto profil
        JPanel panelFoto = new JPanel();
        panelFoto.setLayout(new BoxLayout(panelFoto, BoxLayout.Y_AXIS));
        panelFoto.setBackground(Color.WHITE);

        lblFoto = new JLabel("Belum ada foto", SwingConstants.CENTER);
        lblFoto.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblFoto.setForeground(COLOR_TEXT_MUTED);
        lblFoto.setOpaque(true);
        lblFoto.setBackground(COLOR_BG_SOFT_PURPLE);
        lblFoto.setBorder(BorderFactory.createLineBorder(COLOR_BORDER_PURPLE));
        Dimension d = new Dimension(UKURAN_PREVIEW, UKURAN_PREVIEW);
        lblFoto.setPreferredSize(d);
        lblFoto.setMinimumSize(d);
        lblFoto.setMaximumSize(d);
        lblFoto.setAlignmentX(Component.CENTER_ALIGNMENT);

        btnPilihFoto = buatTombol("Pilih Foto...", COLOR_PLUM_DARK);
        btnHapusFoto = buatTombol("Hapus Foto", COLOR_MAROON_ACCENT);
        btnPilihFoto.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnHapusFoto.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnPilihFoto.setMaximumSize(new Dimension(UKURAN_PREVIEW, 30));
        btnHapusFoto.setMaximumSize(new Dimension(UKURAN_PREVIEW, 30));

        panelFoto.add(lblFoto);
        panelFoto.add(Box.createVerticalStrut(8));
        panelFoto.add(btnPilihFoto);
        panelFoto.add(Box.createVerticalStrut(6));
        panelFoto.add(btnHapusFoto);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridheight = 7;
        gbc.insets = new Insets(5, 6, 5, 22);
        card.add(panelFoto, gbc);
        gbc.gridheight = 1;
        gbc.insets = new Insets(5, 6, 5, 6);

        txtUsername = buatField(false);
        txtRole = buatField(false);
        txtStatus = buatField(false);
        txtNama = buatField(true);
        txtEmail = buatField(true);
        txtNoHp = buatField(true);

        tambahBaris(card, gbc, 1, 0, "Username", txtUsername);
        tambahBaris(card, gbc, 1, 1, "Role", txtRole);
        tambahBaris(card, gbc, 1, 2, "Status Akun", txtStatus);
        tambahBaris(card, gbc, 1, 3, "Nama Lengkap", txtNama);
        tambahBaris(card, gbc, 1, 4, "Email", txtEmail);
        tambahBaris(card, gbc, 1, 5, "No. HP", txtNoHp);

        btnSimpan = buatTombol("Simpan Perubahan", COLOR_PLUM_DARK);
        btnSimpan.setPreferredSize(new Dimension(160, 32));
        gbc.gridx = 2;
        gbc.gridy = 6;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        gbc.insets = new Insets(10, 6, 5, 6);
        card.add(btnSimpan, gbc);

        btnPilihFoto.addActionListener(e -> pilihFoto());
        btnHapusFoto.addActionListener(e -> hapusFoto());
        btnSimpan.addActionListener(e -> simpanProfil());
        return card;
    }

    /** Bagian B: Password Lama, Password Baru, Konfirmasi Password Baru. */
    private JPanel buatKartuPassword() {
        JPanel card = buatKartu("Bagian B - Ganti Password");
        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.anchor = GridBagConstraints.WEST;

        pwdLama = buatPasswordField();
        pwdBaru = buatPasswordField();
        pwdKonfirmasi = buatPasswordField();

        tambahBaris(card, gbc, 0, 0, "Password Lama", buatPasswordPanel(pwdLama));
        tambahBaris(card, gbc, 0, 1, "Password Baru", buatPasswordPanel(pwdBaru));
        tambahBaris(card, gbc, 0, 2, "Konfirmasi Password Baru", buatPasswordPanel(pwdKonfirmasi));

        btnUbahPassword = buatTombol("Ubah Password", COLOR_MAROON_ACCENT);
        btnUbahPassword.setPreferredSize(new Dimension(160, 32));
        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        gbc.insets = new Insets(10, 6, 5, 6);
        card.add(btnUbahPassword, gbc);

        btnUbahPassword.addActionListener(e -> ubahPassword());
        return card;
    }

    private JPanel buatKartu(String judul) {
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(COLOR_BORDER_PURPLE),
                        " " + judul + " ",
                        javax.swing.border.TitledBorder.LEFT,
                        javax.swing.border.TitledBorder.TOP,
                        new Font("Segoe UI", Font.BOLD, 13),
                        COLOR_PLUM_DARK),
                BorderFactory.createEmptyBorder(8, 10, 10, 10)));
        return card;
    }

    /** Menambah satu baris "label + field". kolomLabel = indeks kolom GridBag untuk label. */
    private void tambahBaris(JPanel panel, GridBagConstraints gbc, int kolomLabel,
            int baris, String label, JComponent field) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lbl.setForeground(COLOR_PLUM_DARK);

        gbc.anchor = GridBagConstraints.WEST;
        gbc.gridx = kolomLabel;
        gbc.gridy = baris;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        panel.add(lbl, gbc);

        gbc.gridx = kolomLabel + 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        panel.add(field, gbc);
    }

    private JTextField buatField(boolean editable) {
        JTextField f = new JTextField(24);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setEditable(editable);
        f.setBackground(editable ? Color.WHITE : COLOR_READONLY_BG);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDER_PURPLE),
                BorderFactory.createEmptyBorder(4, 6, 4, 6)));
        return f;
    }

    private JPasswordField buatPasswordField() {
        JPasswordField f = new JPasswordField(24);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDER_PURPLE),
                BorderFactory.createEmptyBorder(4, 6, 4, 6)));
        return f;
    }

    /**
     * Membungkus JPasswordField dengan tombol ikon mata di sisi kanan.
     * Klik ikon untuk menampilkan / menyembunyikan password yang diketik.
     */
    private JPanel buatPasswordPanel(final JPasswordField field) {
        final char echoAsli = field.getEchoChar();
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

    private JButton buatTombol(String teks, Color warna) {
        JButton b = new JButton(teks);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setBackground(warna);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        return b;
    }

    // ------------------------------------------------------------------
    //  Memuat data dari session
    // ------------------------------------------------------------------
    private void muatProfilDariSession() {
        User sesi = UserSession.getCurrentUser();
        if (sesi == null) {
            JOptionPane.showMessageDialog(this,
                    "Session tidak ditemukan. Silakan login ulang.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            SwingUtilities.invokeLater(this::dispose);
            return;
        }
        try {
            UserProfile dariDb = userDAO.findProfileById(sesi.getIdUser());
            if (dariDb == null) {
                JOptionPane.showMessageDialog(this,
                        "Data user tidak ditemukan di database.",
                        "Peringatan", JOptionPane.WARNING_MESSAGE);
                SwingUtilities.invokeLater(this::dispose);
                return;
            }
            tampilkanProfil(dariDb);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Tidak dapat mengakses database: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Menampilkan data profil ke komponen form. */
    void tampilkanProfil(UserProfile p) {
        this.profil = p;
        txtUsername.setText(p.getUsername());
        txtRole.setText(p.getRole());
        txtStatus.setText(p.getStatusAkun());
        txtNama.setText(p.getNamaLengkap() == null ? "" : p.getNamaLengkap());
        txtEmail.setText(p.getEmail() == null ? "" : p.getEmail());
        txtNoHp.setText(p.getNoHp() == null ? "" : p.getNoHp());
        fotoSaatIni = p.getFotoProfil();
        tampilkanFoto();
    }

    private void tampilkanFoto() {
        ImageIcon icon = ImageUtil.toIcon(fotoSaatIni, UKURAN_PREVIEW - 2);
        if (icon == null) {
            lblFoto.setIcon(null);
            lblFoto.setText("Belum ada foto");
        } else {
            lblFoto.setText(null);
            lblFoto.setIcon(icon);
        }
        btnHapusFoto.setEnabled(icon != null);
    }

    // ------------------------------------------------------------------
    //  Bagian A - Edit Profil
    // ------------------------------------------------------------------
    private void pilihFoto() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Pilih Foto Profil");
        chooser.setFileFilter(new FileNameExtensionFilter(
                "Gambar (JPG, PNG, GIF)", "jpg", "jpeg", "png", "gif"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        try {
            fotoSaatIni = ImageUtil.toProfilePng(file);
            tampilkanFoto();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Foto Tidak Valid", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void hapusFoto() {
        fotoSaatIni = null;
        tampilkanFoto();
    }

    private void simpanProfil() {
        if (profil == null) {
            return;
        }
        String nama = txtNama.getText().trim();
        String email = txtEmail.getText().trim();
        String noHp = txtNoHp.getText().trim();

        String error = ProfileValidator.validateProfile(nama, email, noHp);
        if (error != null) {
            JOptionPane.showMessageDialog(this, error,
                    "Validasi Profil", JOptionPane.WARNING_MESSAGE);
            return;
        }

        profil.setNamaLengkap(nama);
        profil.setEmail(email);
        profil.setNoHp(noHp);
        profil.setFotoProfil(fotoSaatIni);

        try {
            if (userDAO.updateProfile(profil)) {
                // Muat ulang dari database agar terlihat bahwa data benar-benar tersimpan.
                UserProfile terbaru = userDAO.findProfileById(profil.getIdUser());
                if (terbaru != null) {
                    tampilkanProfil(terbaru);
                }
                JOptionPane.showMessageDialog(this,
                        "Profil berhasil diperbarui.",
                        "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Profil tidak berhasil disimpan.",
                        "Gagal", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal menyimpan profil: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ------------------------------------------------------------------
    //  Bagian B - Ganti Password
    // ------------------------------------------------------------------
    private void ubahPassword() {
        if (profil == null) {
            return;
        }
        char[] lama = pwdLama.getPassword();
        char[] baru = pwdBaru.getPassword();
        char[] konfirmasi = pwdKonfirmasi.getPassword();
        try {
            // 1. Periksa password lama
            if (lama.length == 0) {
                JOptionPane.showMessageDialog(this,
                        "Password lama wajib diisi!",
                        "Validasi", JOptionPane.WARNING_MESSAGE);
                pwdLama.requestFocus();
                return;
            }
            if (!userDAO.verifyPassword(profil.getIdUser(), lama)) {
                JOptionPane.showMessageDialog(this,
                        "Password lama salah.",
                        "Validasi Password", JOptionPane.WARNING_MESSAGE);
                pwdLama.requestFocus();
                return;
            }
            // 2. Validasi password baru (kosong / konfirmasi beda / sama dengan lama)
            String error = ProfileValidator.validatePasswordChange(lama, baru, konfirmasi);
            if (error != null) {
                JOptionPane.showMessageDialog(this, error,
                        "Validasi Password", JOptionPane.WARNING_MESSAGE);
                return;
            }
            // 3. Hash password baru lalu perbarui database
            if (userDAO.updatePassword(profil.getIdUser(), baru)) {
                pwdLama.setText("");
                pwdBaru.setText("");
                pwdKonfirmasi.setText("");
                JOptionPane.showMessageDialog(this,
                        "Password berhasil diubah.\n"
                        + "Gunakan password baru saat login berikutnya.",
                        "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Password tidak berhasil diubah.",
                        "Gagal", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal mengubah password: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(lama, '\0');
            Arrays.fill(baru, '\0');
            Arrays.fill(konfirmasi, '\0');
        }
    }
}