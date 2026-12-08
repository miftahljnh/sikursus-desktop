package dao;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Pembayaran;
import model.PendaftaranOption;

/**
 * Akses data pembayaran (UAS II). Seluruh SQL berada di sini, bukan di JFrame.
 */
public class PembayaranDAO {

    // SELECT dasar: pembayaran + peserta + kelas + kursus (INNER JOIN seperti laporan_pembayaran)
    private static final String SELECT_DASAR =
            "SELECT pb.id_pembayaran, pb.id_pendaftaran, pb.tanggal_bayar, pb.nominal, "
          + "pb.metode, pb.status, ps.nim, ps.nama AS nama_peserta, "
          + "kls.nama_kelas, krs.nama_kursus "
          + "FROM pembayaran pb "
          + "INNER JOIN pendaftaran p ON pb.id_pendaftaran = p.id_pendaftaran "
          + "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta "
          + "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas "
          + "INNER JOIN kursus krs ON kls.id_kursus = krs.id_kursus ";

    private Pembayaran mapRow(ResultSet rs) throws SQLException {
        Pembayaran b = new Pembayaran();
        b.setIdPembayaran(rs.getInt("id_pembayaran"));
        b.setIdPendaftaran(rs.getInt("id_pendaftaran"));
        b.setNim(rs.getString("nim"));
        b.setNamaPeserta(rs.getString("nama_peserta"));
        b.setNamaKursus(rs.getString("nama_kursus"));
        b.setNamaKelas(rs.getString("nama_kelas"));
        b.setTanggalBayar(rs.getDate("tanggal_bayar"));
        b.setNominal(rs.getBigDecimal("nominal"));
        b.setMetode(rs.getString("metode"));
        b.setStatus(rs.getString("status"));
        return b;
    }

    // READ semua pembayaran (terbaru di atas)
    public List<Pembayaran> findAll() throws SQLException {
        List<Pembayaran> data = new ArrayList<>();
        String sql = SELECT_DASAR + "ORDER BY pb.id_pembayaran DESC";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                data.add(mapRow(rs));
            }
        }
        return data;
    }

    // SEARCH berdasarkan NIM / nama peserta / nama kursus
    public List<Pembayaran> search(String keyword) throws SQLException {
        List<Pembayaran> data = new ArrayList<>();
        String sql = SELECT_DASAR
                   + "WHERE ps.nim LIKE ? OR ps.nama LIKE ? OR krs.nama_kursus LIKE ? OR kls.nama_kelas LIKE ? "
                   + "ORDER BY pb.id_pembayaran DESC";
        String pattern = "%" + keyword.trim() + "%";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    data.add(mapRow(rs));
                }
            }
        }
        return data;
    }

    // READ satu pembayaran berdasarkan primary key (null jika tidak ada)
    public Pembayaran findById(int idPembayaran) throws SQLException {
        String sql = SELECT_DASAR + "WHERE pb.id_pembayaran = ?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idPembayaran);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    // Daftar pendaftaran untuk combo "Pendaftar"
    public List<PendaftaranOption> findPendaftaranOptions() throws SQLException {
        List<PendaftaranOption> data = new ArrayList<>();
        String sql = "SELECT p.id_pendaftaran, ps.nama, kls.nama_kelas "
                   + "FROM pendaftaran p "
                   + "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta "
                   + "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas "
                   + "ORDER BY p.id_pendaftaran";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("id_pendaftaran");
                data.add(new PendaftaranOption(id,
                        "#" + id + " - " + rs.getString("nama") + " / " + rs.getString("nama_kelas")));
            }
        }
        return data;
    }

    // CREATE
    public boolean insert(Pembayaran b) throws SQLException {
        String sql = "INSERT INTO pembayaran (id_pendaftaran, tanggal_bayar, nominal, metode, status) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, b.getIdPendaftaran());
            ps.setDate(2, b.getTanggalBayar());
            ps.setBigDecimal(3, b.getNominal());
            ps.setString(4, b.getMetode());
            ps.setString(5, b.getStatus());
            return ps.executeUpdate() == 1;
        }
    }

    // UPDATE berdasarkan primary key
    public boolean update(Pembayaran b) throws SQLException {
        String sql = "UPDATE pembayaran SET id_pendaftaran=?, tanggal_bayar=?, nominal=?, "
                   + "metode=?, status=? WHERE id_pembayaran=?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, b.getIdPendaftaran());
            ps.setDate(2, b.getTanggalBayar());
            ps.setBigDecimal(3, b.getNominal());
            ps.setString(4, b.getMetode());
            ps.setString(5, b.getStatus());
            ps.setInt(6, b.getIdPembayaran());
            return ps.executeUpdate() > 0;
        }
    }

    // DELETE berdasarkan primary key
    public boolean delete(int idPembayaran) throws SQLException {
        String sql = "DELETE FROM pembayaran WHERE id_pembayaran=?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idPembayaran);
            return ps.executeUpdate() > 0;
        }
    }
}
