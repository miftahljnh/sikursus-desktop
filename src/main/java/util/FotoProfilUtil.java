package util;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

/**
 * Utilitas foto profil (UAS I).
 * File gambar disalin ke folder "foto_profil/" dengan nama user_{id}.{ext},
 * lalu path relatifnya disimpan di kolom users.foto_profil.
 */
public final class FotoProfilUtil {
    public static final String FOLDER = "foto_profil";
    private static final long MAKS_BYTE = 2L * 1024 * 1024; // 2 MB

    private FotoProfilUtil() {}

    /** Memeriksa file gambar (format, ukuran, dan keabsahan). Melempar IOException jika tidak valid. */
    public static void validasi(File sumber) throws IOException {
        if (sumber == null || !sumber.isFile()) {
            throw new IOException("File foto tidak ditemukan.");
        }
        if (!ekstensi(sumber.getName()).matches("jpg|jpeg|png|gif")) {
            throw new IOException("Format foto harus JPG, PNG, atau GIF.");
        }
        if (sumber.length() > MAKS_BYTE) {
            throw new IOException("Ukuran foto maksimal 2 MB.");
        }
        if (ImageIO.read(sumber) == null) {
            throw new IOException("File yang dipilih bukan gambar yang valid.");
        }
    }

    /** Menyalin foto ke folder aplikasi dan mengembalikan path relatif untuk disimpan di database. */
    public static String simpan(File sumber, int idUser) throws IOException {
        validasi(sumber);

        Path dir = Paths.get(FOLDER);
        Files.createDirectories(dir);

        Path tujuan = dir.resolve("user_" + idUser + "." + ekstensi(sumber.getName()));
        Path asal = sumber.toPath().toAbsolutePath().normalize();
        Path tujuanAbs = tujuan.toAbsolutePath().normalize();

        if (!asal.equals(tujuanAbs)) {
            // hapus foto lama milik user ini (mis. beda ekstensi) agar tidak menumpuk
            try (DirectoryStream<Path> ds = Files.newDirectoryStream(dir, "user_" + idUser + ".*")) {
                for (Path lama : ds) {
                    Files.deleteIfExists(lama);
                }
            }
            Files.copy(asal, tujuanAbs, StandardCopyOption.REPLACE_EXISTING);
        }
        return FOLDER + "/" + tujuan.getFileName();
    }

    public static ImageIcon muat(String path, int ukuran) {
        if (path == null || path.trim().isEmpty()) return null;
        return muat(new File(path), ukuran);
    }

    /** Memuat gambar dan menskalakannya agar muat dalam kotak ukuran x ukuran (proporsi tetap). */
    public static ImageIcon muat(File file, int ukuran) {
        try {
            if (file == null || !file.isFile()) return null;
            BufferedImage src = ImageIO.read(file);
            if (src == null) return null;

            double skala = Math.min((double) ukuran / src.getWidth(), (double) ukuran / src.getHeight());
            int w = Math.max(1, (int) Math.round(src.getWidth() * skala));
            int h = Math.max(1, (int) Math.round(src.getHeight() * skala));

            BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = out.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g.drawImage(src, 0, 0, w, h, null);
            g.dispose();
            return new ImageIcon(out);
        } catch (IOException ex) {
            return null;
        }
    }

    private static String ekstensi(String nama) {
        int titik = nama.lastIndexOf('.');
        return titik < 0 ? "" : nama.substring(titik + 1).toLowerCase();
    }
}
