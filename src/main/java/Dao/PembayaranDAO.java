package dao;

import config.Database;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.PendaftarItem;
import model.Pembayaran;

/** DAO untuk halaman Pembayaran. Seluruh SQL ada di sini, bukan di JFrame. */
public class PembayaranDAO {

    private static final String SQL_DASAR
            = "SELECT pb.id_pembayaran, pb.id_pendaftaran, pb.tanggal_bayar, pb.nominal, "
            + "pb.metode, pb.status, ps.nim, ps.nama AS nama_peserta, "
            + "krs.nama_kursus, kls.nama_kelas "
            + "FROM pembayaran pb "
            + "INNER JOIN pendaftaran p ON pb.id_pendaftaran = p.id_pendaftaran "
            + "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta "
            + "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas "
            + "INNER JOIN kursus krs ON kls.id_kursus = krs.id_kursus ";

    // ------------------------------------------------------------------
    //  Baca data
    // ------------------------------------------------------------------

    /** Mengambil semua transaksi pembayaran. */
    public List<Pembayaran> findAll() throws SQLException {
        return findAll(null);
    }

    /**
     * Mencari pembayaran berdasarkan kata kunci (nama peserta, NIM, kelas,
     * kursus, metode, atau status). Kata kunci kosong = tampilkan semua.
     */
    public List<Pembayaran> findAll(String keyword) throws SQLException {
        boolean cari = keyword != null && !keyword.trim().isEmpty();
        String sql = SQL_DASAR;
        if (cari) {
            sql += "WHERE ps.nama LIKE ? OR ps.nim LIKE ? OR kls.nama_kelas LIKE ? "
                    + "OR krs.nama_kursus LIKE ? OR pb.metode LIKE ? OR pb.status LIKE ? ";
        }
        sql += "ORDER BY pb.id_pembayaran";

        List<Pembayaran> hasil = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (cari) {
                String pola = "%" + keyword.trim() + "%";
                for (int i = 1; i <= 6; i++) {
                    ps.setString(i, pola);
                }
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(map(rs));
                }
            }
        }
        return hasil;
    }

    /** Mengambil satu pembayaran berdasarkan id_pembayaran. Null jika tidak ada. */
    public Pembayaran findById(int idPembayaran) throws SQLException {
        String sql = SQL_DASAR + "WHERE pb.id_pembayaran = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPembayaran);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    /** Daftar pendaftaran untuk ComboBox "Pendaftar". */
    public List<PendaftarItem> findDaftarPendaftar() throws SQLException {
        String sql = "SELECT p.id_pendaftaran, ps.nama, kls.nama_kelas "
                + "FROM pendaftaran p "
                + "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta "
                + "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas "
                + "ORDER BY p.id_pendaftaran";
        List<PendaftarItem> hasil = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new PendaftarItem(
                        rs.getInt("id_pendaftaran"),
                        rs.getString("nama"),
                        rs.getString("nama_kelas")));
            }
        }
        return hasil;
    }

    // ------------------------------------------------------------------
    //  Tambah / ubah / hapus
    // ------------------------------------------------------------------

    /** Menyimpan pembayaran baru. Mengembalikan id_pembayaran yang baru dibuat. */
    public int simpan(int idPendaftaran, Date tanggalBayar, BigDecimal nominal,
            String metode, String status) throws SQLException {
        String sql = "INSERT INTO pembayaran "
                + "(id_pendaftaran, tanggal_bayar, nominal, metode, status) "
                + "VALUES (?,?,?,?,?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, idPendaftaran);
            ps.setDate(2, tanggalBayar);
            ps.setBigDecimal(3, nominal);
            ps.setString(4, metode);
            ps.setString(5, status);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /** Mengubah pembayaran. True jika ada baris yang berubah. */
    public boolean ubah(int idPembayaran, int idPendaftaran, Date tanggalBayar,
            BigDecimal nominal, String metode, String status) throws SQLException {
        String sql = "UPDATE pembayaran SET id_pendaftaran=?, tanggal_bayar=?, "
                + "nominal=?, metode=?, status=? WHERE id_pembayaran=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPendaftaran);
            ps.setDate(2, tanggalBayar);
            ps.setBigDecimal(3, nominal);
            ps.setString(4, metode);
            ps.setString(5, status);
            ps.setInt(6, idPembayaran);
            return ps.executeUpdate() > 0;
        }
    }

    /** Menghapus pembayaran. True jika ada baris yang terhapus. */
    public boolean hapus(int idPembayaran) throws SQLException {
        String sql = "DELETE FROM pembayaran WHERE id_pembayaran=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPembayaran);
            return ps.executeUpdate() > 0;
        }
    }

    private Pembayaran map(ResultSet rs) throws SQLException {
        return new Pembayaran(
                rs.getInt("id_pembayaran"),
                rs.getInt("id_pendaftaran"),
                rs.getDate("tanggal_bayar"),
                rs.getBigDecimal("nominal"),
                rs.getString("metode"),
                rs.getString("status"),
                rs.getString("nim"),
                rs.getString("nama_peserta"),
                rs.getString("nama_kursus"),
                rs.getString("nama_kelas"));
    }
}