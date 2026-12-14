package dao;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Kehadiran;
import model.PendaftarItem;

/** DAO modul Kehadiran. Seluruh SQL kehadiran ada di sini, bukan di JFrame. */
public class KehadiranDAO {

    /** Membuat tabel kehadiran jika belum ada (sama dengan database/uas3_kehadiran.sql). */
    public void pastikanTabel() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS kehadiran ("
                + "id_kehadiran int(11) NOT NULL AUTO_INCREMENT, "
                + "id_pendaftaran int(11) NOT NULL, "
                + "pertemuan int(11) NOT NULL, "
                + "tanggal date NOT NULL, "
                + "status enum('HADIR','IZIN','SAKIT','ALPA') NOT NULL DEFAULT 'HADIR', "
                + "keterangan varchar(255) DEFAULT NULL, "
                + "PRIMARY KEY (id_kehadiran), "
                + "UNIQUE KEY uk_pendaftaran_pertemuan (id_pendaftaran, pertemuan), "
                + "CONSTRAINT fk_kehadiran_pendaftaran FOREIGN KEY (id_pendaftaran) "
                + "REFERENCES pendaftaran (id_pendaftaran)"
                + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci";
        try (Connection conn = Database.getConnection();
             Statement st = conn.createStatement()) {
            st.execute(sql);
        }
    }

    /** Semua kehadiran, atau yang cocok dengan kata kunci (peserta, kelas, status). */
    public List<Kehadiran> findAll(String keyword) throws SQLException {
        boolean cari = keyword != null && !keyword.trim().isEmpty();
        String sql = "SELECT h.id_kehadiran, h.id_pendaftaran, h.pertemuan, h.tanggal, "
                + "h.status, h.keterangan, ps.nama, kls.nama_kelas "
                + "FROM kehadiran h "
                + "INNER JOIN pendaftaran p ON h.id_pendaftaran = p.id_pendaftaran "
                + "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta "
                + "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas ";
        if (cari) {
            sql += "WHERE ps.nama LIKE ? OR kls.nama_kelas LIKE ? OR h.status LIKE ? ";
        }
        sql += "ORDER BY h.id_kehadiran";

        List<Kehadiran> hasil = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (cari) {
                String pola = "%" + keyword.trim() + "%";
                for (int i = 1; i <= 3; i++) {
                    ps.setString(i, pola);
                }
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new Kehadiran(
                            rs.getInt("id_kehadiran"),
                            rs.getInt("id_pendaftaran"),
                            rs.getInt("pertemuan"),
                            rs.getDate("tanggal"),
                            rs.getString("status"),
                            rs.getString("keterangan"),
                            rs.getString("nama"),
                            rs.getString("nama_kelas")));
                }
            }
        }
        return hasil;
    }

    /** Daftar pendaftaran untuk ComboBox "Peserta / Pendaftaran". */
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
                hasil.add(new PendaftarItem(rs.getInt("id_pendaftaran"),
                        rs.getString("nama"), rs.getString("nama_kelas")));
            }
        }
        return hasil;
    }

    /**
     * True jika pertemuan tersebut sudah dicatat untuk pendaftaran ini.
     * kecualiId = id data yang sedang diubah (0 saat menyimpan data baru).
     */
    public boolean sudahAda(int idPendaftaran, int pertemuan, int kecualiId) throws SQLException {
        String sql = "SELECT 1 FROM kehadiran "
                + "WHERE id_pendaftaran=? AND pertemuan=? AND id_kehadiran<>?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPendaftaran);
            ps.setInt(2, pertemuan);
            ps.setInt(3, kecualiId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void simpan(Kehadiran k) throws SQLException {
        String sql = "INSERT INTO kehadiran "
                + "(id_pendaftaran, pertemuan, tanggal, status, keterangan) "
                + "VALUES (?,?,?,?,?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            isiParameter(ps, k);
            ps.executeUpdate();
        }
    }

    public boolean ubah(Kehadiran k) throws SQLException {
        String sql = "UPDATE kehadiran SET id_pendaftaran=?, pertemuan=?, tanggal=?, "
                + "status=?, keterangan=? WHERE id_kehadiran=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            isiParameter(ps, k);
            ps.setInt(6, k.getIdKehadiran());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean hapus(int idKehadiran) throws SQLException {
        String sql = "DELETE FROM kehadiran WHERE id_kehadiran=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idKehadiran);
            return ps.executeUpdate() > 0;
        }
    }

    private void isiParameter(PreparedStatement ps, Kehadiran k) throws SQLException {
        ps.setInt(1, k.getIdPendaftaran());
        ps.setInt(2, k.getPertemuan());
        ps.setDate(3, k.getTanggal());
        ps.setString(4, k.getStatus());
        ps.setString(5, k.getKeterangan());
    }
}
