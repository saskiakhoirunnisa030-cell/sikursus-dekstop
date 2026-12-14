package model;

import java.sql.Date;

/** Satu catatan kehadiran peserta pada satu pertemuan kelas. */
public class Kehadiran {
    private final int idKehadiran;
    private final int idPendaftaran;
    private final int pertemuan;
    private final Date tanggal;
    private final String status;
    private final String keterangan;
    private final String namaPeserta;
    private final String namaKelas;

    /** Dipakai form saat menyimpan / mengubah data. */
    public Kehadiran(int idKehadiran, int idPendaftaran, int pertemuan,
            Date tanggal, String status, String keterangan) {
        this(idKehadiran, idPendaftaran, pertemuan, tanggal, status, keterangan, "", "");
    }

    /** Dipakai DAO saat membaca data (termasuk nama peserta dan kelas). */
    public Kehadiran(int idKehadiran, int idPendaftaran, int pertemuan,
            Date tanggal, String status, String keterangan,
            String namaPeserta, String namaKelas) {
        this.idKehadiran = idKehadiran;
        this.idPendaftaran = idPendaftaran;
        this.pertemuan = pertemuan;
        this.tanggal = tanggal;
        this.status = status;
        this.keterangan = keterangan;
        this.namaPeserta = namaPeserta;
        this.namaKelas = namaKelas;
    }

    public int getIdKehadiran() { return idKehadiran; }
    public int getIdPendaftaran() { return idPendaftaran; }
    public int getPertemuan() { return pertemuan; }
    public Date getTanggal() { return tanggal; }
    public String getStatus() { return status; }
    public String getKeterangan() { return keterangan; }
    public String getNamaPeserta() { return namaPeserta; }
    public String getNamaKelas() { return namaKelas; }
}
