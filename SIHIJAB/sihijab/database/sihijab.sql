-- OPSIONAL: aplikasi membuat database & tabel ini otomatis saat dijalankan.
-- File ini hanya untuk referensi / impor manual lewat phpMyAdmin.
CREATE DATABASE IF NOT EXISTS sihijab CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE sihijab;

CREATE TABLE IF NOT EXISTS users (
  id INT PRIMARY KEY,
  name VARCHAR(120) NOT NULL,
  email VARCHAR(190) NOT NULL UNIQUE,
  hash VARCHAR(100) NOT NULL,
  role VARCHAR(20) NOT NULL
);
CREATE TABLE IF NOT EXISTS products (
  id INT PRIMARY KEY,
  name VARCHAR(200) NOT NULL,
  category VARCHAR(50) NOT NULL,
  price BIGINT NOT NULL,
  stock INT NOT NULL,
  c1 VARCHAR(7) NOT NULL,
  c2 VARCHAR(7) NOT NULL,
  descr TEXT
);
CREATE TABLE IF NOT EXISTS orders (
  id INT PRIMARY KEY,
  user_id INT NOT NULL,
  user_name VARCHAR(120),
  created_at VARCHAR(40),
  address TEXT,
  payment VARCHAR(60),
  status VARCHAR(40),
  total BIGINT NOT NULL
);
CREATE TABLE IF NOT EXISTS order_lines (
  order_id INT NOT NULL,
  pid INT NOT NULL,
  name VARCHAR(200),
  qty INT NOT NULL,
  price BIGINT NOT NULL
);
