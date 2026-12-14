package dao;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Kehadiran;

/**
 * Semua SQL untuk modul Kehadiran. Tabel kehadiran dibuat otomatis kalau
 * belum ada, jadi aplikasi tetap jalan walaupun database/kehadiran.sql
 * belum dijalankan.
 */
public class KehadiranDAO {

    /** Kode error MySQL untuk data kembar (pertemuan yang sama untuk pendaftaran yang sama). */
    public static final int ERROR_DUPLIKAT = 1062;

    private static final String SELECT_DASAR
            = "SELECT k.id_kehadiran, k.id_pendaftaran, k.pertemuan, k.tanggal, "
            + "k.status, k.keterangan, ps.nim, ps.nama AS nama_peserta, kls.nama_kelas "
            + "FROM kehadiran k "
            + "INNER JOIN pendaftaran p ON k.id_pendaftaran = p.id_pendaftaran "
            + "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta "
            + "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas ";

    private Connection buka() throws SQLException {
        Connection conn = Database.getConnection();
        try (Statement st = conn.createStatement()) {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS kehadiran ("
                    + "id_kehadiran INT AUTO_INCREMENT PRIMARY KEY, "
                    + "id_pendaftaran INT NOT NULL, "
                    + "pertemuan INT NOT NULL, "
                    + "tanggal DATE NOT NULL, "
                    + "status ENUM('HADIR','IZIN','SAKIT','ALPA') NOT NULL DEFAULT 'HADIR', "
                    + "keterangan VARCHAR(255) NULL, "
                    + "UNIQUE KEY uk_pendaftaran_pertemuan (id_pendaftaran, pertemuan), "
                    + "CONSTRAINT fk_kehadiran_pendaftaran FOREIGN KEY (id_pendaftaran) "
                    + "REFERENCES pendaftaran(id_pendaftaran))");
        } catch (SQLException ex) {
            conn.close();
            throw ex;
        }
        return conn;
    }

    private Kehadiran mapRow(ResultSet rs) throws SQLException {
        Kehadiran k = new Kehadiran(
                rs.getInt("id_pendaftaran"),
                rs.getInt("pertemuan"),
                rs.getDate("tanggal"),
                rs.getString("status"),
                rs.getString("keterangan"));
        k.setIdKehadiran(rs.getInt("id_kehadiran"));
        k.setInfoTampilan(rs.getString("nim"),
                rs.getString("nama_peserta"), rs.getString("nama_kelas"));
        return k;
    }

    public List<Kehadiran> findAll() throws SQLException {
        List<Kehadiran> data = new ArrayList<>();
        String sql = SELECT_DASAR + "ORDER BY k.id_kehadiran";
        try (Connection conn = buka();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                data.add(mapRow(rs));
            }
        }
        return data;
    }

    public List<Kehadiran> search(String keyword) throws SQLException {
        List<Kehadiran> data = new ArrayList<>();
        String sql = SELECT_DASAR
                + "WHERE ps.nim LIKE ? OR ps.nama LIKE ? OR kls.nama_kelas LIKE ? "
                + "OR k.status LIKE ? ORDER BY k.id_kehadiran";
        String pattern = "%" + keyword.trim() + "%";
        try (Connection conn = buka();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 1; i <= 4; i++) {
                ps.setString(i, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    data.add(mapRow(rs));
                }
            }
        }
        return data;
    }

    public boolean insert(Kehadiran k) throws SQLException {
        String sql = "INSERT INTO kehadiran "
                + "(id_pendaftaran, pertemuan, tanggal, status, keterangan) "
                + "VALUES (?,?,?,?,?)";
        try (Connection conn = buka();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, k.getIdPendaftaran());
            ps.setInt(2, k.getPertemuan());
            ps.setDate(3, k.getTanggal());
            ps.setString(4, k.getStatus());
            ps.setString(5, kosongJadiNull(k.getKeterangan()));
            return ps.executeUpdate() == 1;
        }
    }

    public boolean update(Kehadiran k) throws SQLException {
        String sql = "UPDATE kehadiran SET id_pendaftaran=?, pertemuan=?, "
                + "tanggal=?, status=?, keterangan=? WHERE id_kehadiran=?";
        try (Connection conn = buka();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, k.getIdPendaftaran());
            ps.setInt(2, k.getPertemuan());
            ps.setDate(3, k.getTanggal());
            ps.setString(4, k.getStatus());
            ps.setString(5, kosongJadiNull(k.getKeterangan()));
            ps.setInt(6, k.getIdKehadiran());
            return ps.executeUpdate() == 1;
        }
    }

    public boolean delete(int idKehadiran) throws SQLException {
        String sql = "DELETE FROM kehadiran WHERE id_kehadiran=?";
        try (Connection conn = buka();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idKehadiran);
            return ps.executeUpdate() == 1;
        }
    }

    private String kosongJadiNull(String s) {
        return s == null || s.trim().isEmpty() ? null : s.trim();
    }
}
