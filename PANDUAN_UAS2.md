# UAS II - Fitur Kuitansi Jasper Per Pembayaran (SIKURSUS Desktop)

## Cara menjalankan
1. Database: tidak ada perubahan struktur. Pakai `database/db_sikursus.sql` yang sudah ada.
   (Opsional) jalankan `database/uas2_demo_pembayaran.sql` untuk menambah 2 data pembayaran.
2. Buka project di NetBeans, **Clean and Build** (Maven mengunduh library).
3. Jalankan `view/LoginFrame.java`, login `admin` / `Admin@123` atau `operator` / `Operator@123`.

## Skenario demo (sesuai soal)
1. Menu **Transaksi > Pembayaran** -> halaman **Transaksi Pembayaran** (form + JTable semua pembayaran). Klik baris untuk mengisi form; tersedia Simpan, Ubah, Hapus, Reset, Cari, Cetak Semua, Cetak Periode.
2. Klik **Cetak Kuitansi** tanpa memilih baris -> muncul peringatan "Pilih satu pembayaran...".
3. Pilih pembayaran ID 1 -> **Cetak Kuitansi** -> JasperViewer hanya menampilkan kuitansi ID 1.
4. Tutup viewer, pilih pembayaran ID 2 -> **Cetak Kuitansi** -> kuitansi berubah (peserta, kursus, nominal, metode berbeda).

## Alur kerja
JTable (pilih baris) -> ambil `id_pembayaran` (kolom 0) -> `ReportService.cetakKuitansi(id)`
-> parameter Jasper `P_ID_PEMBAYARAN` -> `WHERE pb.id_pembayaran = $P{P_ID_PEMBAYARAN}` -> JasperViewer.

## Isi kuitansi
No. Transaksi, Nama, NIM, Kursus, Kelas, Tanggal, Metode, Total Bayar (format Rp500.000), Status.

## Daftar perubahan (tidak ada fitur lama yang dihapus)
| File | Perubahan |
|---|---|
| `model/Pembayaran.java`, `model/PendaftaranOption.java` | BARU - model pembayaran (+ data peserta/kursus/kelas) dan item combo Pendaftar |
| `dao/PembayaranDAO.java` | BARU - `findAll`, `search`, `findById`, `findPendaftaranOptions`, `insert`, `update`, `delete` (semua SQL di DAO) |
| `view/PembayaranFrame.java` | BARU - halaman Transaksi Pembayaran: form CRUD, JTable, pencarian, Cetak Semua/Periode, tombol **Cetak Kuitansi** |
| `report/ReportService.java` | Tambah `cetakKuitansi(int idPembayaran)`; `tampilkanLaporanPeserta()` yang tadinya `UnsupportedOperationException` kini memanggil `cetakPeserta()` |
| `resources/report/kuitansi_pembayaran.jrxml` | BARU - desain kuitansi, parameter `P_ID_PEMBAYARAN` |
| `view/DashboardFrame.java` | Menu Transaksi > Pembayaran kini membuka `PembayaranFrame` (sebelumnya hanya dialog "sedang dikembangkan") |
| `database/uas2_demo_pembayaran.sql` | BARU (opsional) - data demo |

## Poin penjelasan jika ditanya dosen
- **Satu pembayaran saja**: query report memakai `WHERE id_pembayaran = parameter`, bukan rentang/semua data.
- **Kompilasi report**: `ReportService` memakai `kuitansi_pembayaran.jasper` bila ada; bila belum ada,
  `.jrxml` dikompilasi otomatis saat tombol diklik (`JasperCompileManager`). Boleh juga dibuka di
  Jaspersoft Studio -> Compile -> simpan `.jasper` di folder yang sama.
- **JOIN**: pembayaran -> pendaftaran -> peserta, kelas -> kursus (sama dengan laporan_pembayaran).
- **Struktur**: SQL di DAO, tampilan di view, pemanggilan Jasper di report/ReportService.
