-- UAS I: Fitur User Profile
-- Jalankan skrip ini HANYA jika database db_sikursus Anda sudah ada
-- (jika membuat database baru dari db_sikursus.sql, kolom ini sudah termasuk).

USE db_sikursus;

ALTER TABLE users
  ADD COLUMN nama_lengkap VARCHAR(100) NULL,
  ADD COLUMN email        VARCHAR(120) NULL,
  ADD COLUMN no_hp        VARCHAR(25)  NULL,
  ADD COLUMN foto_profil  VARCHAR(255) NULL;

-- Data awal agar halaman Profil Saya tidak kosong saat demo
UPDATE users SET nama_lengkap = 'Administrator', email = 'admin@gmail.com',    no_hp = '081200000001' WHERE username = 'admin';
UPDATE users SET nama_lengkap = 'Operator',      email = 'operator@gmail.com', no_hp = '08123456789'  WHERE username = 'operator';
