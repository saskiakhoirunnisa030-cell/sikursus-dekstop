package view;

import config.Database;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.text.JTextComponent;

/** Form CRUD umum: subclass cukup menentukan tabel dan daftar kolomnya. */
public abstract class CrudFrame extends JFrame {

    protected static class Kolom {
        final String nama, label;
        String tipe = "teks", sql;
        String[] pilihan;
        boolean wajib = true;

        Kolom(String nama, String label) { this.nama = nama; this.label = label; }
        Kolom tipe(String t) { tipe = t; return this; }
        Kolom opsional() { wajib = false; return this; }
        Kolom pilihan(String... p) { pilihan = p; return this; }
        /** Query harus menghasilkan 2 kolom: id, teks yang ditampilkan. */
        Kolom relasi(String q) { sql = q; return this; }
    }

    private static class Item {
        final String id, teks;
        Item(String id, String teks) { this.id = id; this.teks = teks; }
        @Override public String toString() { return teks; }
    }

    private final String tabel, pk;
    private final Kolom[] kolom;
    private final List<JComponent> input = new ArrayList<>();
    private final List<String[]> data = new ArrayList<>();
    private final DefaultTableModel model;
    private final JTable grid;

    protected CrudFrame(String judul, String tabel, String pk, Kolom... kolom) {
        this.tabel = tabel;
        this.pk = pk;
        this.kolom = kolom;
        setTitle("SIKURSUS Desktop - " + judul);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel form = new JPanel(new GridBagLayout());
        txtId.setEnabled(false);
        baris(form, "ID", txtId);
        List<String> header = new ArrayList<>();
        header.add("ID");
        for (Kolom k : kolom) {
            JComponent c = k.pilihan != null || k.sql != null ? new JComboBox<Item>()
                    : k.tipe.equals("area") ? new JTextArea(3, 20) : new JTextField();
            input.add(c);
            header.add(k.label);
            baris(form, k.label + (k.tipe.equals("tanggal") ? " (yyyy-mm-dd)" : ""),
                    c instanceof JTextArea ? new JScrollPane(c) : c);
        }
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 10));
        tombol(tombol, "Simpan", () -> simpan(false));
        tombol(tombol, "Ubah", () -> simpan(true));
        tombol(tombol, "Hapus", this::hapus);
        tombol(tombol, "Reset", this::muat);
        tombol(tombol, "Tutup", this::dispose);

        model = new DefaultTableModel(header.toArray(), 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        grid = new JTable(model);
        grid.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        grid.getSelectionModel().addListSelectionListener(e -> pilih());

        TableRowSorter<DefaultTableModel> urut = new TableRowSorter<>(model);
        grid.setRowSorter(urut);
        Runnable cari = () -> urut.setRowFilter(RowFilter.regexFilter(
                "(?i)" + java.util.regex.Pattern.quote(txtCari.getText().trim())));
        txtCari.addActionListener(e -> cari.run());
        JPanel panelCari = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelCari.add(new JLabel("Pencarian"));
        panelCari.add(txtCari);
        tombol(panelCari, "Cari", cari);

        Color maroon = new Color(136, 14, 79);
        String namaForm = judul.replace("Master ", "Master Data ");
        setTitle("SIKURSUS Desktop - " + namaForm);
        JLabel kepala = new JLabel(namaForm, SwingConstants.CENTER);
        kepala.setOpaque(true);
        kepala.setBackground(maroon);
        kepala.setForeground(Color.WHITE);
        kepala.setFont(new Font("Segoe UI", Font.BOLD, 18));
        kepala.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(form);
        atas.add(tombol, BorderLayout.SOUTH);
        JPanel tabelPanel = new JPanel(new BorderLayout());
        tabelPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(maroon),
                "Data " + judul.replace("Master ", "")));
        tabelPanel.add(panelCari, BorderLayout.NORTH);
        JScrollPane gulir = new JScrollPane(grid);
        gulir.setPreferredSize(new Dimension(780, 190));
        tabelPanel.add(gulir);
        JPanel isi = new JPanel(new BorderLayout(0, 10));
        isi.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        isi.add(atas, BorderLayout.NORTH);
        isi.add(tabelPanel);
        add(kepala, BorderLayout.NORTH);
        add(new JScrollPane(isi));
        Dimension layar = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(860, Math.min(780, layar.height - 60));
        setLocationRelativeTo(null);
        muat();
    }

    private final JTextField txtId = new JTextField();
    private final JTextField txtCari = new JTextField(24);

    private void baris(JPanel form, String teks, JComponent isi) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = form.getComponentCount() / 2;
        g.insets = new Insets(4, 8, 4, 8);
        g.anchor = GridBagConstraints.WEST;
        form.add(new JLabel(teks), g);
        g.fill = GridBagConstraints.HORIZONTAL;
        isi.setPreferredSize(new Dimension(430, isi instanceof JScrollPane ? 60 : 28));
        form.add(isi, g);
    }

    private String kode(String id) {
        String awal = tabel.equals("instruktur") ? "INS-" : tabel.equals("kursus") ? "KRS-"
                : tabel.equals("kelas") ? "KLS-" : "";
        return awal.isEmpty() ? id : awal + (id.length() < 2 ? "0" + id : id);
    }

    private void tombol(JPanel p, String teks, Runnable aksi) {
        JButton b = new JButton(teks);
        b.addActionListener(e -> aksi.run());
        p.add(b);
    }

    private void pesan(String teks) { JOptionPane.showMessageDialog(this, teks); }

    /** Memuat ulang isi pilihan dan tabel. */
    private void muat() {
        txtId.setText("");
        txtCari.setText("");
        model.setRowCount(0);
        data.clear();
        try (Connection c = Database.getConnection(); Statement s = c.createStatement()) {
            for (int i = 0; i < kolom.length; i++) {
                JComponent in = input.get(i);
                if (in instanceof JTextComponent) {
                    ((JTextComponent) in).setText("");
                    continue;
                }
                @SuppressWarnings("unchecked")
                JComboBox<Item> box = (JComboBox<Item>) in;
                box.removeAllItems();
                if (kolom[i].pilihan != null) {
                    for (String p : kolom[i].pilihan) box.addItem(new Item(p, p));
                } else {
                    try (ResultSet r = s.executeQuery(kolom[i].sql)) {
                        while (r.next()) box.addItem(new Item(r.getString(1), r.getString(2)));
                    }
                }
            }
            StringBuilder q = new StringBuilder("SELECT " + pk);
            for (Kolom k : kolom) q.append(", ").append(k.nama);
            try (ResultSet r = s.executeQuery(q + " FROM " + tabel + " ORDER BY " + pk)) {
                while (r.next()) {
                    String[] baris = new String[kolom.length + 1];
                    Object[] tampil = new Object[kolom.length + 1];
                    for (int i = 0; i < baris.length; i++) {
                        baris[i] = r.getString(i + 1);
                        tampil[i] = i > 0 && kolom[i - 1].sql != null ? teks(i - 1, baris[i]) : i == 0 ? kode(baris[i]) : baris[i];
                    }
                    data.add(baris);
                    model.addRow(tampil);
                }
            }
        } catch (SQLException ex) {
            pesan("Gagal memuat data: " + ex.getMessage());
        }
    }

    private String teks(int i, String id) {
        JComboBox<?> box = (JComboBox<?>) input.get(i);
        for (int n = 0; n < box.getItemCount(); n++) {
            Item it = (Item) box.getItemAt(n);
            if (it.id.equals(id)) return it.teks;
        }
        return id;
    }

    private void pilih() {
        int row = grid.getSelectedRow() < 0 ? -1 : grid.convertRowIndexToModel(grid.getSelectedRow());
        if (row < 0) return;
        txtId.setText(kode(data.get(row)[0]));
        for (int i = 0; i < kolom.length; i++) {
            String v = data.get(row)[i + 1];
            if (input.get(i) instanceof JTextComponent) {
                ((JTextComponent) input.get(i)).setText(v == null ? "" : v);
            } else {
                JComboBox<?> box = (JComboBox<?>) input.get(i);
                for (int n = 0; n < box.getItemCount(); n++) {
                    if (((Item) box.getItemAt(n)).id.equals(v)) box.setSelectedIndex(n);
                }
            }
        }
    }

    private void simpan(boolean ubah) {
        int row = grid.getSelectedRow() < 0 ? -1 : grid.convertRowIndexToModel(grid.getSelectedRow());
        if (ubah && row < 0) { pesan("Pilih data di tabel dulu."); return; }
        List<String> nilai = new ArrayList<>();
        for (int i = 0; i < kolom.length; i++) {
            Kolom k = kolom[i];
            String v;
            if (input.get(i) instanceof JTextComponent) {
                v = ((JTextComponent) input.get(i)).getText().trim();
            } else {
                Item it = (Item) ((JComboBox<?>) input.get(i)).getSelectedItem();
                v = it == null ? "" : it.id;
            }
            if (v.isEmpty() && k.wajib) { pesan(k.label + " wajib diisi."); return; }
            try {
                if (k.tipe.equals("tanggal") && !v.matches("\\d{4}-\\d{2}-\\d{2}")) throw new IllegalArgumentException();
                if (k.tipe.equals("tanggal")) java.time.LocalDate.parse(v);
                if (k.tipe.equals("angka") && new BigDecimal(v).signum() < 0) throw new IllegalArgumentException();
                if (k.tipe.equals("bulat") && Integer.parseInt(v) <= 0) throw new IllegalArgumentException();
            } catch (RuntimeException ex) {
                pesan(k.label + " tidak valid.");
                return;
            }
            nilai.add(v.isEmpty() ? null : v);
        }
        List<String> nama = new ArrayList<>();
        for (Kolom k : kolom) nama.add(k.nama);
        String sql = ubah
                ? "UPDATE " + tabel + " SET " + String.join("=?, ", nama) + "=? WHERE " + pk + "=?"
                : "INSERT INTO " + tabel + " (" + String.join(", ", nama) + ") VALUES ("
                  + String.join(",", Collections.nCopies(nama.size(), "?")) + ")";
        if (ubah) nilai.add(data.get(row)[0]);
        jalankan(sql, nilai);
    }

    private void hapus() {
        int row = grid.getSelectedRow() < 0 ? -1 : grid.convertRowIndexToModel(grid.getSelectedRow());
        if (row < 0) { pesan("Pilih data di tabel dulu."); return; }
        if (JOptionPane.showConfirmDialog(this, "Hapus data ini?", "Konfirmasi",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        jalankan("DELETE FROM " + tabel + " WHERE " + pk + "=?", Collections.singletonList(data.get(row)[0]));
    }

    private void jalankan(String sql, List<String> nilai) {
        try (Connection c = Database.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            for (int i = 0; i < nilai.size(); i++) p.setString(i + 1, nilai.get(i));
            p.executeUpdate();
            muat();
            pesan("Berhasil.");
        } catch (SQLIntegrityConstraintViolationException ex) {
            pesan("Ditolak: data sudah ada (duplikat) atau masih dipakai data lain.\n" + ex.getMessage());
        } catch (SQLException ex) {
            pesan("Gagal: " + ex.getMessage());
        }
    }
}
