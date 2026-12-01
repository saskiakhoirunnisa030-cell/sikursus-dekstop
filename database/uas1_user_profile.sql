-- =====================================================================
-- UAS I - Fitur User Profile (SIKURSUS Desktop)
-- Menambah kolom profil pada tabel `users` di database `db_sikursus`.
--
-- CATATAN: Menjalankan file ini bersifat OPSIONAL.
-- Aplikasi sudah menambahkan kolom-kolom ini otomatis (UserDAO.ensureProfileColumns)
-- saat halaman "Profil Saya" pertama kali dibuka.
-- Jika kolom sudah ada, perintah di bawah akan error "Duplicate column name" (aman diabaikan).
-- =====================================================================
USE `db_sikursus`;

ALTER TABLE `users`
  ADD COLUMN `nama_lengkap` VARCHAR(100) NULL AFTER `aktif`,
  ADD COLUMN `email`        VARCHAR(120) NULL AFTER `nama_lengkap`,
  ADD COLUMN `no_hp`        VARCHAR(25)  NULL AFTER `email`,
  ADD COLUMN `foto_profil`  LONGBLOB     NULL AFTER `no_hp`;

-- (Opsional) isi contoh data profil untuk akun operator seperti pada soal:
-- UPDATE `users` SET nama_lengkap='Operator SIKURSUS', email='operator@gmail.com', no_hp='08123456789'
-- WHERE username='operator';
