CREATE DATABASE IF NOT EXISTS warnet_db;
USE warnet_db;

-- Admin / petugas
CREATE TABLE IF NOT EXISTS operator (
    id_operator   INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password      CHAR(64)     NOT NULL,
    nama          VARCHAR(100) NOT NULL,
    role          ENUM('Admin', 'Petugas') NOT NULL DEFAULT 'Petugas'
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
    FOREIGN KEY (id_member)   REFERENCES member(id_member)
) ENGINE=InnoDB;

-- Akun awal: admin / admin123
INSERT IGNORE INTO operator (username, password, nama, role)
VALUES ('admin', SHA2('admin123', 256), 'Administrator', 'Admin');