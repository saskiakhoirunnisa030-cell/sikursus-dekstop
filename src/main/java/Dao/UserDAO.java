package dao;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import model.User;
import model.UserProfile;
import util.PasswordUtil;

public class UserDAO {

    /** Mengembalikan User jika username/password benar dan akun aktif, selain itu null. */
    public User authenticate(String username, char[] password)
            throws SQLException {
        String sql = "SELECT id_user, username, password_hash, role, aktif "
                + "FROM users WHERE username=? AND aktif=1";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()
                        && PasswordUtil.verify(password, rs.getString("password_hash"))) {
                    return new User(
                            rs.getInt("id_user"),
                            rs.getString("username"),
                            rs.getString("role"),
                            rs.getBoolean("aktif"));
                }
            }
        }
        return null;
    }

    // =====================================================================
    //  UAS I - FITUR USER PROFILE
    // =====================================================================

    private static boolean kolomProfilSiap = false;

    /**
     * Memastikan kolom profil (nama_lengkap, email, no_hp, foto_profil) ada di tabel users.
     * Jika belum ada, kolom ditambahkan otomatis sehingga tidak perlu menjalankan SQL manual.
     * (File database/uas1_user_profile.sql tetap disediakan sebagai alternatif.)
     */
    public static synchronized void ensureProfileColumns() throws SQLException {
        if (kolomProfilSiap) {
            return;
        }
        try (Connection conn = Database.getConnection()) {
            tambahKolomJikaBelum(conn, "nama_lengkap", "VARCHAR(100) NULL");
            tambahKolomJikaBelum(conn, "email", "VARCHAR(120) NULL");
            tambahKolomJikaBelum(conn, "no_hp", "VARCHAR(25) NULL");
            tambahKolomJikaBelum(conn, "foto_profil", "LONGBLOB NULL");
        }
        kolomProfilSiap = true;
    }

    private static void tambahKolomJikaBelum(Connection conn, String kolom, String definisi)
            throws SQLException {
        String cek = "SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS "
                + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'users' AND COLUMN_NAME = ?";
        boolean ada;
        try (PreparedStatement ps = conn.prepareStatement(cek)) {
            ps.setString(1, kolom);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                ada = rs.getInt(1) > 0;
            }
        }
        if (!ada) {
            try (Statement st = conn.createStatement()) {
                st.executeUpdate("ALTER TABLE users ADD COLUMN " + kolom + " " + definisi);
            }
        }
    }

    /** Mengambil profil lengkap berdasarkan id user (diambil dari session). Null jika tidak ada. */
    public UserProfile findProfileById(int idUser) throws SQLException {
        ensureProfileColumns();
        String sql = "SELECT id_user, username, role, aktif, "
                + "nama_lengkap, email, no_hp, foto_profil "
                + "FROM users WHERE id_user=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                UserProfile p = new UserProfile(
                        rs.getInt("id_user"),
                        rs.getString("username"),
                        rs.getString("role"),
                        rs.getBoolean("aktif"));
                p.setNamaLengkap(rs.getString("nama_lengkap"));
                p.setEmail(rs.getString("email"));
                p.setNoHp(rs.getString("no_hp"));
                p.setFotoProfil(rs.getBytes("foto_profil"));
                return p;
            }
        }
    }

    /** Menyimpan perubahan profil (nama, email, no. HP, foto). Username & role tidak diubah. */
    public boolean updateProfile(UserProfile profil) throws SQLException {
        ensureProfileColumns();
        String sql = "UPDATE users SET nama_lengkap=?, email=?, no_hp=?, foto_profil=? "
                + "WHERE id_user=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nullJikaKosong(profil.getNamaLengkap()));
            ps.setString(2, nullJikaKosong(profil.getEmail()));
            ps.setString(3, nullJikaKosong(profil.getNoHp()));
            if (profil.getFotoProfil() == null) {
                ps.setNull(4, Types.BLOB);
            } else {
                ps.setBytes(4, profil.getFotoProfil());
            }
            ps.setInt(5, profil.getIdUser());
            return ps.executeUpdate() > 0;
        }
    }

    /** Memeriksa apakah password yang diketik cocok dengan hash di database. */
    public boolean verifyPassword(int idUser, char[] password) throws SQLException {
        String sql = "SELECT password_hash FROM users WHERE id_user=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && PasswordUtil.verify(password, rs.getString("password_hash"));
            }
        }
    }

    /** Mengganti password. Password baru di-hash dengan PasswordUtil (tidak disimpan sebagai teks biasa). */
    public boolean updatePassword(int idUser, char[] passwordBaru) throws SQLException {
        String sql = "UPDATE users SET password_hash=? WHERE id_user=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, PasswordUtil.hash(passwordBaru));
            ps.setInt(2, idUser);
            return ps.executeUpdate() > 0;
        }
    }

    private static String nullJikaKosong(String s) {
        if (s == null || s.trim().isEmpty()) {
            return null;
        }
        return s.trim();
    }
}
