-- OPSIONAL (UAS II): data tambahan agar demo "pilih dua transaksi berbeda" lebih jelas.
-- Tidak mengubah struktur tabel. Jalankan di phpMyAdmin pada database db_sikursus.
INSERT INTO `pembayaran` (`id_pendaftaran`, `tanggal_bayar`, `nominal`, `metode`, `status`) VALUES
(1, '2026-12-08', 250000.00, 'TUNAI', 'MENUNGGU'),
(2, '2026-12-08', 150000.00, 'QRIS',  'LUNAS');
