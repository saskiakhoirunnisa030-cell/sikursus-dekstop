package model;

/**
 * Satu pilihan pada ComboBox "Pendaftar" di halaman Pembayaran.
 * Tampil sebagai: "#2 - Siti Rahmah / DS-A".
 */
public class PendaftarItem {
    private final int idPendaftaran;
    private final String namaPeserta;
    private final String namaKelas;

    public PendaftarItem(int idPendaftaran, String namaPeserta, String namaKelas) {
        this.idPendaftaran = idPendaftaran;
        this.namaPeserta = namaPeserta;
        this.namaKelas = namaKelas;
    }

    public int getIdPendaftaran() { return idPendaftaran; }
    public String getNamaPeserta() { return namaPeserta; }
    public String getNamaKelas() { return namaKelas; }

    @Override
    public String toString() {
        return "#" + idPendaftaran + " - " + namaPeserta + " / " + namaKelas;
    }
}