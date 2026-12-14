package view;

import config.Database;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import report.ReportService;

/** Daftar pendaftaran kursus (menu Transaksi > Pendaftaran). */
public class PendaftaranFrame extends JFrame {

    private static final Color MAROON = new Color(136, 14, 79);
    private static final Color PINK = new Color(245, 238, 245);

    private final DefaultTableModel model = new DefaultTableModel(new String[]{
        "ID", "Tanggal Daftar", "Status", "NIM", "Peserta", "Kelas", "Kursus", "Biaya"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabel = new JTable(model);

    public PendaftaranFrame() {
        setTitle("SIKURSUS Desktop - Data Pendaftaran");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JLabel judul = new JLabel("Data Pendaftaran Kursus", SwingConstants.CENTER);
        judul.setOpaque(true);
        judul.setBackground(MAROON);
        judul.setForeground(Color.WHITE);
        judul.setFont(new Font("Segoe UI", Font.BOLD, 20));
        judul.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        tabel.setRowHeight(24);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        tombol.setOpaque(false);
        tombol.add(tombol("Cetak Terpilih", new Color(216, 27, 96), this::cetak));
        tombol.add(tombol("Refresh", new Color(211, 47, 47), this::muat));
        tombol.add(tombol("Kelola Data", MAROON, this::kelola));

        JPanel isi = new JPanel(new BorderLayout(0, 18));
        isi.setBackground(PINK);
        isi.setBorder(BorderFactory.createEmptyBorder(20, 24, 18, 24));
        isi.add(new JScrollPane(tabel));
        isi.add(tombol, BorderLayout.SOUTH);

        add(judul, BorderLayout.NORTH);
        add(isi);
        setSize(900, 520);
        setLocationRelativeTo(null);
        muat();
    }

    private JButton tombol(String teks, Color warna, Runnable aksi) {
        JButton b = new JButton(teks);
        b.setBackground(warna);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setPreferredSize(new Dimension(140, 34));
        b.addActionListener(e -> aksi.run());
        return b;
    }

    private void muat() {
        model.setRowCount(0);
        String sql = "SELECT d.id_pendaftaran, d.tanggal_daftar, d.status, p.nim, p.nama, "
                + "k.nama_kelas, ks.nama_kursus, ks.biaya FROM pendaftaran d "
                + "JOIN peserta p ON p.id_peserta = d.id_peserta "
                + "JOIN kelas k ON k.id_kelas = d.id_kelas "
                + "JOIN kursus ks ON ks.id_kursus = k.id_kursus ORDER BY d.id_pendaftaran";
        try (Connection c = Database.getConnection(); Statement s = c.createStatement();
             ResultSet r = s.executeQuery(sql)) {
            while (r.next()) {
                Object[] baris = new Object[8];
                for (int i = 0; i < 8; i++) baris[i] = r.getString(i + 1);
                model.addRow(baris);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data: " + ex.getMessage());
        }
    }

    private void cetak() {
        int row = tabel.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih satu data pendaftaran terlebih dahulu.");
            return;
        }
        int id = Integer.parseInt(model.getValueAt(tabel.convertRowIndexToModel(row), 0).toString());
        ReportService.cetakPendaftaran(id);
    }

    private void kelola() {
        Form form = new Form();
        form.addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent e) { muat(); }
        });
        form.setVisible(true);
    }

    /** Form tambah, ubah, dan hapus pendaftaran. */
    static class Form extends CrudFrame {
        Form() {
            super("Pendaftaran", "pendaftaran", "id_pendaftaran",
                    new Kolom("id_peserta", "Peserta").relasi("SELECT id_peserta, CONCAT(nim, ' - ', nama) FROM peserta"),
                    new Kolom("id_kelas", "Kelas").relasi("SELECT id_kelas, nama_kelas FROM kelas"),
                    new Kolom("tanggal_daftar", "Tanggal Daftar").tipe("tanggal"),
                    new Kolom("status", "Status").pilihan("DAFTAR", "AKTIF", "SELESAI", "BATAL"));
        }
    }
}
