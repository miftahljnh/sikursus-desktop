package dao;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.PembayaranInfo;

public class PembayaranDAO {

    private static final String SELECT_DASAR
            = "SELECT pb.id_pembayaran, ps.nim, ps.nama AS nama_peserta, "
            + "krs.nama_kursus, kls.nama_kelas, pb.tanggal_bayar, pb.nominal, "
            + "pb.metode, pb.status AS status_pembayaran "
            + "FROM pembayaran pb "
            + "INNER JOIN pendaftaran p ON pb.id_pendaftaran = p.id_pendaftaran "
            + "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta "
            + "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas "
            + "INNER JOIN kursus krs ON kls.id_kursus = krs.id_kursus ";

    private PembayaranInfo mapRow(ResultSet rs) throws SQLException {
        return new PembayaranInfo(
                rs.getInt("id_pembayaran"),
                rs.getString("nim"),
                rs.getString("nama_peserta"),
                rs.getString("nama_kursus"),
                rs.getString("nama_kelas"),
                rs.getDate("tanggal_bayar"),
                rs.getBigDecimal("nominal"),
                rs.getString("metode"),
                rs.getString("status_pembayaran")
        );
    }

    public List<PembayaranInfo> findAll() throws SQLException {
        List<PembayaranInfo> data = new ArrayList<>();
        String sql = SELECT_DASAR + "ORDER BY pb.id_pembayaran";

        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                data.add(mapRow(rs));
            }
        }
        return data;
    }

    public List<PembayaranInfo> search(String keyword) throws SQLException {
        List<PembayaranInfo> data = new ArrayList<>();
        String sql = SELECT_DASAR
                + "WHERE ps.nim LIKE ? OR ps.nama LIKE ? OR krs.nama_kursus LIKE ? "
                + "OR kls.nama_kelas LIKE ? OR pb.metode LIKE ? "
                + "ORDER BY pb.id_pembayaran";
        String pattern = "%" + keyword.trim() + "%";

        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            for (int i = 1; i <= 5; i++) {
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
}
