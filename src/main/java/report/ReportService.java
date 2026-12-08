package report;

import config.Database;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.Date;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JOptionPane;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.view.JasperViewer;

public class ReportService {

    // 1. Report Peserta (Tanpa Parameter)
    public static void cetakPeserta() {
        tampilkanReport("/report/laporan_peserta.jasper", new HashMap<>());
    }

    // 2. Report Pendaftaran (Parameter Integer)
    public static void cetakPendaftaran(int idPendaftaran) {
        Map<String, Object> params = new HashMap<>();
        params.put("P_ID_PENDAFTARAN", idPendaftaran);
        tampilkanReport("/report/laporan_pendaftaran.jasper", params);
    }

    // 3. Report Pembayaran (Parameter Rentang Tanggal)
    public static void cetakPembayaran(Date tanggalAwal, Date tanggalAkhir) {
        Map<String, Object> params = new HashMap<>();
        params.put("P_TANGGAL_AWAL", tanggalAwal);
        params.put("P_TANGGAL_AKHIR", tanggalAkhir);
        tampilkanReport("/report/laporan_pembayaran.jasper", params);
    }

    // 4. Kuitansi Pembayaran (UAS II) - Parameter Integer P_ID_PEMBAYARAN
    //    Hanya SATU pembayaran yang dicetak, sesuai id_pembayaran yang dikirim.
    public static void cetakKuitansi(int idPembayaran) {
        Map<String, Object> params = new HashMap<>();
        params.put("P_ID_PEMBAYARAN", idPembayaran);
        tampilkanReportDenganFallback("/report/kuitansi_pembayaran", params);
    }

    // Memakai file .jasper jika ada; jika belum ada, .jrxml dikompilasi saat dijalankan.
    private static void tampilkanReportDenganFallback(String pathTanpaEkstensi, Map<String, Object> params) {
        try (Connection conn = Database.getConnection()) {
            JasperPrint print;
            InputStream jasper = ReportService.class.getResourceAsStream(pathTanpaEkstensi + ".jasper");
            if (jasper != null) {
                try (InputStream in = jasper) {
                    print = JasperFillManager.fillReport(in, params, conn);
                }
            } else {
                try (InputStream jrxml = ReportService.class.getResourceAsStream(pathTanpaEkstensi + ".jrxml")) {
                    if (jrxml == null) {
                        throw new IllegalStateException("File report tidak ditemukan: " + pathTanpaEkstensi);
                    }
                    JasperReport report = JasperCompileManager.compileReport(jrxml);
                    print = JasperFillManager.fillReport(report, params, conn);
                }
            }

            if (print.getPages().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Data pembayaran tidak ditemukan.");
                return;
            }

            JasperViewer.viewReport(print, false);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null, "Gagal mencetak kuitansi: " + ex.getMessage());
        }
    }

    // Helper umum untuk menjalankan JasperReports
    private static void tampilkanReport(String pathJasper, Map<String, Object> params) {
        try (Connection conn = Database.getConnection();
             InputStream reportStream = ReportService.class.getResourceAsStream(pathJasper)) {

            if (reportStream == null) {
                throw new IllegalStateException("File report tidak ditemukan: " + pathJasper);
            }

            JasperPrint print = JasperFillManager.fillReport(reportStream, params, conn);

            if (print.getPages().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Data laporan tidak ditemukan pada kriteria tersebut.");
                return;
            }

            JasperViewer.viewReport(print, false);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null, "Gagal mencetak laporan: " + ex.getMessage());
        }
    }

    public static void tampilkanLaporanPeserta() {
        cetakPeserta();
    }
}