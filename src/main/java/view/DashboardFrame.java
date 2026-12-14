package view;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.net.URL;
import javax.swing.*;
import model.User;
import report.ReportService;
import util.UserSession;
import util.WindowManager;

public class DashboardFrame extends JFrame {
    // Palet warna: Ungu elegan dengan aksen Maroon
    private static final Color COLOR_PLUM_DARK = new Color(136, 14, 79);
    private static final Color COLOR_MAROON_ACCENT = new Color(136, 14, 79);
    private static final Color COLOR_BG_SOFT_PURPLE = new Color(245, 238, 245);
    private static final Color COLOR_BORDER_PURPLE = new Color(216, 180, 200);
    private static final Color COLOR_SEPARATOR_PURPLE = new Color(216, 204, 230);
    private static final Color COLOR_TEXT_MUTED = new Color(110, 90, 105);

    private JLabel lblUser;
    private JLabel lblRole;

    private JMenu menuMaster;
    private JMenu menuTransaksi;
    private JMenu menuLaporan;
    private JMenu menuAkun;
    private JMenu menuKeluar;

    private JMenuItem miPeserta;
    private JMenuItem miInstruktur;
    private JMenuItem miKursus;
    private JMenuItem miKelas;

    private JMenuItem miPendaftaran;
    private JMenuItem miPembayaran;
    private JMenuItem miKehadiran;

    private JMenuItem miLaporanPeserta;
    private JMenuItem miLaporanPendaftaran;
    private JMenuItem miLaporanPembayaran;

    private JMenuItem miProfilSaya;

    private JMenuItem miLogout;
    private JMenuItem miTutup;

    public DashboardFrame() {
        initComponents();
        setLocationRelativeTo(null);
        applySession();
    }

