package dao;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import model.User;
import util.PasswordUtil;

public class UserDAO {

    /**
     * @return object User kalau username + password cocok dan akun aktif,
     *         selain itu null.
     */
    public User authenticate(String username, char[] password)
            throws SQLException {

        String sql = "SELECT id_user, username, password_hash, role, aktif "
                + "FROM users WHERE username=? AND aktif=1";

        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()
                        && PasswordUtil.verify(
                                password,
                                rs.getString("password_hash"))) {
                    return new User(
                            rs.getInt("id_user"),
                            rs.getString("username"),
                            rs.getString("role"),
                            rs.getBoolean("aktif")
                    );
                }
            }
        }
        return null;
    }

    // ===================== PROFIL & GANTI PASSWORD =====================

    /**
     * Menambah kolom nama_lengkap, email, no_hp ke tabel users kalau belum ada.
     * Jadi aplikasi tetap jalan walaupun database/profil.sql belum dijalankan.
     */
    private void pastikanKolomProfil(Connection conn) throws SQLException {
        String[][] kolom = {
            {"nama_lengkap", "VARCHAR(100) NULL"},
            {"email", "VARCHAR(120) NULL"},
            {"no_hp", "VARCHAR(25) NULL"},
            {"foto_profil", "LONGBLOB NULL"}
        };
        String cek = "SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS "
                + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'users' "
                + "AND COLUMN_NAME = ?";
        for (String[] k : kolom) {
            boolean ada;
            try (PreparedStatement ps = conn.prepareStatement(cek)) {
                ps.setString(1, k[0]);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    ada = rs.getInt(1) > 0;
                }
            }
            if (!ada) {
                try (Statement st = conn.createStatement()) {
                    st.executeUpdate("ALTER TABLE users ADD COLUMN "
                            + k[0] + " " + k[1]);
                }
            }
        }
    }

    /** Mengisi nama lengkap, email, dan no HP milik user dari database. */
    public void muatProfil(User user) throws SQLException {
        String sql = "SELECT nama_lengkap, email, no_hp FROM users WHERE id_user=?";
        try (Connection conn = Database.getConnection()) {
            pastikanKolomProfil(conn);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, user.getIdUser());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        user.setNamaLengkap(rs.getString("nama_lengkap"));
                        user.setEmail(rs.getString("email"));
                        user.setNoHp(rs.getString("no_hp"));
                    }
                }
            }
        }
    }

    /** Mengambil foto profil (PNG/JPG dalam bentuk byte), null kalau belum ada. */
    public byte[] muatFoto(int idUser) throws SQLException {
        String sql = "SELECT foto_profil FROM users WHERE id_user=?";
        try (Connection conn = Database.getConnection()) {
            pastikanKolomProfil(conn);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, idUser);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? rs.getBytes("foto_profil") : null;
                }
            }
        }
    }

    /**
     * Menyimpan perubahan profil.
     *
     * @param ubahFoto true kalau foto ikut diganti/dihapus (foto null = hapus foto)
     * @return true kalau 1 baris berubah.
     */
    public boolean simpanProfil(int idUser, String nama, String email, String noHp,
            boolean ubahFoto, byte[] foto) throws SQLException {
        String sql = "UPDATE users SET nama_lengkap=?, email=?, no_hp=?"
                + (ubahFoto ? ", foto_profil=?" : "")
                + " WHERE id_user=?";
        try (Connection conn = Database.getConnection()) {
            pastikanKolomProfil(conn);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                int i = 1;
                ps.setString(i++, nama);
                ps.setString(i++, email.isEmpty() ? null : email);
                ps.setString(i++, noHp.isEmpty() ? null : noHp);
                if (ubahFoto) {
                    if (foto == null) {
                        ps.setNull(i++, java.sql.Types.BLOB);
                    } else {
                        ps.setBytes(i++, foto);
                    }
                }
                ps.setInt(i, idUser);
                return ps.executeUpdate() == 1;
            }
        }
    }

    /**
     * Ganti password: password lama diperiksa dulu terhadap hash di database.
     * Password baru disimpan sebagai hash PBKDF2, bukan teks asli.
     *
     * @return true kalau berhasil, false kalau password lama salah.
     */
    public boolean gantiPassword(int idUser, char[] lama, char[] baru)
            throws SQLException {
        String ambil = "SELECT password_hash FROM users WHERE id_user=?";
        String ubah = "UPDATE users SET password_hash=? WHERE id_user=?";
        try (Connection conn = Database.getConnection()) {
            String hashLama = null;
            try (PreparedStatement ps = conn.prepareStatement(ambil)) {
                ps.setInt(1, idUser);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        hashLama = rs.getString("password_hash");
                    }
                }
            }
            if (hashLama == null || !PasswordUtil.verify(lama, hashLama)) {
                return false;
            }
            try (PreparedStatement ps = conn.prepareStatement(ubah)) {
                ps.setString(1, PasswordUtil.hash(baru));
                ps.setInt(2, idUser);
                return ps.executeUpdate() == 1;
            }
        }
    }
}
