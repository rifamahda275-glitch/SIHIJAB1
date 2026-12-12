package sihijab;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.*;

/**
 * Penyimpanan permanen. Default: MySQL/MariaDB dari XAMPP. Opsi lain: SQLite (db.type=sqlite).
 * Pengaturan ada di file db.properties. Jika database/driver tidak tersedia,
 * aplikasi tetap jalan dengan data di memori saja.
 */
final class Db {
    static Connection conn;
    static boolean enabled;

    static final String[] DDL = {
        "CREATE TABLE IF NOT EXISTS users (id INT PRIMARY KEY, name VARCHAR(120) NOT NULL, email VARCHAR(190) NOT NULL UNIQUE, hash VARCHAR(100) NOT NULL, role VARCHAR(20) NOT NULL)",
        "CREATE TABLE IF NOT EXISTS products (id INT PRIMARY KEY, name VARCHAR(200) NOT NULL, category VARCHAR(50) NOT NULL, price BIGINT NOT NULL, stock INT NOT NULL, c1 VARCHAR(7) NOT NULL, c2 VARCHAR(7) NOT NULL, descr TEXT)",
        "CREATE TABLE IF NOT EXISTS orders (id INT PRIMARY KEY, user_id INT NOT NULL, user_name VARCHAR(120), created_at VARCHAR(40), address TEXT, payment VARCHAR(60), status VARCHAR(40), total BIGINT NOT NULL)",
        "CREATE TABLE IF NOT EXISTS order_lines (order_id INT NOT NULL, pid INT NOT NULL, name VARCHAR(200), qty INT NOT NULL, price BIGINT NOT NULL)"
    };
    static final String SAVE_USER = "REPLACE INTO users (id,name,email,hash,role) VALUES (?,?,?,?,?)";
    static final String SAVE_PRODUCT = "REPLACE INTO products (id,name,category,price,stock,c1,c2,descr) VALUES (?,?,?,?,?,?,?,?)";
    static final String SAVE_ORDER = "REPLACE INTO orders (id,user_id,user_name,created_at,address,payment,status,total) VALUES (?,?,?,?,?,?,?,?)";
    static final String DEL_LINES = "DELETE FROM order_lines WHERE order_id = ?";
    static final String SAVE_LINE = "INSERT INTO order_lines (order_id,pid,name,qty,price) VALUES (?,?,?,?,?)";

