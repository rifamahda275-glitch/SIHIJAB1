package sihijab;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

record User(int id, String name, String email, String hash, String role) {}

record Line(int pid, String name, int qty, long price) {}

final class Product {
    int id;
    String name, category, c1, c2, skin, desc;
    long price;
    int stock;

    Product(int id, String name, String category, long price, int stock, String c1, String c2, String desc) {
        this.id = id; this.name = name; this.category = category; this.price = price;
        this.stock = stock; this.c1 = c1; this.c2 = c2; this.desc = desc;
        this.skin = Svg.SKINS[Math.abs(id) % Svg.SKINS.length];
    }

    String style() { return Svg.styleOf(category); }
}

final class Order {
    int id, userId;
    String userName, date, address, payment, status;
    List<Line> lines = new ArrayList<>();
    long total;
}

/** Penyimpanan data in-memory (reset tiap aplikasi dijalankan ulang). */
final class Store {
    static final String ADMIN = "admin", BUYER = "buyer";
    static final String[] CATEGORIES = {"Pashmina", "Segi Empat", "Instan", "Bergo"};
    static final String[] STATUSES = {"Menunggu Pembayaran", "Diproses", "Dikirim", "Selesai", "Dibatalkan"};
    static final String[] PAYMENTS = {"Transfer Bank BCA", "Transfer Bank BRI", "QRIS", "COD (Bayar di Tempat)"};

    private static final List<User> users = new ArrayList<>();
    private static final Map<Integer, Product> products = new LinkedHashMap<>();
    private static final List<Order> orders = new ArrayList<>();
    private static int userSeq = 1, productSeq = 1, orderSeq = 1001;

