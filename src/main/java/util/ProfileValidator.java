package util;

import java.util.Arrays;
import java.util.regex.Pattern;

/**
 * Validasi input untuk fitur Profil Saya dan Ganti Password.
 * Semua method mengembalikan pesan error, atau null jika input valid.
 */
public final class ProfileValidator {
    private static final Pattern EMAIL
            = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern NO_HP = Pattern.compile("^\\+?[0-9]{8,15}$");

    private ProfileValidator() {}

    /** Validasi data profil (nama wajib; email dan no. HP opsional tapi harus berformat benar). */
    public static String validateProfile(String nama, String email, String noHp) {
        if (nama == null || nama.trim().isEmpty()) {
            return "Nama lengkap wajib diisi.";
        }
        if (nama.trim().length() > 100) {
            return "Nama lengkap maksimal 100 karakter.";
        }
        if (email != null && !email.trim().isEmpty()) {
            if (email.trim().length() > 120) {
                return "Email maksimal 120 karakter.";
            }
            if (!EMAIL.matcher(email.trim()).matches()) {
                return "Format email tidak valid (contoh: operator@gmail.com).";
            }
        }
        if (noHp != null && !noHp.trim().isEmpty()
                && !NO_HP.matcher(noHp.trim()).matches()) {
            return "Nomor HP harus berupa angka 8-15 digit (contoh: 08123456789).";
        }
        return null;
    }

    /**
     * Validasi password baru. Dipanggil SETELAH password lama terbukti benar.
     * Menolak jika: password baru kosong, konfirmasi tidak sama,
     * atau password baru sama dengan password lama.
     */
    public static String validatePasswordChange(char[] lama, char[] baru, char[] konfirmasi) {
        if (isBlank(baru)) {
            return "Password baru tidak boleh kosong.";
        }
        if (!Arrays.equals(baru, konfirmasi)) {
            return "Konfirmasi password baru tidak sama dengan password baru.";
        }
        if (Arrays.equals(baru, lama)) {
            return "Password baru tidak boleh sama dengan password lama.";
        }
        return null;
    }

    private static boolean isBlank(char[] chars) {
        if (chars == null) {
            return true;
        }
        for (char c : chars) {
            if (!Character.isWhitespace(c)) {
                return false;
            }
        }
        return true;
    }
}
