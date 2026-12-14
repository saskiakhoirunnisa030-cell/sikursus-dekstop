-- Jalankan sekali di phpMyAdmin pada database db_sikursus
ALTER TABLE instruktur
  ADD COLUMN IF NOT EXISTS jenis_kelamin ENUM('L','P') NOT NULL DEFAULT 'L',
  ADD COLUMN IF NOT EXISTS status VARCHAR(20) NOT NULL DEFAULT 'Aktif',
  ADD COLUMN IF NOT EXISTS catatan TEXT NULL;
