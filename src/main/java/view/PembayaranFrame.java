package view;

import dao.PembayaranDAO;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import model.PendaftarItem;
import model.Pembayaran;
import report.ReportService;

/**
 * Halaman Transaksi Pembayaran.
 * Form (Pendaftar, Tanggal, Nominal, Metode, Status) + tombol Simpan / Ubah /
 * Hapus / Reset, pencarian, tabel data, serta cetak laporan (semua, periode)
 * dan kuitansi per transaksi lewat JasperReports.
 */
public class PembayaranFrame extends JFrame {

    // Palet warna (selaras dengan DashboardFrame & LoginFrame)
    private static final Color COLOR_PLUM_DARK = new Color(74, 24, 92);
    private static final Color COLOR_PLUM_MID = new Color(112, 48, 140);
    private static final Color COLOR_MAROON_ACCENT = new Color(122, 20, 56);
    private static final Color COLOR_BG_SOFT_PURPLE = new Color(244, 239, 250);
    private static final Color COLOR_BORDER_PURPLE = new Color(196, 178, 214);
    private static final Color COLOR_TEXT_MUTED = new Color(102, 88, 118);

    private static final String[] METODE = {"TUNAI", "TRANSFER", "QRIS"};
    private static final String[] STATUS = {"MENUNGGU", "LUNAS", "BATAL"};

    private static final String[] KOLOM = {
        "ID", "Pendaftaran", "Peserta", "Kelas", "Tanggal", "Nominal", "Metode", "Status"
    };
    private static final int KOLOM_ID = 0;
    private static final int KOLOM_PENDAFTARAN = 1;
    private static final int KOLOM_NOMINAL = 5;

    private final PembayaranDAO dao = new PembayaranDAO();
    private final DecimalFormat formatRupiah = new DecimalFormat("#,##0.##",
            new DecimalFormatSymbols(new Locale("id", "ID")));

