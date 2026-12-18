CREATE DATABASE IF NOT EXISTS warnet_db;
USE warnet_db;

-- Admin / petugas
CREATE TABLE IF NOT EXISTS operator (
    id_operator   INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password      CHAR(64)     NOT NULL,
    nama          VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

-- Member
CREATE TABLE IF NOT EXISTS member (
    id_member INT AUTO_INCREMENT PRIMARY KEY,
    nama      VARCHAR(100)  NOT NULL,
    no_hp     VARCHAR(15)   NOT NULL UNIQUE,
    jenis     ENUM('Reguler', 'VIP') NOT NULL DEFAULT 'Reguler',
    saldo     DECIMAL(12,2) NOT NULL DEFAULT 0,
    poin      INT           NOT NULL DEFAULT 0
) ENGINE=InnoDB;

-- pc
CREATE TABLE IF NOT EXISTS unit_pc (
    nomor_pc    VARCHAR(10)  NOT NULL PRIMARY KEY,
    spesifikasi VARCHAR(100) NOT NULL,
    status      ENUM('Tersedia', 'Digunakan', 'Maintenance') NOT NULL DEFAULT 'Tersedia'
) ENGINE=InnoDB;

-- Transaksi
CREATE TABLE IF NOT EXISTS transaksi (
    id_transaksi   INT AUTO_INCREMENT PRIMARY KEY,
    id_operator    INT NOT NULL,
    id_member      INT NULL,            
    nama_pelanggan VARCHAR(100) NOT NULL,
    nomor_pc       VARCHAR(10)  NOT NULL,
    jenis_paket    ENUM('Per Jam', 'Paket Pagi', 'Paket Malam') NOT NULL,
    durasi_jam     INT NOT NULL,
    total_bayar    DECIMAL(12,2) NOT NULL,
    waktu_mulai    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    waktu_selesai  DATETIME NULL,
    FOREIGN KEY (id_operator) REFERENCES operator(id_operator),
    FOREIGN KEY (id_member)   REFERENCES member(id_member),
    FOREIGN KEY (nomor_pc)    REFERENCES unit_pc(nomor_pc)
) ENGINE=InnoDB;

-- Data operator (2 data; 'admin' sudah ada dari skrip awal, jadi dipakai INSERT IGNORE)
INSERT IGNORE INTO operator (username, password, nama) VALUES
('petugas1',  SHA2('petugas123', 256),  'Anisa'),
('petugas2', SHA2('petugas256', 256), 'Budi Santoso');

-- Data member
INSERT INTO member (nama, no_hp, jenis, saldo, poin) VALUES
('Andi Prasetyo',   '081234567801', 'Reguler', 25000.00,  10),
('Siti Aminah',     '081234567802', 'VIP',     150000.00, 85),
('Rizky Maulana',   '081234567803', 'Reguler', 5000.00,   3),
('Dewi Lestari',    '081234567804', 'VIP',     200000.00, 120),
('Fajar Nugroho',   '081234567805', 'Reguler', 50000.00,  22),
('Lina Marlina',    '081234567806', 'Reguler', 0.00,      0),
('Hendra Wijaya',   '081234567807', 'VIP',     100000.00, 64),
('Putri Ayu',       '081234567808', 'Reguler', 15000.00,  7);

-- Data unit PC
INSERT INTO unit_pc (nomor_pc, spesifikasi, status) VALUES
('PC-01', 'Intel i3 Gen 10, RAM 8GB, GTX 1650',     'Tersedia'),
('PC-02', 'Intel i3 Gen 10, RAM 8GB, GTX 1650',     'Digunakan'),
('PC-03', 'Intel i5 Gen 11, RAM 16GB, RTX 3050',    'Tersedia'),
('PC-04', 'Intel i5 Gen 11, RAM 16GB, RTX 3050',    'Digunakan'),
('PC-05', 'Intel i5 Gen 12, RAM 16GB, RTX 3060',    'Tersedia'),
('PC-06', 'Intel i7 Gen 12, RAM 32GB, RTX 3070',    'Maintenance'),
('PC-07', 'Ryzen 5 5600, RAM 16GB, RX 6600',        'Tersedia'),
('PC-08', 'Ryzen 7 5700X, RAM 32GB, RTX 3060 Ti',   'Tersedia');

-- Data transaksi
INSERT INTO transaksi
    (id_operator, id_member, nama_pelanggan, nomor_pc, jenis_paket, durasi_jam, total_bayar, waktu_mulai, waktu_selesai)
VALUES
(1, 1,    'Andi Prasetyo', 'PC-01', 'Per Jam',     2,  8000.00,  '2026-12-15 09:00:00', '2026-12-15 11:00:00'),
(2, 2,    'Siti Aminah',   'PC-03', 'Paket Pagi',  5,  15000.00, '2026-12-15 06:00:00', '2026-12-15 11:00:00'),
(2, NULL, 'Tamu - Joko',   'PC-02', 'Per Jam',     3,  12000.00, '2026-12-15 13:00:00', '2026-12-15 16:00:00'),
(1, 4,    'Dewi Lestari',  'PC-05', 'Paket Malam', 6,  18000.00, '2026-12-15 22:00:00', '2026-12-16 04:00:00'),
(1, 5,    'Fajar Nugroho', 'PC-07', 'Per Jam',     1,  4000.00,  '2026-12-16 10:00:00', '2026-12-16 11:00:00'),
(2, NULL, 'Tamu - Rina',   'PC-08', 'Per Jam',     4,  16000.00, '2026-12-16 14:00:00', '2026-12-16 18:00:00'),
(2, 7,    'Hendra Wijaya', 'PC-01', 'Paket Malam', 6,  18000.00, '2026-12-16 22:00:00', '2026-12-17 04:00:00'),
(1, 3,    'Rizky Maulana', 'PC-03', 'Per Jam',     1,  4000.00,  '2026-12-17 15:00:00', '2026-12-17 16:00:00'),
-- Transaksi yang masih berjalan (waktu_selesai NULL), cocok dengan PC berstatus 'Digunakan'
(2, 8,    'Putri Ayu',     'PC-02', 'Per Jam',     2,  8000.00,  '2026-12-18 10:00:00', NULL),
(1, NULL, 'Tamu - Bayu',   'PC-04', 'Per Jam',     3,  12000.00, '2026-12-18 11:00:00', NULL);