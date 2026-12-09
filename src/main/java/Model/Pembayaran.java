package model;

import java.math.BigDecimal;
import java.sql.Date;

/**
 * Data satu transaksi pembayaran beserta info peserta, kursus, dan kelas
 * (hasil join pembayaran - pendaftaran - peserta - kelas - kursus).
 */
public class Pembayaran {
    private final int idPembayaran;
    private final int idPendaftaran;
    private final Date tanggalBayar;
    private final BigDecimal nominal;
    private final String metode;
    private final String status;
    private final String nim;
    private final String namaPeserta;
    private final String namaKursus;
    private final String namaKelas;

    public Pembayaran(int idPembayaran, int idPendaftaran, Date tanggalBayar,
            BigDecimal nominal, String metode, String status,
            String nim, String namaPeserta, String namaKursus, String namaKelas) {
        this.idPembayaran = idPembayaran;
        this.idPendaftaran = idPendaftaran;
        this.tanggalBayar = tanggalBayar;
        this.nominal = nominal;
        this.metode = metode;
        this.status = status;
        this.nim = nim;
        this.namaPeserta = namaPeserta;
        this.namaKursus = namaKursus;
        this.namaKelas = namaKelas;
    }

    public int getIdPembayaran() { return idPembayaran; }
    public int getIdPendaftaran() { return idPendaftaran; }
    public Date getTanggalBayar() { return tanggalBayar; }
    public BigDecimal getNominal() { return nominal; }
    public String getMetode() { return metode; }
    public String getStatus() { return status; }
    public String getNim() { return nim; }
    public String getNamaPeserta() { return namaPeserta; }
    public String getNamaKursus() { return namaKursus; }
    public String getNamaKelas() { return namaKelas; }
}
