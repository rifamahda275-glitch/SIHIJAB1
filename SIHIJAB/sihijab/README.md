# Si Hijab - Toko Hijab Online (Java)

Aplikasi web toko hijab dengan **2 login terpisah** (Pembeli & Admin), katalog bergambar, keranjang, checkout,
dan dashboard admin. Dibuat dengan **Java (JDK 17+)** dan database **MySQL (XAMPP)**.
Gambar hijab dibuat otomatis sebagai SVG oleh kode Java, jadi tidak perlu file gambar.

## Cara menjalankan di VS Code
1. Pasang **JDK 17 atau lebih baru** dan extension **Extension Pack for Java** di VS Code.
2. Buka folder `sihijab` (File > Open Folder).
3. Buka `src/main/java/sihijab/Main.java`, klik **Run** di atas `main` (atau tekan F5).
4. Buka browser: **http://localhost:8080**

Alternatif lewat terminal (juga mengunduh driver database otomatis): `run.bat` (Windows) atau `./run.sh` (Linux/Mac).
Ganti port: set environment variable `PORT` (contoh `PORT=9000`).

## Akun demo
| Peran   | Halaman login | Email | Password |
|---------|---------------|-------|----------|
| Admin   | /admin/login  | admin@sihijab.com | admin123 |
| Pembeli | /login        | buyer@sihijab.com | buyer123 |

Pembeli baru bisa mendaftar di /daftar.

## Fitur
**Pembeli**: beranda dengan banner, katalog + filter kategori + pencarian, keranjang, checkout (alamat & metode bayar), riwayat pesanan.

**Admin**: dashboard (statistik, pendapatan per kategori, produk terlaris, stok menipis, pesanan terbaru),
tambah/edit/hapus produk dengan pratinjau gambar langsung, kelola status pesanan (stok kembali otomatis jika dibatalkan).

## Struktur
```
src/main/java/sihijab/
  Main.java   - server HTTP, routing, sesi login
  Store.java  - logika data: produk, pesanan, akun
  Db.java     - penyimpanan ke MySQL XAMPP / SQLite (JDBC)
  Pages.java  - tampilan HTML + CSS
  Svg.java    - pembuat gambar hijab (SVG)
```

## Database (MySQL XAMPP)
Data (produk, akun, pesanan) disimpan permanen di **MySQL milik XAMPP**, database bernama `sihijab`.
Database dan tabel dibuat **otomatis** saat aplikasi pertama dijalankan, lalu diisi 23 produk contoh.

**Langkah:**
1. Buka **XAMPP Control Panel**, klik **Start** pada **MySQL** (Apache tidak wajib; hanya perlu kalau mau melihat data lewat phpMyAdmin).
2. Buka proyek di VS Code, lalu Run `Main.java` (driver MySQL/MariaDB dipasang otomatis lewat `pom.xml`;
   butuh internet saat pertama). Atau jalankan `run.bat` / `run.sh` (driver diunduh otomatis ke folder `lib/`).
3. Cek console, harus muncul: `Database : MySQL XAMPP -> localhost:3306/sihijab`.
4. Lihat datanya di **http://localhost/phpmyadmin** > database `sihijab`
   (tabel: `users`, `products`, `orders`, `order_lines`).

**Pengaturan** ada di file `db.properties`. Default XAMPP: host `localhost`, port `3306`, user `root`, password kosong.
Ubah di sana jika port/password MySQL Anda berbeda. Untuk memakai SQLite, ganti `db.type=sqlite`.

Jika MySQL belum di-Start atau driver tidak ada, aplikasi tetap jalan tetapi data hanya di memori (ada peringatan di console).
Untuk mengembalikan data awal: hapus database `sihijab` lewat phpMyAdmin, lalu jalankan ulang aplikasi.
File `database/sihijab.sql` hanya referensi (opsional).

## Catatan
- Password di-hash SHA-256 (cukup untuk demo; untuk produksi pakai bcrypt/argon2 dan HTTPS).