    private final DefaultTableModel model = new DefaultTableModel(KOLOM, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int columnIndex) {
            if (columnIndex == KOLOM_ID || columnIndex == KOLOM_PENDAFTARAN) {
                return Integer.class;
            }
            if (columnIndex == KOLOM_NOMINAL) {
                return BigDecimal.class;
            }
            return String.class;
        }
    };

    /** Data yang sedang tampil di tabel (urutan sama dengan baris pada model). */
    private List<Pembayaran> dataTabel = new ArrayList<>();

    // Form
    private JComboBox<PendaftarItem> cmbPendaftar;
    private JTextField txtTanggal;
    private JTextField txtNominal;
    private JComboBox<String> cmbMetode;
    private JComboBox<String> cmbStatus;

    // Data
    private JTextField txtCari;
    private JTextField txtAwal;
    private JTextField txtAkhir;
    private JTable tblPembayaran;
    private JLabel lblJumlah;

    public PembayaranFrame() {
        initComponents();
        setLocationRelativeTo(null);
        muatPendaftar();
        resetForm();
        muatData();
    }

    // ------------------------------------------------------------------
    //  Tampilan
    // ------------------------------------------------------------------
    private void initComponents() {
        setTitle("Transaksi Pembayaran - SIKURSUS Desktop");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(1100, 720);
        setMinimumSize(new Dimension(920, 580));
        setLayout(new BorderLayout());
        getContentPane().setBackground(COLOR_BG_SOFT_PURPLE);

        add(buatHeader(), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setBackground(COLOR_BG_SOFT_PURPLE);
        body.setBorder(BorderFactory.createEmptyBorder(14, 20, 16, 20));
        body.add(buatPanelForm(), BorderLayout.NORTH);
        body.add(buatPanelData(), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
    }

    private JPanel buatHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(COLOR_PLUM_DARK);
        header.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JLabel lblTitle = new JLabel("Transaksi Pembayaran", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(Color.WHITE);
        header.add(lblTitle, BorderLayout.CENTER);
        return header;
    }

    private Border borderKartu(String judul) {
        TitledBorder tb = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(COLOR_BORDER_PURPLE), judul,
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 13), COLOR_MAROON_ACCENT);
        return BorderFactory.createCompoundBorder(tb,
                BorderFactory.createEmptyBorder(6, 12, 10, 12));
    }

    // ----- Form -----
    private JPanel buatPanelForm() {
        JPanel kartu = new JPanel(new BorderLayout(0, 12));
        kartu.setBackground(Color.WHITE);
        kartu.setBorder(borderKartu("Form Pembayaran"));

        cmbPendaftar = new JComboBox<>();
        gayaCombo(cmbPendaftar);
        txtTanggal = new JTextField();
        gayaField(txtTanggal);
        txtNominal = new JTextField();
        gayaField(txtNominal);
        cmbMetode = new JComboBox<>(METODE);
        gayaCombo(cmbMetode);
        cmbStatus = new JComboBox<>(STATUS);
        gayaCombo(cmbStatus);

        JPanel isian = new JPanel(new GridBagLayout());
        isian.setBackground(Color.WHITE);
        tambahBaris(isian, 0, "Pendaftar", cmbPendaftar);
        tambahBaris(isian, 1, "Tanggal Bayar (yyyy-MM-dd)", txtTanggal);
        tambahBaris(isian, 2, "Nominal", txtNominal);
        tambahBaris(isian, 3, "Metode", cmbMetode);
        tambahBaris(isian, 4, "Status", cmbStatus);
        kartu.add(isian, BorderLayout.CENTER);

        JButton btnSimpan = buatTombol("Simpan", COLOR_PLUM_DARK, 110);
        JButton btnUbah = buatTombol("Ubah", COLOR_PLUM_MID, 110);
        JButton btnHapus = buatTombol("Hapus", COLOR_MAROON_ACCENT, 110);
        JButton btnReset = buatTombol("Reset", COLOR_TEXT_MUTED, 110);
        JButton btnCetakSemua = buatTombol("Cetak Semua", COLOR_PLUM_DARK, 140);
        JButton btnCetakKuitansi = buatTombol("Cetak Kuitansi", COLOR_MAROON_ACCENT, 150);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        tombol.setBackground(Color.WHITE);
        tombol.add(btnSimpan);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnReset);
        tombol.add(btnCetakSemua);
        tombol.add(btnCetakKuitansi);
        kartu.add(tombol, BorderLayout.SOUTH);

        btnSimpan.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnReset.addActionListener(e -> {
            muatPendaftar();
            resetForm();
        });
        btnCetakSemua.addActionListener(e -> cetakSemua());
        btnCetakKuitansi.addActionListener(e -> cetakKuitansi());
        return kartu;
    }

    private void tambahBaris(JPanel panel, int baris, String label, JComponent isi) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(COLOR_PLUM_DARK);

        GridBagConstraints gl = new GridBagConstraints();
        gl.gridx = 0;
        gl.gridy = baris;
        gl.anchor = GridBagConstraints.WEST;
        gl.insets = new Insets(5, 0, 5, 20);
        gl.ipadx = 20;
        panel.add(lbl, gl);

        GridBagConstraints gf = new GridBagConstraints();
        gf.gridx = 1;
        gf.gridy = baris;
        gf.weightx = 1;
        gf.fill = GridBagConstraints.HORIZONTAL;
        gf.insets = new Insets(5, 0, 5, 0);
        panel.add(isi, gf);
    }

    // ----- Data -----
    private JPanel buatPanelData() {
        JPanel kartu = new JPanel(new BorderLayout(0, 10));
        kartu.setBackground(Color.WHITE);
        kartu.setBorder(borderKartu("Data Pembayaran"));

        // Baris cari + periode
        txtCari = new JTextField(16);
        gayaField(txtCari);
        txtAwal = new JTextField(LocalDate.now().toString(), 8);
        gayaField(txtAwal);
        txtAkhir = new JTextField(LocalDate.now().toString(), 8);
        gayaField(txtAkhir);

        JButton btnCari = buatTombol("Cari", COLOR_PLUM_MID, 80);
        JButton btnPeriode = buatTombol("Cetak Periode", COLOR_MAROON_ACCENT, 140);

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bar.setBackground(Color.WHITE);
        bar.add(labelKecil("Cari"));
        bar.add(txtCari);
        bar.add(btnCari);
        bar.add(Box.createHorizontalStrut(12));
        bar.add(labelKecil("Awal"));
        bar.add(txtAwal);
        bar.add(labelKecil("Akhir"));
        bar.add(txtAkhir);
        bar.add(btnPeriode);
        kartu.add(bar, BorderLayout.NORTH);

        btnCari.addActionListener(e -> muatData());
        txtCari.addActionListener(e -> muatData());
        btnPeriode.addActionListener(e -> cetakPeriode());

        // Tabel
        tblPembayaran = new JTable(model);
        tblPembayaran.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblPembayaran.setRowHeight(28);
        tblPembayaran.setAutoCreateRowSorter(true);
        tblPembayaran.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblPembayaran.setGridColor(COLOR_BORDER_PURPLE);
        tblPembayaran.setSelectionBackground(COLOR_BORDER_PURPLE);
        tblPembayaran.setSelectionForeground(COLOR_PLUM_DARK);
        tblPembayaran.setFillsViewportHeight(true);

        JTableHeader th = tblPembayaran.getTableHeader();
        th.setFont(new Font("Segoe UI", Font.BOLD, 13));
        th.setBackground(COLOR_PLUM_DARK);
        th.setForeground(Color.WHITE);
        th.setReorderingAllowed(false);

        DefaultTableCellRenderer rupiah = new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                setText(value == null ? "" : "Rp" + formatRupiah.format(value));
                setHorizontalAlignment(SwingConstants.RIGHT);
            }
        };
        tblPembayaran.getColumnModel().getColumn(KOLOM_NOMINAL).setCellRenderer(rupiah);

        DefaultTableCellRenderer tengah = new DefaultTableCellRenderer();
        tengah.setHorizontalAlignment(SwingConstants.CENTER);
        tblPembayaran.getColumnModel().getColumn(KOLOM_ID).setCellRenderer(tengah);
        tblPembayaran.getColumnModel().getColumn(KOLOM_PENDAFTARAN).setCellRenderer(tengah);

        int[] lebar = {60, 100, 200, 110, 110, 130, 110, 100};
        for (int i = 0; i < lebar.length; i++) {
            tblPembayaran.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }

        // Klik baris -> isi form
        tblPembayaran.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Pembayaran p = pembayaranTerpilih();
                if (p != null) {
                    isiForm(p);
                }
            }
        });

        JScrollPane scroll = new JScrollPane(tblPembayaran);
        scroll.setBorder(BorderFactory.createLineBorder(COLOR_BORDER_PURPLE));
        scroll.getViewport().setBackground(Color.WHITE);
        kartu.add(scroll, BorderLayout.CENTER);

        lblJumlah = new JLabel(" ");
        lblJumlah.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblJumlah.setForeground(COLOR_TEXT_MUTED);
        kartu.add(lblJumlah, BorderLayout.SOUTH);
        return kartu;
    }

    private JLabel labelKecil(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        l.setForeground(COLOR_PLUM_DARK);
        return l;
    }

    private void gayaField(JTextField f) {
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDER_PURPLE),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
    }

    private void gayaCombo(JComboBox<?> c) {
        c.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        c.setBackground(Color.WHITE);
        c.setPreferredSize(new Dimension(300, 32));
    }

    private JButton buatTombol(String teks, Color warna, int lebar) {
        JButton b = new JButton(teks);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setBackground(warna);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(lebar, 36));
        return b;
    }

    // ------------------------------------------------------------------
    //  Data
    // ------------------------------------------------------------------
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
            for (Pembayaran p : dataTabel) {
                model.addRow(new Object[]{
                    p.getIdPembayaran(),
                    p.getIdPendaftaran(),
                    p.getNamaPeserta(),
                    p.getNamaKelas(),
                    String.valueOf(p.getTanggalBayar()),
                    p.getNominal(),
                    p.getMetode(),
                    p.getStatus()
                });
            }
            lblJumlah.setText("Total " + dataTabel.size() + " transaksi pembayaran.");
        } catch (SQLException ex) {
            dataTabel = new ArrayList<>();
            lblJumlah.setText(" ");
            pesanDatabase("Tidak dapat memuat data pembayaran", ex);
        }
    }

    /** Pembayaran pada baris yang dipilih di tabel (null jika belum ada). */
    private Pembayaran pembayaranTerpilih() {
        int viewRow = tblPembayaran.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        int modelRow = tblPembayaran.convertRowIndexToModel(viewRow);
        return modelRow < dataTabel.size() ? dataTabel.get(modelRow) : null;
    }

    private void isiForm(Pembayaran p) {
        for (int i = 0; i < cmbPendaftar.getItemCount(); i++) {
            if (cmbPendaftar.getItemAt(i).getIdPendaftaran() == p.getIdPendaftaran()) {
                cmbPendaftar.setSelectedIndex(i);
                break;
            }
        }
        txtTanggal.setText(String.valueOf(p.getTanggalBayar()));
        txtNominal.setText(p.getNominal().toPlainString());
        cmbMetode.setSelectedItem(p.getMetode());
        cmbStatus.setSelectedItem(p.getStatus());
    }

    private void resetForm() {
        tblPembayaran.clearSelection();
        if (cmbPendaftar.getItemCount() > 0) {
            cmbPendaftar.setSelectedIndex(0);
        }
        txtTanggal.setText(LocalDate.now().toString());
        txtNominal.setText("");
        cmbMetode.setSelectedIndex(0);
        cmbStatus.setSelectedIndex(0);
        txtNominal.requestFocus();
    }

    // ------------------------------------------------------------------
    //  Validasi form
    // ------------------------------------------------------------------
    private static class InputForm {
        int idPendaftaran;
        Date tanggal;
        BigDecimal nominal;
        String metode;
        String status;
    }

    /** Membaca dan memvalidasi form. Mengembalikan null (dengan pesan) jika ada yang salah. */
    private InputForm bacaForm() {
        PendaftarItem pendaftar = (PendaftarItem) cmbPendaftar.getSelectedItem();
        if (pendaftar == null) {
            peringatan("Pilih pendaftar terlebih dahulu.");
            cmbPendaftar.requestFocus();
            return null;
        }

        Date tanggal;
        try {
            tanggal = Date.valueOf(LocalDate.parse(txtTanggal.getText().trim()));
        } catch (DateTimeParseException ex) {
            peringatan("Tanggal bayar tidak valid. Gunakan format yyyy-MM-dd, contoh: 2026-12-08.");
            txtTanggal.requestFocus();
            return null;
        }

        String teksNominal = txtNominal.getText().trim();
        if (!teksNominal.matches("\\d{1,10}(\\.\\d{1,2})?")) {
            peringatan("Nominal harus berupa angka tanpa pemisah ribuan.\n"
                    + "Contoh: 650000 atau 650000.50");
            txtNominal.requestFocus();
            return null;
        }
        BigDecimal nominal = new BigDecimal(teksNominal);
        if (nominal.signum() <= 0) {
            peringatan("Nominal harus lebih besar dari 0.");
            txtNominal.requestFocus();
            return null;
        }

        InputForm in = new InputForm();
        in.idPendaftaran = pendaftar.getIdPendaftaran();
        in.tanggal = tanggal;
        in.nominal = nominal;
        in.metode = (String) cmbMetode.getSelectedItem();
        in.status = (String) cmbStatus.getSelectedItem();
        return in;
    }

    // ------------------------------------------------------------------
    //  Aksi tombol
    // ------------------------------------------------------------------
    private void simpan() {
        InputForm in = bacaForm();
        if (in == null) {
            return;
        }
        try {
            int id = dao.simpan(in.idPendaftaran, in.tanggal, in.nominal, in.metode, in.status);
            informasi("Pembayaran No. " + id + " berhasil disimpan.");
            muatData();
            resetForm();
        } catch (SQLException ex) {
            pesanDatabase("Gagal menyimpan pembayaran", ex);
        }
    }

    private void ubah() {
        Pembayaran p = pembayaranTerpilih();
        if (p == null) {
            peringatan("Pilih satu pembayaran pada tabel yang akan diubah.");
            return;
        }
        InputForm in = bacaForm();
        if (in == null) {
            return;
        }
        try {
            if (dao.ubah(p.getIdPembayaran(), in.idPendaftaran, in.tanggal,
                    in.nominal, in.metode, in.status)) {
                informasi("Pembayaran No. " + p.getIdPembayaran() + " berhasil diubah.");
            } else {
                peringatan("Data pembayaran No. " + p.getIdPembayaran() + " tidak ditemukan.");
            }
            muatData();
            resetForm();
        } catch (SQLException ex) {
            pesanDatabase("Gagal mengubah pembayaran", ex);
        }
    }

    private void hapus() {
        Pembayaran p = pembayaranTerpilih();
        if (p == null) {
            peringatan("Pilih satu pembayaran pada tabel yang akan dihapus.");
            return;
        }
        int pilihan = JOptionPane.showConfirmDialog(this,
                "Hapus pembayaran No. " + p.getIdPembayaran() + " atas nama "
                + p.getNamaPeserta() + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            dao.hapus(p.getIdPembayaran());
            informasi("Pembayaran No. " + p.getIdPembayaran() + " berhasil dihapus.");
            muatData();
            resetForm();
        } catch (SQLException ex) {
            pesanDatabase("Gagal menghapus pembayaran", ex);
        }
    }

    // ------------------------------------------------------------------
    //  Cetak
    // ------------------------------------------------------------------
    private void cetakSemua() {
        ReportService.cetakPembayaran(Date.valueOf("2000-01-01"), Date.valueOf("2099-12-31"));
    }

    private void cetakPeriode() {
        Date awal;
        Date akhir;
        try {
            awal = Date.valueOf(LocalDate.parse(txtAwal.getText().trim()));
        } catch (DateTimeParseException ex) {
            peringatan("Tanggal awal tidak valid. Gunakan format yyyy-MM-dd.");
            txtAwal.requestFocus();
            return;
        }
        try {
            akhir = Date.valueOf(LocalDate.parse(txtAkhir.getText().trim()));
        } catch (DateTimeParseException ex) {
            peringatan("Tanggal akhir tidak valid. Gunakan format yyyy-MM-dd.");
            txtAkhir.requestFocus();
            return;
        }
        if (awal.after(akhir)) {
            peringatan("Tanggal awal tidak boleh setelah tanggal akhir.");
            txtAwal.requestFocus();
            return;
        }
        ReportService.cetakPembayaran(awal, akhir);
    }

    private void cetakKuitansi() {
        Pembayaran p = pembayaranTerpilih();
        if (p == null) {
            peringatan("Pilih satu pembayaran pada tabel terlebih dahulu.");
            return;
        }
        try {
            if (dao.findById(p.getIdPembayaran()) == null) {
                peringatan("Data pembayaran No. " + p.getIdPembayaran()
                        + " tidak ditemukan.\nTabel akan dimuat ulang.");
                muatData();
                return;
            }
        } catch (SQLException ex) {
            pesanDatabase("Gagal memeriksa data pembayaran", ex);
            return;
        }
        ReportService.cetakKuitansi(p.getIdPembayaran());
    }

    // ------------------------------------------------------------------
    //  Dialog bantu
    // ------------------------------------------------------------------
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