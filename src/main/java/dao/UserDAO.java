package dao;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import model.User;
import util.PasswordUtil;

public class UserDAO {

    private static final String KOLOM =
            "id_user, username, password_hash, role, aktif, nama_lengkap, email, no_hp, foto_profil";

    // Mengubah satu baris ResultSet menjadi object User
    private User mapRow(ResultSet rs) throws SQLException {
        return new User(
                rs.getInt("id_user"),
                rs.getString("username"),
                rs.getString("role"),
                rs.getBoolean("aktif"),
                rs.getString("nama_lengkap"),
                rs.getString("email"),
                rs.getString("no_hp"),
                rs.getString("foto_profil")
        );
    }

    // LOGIN
    public User authenticate(String username, char[] password) throws SQLException {
        String sql = "SELECT " + KOLOM + " FROM users WHERE username=? AND aktif=1";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && PasswordUtil.verify(password, rs.getString("password_hash"))) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    // UAS I: ambil data terbaru berdasarkan id (dipakai untuk refresh session)
    public User findById(int idUser) throws SQLException {
        String sql = "SELECT " + KOLOM + " FROM users WHERE id_user=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    // UAS I Bagian A: hanya 4 kolom profil yang diubah.
    // username, role, dan aktif sengaja TIDAK ikut diubah.
    public boolean updateProfil(User u) throws SQLException {
        String sql = "UPDATE users SET nama_lengkap=?, email=?, no_hp=?, foto_profil=? WHERE id_user=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u.getNamaLengkap());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getNoHp());
            ps.setString(4, u.getFotoProfil());
            ps.setInt(5, u.getIdUser());
            return ps.executeUpdate() == 1;
        }
    }

    // UAS I Bagian B: ganti password.
    // Alur: cek password lama -> validasi password baru -> hash -> update database.
    // Jika validasi gagal, dilempar IllegalArgumentException berisi pesan untuk user.
    public void changePassword(int idUser, char[] lama, char[] baru, char[] konfirmasi)
            throws SQLException {
        String hashLama = ambilHash(idUser);

        if (!PasswordUtil.verify(lama, hashLama)) {
            throw new IllegalArgumentException("Password lama salah.");
        }
        if (baru == null || baru.length == 0) {
            throw new IllegalArgumentException("Password baru tidak boleh kosong.");
        }
        if (!Arrays.equals(baru, konfirmasi)) {
            throw new IllegalArgumentException("Konfirmasi password baru tidak sama.");
        }
        // Hash memakai salt acak, jadi tidak bisa dibandingkan dengan equals().
        // Cara yang benar: verifikasi password baru terhadap hash lama.
        if (PasswordUtil.verify(baru, hashLama)) {
            throw new IllegalArgumentException("Password baru tidak boleh sama dengan password lama.");
        }

        String sql = "UPDATE users SET password_hash=? WHERE id_user=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, PasswordUtil.hash(baru)); // disimpan sebagai hash, bukan teks biasa
            ps.setInt(2, idUser);
            ps.executeUpdate();
        }
    }

    private String ambilHash(int idUser) throws SQLException {
        String sql = "SELECT password_hash FROM users WHERE id_user=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }
}
