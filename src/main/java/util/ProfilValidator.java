package util;

import java.util.regex.Pattern;

/**
 * Aturan validasi untuk form Profil dan Ganti Password.
 * Setiap method mengembalikan pesan error, atau null kalau input valid.
 */
public final class ProfilValidator {

    private static final Pattern EMAIL
            = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern HP = Pattern.compile("^\\+?[0-9]{8,15}$");

    public static final int PASSWORD_MIN = 8;

    private ProfilValidator() {
    }

    public static String cekProfil(String nama, String email, String noHp) {
        if (nama == null || nama.trim().isEmpty()) {
            return "Nama lengkap wajib diisi.";
        }
        if (nama.trim().length() > 100) {
            return "Nama lengkap maksimal 100 karakter.";
        }
        if (email != null && !email.trim().isEmpty()) {
            if (email.trim().length() > 120 || !EMAIL.matcher(email.trim()).matches()) {
                return "Format email tidak valid. Contoh: nama@example.com";
            }
        }
        if (noHp != null && !noHp.trim().isEmpty()) {
            if (!HP.matcher(bersihkanNoHp(noHp)).matches()) {
                return "No HP harus 8-15 angka (boleh diawali +).";
            }
        }
        return null;
    }

    /** Spasi dan tanda minus dibuang supaya "0812-3456 7890" tetap diterima. */
    public static String bersihkanNoHp(String noHp) {
        return noHp == null ? "" : noHp.trim().replace(" ", "").replace("-", "");
    }

    public static String cekPasswordBaru(char[] lama, char[] baru, char[] konfirmasi) {
        if (lama.length == 0) {
            return "Password lama wajib diisi.";
        }
        if (baru.length == 0) {
            return "Password baru wajib diisi.";
        }
        if (baru.length < PASSWORD_MIN) {
            return "Password baru minimal " + PASSWORD_MIN + " karakter.";
        }
        boolean huruf = false;
        boolean angka = false;
        for (char c : baru) {
            if (Character.isLetter(c)) {
                huruf = true;
            }
            if (Character.isDigit(c)) {
                angka = true;
            }
        }
        if (!huruf || !angka) {
            return "Password baru harus mengandung huruf dan angka.";
        }
        if (java.util.Arrays.equals(lama, baru)) {
            return "Password baru tidak boleh sama dengan password lama.";
        }
        if (!java.util.Arrays.equals(baru, konfirmasi)) {
            return "Konfirmasi password tidak sama dengan password baru.";
        }
        return null;
    }
}
