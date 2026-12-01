# UAS I - Fitur User Profile (SIKURSUS Desktop)

## Cara menjalankan
1. **Database** (pilih salah satu):
   - Database BARU: buat database `db_sikursus`, lalu import `database/db_sikursus.sql` (sudah berisi kolom profil).
   - Database LAMA (sudah ada): jalankan `database/uas1_user_profile.sql` di phpMyAdmin.
2. Buka project di NetBeans, lalu **Clean and Build** (Maven akan mengunduh library).
3. Jalankan `view/LoginFrame.java` (atau `app/Main.java`).
4. Akun demo: `operator` / `Operator@123`  dan  `admin` / `Admin@123`.

## Skenario demo (sesuai soal)
1. Login sebagai `operator`.
2. Menu **Akun > Profil Saya**.
3. Ubah Nama / Email / No. HP (dan Pilih Foto) lalu klik **Simpan Perubahan**.
   Cek di phpMyAdmin: tabel `users` berubah.
4. Di bagian **Ganti Password** isi Password Lama, Baru, Konfirmasi, lalu **Ganti Password**.
   Coba juga 4 kasus tolak: password lama salah, baru kosong, konfirmasi beda, baru = lama.
5. Menu **Keluar > Logout**.
6. Login lagi dengan password baru -> berhasil.

> Catatan: setelah demo password `operator` berubah. Kembalikan lewat fitur Ganti Password
> (mis. kembali ke `Operator@123`) atau import ulang `db_sikursus.sql`.

## Daftar perubahan (tidak ada fitur lama yang dihapus)
| File | Perubahan |
|---|---|
| `database/db_sikursus.sql` | Tabel `users` + kolom `nama_lengkap, email, no_hp, foto_profil` |
| `database/uas1_user_profile.sql` | BARU - skrip ALTER TABLE untuk database yang sudah ada |
| `model/User.java` | Tambah 4 field profil (constructor lama tetap ada) |
| `dao/UserDAO.java` | Tambah `findById`, `updateProfil`, `changePassword`; `authenticate` ikut memuat kolom profil |
| `util/FotoProfilUtil.java` | BARU - validasi, simpan, dan muat foto profil (folder `foto_profil/`) |
| `view/ProfilFrame.java` | BARU - halaman Profil Saya (data dari `UserSession`) |
| `view/DashboardFrame.java` | Tambah menu Akun > Profil Saya; header menampilkan nama lengkap |
| folder `Model/` | Di-rename menjadi `model/` agar sama dengan `package model;` |

## Poin penjelasan jika ditanya dosen
- **Data dari session**: `ProfilFrame` membaca `UserSession.getCurrentUser()`, tanpa tabel pilihan.
- **Hashing**: memakai `PasswordUtil.hash/verify` yang sudah ada (PBKDF2-SHA256 + salt acak, 120.000 iterasi).
- **Password baru = lama**: dicek dengan `PasswordUtil.verify(baru, hashLama)` karena salt acak membuat
  dua hash dari password yang sama berbeda (tidak bisa dibandingkan dengan `equals`).
- **Keamanan**: `username`, `role`, `aktif` bersifat read-only; `updateProfil` hanya mengubah 4 kolom profil.
- **Struktur**: SQL berada di DAO, bukan di JFrame; foto disimpan sebagai path (bukan BLOB).
- **Refresh session**: setelah simpan, session diganti dengan data terbaru dari database.
