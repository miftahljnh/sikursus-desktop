package model;

/** Item combo "Pendaftar" pada halaman Transaksi Pembayaran: "#2 - Siti Rahmah / DS-A". */
public class PendaftaranOption {
    private final int idPendaftaran;
    private final String label;

    public PendaftaranOption(int idPendaftaran, String label) {
        this.idPendaftaran = idPendaftaran;
        this.label = label;
    }

    public int getIdPendaftaran() { return idPendaftaran; }

    @Override
    public String toString() { return label; }
}
