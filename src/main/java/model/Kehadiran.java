package model;

import java.sql.Date;

/**
 * Satu catatan kehadiran peserta pada satu pertemuan kelas.
 * nim, namaPeserta, dan namaKelas hanya terisi saat data dibaca dari
 * database (hasil JOIN) untuk ditampilkan di JTable.
 */
public class Kehadiran {

    private int idKehadiran;
    private int idPendaftaran;
    private int pertemuan;
    private Date tanggal;
    private String status;
    private String keterangan;

    // data tampilan (hasil JOIN)
    private String nim = "";
    private String namaPeserta = "";
    private String namaKelas = "";

    public Kehadiran() {
    }

    public Kehadiran(int idPendaftaran, int pertemuan, Date tanggal,
            String status, String keterangan) {
        this.idPendaftaran = idPendaftaran;
        this.pertemuan = pertemuan;
        this.tanggal = tanggal;
        this.status = status;
        this.keterangan = keterangan == null ? "" : keterangan;
    }

    public int getIdKehadiran() {
        return idKehadiran;
    }

    public void setIdKehadiran(int idKehadiran) {
        this.idKehadiran = idKehadiran;
    }

    public int getIdPendaftaran() {
        return idPendaftaran;
    }

    public int getPertemuan() {
        return pertemuan;
    }

    public Date getTanggal() {
        return tanggal;
    }

    public String getStatus() {
        return status;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public String getNim() {
        return nim;
    }

    public String getNamaPeserta() {
        return namaPeserta;
    }

    public String getNamaKelas() {
        return namaKelas;
    }

    public void setInfoTampilan(String nim, String namaPeserta, String namaKelas) {
        this.nim = nim == null ? "" : nim;
        this.namaPeserta = namaPeserta == null ? "" : namaPeserta;
        this.namaKelas = namaKelas == null ? "" : namaKelas;
    }
}