    static String hash(String pw) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-256").digest(("sihijab::" + pw).getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : d) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    private static void addUser(User u) {
        users.add(u);
        Db.saveUser(u);
    }

    /** Dipanggil saat start: muat data dari database; kalau masih kosong, isi data awal. */
    static synchronized void seed() {
        Db.init();
        if (Db.enabled) {
            List<User> us = Db.loadUsers();
            if (!us.isEmpty()) {
                users.addAll(us);
                for (User u : us) userSeq = Math.max(userSeq, u.id() + 1);
                for (Product p : Db.loadProducts()) {
                    products.put(p.id, p);
                    productSeq = Math.max(productSeq, p.id + 1);
                }
                orders.addAll(Db.loadOrders());
                for (Order o : orders) orderSeq = Math.max(orderSeq, o.id + 1);
                System.out.println("  Data dimuat dari database: " + products.size() + " produk, " + orders.size() + " pesanan.");
                return;
            }
        }
        addUser(new User(userSeq++, "Administrator", "admin@sihijab.com", hash("admin123"), ADMIN));
        addUser(new User(userSeq++, "Aisyah Putri", "buyer@sihijab.com", hash("buyer123"), BUYER));
        addUser(new User(userSeq++, "Nadia Rahma", "nadia@mail.com", hash("nadia123"), BUYER));

        addProduct("Pashmina Silk Dusty Rose", "Pashmina", 85000, 25, "#d99aa8", "#8c4a5c", "Pashmina silk jatuh dan lembut, adem dipakai seharian.");
        addProduct("Pashmina Ceruty Sage", "Pashmina", 65000, 30, "#9db69a", "#4f6b4d", "Ceruty babyboy anti kusut, warna sage yang kalem.");
        addProduct("Segi Empat Voal Mocca", "Segi Empat", 55000, 40, "#b08968", "#6f4e37", "Voal ultrafine, mudah dibentuk dan tidak menerawang.");
        addProduct("Segi Empat Satin Navy", "Segi Empat", 72000, 18, "#3e5c8a", "#1f3250", "Satin premium dengan kilau elegan untuk acara spesial.");
        addProduct("Hijab Instan Jersey Lilac", "Instan", 69000, 35, "#b39ddb", "#5e4a8f", "Jersey stretch, praktis tinggal pakai tanpa jarum.");
        addProduct("Instan Pet Antem Maroon", "Instan", 78000, 22, "#8e2f45", "#e8d5b7", "Pet antem dengan busa tipis, tampil rapi dan menutup dada.");
        addProduct("Bergo Maryam Cream", "Bergo", 59000, 28, "#e8d5b7", "#a8865a", "Bergo maryam bahan diamond, ringan dan sejuk.");
        addProduct("Bergo Daily Teal", "Bergo", 62000, 15, "#3a9a96", "#f2e6d0", "Bergo harian warna teal segar, nyaman untuk aktivitas.");
        addProduct("Segi Empat Paris Peach", "Segi Empat", 49000, 50, "#f2a88f", "#b5603f", "Paris premium, warna peach manis untuk gaya harian.");
        addProduct("Pashmina Plisket Black", "Pashmina", 75000, 32, "#2b2b33", "#8a8a99", "Pashmina plisket tidak perlu disetrika, elegan untuk kerja dan acara.");
        addProduct("Pashmina Oval Lavender", "Pashmina", 68000, 24, "#c9b6e4", "#7b5ea7", "Pashmina oval jatuh sempurna, warna lavender lembut.");
        addProduct("Pashmina Inner Set Mauve", "Pashmina", 92000, 14, "#a9718a", "#e9d3dc", "Satu set pashmina dan inner, praktis dan tidak ribet.");
        addProduct("Pashmina Kaos Olive", "Pashmina", 52000, 45, "#8a8f5a", "#4d5230", "Pashmina kaos stretch, nyaman untuk harian dan olahraga ringan.");
        addProduct("Pashmina Satin Silk Champagne", "Pashmina", 98000, 12, "#e6c9a8", "#9c7a54", "Satin silk berkilau mewah untuk kondangan dan pesta.");
        addProduct("Segi Empat Voal Lasercut Dusty Blue", "Segi Empat", 62000, 38, "#8fb0cc", "#3f6384", "Voal lasercut dengan tepi rapi, tinggal pakai tanpa jahit tepi.");
        addProduct("Segi Empat Motif Floral Rose", "Segi Empat", 58000, 27, "#e58ca6", "#8e3556", "Motif bunga printing tajam, warna tidak mudah luntur.");
        addProduct("Segi Empat Katun Rayon Terracotta", "Segi Empat", 46000, 55, "#c46b4a", "#6e301a", "Katun rayon adem, cocok untuk cuaca panas.");
        addProduct("Instan Bergo Ceruty Mint", "Instan", 64000, 30, "#a8d5c2", "#3f8570", "Instan ceruty ringan dengan warna mint yang segar.");
        addProduct("Instan Pad Diamond Charcoal", "Instan", 73000, 20, "#4a4e5a", "#d6d8df", "Instan diamond dengan pad, rapi dan menutup dada.");
        addProduct("Instan Kaos Sport Navy", "Instan", 45000, 60, "#27406b", "#e9edf5", "Hijab sport anti gerah, menyerap keringat dan tidak melorot.");
        addProduct("Bergo Ruffle Soft Pink", "Bergo", 66000, 26, "#f2b8c6", "#a9506b", "Bergo dengan detail ruffle manis, nyaman dipakai seharian.");
        addProduct("Bergo Premium Mustard", "Bergo", 70000, 17, "#d4a537", "#7a5a12", "Bergo premium bahan jersey, warna mustard hangat.");
        addProduct("Bergo Syari Hitam Panjang", "Bergo", 85000, 33, "#25232b", "#6b6677", "Bergo syari panjang menutup dada dan punggung, bahan jatuh.");

        // pesanan contoh agar dashboard admin tidak kosong
        sample(2, new int[][]{{1, 2}, {3, 1}}, "Jl. Melati No. 12, Nganjuk", "QRIS", "Selesai", "02 Des 2026 10:15");
        sample(3, new int[][]{{6, 1}}, "Jl. Veteran No. 5, Kediri", "Transfer Bank BCA", "Dikirim", "06 Des 2026 14:40");
        sample(2, new int[][]{{5, 2}, {9, 1}, {7, 1}}, "Jl. Melati No. 12, Nganjuk", "COD (Bayar di Tempat)", "Diproses", "08 Des 2026 09:05");
        sample(3, new int[][]{{4, 1}, {2, 1}}, "Jl. Veteran No. 5, Kediri", "Transfer Bank BRI", "Menunggu Pembayaran", "10 Des 2026 19:30");
        sample(2, new int[][]{{8, 1}}, "Jl. Melati No. 12, Nganjuk", "QRIS", "Selesai", "11 Des 2026 08:20");
    }

    private static void sample(int uid, int[][] items, String addr, String pay, String status, String date) {
        User u = userById(uid);
        Order o = new Order();
        o.id = orderSeq++; o.userId = uid; o.userName = u.name(); o.address = addr; o.payment = pay;
        o.status = status; o.date = date;
        for (int[] it : items) {
            Product p = products.get(it[0]);
            o.lines.add(new Line(p.id, p.name, it[1], p.price));
            o.total += p.price * it[1];
        }
        orders.add(0, o);
        Db.saveOrder(o);
    }

    // ---------- User ----------
    static synchronized User userById(int id) {
        for (User u : users) if (u.id() == id) return u;
        return null;
    }

    static synchronized User authenticate(String email, String pw, String role) {
        String h = hash(pw == null ? "" : pw);
        for (User u : users)
            if (u.email().equalsIgnoreCase(email == null ? "" : email.trim()) && u.hash().equals(h) && u.role().equals(role))
                return u;
        return null;
    }

    static synchronized User register(String name, String email, String pw) {
        for (User u : users) if (u.email().equalsIgnoreCase(email)) return null;
        User u = new User(userSeq++, name, email.trim(), hash(pw), BUYER);
        addUser(u);
        return u;
    }

    static synchronized int countBuyers() {
        int n = 0;
        for (User u : users) if (u.role().equals(BUYER)) n++;
        return n;
    }

    // ---------- Produk ----------
    static synchronized Product addProduct(String name, String cat, long price, int stock, String c1, String c2, String desc) {
        Product p = new Product(productSeq++, name, cat, price, stock, c1, c2, desc);
        products.put(p.id, p);
        Db.saveProduct(p);
        return p;
    }

    static synchronized List<Product> products() { return new ArrayList<>(products.values()); }

    static synchronized Product product(int id) { return products.get(id); }

    static synchronized void updateProduct(int id, String name, String cat, long price, int stock, String c1, String c2, String desc) {
        Product p = products.get(id);
        if (p == null) return;
        p.name = name; p.category = cat; p.price = price; p.stock = stock; p.c1 = c1; p.c2 = c2; p.desc = desc;
        Db.saveProduct(p);
    }

    static synchronized void deleteProduct(int id) {
        products.remove(id);
        Db.deleteProduct(id);
    }

    // ---------- Pesanan ----------
    static synchronized Order createOrder(User u, Map<Integer, Integer> cart, String address, String payment) {
        if (cart.isEmpty()) throw new IllegalStateException("Keranjang masih kosong.");
        Order o = new Order();
        for (Map.Entry<Integer, Integer> e : cart.entrySet()) {
            Product p = products.get(e.getKey());
            if (p == null) throw new IllegalStateException("Ada produk yang sudah tidak tersedia.");
            if (p.stock < e.getValue()) throw new IllegalStateException("Stok \"" + p.name + "\" tidak cukup (sisa " + p.stock + ").");
        }
        for (Map.Entry<Integer, Integer> e : cart.entrySet()) {
            Product p = products.get(e.getKey());
            p.stock -= e.getValue();
            Db.saveProduct(p);
            o.lines.add(new Line(p.id, p.name, e.getValue(), p.price));
            o.total += p.price * e.getValue();
        }
        o.id = orderSeq++; o.userId = u.id(); o.userName = u.name(); o.address = address; o.payment = payment;
        o.status = STATUSES[0];
        o.date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm", Locale.forLanguageTag("id-ID")));
        orders.add(0, o);
        Db.saveOrder(o);
        return o;
    }

    static synchronized List<Order> orders() { return new ArrayList<>(orders); }

    static synchronized List<Order> ordersOf(int uid) {
        List<Order> r = new ArrayList<>();
        for (Order o : orders) if (o.userId == uid) r.add(o);
        return r;
    }

    static synchronized void updateStatus(int id, String status) {
        for (Order o : orders) {
            if (o.id != id) continue;
            if (!o.status.equals("Dibatalkan") && status.equals("Dibatalkan")) {
                for (Line l : o.lines) { Product p = products.get(l.pid()); if (p != null) { p.stock += l.qty(); Db.saveProduct(p); } }
            }
            o.status = status;
            Db.saveOrder(o);
        }
    }

    // ---------- Statistik ----------
    static synchronized long revenue() {
        long t = 0;
        for (Order o : orders) if (!o.status.equals("Dibatalkan")) t += o.total;
        return t;
    }

    static synchronized Map<String, Long> revenueByCategory() {
        Map<String, Long> m = new LinkedHashMap<>();
        for (String c : CATEGORIES) m.put(c, 0L);
        for (Order o : orders) {
            if (o.status.equals("Dibatalkan")) continue;
            for (Line l : o.lines) {
                Product p = products.get(l.pid());
                if (p != null) m.merge(p.category, l.price() * l.qty(), Long::sum);
            }
        }
        return m;
    }

    static synchronized Map<Integer, Integer> soldPerProduct() {
        Map<Integer, Integer> m = new HashMap<>();
        for (Order o : orders) {
            if (o.status.equals("Dibatalkan")) continue;
            for (Line l : o.lines) m.merge(l.pid(), l.qty(), Integer::sum);
        }
        return m;
    }
}