    static synchronized void init() {
        Properties pr = new Properties();
        File cfg = new File("db.properties");
        if (cfg.exists()) {
            try (Reader in = new InputStreamReader(new FileInputStream(cfg), StandardCharsets.UTF_8)) { pr.load(in); }
            catch (IOException e) { System.out.println("  [!] db.properties tidak terbaca, memakai pengaturan default."); }
        }
        String type = pr.getProperty("db.type", "mysql").trim().toLowerCase();
        try {
            String label;
            if (type.equals("sqlite")) {
                String path = pr.getProperty("db.file", "sihijab.db").trim();
                Class.forName("org.sqlite.JDBC");
                conn = DriverManager.getConnection("jdbc:sqlite:" + path);
                label = "SQLite -> " + new File(path).getAbsolutePath();
            } else {
                String host = pr.getProperty("db.host", "localhost").trim();
                String port = pr.getProperty("db.port", "3306").trim();
                String name = pr.getProperty("db.name", "sihijab").trim();
                String user = pr.getProperty("db.user", "root").trim();
                String pass = pr.getProperty("db.password", "");
                if (!name.matches("[A-Za-z0-9_]+")) throw new SQLException("Nama database hanya boleh huruf, angka, dan underscore.");
                Class.forName("org.mariadb.jdbc.Driver");
                String base = "jdbc:mariadb://" + host + ":" + port + "/";
                try (Connection c = DriverManager.getConnection(base + "?connectTimeout=4000", user, pass);
                     Statement st = c.createStatement()) {
                    st.execute("CREATE DATABASE IF NOT EXISTS `" + name + "` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
                }
                conn = DriverManager.getConnection(base + name + "?connectTimeout=4000", user, pass);
                label = "MySQL XAMPP -> " + host + ":" + port + "/" + name;
            }
            try (Statement st = conn.createStatement()) {
                for (String ddl : DDL) st.execute(ddl);
            }
            enabled = true;
            System.out.println("  Database : " + label);
        } catch (ClassNotFoundException e) {
            System.out.println("  [!] Driver database tidak ditemukan. Data hanya disimpan di memori.");
            System.out.println("      Lihat README.md (bagian Database) untuk memasang driver.");
        } catch (SQLException e) {
            System.out.println("  [!] Gagal terhubung ke database: " + e.getMessage());
            System.out.println("      Pastikan MySQL di XAMPP sudah di-Start. Sementara memakai data di memori.");
        }
    }

    private static void log(SQLException e) { System.err.println("[DB] " + e.getMessage()); }

    // ---------------- baca ----------------
    static synchronized List<User> loadUsers() {
        List<User> l = new ArrayList<>();
        if (!enabled) return l;
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery("SELECT id,name,email,hash,role FROM users ORDER BY id")) {
            while (rs.next()) l.add(new User(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5)));
        } catch (SQLException e) { log(e); }
        return l;
    }

    static synchronized List<Product> loadProducts() {
        List<Product> l = new ArrayList<>();
        if (!enabled) return l;
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery("SELECT id,name,category,price,stock,c1,c2,descr FROM products ORDER BY id")) {
            while (rs.next())
                l.add(new Product(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getLong(4), rs.getInt(5), rs.getString(6), rs.getString(7), rs.getString(8)));
        } catch (SQLException e) { log(e); }
        return l;
    }

    static synchronized List<Order> loadOrders() {
        List<Order> l = new ArrayList<>();
        if (!enabled) return l;
        Map<Integer, Order> byId = new HashMap<>();
        try (Statement st = conn.createStatement()) {
            try (ResultSet rs = st.executeQuery("SELECT id,user_id,user_name,created_at,address,payment,status,total FROM orders ORDER BY id DESC")) {
                while (rs.next()) {
                    Order o = new Order();
                    o.id = rs.getInt(1); o.userId = rs.getInt(2); o.userName = rs.getString(3); o.date = rs.getString(4);
                    o.address = rs.getString(5); o.payment = rs.getString(6); o.status = rs.getString(7); o.total = rs.getLong(8);
                    l.add(o); byId.put(o.id, o);
                }
            }
            try (ResultSet rs = st.executeQuery("SELECT order_id,pid,name,qty,price FROM order_lines ORDER BY order_id")) {
                while (rs.next()) {
                    Order o = byId.get(rs.getInt(1));
                    if (o != null) o.lines.add(new Line(rs.getInt(2), rs.getString(3), rs.getInt(4), rs.getLong(5)));
                }
            }
        } catch (SQLException e) { log(e); }
        return l;
    }

    // ---------------- tulis ----------------
    static synchronized void saveUser(User u) {
        if (!enabled) return;
        try (PreparedStatement ps = conn.prepareStatement(SAVE_USER)) {
            ps.setInt(1, u.id()); ps.setString(2, u.name()); ps.setString(3, u.email()); ps.setString(4, u.hash()); ps.setString(5, u.role());
            ps.executeUpdate();
        } catch (SQLException e) { log(e); }
    }

    static synchronized void saveProduct(Product p) {
        if (!enabled) return;
        try (PreparedStatement ps = conn.prepareStatement(SAVE_PRODUCT)) {
            ps.setInt(1, p.id); ps.setString(2, p.name); ps.setString(3, p.category); ps.setLong(4, p.price); ps.setInt(5, p.stock);
            ps.setString(6, p.c1); ps.setString(7, p.c2); ps.setString(8, p.desc);
            ps.executeUpdate();
        } catch (SQLException e) { log(e); }
    }

    static synchronized void deleteProduct(int id) {
        if (!enabled) return;
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM products WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) { log(e); }
    }

    static synchronized void saveOrder(Order o) {
        if (!enabled) return;
        try {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(SAVE_ORDER)) {
                ps.setInt(1, o.id); ps.setInt(2, o.userId); ps.setString(3, o.userName); ps.setString(4, o.date);
                ps.setString(5, o.address); ps.setString(6, o.payment); ps.setString(7, o.status); ps.setLong(8, o.total);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(DEL_LINES)) {
                ps.setInt(1, o.id);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(SAVE_LINE)) {
                for (Line l : o.lines) {
                    ps.setInt(1, o.id); ps.setInt(2, l.pid()); ps.setString(3, l.name()); ps.setInt(4, l.qty()); ps.setLong(5, l.price());
                    ps.executeUpdate();
                }
            }
            conn.commit();
        } catch (SQLException e) {
            log(e);
            try { conn.rollback(); } catch (SQLException ignored) { }
        } finally {
            try { conn.setAutoCommit(true); } catch (SQLException ignored) { }
        }
    }
}
