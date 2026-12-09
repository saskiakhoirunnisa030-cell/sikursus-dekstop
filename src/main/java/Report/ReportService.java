package report;

import config.Database;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.sql.Connection;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import javax.swing.JOptionPane;
import model.User;
import net.sf.jasperreports.engine.JRParameter;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.util.JRLoader;
import net.sf.jasperreports.view.JasperViewer;
import util.UserSession;

public class ReportService {

    public static void tampilkanLaporanPeserta() {
        String reportPath = "/report/laporan_peserta.jasper";

        try (Connection conn = Database.getConnection();
             InputStream reportStream = ReportService.class.getResourceAsStream(reportPath)) {

            if (conn == null) {
                JOptionPane.showMessageDialog(
                        null,
                        "Koneksi database gagal. Pastikan MySQL/XAMPP sudah aktif dan database db_sikursus tersedia.",
                        "Error Koneksi",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            if (reportStream == null) {
                JOptionPane.showMessageDialog(
                        null,
                        "File laporan tidak ditemukan di classpath: " + reportPath
                                + "\nPastikan laporan_peserta.jasper ada di src/main/resources/report/ lalu Clean and Build.",
                        "Error Report",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            JasperPrint jasperPrint = JasperFillManager.fillReport(
                    reportStream,
                    new HashMap<>(),
                    conn
            );

            // Parameter kedua 'false' agar menutup JasperViewer tidak mematikan aplikasi utama
            JasperViewer.viewReport(jasperPrint, false);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    null,
                    "Gagal menampilkan laporan: " + ex.getMessage(),
                    "Error Cetak",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    public static void cetakPendaftaran(Integer idPendaftaran) {
        String reportPath = "/report/laporan_pendaftaran.jasper";

        try (Connection conn = Database.getConnection();
             InputStream reportStream = ReportService.class.getResourceAsStream(reportPath)) {

            if (conn == null) {
                JOptionPane.showMessageDialog(
                        null,
                        "Koneksi database gagal. Pastikan MySQL/XAMPP sudah aktif dan database db_sikursus tersedia.",
                        "Error Koneksi",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            if (reportStream == null) {
                JOptionPane.showMessageDialog(
                        null,
                        "File laporan tidak ditemukan di classpath: " + reportPath
                                + "\nPastikan laporan_pendaftaran.jasper ada di src/main/resources/report/ lalu Clean and Build.",
                        "Error Report",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            Map<String, Object> params = new HashMap<>();
            params.put("P_ID_PENDAFTARAN", idPendaftaran);

            JasperPrint jasperPrint = JasperFillManager.fillReport(
                    reportStream,
                    params,
                    conn
            );

            if (jasperPrint.getPages().isEmpty()) {
                JOptionPane.showMessageDialog(
                        null,
                        "Tidak ada data pendaftaran untuk ID tersebut.",
                        "Informasi",
                        JOptionPane.INFORMATION_MESSAGE
                );
                return;
            }

            // Parameter kedua 'false' agar menutup JasperViewer tidak mematikan aplikasi utama
            JasperViewer.viewReport(jasperPrint, false);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    null,
                    "Gagal menampilkan laporan pendaftaran: " + ex.getMessage(),
                    "Error Cetak",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    public static void cetakPembayaran(java.sql.Date tanggalAwal, java.sql.Date tanggalAkhir) {
        String reportPath = "/report/laporan_pembayaran.jasper";

        try (Connection conn = Database.getConnection();
             InputStream reportStream = ReportService.class.getResourceAsStream(reportPath)) {

            if (conn == null) {
                JOptionPane.showMessageDialog(
                        null,
                        "Koneksi database gagal. Pastikan MySQL/XAMPP sudah aktif dan database db_sikursus tersedia.",
                        "Error Koneksi",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            if (reportStream == null) {
                JOptionPane.showMessageDialog(
                        null,
                        "File laporan tidak ditemukan di classpath: " + reportPath
                                + "\nPastikan laporan_pembayaran.jasper ada di src/main/resources/report/ lalu Clean and Build.",
                        "Error Report",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            Map<String, Object> params = new HashMap<>();
            params.put("P_TANGGAL_AWAL", tanggalAwal);
            params.put("P_TANGGAL_AKHIR", tanggalAkhir);

            JasperPrint jasperPrint = JasperFillManager.fillReport(
                    reportStream,
                    params,
                    conn
            );

            if (jasperPrint.getPages().isEmpty()) {
                JOptionPane.showMessageDialog(
                        null,
                        "Tidak ada data pembayaran pada rentang tanggal tersebut.",
                        "Informasi",
                        JOptionPane.INFORMATION_MESSAGE
                );
                return;
            }

            JasperViewer.viewReport(jasperPrint, false);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    null,
                    "Gagal menampilkan laporan pembayaran: " + ex.getMessage(),
                    "Error Cetak",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =====================================================================
    //  UAS II - KUITANSI PEMBAYARAN (SATU PEMBAYARAN)
    // =====================================================================

    /** Cache laporan kuitansi agar kompilasi .jrxml hanya terjadi sekali per sesi aplikasi. */
    private static JasperReport kuitansiReport;

    /** Membuka resource laporan; mencoba folder /report dan /Report. */
    private static InputStream bukaResourceLaporan(String namaFile) {
        InputStream in = ReportService.class.getResourceAsStream("/report/" + namaFile);
        if (in == null) {
            in = ReportService.class.getResourceAsStream("/Report/" + namaFile);
        }
        return in;
    }

    /**
     * Memuat laporan kuitansi. Jika kuitansi_pembayaran.jasper sudah ada, file itu dipakai.
     * Jika tidak, kuitansi_pembayaran.jrxml dikompilasi otomatis (tidak perlu Jaspersoft Studio).
     */
    private static synchronized JasperReport muatLaporanKuitansi() throws Exception {
        if (kuitansiReport != null) {
            return kuitansiReport;
        }
        try (InputStream jasper = bukaResourceLaporan("kuitansi_pembayaran.jasper")) {
            if (jasper != null) {
                kuitansiReport = (JasperReport) JRLoader.loadObject(jasper);
                return kuitansiReport;
            }
        }
        try (InputStream jrxml = bukaResourceLaporan("kuitansi_pembayaran.jrxml")) {
            if (jrxml == null) {
                throw new FileNotFoundException(
                        "kuitansi_pembayaran.jrxml tidak ditemukan di src/main/resources/Report/. "
                        + "Pastikan file ada di sana lalu Clean and Build.");
            }
            kuitansiReport = JasperCompileManager.compileReport(jrxml);
        }
        return kuitansiReport;
    }

    /**
     * Mencetak kuitansi untuk SATU pembayaran saja.
     * id_pembayaran dikirim ke Jasper lewat parameter P_ID_PEMBAYARAN.
     */
    public static void cetakKuitansi(int idPembayaran) {
        try (Connection conn = Database.getConnection()) {

            if (conn == null) {
                JOptionPane.showMessageDialog(
                        null,
                        "Koneksi database gagal. Pastikan MySQL/XAMPP sudah aktif dan database db_sikursus tersedia.",
                        "Error Koneksi",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            JasperReport report = muatLaporanKuitansi();

            User petugas = UserSession.getCurrentUser();

            Map<String, Object> params = new HashMap<>();
            params.put("P_ID_PEMBAYARAN", Integer.valueOf(idPembayaran));
            params.put("P_PETUGAS", petugas != null ? petugas.getUsername() : "Petugas");
            params.put(JRParameter.REPORT_LOCALE, new Locale("id", "ID"));

            JasperPrint jasperPrint = JasperFillManager.fillReport(report, params, conn);

            if (jasperPrint.getPages().isEmpty()) {
                JOptionPane.showMessageDialog(
                        null,
                        "Tidak ada data pembayaran untuk ID " + idPembayaran + ".",
                        "Informasi",
                        JOptionPane.INFORMATION_MESSAGE
                );
                return;
            }

            JasperViewer viewer = new JasperViewer(jasperPrint, false);
            viewer.setTitle("Kuitansi Pembayaran No. " + idPembayaran);
            viewer.setVisible(true);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    null,
                    "Gagal menampilkan kuitansi: " + ex.getMessage(),
                    "Error Cetak",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