    private void initComponents() {
        setTitle("Dashboard - SIKURSUS Desktop");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(750, 500);
        setLayout(new BorderLayout());

        // 1. Menu Bar di Atas dengan Warna Ungu Plum
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(COLOR_PLUM_DARK);
        menuBar.setOpaque(true);
        menuBar.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, COLOR_MAROON_ACCENT));

        // Menu Master
        menuMaster = new JMenu("Master");
        menuMaster.setForeground(Color.WHITE);
        miPeserta = new JMenuItem("Peserta");
        miInstruktur = new JMenuItem("Instruktur");
        miKursus = new JMenuItem("Kursus");
        miKelas = new JMenuItem("Kelas");

        // === BAGIAN PERUBAHAN ICON & PADDING TEKS ===
        miPeserta.setIcon(loadIcon("/icons/peserta.png"));
        miInstruktur.setIcon(loadIcon("/icons/instruktur.png"));
        miKursus.setIcon(loadIcon("/icons/kursus.png"));
        miKelas.setIcon(loadIcon("/icons/kelas.png"));

        miPeserta.setIconTextGap(10);
        miInstruktur.setIconTextGap(10);
        miKursus.setIconTextGap(10);
        miKelas.setIconTextGap(10);
        // ============================================

        menuMaster.add(miPeserta);
        menuMaster.add(miInstruktur);
        menuMaster.add(miKursus);
        menuMaster.add(miKelas);
        menuBar.add(menuMaster);

        // Menu Transaksi
        menuTransaksi = new JMenu("Transaksi");
        menuTransaksi.setForeground(Color.WHITE);
        miPendaftaran = new JMenuItem("Pendaftaran");
        miPembayaran = new JMenuItem("Pembayaran");
        miKehadiran = new JMenuItem("Kehadiran");
        menuTransaksi.add(miPendaftaran);
        menuTransaksi.add(miPembayaran);
        menuTransaksi.add(miKehadiran);
        menuBar.add(menuTransaksi);

        // Menu Laporan
        menuLaporan = new JMenu("Laporan");
        menuLaporan.setForeground(Color.WHITE);
        miLaporanPeserta = new JMenuItem("Laporan Peserta");
        miLaporanPendaftaran = new JMenuItem("Laporan Pendaftaran");
        miLaporanPembayaran = new JMenuItem("Laporan Pembayaran");
        menuLaporan.add(miLaporanPeserta);
        menuLaporan.add(miLaporanPendaftaran);
        menuLaporan.add(miLaporanPembayaran);
        menuBar.add(menuLaporan);

        // Menu Akun (UAS I - Fitur User Profile)
        menuAkun = new JMenu("Akun");
        menuAkun.setForeground(Color.WHITE);
        miProfilSaya = new JMenuItem("Profil Saya");
        miProfilSaya.setBackground(Color.WHITE);
        miProfilSaya.setOpaque(true);
        menuAkun.add(miProfilSaya);
        menuBar.add(menuAkun);

        // Menu Keluar
        menuKeluar = new JMenu("Keluar");
        menuKeluar.setForeground(Color.WHITE);
        miLogout = new JMenuItem("Logout");
        miTutup = new JMenuItem("Tutup Aplikasi");
        menuKeluar.add(miLogout);
        menuKeluar.addSeparator();
        menuKeluar.add(miTutup);
        menuBar.add(menuKeluar);

        Color maroon = new Color(136, 14, 79);
        menuBar.remove(menuAkun);
        menuBar.setBackground(maroon);
        menuBar.setBorder(BorderFactory.createEmptyBorder());
        for (java.awt.Component m : menuBar.getComponents()) {
            m.setFont(new Font("Segoe UI", Font.BOLD, 14));
            ((JMenu) m).setMargin(new java.awt.Insets(6, 14, 6, 14));
        }
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(maroon);
        header.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        header.add(label("<html><font size=5>SIKURSUS</font><br>Desktop Edition</html>", 11, Color.WHITE), BorderLayout.WEST);
        JPanel tengah = new JPanel(new GridBagLayout());
        tengah.setOpaque(false);
        tengah.add(menuBar);
        header.add(tengah);

        lblUser = label("admin", 13, Color.WHITE);
        lblRole = label("Role: ADMIN", 11, Color.WHITE);
        lblFoto = new JLabel();
        JPanel nama = new JPanel(new java.awt.GridLayout(2, 1));
        nama.setOpaque(false);
        nama.add(lblUser);
        nama.add(lblRole);
        JPanel profil = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        profil.setOpaque(false);
        profil.add(nama);
        profil.add(lblFoto);
        profil.setToolTipText("Profil Saya");
        profil.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                WindowManager.open(ProfilFrame.class, ProfilFrame::new);
            }
        });
        header.add(profil, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel panelOuterWrapper = new JPanel(new BorderLayout(0, 16));
        panelOuterWrapper.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        panelOuterWrapper.setBackground(new Color(247, 243, 245));

        JPanel banner = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(java.awt.Graphics g) {
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                g2.setPaint(new java.awt.GradientPaint(0, 0, maroon, getWidth(), 0, new Color(170, 40, 95)));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
            }
        };
        banner.setOpaque(false);
        banner.setBorder(BorderFactory.createEmptyBorder(24, 26, 24, 26));
        lblSambut = label("Selamat datang kembali", 22, Color.WHITE);
        lblMode = label("", 12, maroon);
        lblMode.setOpaque(true);
        lblMode.setBackground(Color.WHITE);
        lblMode.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        JPanel teks = new JPanel(new java.awt.GridLayout(2, 1, 0, 6));
        teks.setOpaque(false);
        teks.add(lblSambut);
        teks.add(label("Kelola data master, transaksi kursus, dan laporan SIKURSUS Desktop dari satu layar.", 12, Color.WHITE));
        banner.add(teks);
        JPanel kanan = new JPanel(new GridBagLayout());
        kanan.setOpaque(false);
        kanan.add(lblMode);
        banner.add(kanan, BorderLayout.EAST);
        panelOuterWrapper.add(banner, BorderLayout.NORTH);

        lblAkses = label("", 18, maroon);
        lblStatus = label("", 18, maroon);
        JPanel kartu = new JPanel(new java.awt.GridLayout(1, 3, 16, 0));
        kartu.setOpaque(false);
        kartu.add(kotak(maroon, label("HAK AKSES MENU", 11, Color.GRAY), lblAkses, label("Master, Transaksi, Laporan & Profil", 12, Color.GRAY)));
        kartu.add(kotak(maroon, label("STATUS PENGGUNA", 11, Color.GRAY), lblStatus, label("Terhubung lewat UserSession", 12, Color.GRAY)));
        kartu.add(kotak(maroon, label("PUSAT LAPORAN", 11, Color.GRAY), label("3 Jenis Laporan", 18, maroon), label("Peserta, Pendaftaran & Pembayaran", 12, Color.GRAY)));
        JPanel bawah = new JPanel(new java.awt.GridLayout(1, 2, 16, 0));
        bawah.setOpaque(false);
        bawah.add(kotak(Color.LIGHT_GRAY, label("Struktur Menu Utama", 14, maroon),
                label("Master: Peserta, Instruktur, Kursus, dan Kelas.", 12, Color.DARK_GRAY),
                label("Transaksi: Pendaftaran, Pembayaran, dan Kehadiran.", 12, Color.DARK_GRAY),
                label("Laporan & Profil: Cetak laporan dan pengaturan akun aktif.", 12, Color.DARK_GRAY)));
        bawah.add(kotak(Color.LIGHT_GRAY, label("Panduan Singkat Penggunaan", 14, maroon),
                label("Langkah 1: Lengkapi data Instruktur, Kursus, dan Kelas.", 12, Color.DARK_GRAY),
                label("Langkah 2: Daftarkan peserta, lalu catat pembayaran.", 12, Color.DARK_GRAY),
                label("Langkah 3: Klik foto profil untuk melihat Profil Saya.", 12, Color.DARK_GRAY)));
        JPanel isi = new JPanel(new BorderLayout(0, 16));
        isi.setOpaque(false);
        isi.add(kartu, BorderLayout.NORTH);
        isi.add(bawah);
        panelOuterWrapper.add(isi);
        add(panelOuterWrapper, BorderLayout.CENTER);
        setSize(960, 660);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowActivated(java.awt.event.WindowEvent e) { muatFoto(); }
        });

        // Popup Menu Klik Kanan pada Area Dashboard
        JPopupMenu popupDashboard = new JPopupMenu();
        JMenuItem miTentang = new JMenuItem("Tentang Aplikasi");
        JMenuItem miRefresh = new JMenuItem("Refresh");
        popupDashboard.add(miTentang);
        popupDashboard.add(miRefresh);
        panelOuterWrapper.setComponentPopupMenu(popupDashboard);

        // Memperbaiki background menu item
        Color menuBgColor = Color.WHITE;
        miPeserta.setBackground(menuBgColor); miPeserta.setOpaque(true);
        miInstruktur.setBackground(menuBgColor); miInstruktur.setOpaque(true);
        miKursus.setBackground(menuBgColor); miKursus.setOpaque(true);
        miKelas.setBackground(menuBgColor); miKelas.setOpaque(true);

        // Event Listeners Navigasi
        miPeserta.addActionListener(e -> WindowManager.open(MasterPeserta.class, MasterPeserta::new));
        miInstruktur.addActionListener(e -> WindowManager.open(InstrukturFrame.class, InstrukturFrame::new));
        miKursus.addActionListener(e -> WindowManager.open(KursusFrame.class, KursusFrame::new));
        miKelas.addActionListener(e -> WindowManager.open(KelasFrame.class, KelasFrame::new));

        miPendaftaran.addActionListener(e -> WindowManager.open(PendaftaranFrame.class, PendaftaranFrame::new));
        miPembayaran.addActionListener(e -> WindowManager.open(PembayaranFrame.class, PembayaranFrame::new));
        miKehadiran.addActionListener(e -> WindowManager.open(KehadiranFrame.class, KehadiranFrame::new));
        miLaporanPeserta.addActionListener(e -> ReportService.tampilkanLaporanPeserta());
        miLaporanPendaftaran.addActionListener(e -> bukaLaporanPendaftaran());
        miLaporanPembayaran.addActionListener(e -> bukaLaporanPembayaran());

        miProfilSaya.addActionListener(e -> WindowManager.open(ProfilFrame.class, ProfilFrame::new));
        miLogout.addActionListener(this::miLogoutActionPerformed);
        miTutup.addActionListener(this::miTutupActionPerformed);
        miTentang.addActionListener(e -> JOptionPane.showMessageDialog(this, "SIKURSUS Desktop\nProject PBO Program Studi Informatika"));
        miRefresh.addActionListener(e -> JOptionPane.showMessageDialog(this, "Dashboard berhasil direfresh."));
    }

    private void bukaLaporanPendaftaran() {
        String idStr = JOptionPane.showInputDialog(
                this,
                "Masukkan ID Pendaftaran (angka):",
                "1"
        );
        if (idStr == null) {
            return;
        }

        idStr = idStr.trim();
        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "ID Pendaftaran wajib diisi berupa angka.",
                    "Validasi ID",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Integer idPendaftaran;
        try {
            idPendaftaran = Integer.valueOf(idStr);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "ID Pendaftaran harus berupa angka bulat (contoh: 1, 2, 3, 4).",
                    "Format ID Salah",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        ReportService.cetakPendaftaran(idPendaftaran);
    }

    private void bukaLaporanPembayaran() {
        String awalStr = JOptionPane.showInputDialog(
                this,
                "Masukkan Tanggal Awal (yyyy-MM-dd):",
                "2026-11-01"
        );
        if (awalStr == null) {
            return;
        }

        String akhirStr = JOptionPane.showInputDialog(
                this,
                "Masukkan Tanggal Akhir (yyyy-MM-dd):",
                "2026-11-30"
        );
        if (akhirStr == null) {
            return;
        }

        awalStr = awalStr.trim();
        akhirStr = akhirStr.trim();

        if (awalStr.isEmpty() || akhirStr.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Tanggal awal dan tanggal akhir wajib diisi (format yyyy-MM-dd).",
                    "Validasi Tanggal",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        java.sql.Date tanggalAwal;
        java.sql.Date tanggalAkhir;
        try {
            tanggalAwal = java.sql.Date.valueOf(awalStr);
            tanggalAkhir = java.sql.Date.valueOf(akhirStr);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Format tanggal harus yyyy-MM-dd (contoh: 2026-11-01).",
                    "Format Tanggal Salah",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (tanggalAwal.after(tanggalAkhir)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Tanggal awal tidak boleh setelah tanggal akhir.",
                    "Validasi Rentang Tanggal",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        ReportService.cetakPembayaran(tanggalAwal, tanggalAkhir);
    }

    private ImageIcon loadIcon(String path) {
        URL url = getClass().getResource(path);
        if (url == null) {
            System.err.println("Icon tidak ditemukan: " + path);
            return null;
        }

        ImageIcon originalIcon = new ImageIcon(url);

        int targetWidth = 40;
        int targetHeight = 20;

        Image scaledImage = originalIcon.getImage().getScaledInstance(targetWidth, targetHeight, Image.SCALE_SMOOTH);
        return new ImageIcon(scaledImage);
    }

    private JLabel lblFoto, lblSambut, lblMode, lblAkses, lblStatus;

    private static JLabel label(String teks, int ukuran, Color warna) {
        JLabel l = new JLabel(teks);
        l.setFont(new Font("Segoe UI", ukuran > 12 ? Font.BOLD : Font.PLAIN, ukuran));
        l.setForeground(warna);
        return l;
    }

    private static JPanel kotak(Color garis, JLabel... baris) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(garis),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)));
        for (JLabel l : baris) {
            p.add(l);
            p.add(Box.createVerticalStrut(8));
        }
        return p;
    }

    private void muatFoto() {
        User user = UserSession.getCurrentUser();
        if (user == null) return;
        try {
            byte[] foto = new dao.UserDAO().findProfileById(user.getIdUser()).getFotoProfil();
            if (foto != null) lblFoto.setIcon(util.ImageUtil.toIcon(foto, 44));
        } catch (Exception ex) {
            System.err.println("Foto profil tidak dimuat: " + ex.getMessage());
        }
    }

    private void applySession() {
        User user = UserSession.getCurrentUser();
        if (user == null) {
            JOptionPane.showMessageDialog(this, "Session tidak ditemukan. Silakan login ulang.");
            dispose();
            SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
            return;
        }
        lblUser.setText(user.getUsername());
        lblSambut.setText("Selamat datang kembali, " + user.getUsername());
        lblStatus.setText("Online (" + user.getUsername() + ")");
        lblMode.setText("MODE " + user.getRole());
        lblAkses.setText(user.isAdmin() ? "Penuh (Admin)" : "Terbatas (Operator)");
        lblRole.setText("Role: " + user.getRole());
        boolean admin = user.isAdmin();
        miInstruktur.setEnabled(admin);
        miKursus.setEnabled(admin);
        miKelas.setEnabled(admin);
        miPeserta.setEnabled(true);
        menuTransaksi.setEnabled(true);
        menuLaporan.setEnabled(true);
    }

    private void miLogoutActionPerformed(ActionEvent evt) {
        int pilihan = JOptionPane.showConfirmDialog(this, "Logout dari aplikasi?", "Konfirmasi Logout", JOptionPane.YES_NO_OPTION);
        if (pilihan == JOptionPane.YES_OPTION) {
            WindowManager.closeAll();
            UserSession.clear();
            dispose();
            SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
        }
    }

    private void miTutupActionPerformed(ActionEvent evt) {
        int pilihan = JOptionPane.showConfirmDialog(this, "Tutup aplikasi SIKURSUS?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (pilihan == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }
}