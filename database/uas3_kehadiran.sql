-- UAS III - Modul Kehadiran (SIKURSUS Desktop)
-- Jalankan di phpMyAdmin setelah db_sikursus.sql. Aman dijalankan berulang.
USE `db_sikursus`;

CREATE TABLE IF NOT EXISTS `kehadiran` (
  `id_kehadiran`   int(11) NOT NULL AUTO_INCREMENT,
  `id_pendaftaran` int(11) NOT NULL,
  `pertemuan`      int(11) NOT NULL,
  `tanggal`        date NOT NULL,
  `status`         enum('HADIR','IZIN','SAKIT','ALPA') NOT NULL DEFAULT 'HADIR',
  `keterangan`     varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id_kehadiran`),
  UNIQUE KEY `uk_pendaftaran_pertemuan` (`id_pendaftaran`,`pertemuan`),
  CONSTRAINT `fk_kehadiran_pendaftaran`
    FOREIGN KEY (`id_pendaftaran`) REFERENCES `pendaftaran` (`id_pendaftaran`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
