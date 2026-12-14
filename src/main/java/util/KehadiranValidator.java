package util;

import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Aturan validasi form Kehadiran. Mengembalikan pesan error, atau null kalau valid.
 */
public final class KehadiranValidator {

    public static final String[] STATUS = {"HADIR", "IZIN", "SAKIT", "ALPA"};
    public static final int PERTEMUAN_MIN = 1;
    public static final int PERTEMUAN_MAKS = 16;

    private KehadiranValidator() {
    }

    /** Mengubah teks yyyy-MM-dd menjadi java.sql.Date, null kalau tidak valid. */
    public static Date parseTanggal(String teks) {
        if (teks == null) {
            return null;
        }
        try {
            return Date.valueOf(LocalDate.parse(teks.trim()));
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    public static String cek(int idPendaftaran, int pertemuan,
            String tanggal, String status, String keterangan) {
        if (idPendaftaran <= 0) {
            return "Pilih peserta/pendaftaran terlebih dahulu.";
        }
        if (pertemuan < PERTEMUAN_MIN || pertemuan > PERTEMUAN_MAKS) {
            return "Pertemuan harus antara " + PERTEMUAN_MIN + " dan "
                    + PERTEMUAN_MAKS + ".";
        }
        if (tanggal == null || tanggal.trim().isEmpty()) {
            return "Tanggal wajib diisi (format yyyy-MM-dd).";
        }
        if (parseTanggal(tanggal) == null) {
            return "Format tanggal tidak valid. Contoh: 2026-12-14";
        }
        boolean statusValid = false;
        for (String s : STATUS) {
            if (s.equals(status)) {
                statusValid = true;
            }
        }
        if (!statusValid) {
            return "Status harus HADIR, IZIN, SAKIT, atau ALPA.";
        }
        if (keterangan != null && keterangan.trim().length() > 255) {
            return "Keterangan maksimal 255 karakter.";
        }
        return null;
    }
}
