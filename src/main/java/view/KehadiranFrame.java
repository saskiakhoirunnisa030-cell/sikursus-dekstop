package view;

import dao.KehadiranDAO;
import java.awt.*;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import model.Kehadiran;
import model.PendaftarItem;

/** Halaman Kehadiran: mencatat kehadiran peserta pada setiap pertemuan kelas. */
public class KehadiranFrame extends JFrame {

    // Palet warna sama dengan PembayaranFrame
    private static final Color PLUM_DARK = new Color(136, 14, 79);
    private static final Color PLUM_MID = new Color(173, 20, 87);
    private static final Color MAROON = new Color(136, 14, 79);
    private static final Color BG_SOFT = new Color(245, 238, 245);
    private static final Color BORDER = new Color(216, 180, 200);
    private static final Color MUTED = new Color(110, 90, 105);

    private static final String[] STATUS = {"HADIR", "IZIN", "SAKIT", "ALPA"};
    private static final String[] KOLOM = {
        "ID", "Pendaftaran", "Peserta", "Kelas", "Pertemuan", "Tanggal", "Status", "Keterangan"
    };

    private final KehadiranDAO dao = new KehadiranDAO();

    private final DefaultTableModel model = new DefaultTableModel(KOLOM, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int c) {
            return (c == 0 || c == 1 || c == 4) ? Integer.class : String.class;
        }
    };

    private List<Kehadiran> dataTabel = new ArrayList<>();

    private final JComboBox<PendaftarItem> cmbPendaftar = new JComboBox<>();
    private final JTextField txtPertemuan = new JTextField();
    private final JTextField txtTanggal = new JTextField();
    private final JComboBox<String> cmbStatus = new JComboBox<>(STATUS);
    private final JTextField txtKeterangan = new JTextField();
    private final JTextField txtCari = new JTextField(20);
    private final JTable tabel = new JTable(model);
    private final JLabel lblJumlah = new JLabel(" ");

    public KehadiranFrame() {
        initComponents();
        setLocationRelativeTo(null);
        try {
            dao.pastikanTabel();
        } catch (SQLException ex) {
            pesanDatabase("Tidak dapat menyiapkan tabel kehadiran", ex);
        }
        muatPendaftar();
        resetForm();
        muatData();
    }

    private void initComponents() {
        setTitle("Kehadiran Peserta - SIKURSUS Desktop");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(1000, 680);
        setMinimumSize(new Dimension(860, 560));

        JLabel judul = new JLabel("Kehadiran Peserta", SwingConstants.CENTER);
        judul.setFont(new Font("Segoe UI", Font.BOLD, 22));
        judul.setForeground(Color.WHITE);
        judul.setOpaque(true);
        judul.setBackground(PLUM_DARK);
        judul.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        add(judul, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setBackground(BG_SOFT);
        body.setBorder(BorderFactory.createEmptyBorder(14, 20, 16, 20));
        body.add(buatPanelForm(), BorderLayout.NORTH);
        body.add(buatPanelData(), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
    }

    private JPanel buatPanelForm() {
        JPanel kartu = kartu("Form Kehadiran");

        JPanel isian = new JPanel(new GridBagLayout());
        isian.setBackground(Color.WHITE);
        tambahBaris(isian, 0, "Peserta / Pendaftaran", cmbPendaftar);
        tambahBaris(isian, 1, "Pertemuan ke-", txtPertemuan);
        tambahBaris(isian, 2, "Tanggal (yyyy-MM-dd)", txtTanggal);
        tambahBaris(isian, 3, "Status", cmbStatus);
        tambahBaris(isian, 4, "Keterangan", txtKeterangan);
        kartu.add(isian, BorderLayout.CENTER);

        JButton btnSimpan = tombol("Simpan", PLUM_DARK);
        JButton btnUbah = tombol("Ubah", PLUM_MID);
        JButton btnHapus = tombol("Hapus", MAROON);
        JButton btnReset = tombol("Reset", MUTED);
        btnSimpan.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnReset.addActionListener(e -> {
            muatPendaftar();
            resetForm();
            txtCari.setText("");
            muatData();
        });

        JPanel baris = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        baris.setBackground(Color.WHITE);
        baris.add(btnSimpan);
        baris.add(btnUbah);
        baris.add(btnHapus);
        baris.add(btnReset);
        kartu.add(baris, BorderLayout.SOUTH);
        return kartu;
    }

    private JPanel buatPanelData() {
        JPanel kartu = kartu("Data Kehadiran");

        JButton btnCari = tombol("Cari", PLUM_MID);
        btnCari.addActionListener(e -> muatData());
        txtCari.addActionListener(e -> muatData());
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bar.setBackground(Color.WHITE);
        bar.add(new JLabel("Cari (peserta / kelas / status)"));
        bar.add(txtCari);
        bar.add(btnCari);
        kartu.add(bar, BorderLayout.NORTH);

        tabel.setRowHeight(28);
        tabel.setAutoCreateRowSorter(true);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setSelectionBackground(BORDER);
        tabel.setGridColor(BORDER);
        tabel.setFillsViewportHeight(true);
        JTableHeader th = tabel.getTableHeader();
        th.setFont(new Font("Segoe UI", Font.BOLD, 13));
        th.setReorderingAllowed(false);
        int[] lebar = {50, 90, 180, 90, 90, 100, 80, 220};
        for (int i = 0; i < lebar.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }
        DefaultTableCellRenderer tengah = new DefaultTableCellRenderer();
        tengah.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i : new int[]{0, 1, 4}) {
            tabel.getColumnModel().getColumn(i).setCellRenderer(tengah);
        }
        // Klik baris tabel -> isi form
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Kehadiran k = terpilih();
                if (k != null) {
                    isiForm(k);
                }
            }
        });
        kartu.add(new JScrollPane(tabel), BorderLayout.CENTER);
        kartu.add(lblJumlah, BorderLayout.SOUTH);
        return kartu;
    }

    private JPanel kartu(String judul) {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(BorderFactory.createLineBorder(BORDER), judul,
                        TitledBorder.LEFT, TitledBorder.TOP,
                        new Font("Segoe UI", Font.BOLD, 13), MAROON),
                BorderFactory.createEmptyBorder(6, 12, 10, 12)));
        return p;
    }

    private void tambahBaris(JPanel panel, int baris, String teks, JComponent isi) {
        JLabel label = new JLabel(teks);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(PLUM_DARK);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = baris;
        g.anchor = GridBagConstraints.WEST;
        g.insets = new Insets(4, 0, 4, 30);
        panel.add(label, g);

        isi.setPreferredSize(new Dimension(300, 30));
        g.gridx = 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(4, 0, 4, 0);
        panel.add(isi, g);
    }

    private JButton tombol(String teks, Color warna) {
        JButton b = new JButton(teks);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setBackground(warna);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(110, 34));
        return b;
    }

    // ----- Data -----
    private void muatPendaftar() {
        try {
            cmbPendaftar.removeAllItems();
            for (PendaftarItem item : dao.findDaftarPendaftar()) {
                cmbPendaftar.addItem(item);
            }
        } catch (SQLException ex) {
            pesanDatabase("Tidak dapat memuat daftar pendaftar", ex);
        }
    }

    private void muatData() {
        model.setRowCount(0);
        dataTabel = new ArrayList<>();
        try {
            dataTabel = dao.findAll(txtCari.getText());
            for (Kehadiran k : dataTabel) {
                model.addRow(new Object[]{
                    k.getIdKehadiran(), k.getIdPendaftaran(), k.getNamaPeserta(),
                    k.getNamaKelas(), k.getPertemuan(), String.valueOf(k.getTanggal()),
                    k.getStatus(), k.getKeterangan() == null ? "" : k.getKeterangan()
                });
            }
            lblJumlah.setText("Total " + dataTabel.size() + " data kehadiran.");
        } catch (SQLException ex) {
            lblJumlah.setText(" ");
            pesanDatabase("Tidak dapat memuat data kehadiran", ex);
        }
    }

    private Kehadiran terpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            return null;
        }
        int i = tabel.convertRowIndexToModel(baris);
        return i < dataTabel.size() ? dataTabel.get(i) : null;
    }

    private void isiForm(Kehadiran k) {
        for (int i = 0; i < cmbPendaftar.getItemCount(); i++) {
            if (cmbPendaftar.getItemAt(i).getIdPendaftaran() == k.getIdPendaftaran()) {
                cmbPendaftar.setSelectedIndex(i);
                break;
            }
        }
        txtPertemuan.setText(String.valueOf(k.getPertemuan()));
        txtTanggal.setText(String.valueOf(k.getTanggal()));
        cmbStatus.setSelectedItem(k.getStatus());
        txtKeterangan.setText(k.getKeterangan() == null ? "" : k.getKeterangan());
    }

    private void resetForm() {
        tabel.clearSelection();
        if (cmbPendaftar.getItemCount() > 0) {
            cmbPendaftar.setSelectedIndex(0);
        }
        txtPertemuan.setText("");
        txtTanggal.setText(LocalDate.now().toString());
        cmbStatus.setSelectedIndex(0);
        txtKeterangan.setText("");
        txtPertemuan.requestFocus();
    }

    // ----- Validasi -----
    /** Mengembalikan null (dengan pesan peringatan) jika isian tidak valid. */
    private Kehadiran bacaForm(int idKehadiran) {
        PendaftarItem pendaftar = (PendaftarItem) cmbPendaftar.getSelectedItem();
        if (pendaftar == null) {
            peringatan("Pilih peserta / pendaftaran terlebih dahulu.");
            return null;
        }
        String teks = txtPertemuan.getText().trim();
        if (!teks.matches("\\d{1,3}") || Integer.parseInt(teks) < 1) {
            peringatan("Pertemuan harus berupa angka 1 sampai 999.");
            txtPertemuan.requestFocus();
            return null;
        }
        Date tanggal;
        try {
            tanggal = Date.valueOf(LocalDate.parse(txtTanggal.getText().trim()));
        } catch (DateTimeParseException ex) {
            peringatan("Tanggal tidak valid. Gunakan format yyyy-MM-dd, contoh: 2026-12-08.");
            txtTanggal.requestFocus();
            return null;
        }
        String keterangan = txtKeterangan.getText().trim();
        if (keterangan.length() > 255) {
            peringatan("Keterangan maksimal 255 karakter.");
            txtKeterangan.requestFocus();
            return null;
        }
        return new Kehadiran(idKehadiran, pendaftar.getIdPendaftaran(), Integer.parseInt(teks),
                tanggal, (String) cmbStatus.getSelectedItem(), keterangan);
    }

    private boolean duplikat(Kehadiran k) throws SQLException {
        if (dao.sudahAda(k.getIdPendaftaran(), k.getPertemuan(), k.getIdKehadiran())) {
            peringatan("Kehadiran peserta ini pada pertemuan ke-" + k.getPertemuan()
                    + " sudah dicatat.");
            return true;
        }
        return false;
    }

    // ----- Aksi tombol -----
    private void simpan() {
        Kehadiran k = bacaForm(0);
        if (k == null) {
            return;
        }
        try {
            if (duplikat(k)) {
                return;
            }
            dao.simpan(k);
            informasi("Data kehadiran berhasil disimpan.");
            muatData();
            resetForm();
        } catch (SQLException ex) {
            pesanDatabase("Gagal menyimpan kehadiran", ex);
        }
    }

    private void ubah() {
        Kehadiran lama = terpilih();
        if (lama == null) {
            peringatan("Pilih satu data pada tabel yang akan diubah.");
            return;
        }
        Kehadiran k = bacaForm(lama.getIdKehadiran());
        if (k == null) {
            return;
        }
        try {
            if (duplikat(k)) {
                return;
            }
            if (dao.ubah(k)) {
                informasi("Data kehadiran berhasil diubah.");
            } else {
                peringatan("Data kehadiran tidak ditemukan.");
            }
            muatData();
            resetForm();
        } catch (SQLException ex) {
            pesanDatabase("Gagal mengubah kehadiran", ex);
        }
    }

    private void hapus() {
        Kehadiran k = terpilih();
        if (k == null) {
            peringatan("Pilih satu data pada tabel yang akan dihapus.");
            return;
        }
        int jawab = JOptionPane.showConfirmDialog(this,
                "Hapus kehadiran " + k.getNamaPeserta() + " pertemuan ke-" + k.getPertemuan() + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (dao.hapus(k.getIdKehadiran())) {
                informasi("Data kehadiran berhasil dihapus.");
            } else {
                peringatan("Data kehadiran tidak ditemukan.");
            }
            muatData();
            resetForm();
        } catch (SQLException ex) {
            pesanDatabase("Gagal menghapus kehadiran", ex);
        }
    }

    private void peringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }

    private void informasi(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    private void pesanDatabase(String awalan, SQLException ex) {
        JOptionPane.showMessageDialog(this, awalan + ": " + ex.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
    }
}
