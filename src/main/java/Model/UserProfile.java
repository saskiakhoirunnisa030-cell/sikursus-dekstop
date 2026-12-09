package model;

/**
 * Data profil user yang sedang login (UAS I - Fitur User Profile).
 * Username, role, dan status akun bersifat read-only;
 * nama lengkap, email, no. HP, dan foto boleh diubah oleh user sendiri.
 */
public class UserProfile {
    private final int idUser;
    private final String username;
    private final String role;
    private final boolean aktif;

    private String namaLengkap;
    private String email;
    private String noHp;
    private byte[] fotoProfil; // gambar PNG, null jika belum ada foto

    public UserProfile(int idUser, String username, String role, boolean aktif) {
        this.idUser = idUser;
        this.username = username;
        this.role = role;
        this.aktif = aktif;
    }

    public int getIdUser() { return idUser; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public boolean isAktif() { return aktif; }

    /** Teks status akun untuk ditampilkan di form. */
    public String getStatusAkun() { return aktif ? "AKTIF" : "NONAKTIF"; }

    public String getNamaLengkap() { return namaLengkap; }
    public void setNamaLengkap(String namaLengkap) { this.namaLengkap = namaLengkap; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getNoHp() { return noHp; }
    public void setNoHp(String noHp) { this.noHp = noHp; }

    public byte[] getFotoProfil() { return fotoProfil; }
    public void setFotoProfil(byte[] fotoProfil) { this.fotoProfil = fotoProfil; }
}
