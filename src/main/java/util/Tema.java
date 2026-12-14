package util;

import java.awt.Color;

/**
 * Tema warna terpusat untuk seluruh tampilan SIKURSUS.
 * Palette utama (Color Hunt): #BAE5D5, #D7ACD4, #EEC2C2, #F2F2B0.
 * Ubah warna di sini saja, semua frame ikut berubah.
 */
public final class Tema {

    private Tema() {
    }

    // ---- Palette utama ----
    public static final Color MINT     = new Color(0xBA, 0xE5, 0xD5); // #BAE5D5
    public static final Color LAVENDER = new Color(0xD7, 0xAC, 0xD4); // #D7ACD4
    public static final Color PINK     = new Color(0xEE, 0xC2, 0xC2); // #EEC2C2
    public static final Color KUNING   = new Color(0xF2, 0xF2, 0xB0); // #F2F2B0

    // ---- Turunan (agar teks terbaca di atas warna pastel) ----
    public static final Color LATAR    = new Color(250, 246, 250);    // latar halaman
    public static final Color FIELD    = new Color(252, 252, 236);    // latar text field
    public static final Color NONAKTIF = new Color(236, 228, 236);    // field read-only
    public static final Color GARIS    = new Color(178, 134, 175);    // border
    public static final Color TEKS     = new Color(62, 38, 66);       // teks utama (ungu tua)
    public static final Color TEKS_SOFT = new Color(110, 78, 116);    // teks sekunder
}
