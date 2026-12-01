package util;

import java.util.Arrays;
import java.util.regex.Pattern;

/**
 * Validasi untuk fitur Profil Saya (UAS I).
 * Semua method mengembalikan pesan error, atau null jika data valid.
 * Dipisah dari JFrame supaya aturan validasi mudah diuji dan diperiksa.
 */
public final class ProfileValidator {
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern NO_HP = Pattern.compile("^\\+?[0-9]{8,15}$");

    private ProfileValidator() {}

    /** Validasi data profil: nama wajib, email & no. HP boleh kosong tetapi jika diisi harus benar. */
    public static String validateProfil(String namaLengkap, String email, String noHp) {
        if (namaLengkap == null || namaLengkap.trim().isEmpty()) {
            return "Nama lengkap wajib diisi.";
        }
        if (namaLengkap.trim().length() > 100) {
            return "Nama lengkap maksimal 100 karakter.";
        }
        if (email != null && !email.trim().isEmpty() && !EMAIL.matcher(email.trim()).matches()) {
            return "Format email tidak valid. Contoh: operator@gmail.com";
        }
        if (noHp != null && !noHp.trim().isEmpty() && !NO_HP.matcher(noHp.trim()).matches()) {
            return "Nomor HP harus berupa angka 8-15 digit. Contoh: 08123456789";
        }
        return null;
    }

    /**
     * Validasi ganti password sesuai alur soal:
     * password lama diperiksa dulu, baru password baru divalidasi.
     *
     * @param storedHash hash password lama yang tersimpan di database
     */
    public static String validateGantiPassword(char[] lama, char[] baru, char[] konfirmasi, String storedHash) {
        if (lama == null || lama.length == 0) {
            return "Password lama wajib diisi.";
        }
        if (!PasswordUtil.verify(lama, storedHash)) {
            return "Password lama salah.";
        }
        if (baru == null || baru.length == 0) {
            return "Password baru tidak boleh kosong.";
        }
        if (konfirmasi == null || !Arrays.equals(baru, konfirmasi)) {
            return "Konfirmasi password baru tidak sama dengan password baru.";
        }
        if (Arrays.equals(baru, lama)) {
            return "Password baru tidak boleh sama dengan password lama.";
        }
        return null;
    }
}
