package model;

import java.math.BigDecimal;
import java.sql.Date;

/**
 * Model satu transaksi pembayaran beserta data turunannya (peserta, kursus, kelas)
 * hasil JOIN. Dipakai oleh PembayaranDAO dan PembayaranFrame (UAS II).
 */
public class Pembayaran {
    private int idPembayaran;
    private int idPendaftaran;
    private String nim;
    private String namaPeserta;
    private String namaKursus;
    private String namaKelas;
    private Date tanggalBayar;
    private BigDecimal nominal;
    private String metode;
    private String status;

    public Pembayaran() {
    }

    public int getIdPembayaran() { return idPembayaran; }
    public void setIdPembayaran(int idPembayaran) { this.idPembayaran = idPembayaran; }

    public int getIdPendaftaran() { return idPendaftaran; }
    public void setIdPendaftaran(int idPendaftaran) { this.idPendaftaran = idPendaftaran; }

    public String getNim() { return nim; }
    public void setNim(String nim) { this.nim = nim; }

    public String getNamaPeserta() { return namaPeserta; }
    public void setNamaPeserta(String namaPeserta) { this.namaPeserta = namaPeserta; }

    public String getNamaKursus() { return namaKursus; }
    public void setNamaKursus(String namaKursus) { this.namaKursus = namaKursus; }

    public String getNamaKelas() { return namaKelas; }
    public void setNamaKelas(String namaKelas) { this.namaKelas = namaKelas; }

    public Date getTanggalBayar() { return tanggalBayar; }
    public void setTanggalBayar(Date tanggalBayar) { this.tanggalBayar = tanggalBayar; }

    public BigDecimal getNominal() { return nominal; }
    public void setNominal(BigDecimal nominal) { this.nominal = nominal; }

    public String getMetode() { return metode; }
    public void setMetode(String metode) { this.metode = metode; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
