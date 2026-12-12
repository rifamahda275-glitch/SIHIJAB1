package sihijab;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;

public class Main {

    static final Map<String, Session> sessions = new ConcurrentHashMap<>();
    static final SecureRandom RND = new SecureRandom();

    static class Session {
        User user;
        final Map<Integer, Integer> cart = new LinkedHashMap<>();
    }

    /** Pembungkus request + response sederhana. */
    static class Req {
        final HttpExchange ex;
        final String path, method, rawQuery;
        final Map<String, String> query, form;
        Session session;
        String sid;
        boolean setCookie;

        Req(HttpExchange ex) throws IOException {
            this.ex = ex;
            this.path = ex.getRequestURI().getPath();
            this.method = ex.getRequestMethod();
            String rq = ex.getRequestURI().getRawQuery();
            this.rawQuery = rq == null ? "" : rq;
            this.query = parse(rawQuery);
            this.form = method.equals("POST") ? parse(readBody(ex.getRequestBody())) : new HashMap<>();
            String cookie = ex.getRequestHeaders().getFirst("Cookie");
            if (cookie != null) {
                for (String c : cookie.split(";")) {
                    String[] kv = c.trim().split("=", 2);
                    if (kv.length == 2 && kv[0].equals("SID")) sid = kv[1];
                }
            }
            session = sid == null ? null : sessions.get(sid);
            if (session == null) newSession();
        }

        void newSession() {
            if (sid != null) sessions.remove(sid);
            byte[] b = new byte[24];
            RND.nextBytes(b);
            sid = HexFormat.of().formatHex(b);
            session = new Session();
            sessions.put(sid, session);
            setCookie = true;
        }

        User user() { return session.user; }

        int cartCount() {
            int n = 0;
            for (int v : session.cart.values()) n += v;
            return n;
        }

        String q(String k) { return query.getOrDefault(k, ""); }

        String f(String k) { return form.getOrDefault(k, "").trim(); }

        int fi(String k, int def) {
            try { return Integer.parseInt(f(k)); } catch (Exception e) { return def; }
        }

        void send(int code, String type, String body) throws IOException {
            byte[] data = body.getBytes(StandardCharsets.UTF_8);
            ex.getResponseHeaders().set("Content-Type", type);
            if (setCookie) ex.getResponseHeaders().add("Set-Cookie", "SID=" + sid + "; Path=/; HttpOnly; SameSite=Lax");
            ex.sendResponseHeaders(code, data.length == 0 ? -1 : data.length);
            if (data.length > 0) ex.getResponseBody().write(data);
            ex.close();
        }

        void html(String body) throws IOException { send(200, "text/html; charset=utf-8", body); }

        void svg(String body) throws IOException {
            ex.getResponseHeaders().set("Cache-Control", "public, max-age=3600");
            send(200, "image/svg+xml; charset=utf-8", body);
        }

        void redirect(String to) throws IOException {
            ex.getResponseHeaders().set("Location", to);
            if (setCookie) ex.getResponseHeaders().add("Set-Cookie", "SID=" + sid + "; Path=/; HttpOnly; SameSite=Lax");
            ex.sendResponseHeaders(303, -1);
            ex.close();
        }

        void ok(String to, String msg) throws IOException { redirect(withParam(to, "msg", msg)); }

        void err(String to, String msg) throws IOException { redirect(withParam(to, "err", msg)); }
    }

    static String withParam(String to, String k, String v) {
        return to + (to.contains("?") ? "&" : "?") + k + "=" + Pages.url(v);
    }

    static String readBody(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        in.transferTo(out);
        return out.toString(StandardCharsets.UTF_8);
    }

    static Map<String, String> parse(String s) {
        Map<String, String> m = new HashMap<>();
        if (s == null || s.isEmpty()) return m;
        for (String part : s.split("&")) {
            if (part.isEmpty()) continue;
            String[] kv = part.split("=", 2);
            m.put(URLDecoder.decode(kv[0], StandardCharsets.UTF_8), kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "");
        }
        return m;
    }

    // ------------------------------------------------------------------
    public static void main(String[] args) throws Exception {
        Store.seed();
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", ex -> {
            try {
                route(new Req(ex));
            } catch (Exception e) {
                e.printStackTrace();
                try {
                    byte[] d = "Terjadi kesalahan pada server.".getBytes(StandardCharsets.UTF_8);
                    ex.sendResponseHeaders(500, d.length);
                    ex.getResponseBody().write(d);
                } catch (Exception ignored) { }
                ex.close();
            }
        });
        server.setExecutor(Executors.newFixedThreadPool(8));
        server.start();
        System.out.println("=====================================================");
        System.out.println("  Si Hijab berjalan di  http://localhost:" + port);
        System.out.println("  Admin   : admin@sihijab.com / admin123");
        System.out.println("  Pembeli : buyer@sihijab.com / buyer123");
        System.out.println("=====================================================");
    }

    static boolean isBuyer(Req r) { return r.user() != null && r.user().role().equals(Store.BUYER); }

    static boolean isAdmin(Req r) { return r.user() != null && r.user().role().equals(Store.ADMIN); }

    static void route(Req r) throws IOException {
        String p = r.path, m = r.method;
        boolean get = m.equals("GET"), post = m.equals("POST");

        // ---------- gambar ----------
        if (get && p.equals("/img/hijab.svg")) {
            String style = r.q("style"), c1 = r.q("c1"), c2 = r.q("c2"), skin = r.q("skin");
            if (!Svg.validStyle(style)) style = "pashmina";
            if (!Svg.validColor(c1)) c1 = "#d99aa8";
            if (!Svg.validColor(c2)) c2 = "#8c4a5c";
            if (!Svg.validColor(skin)) skin = Svg.SKINS[0];
            r.svg(Svg.hijab(style, c1, c2, skin, true));
            return;
        }
        if (get && p.equals("/img/hero.svg")) { r.svg(Svg.hero()); return; }
        if (get && p.equals("/img/logo.svg")) { r.svg(Svg.logo()); return; }
        if (p.equals("/favicon.ico")) { r.send(204, "image/x-icon", ""); return; }

        // ---------- publik ----------
        if (get && p.equals("/")) { r.html(Pages.home(r)); return; }
        if (get && p.equals("/produk")) { r.html(Pages.catalog(r)); return; }

        // ---------- login pembeli ----------
        if (p.equals("/login")) {
            if (get) {
                if (isBuyer(r)) { r.redirect("/produk"); return; }
                r.html(Pages.buyerLogin(r, r.q("err")));
            } else if (post) {
                User u = Store.authenticate(r.f("email"), r.form.get("password"), Store.BUYER);
                if (u == null) { r.html(Pages.buyerLogin(r, "Email atau password salah.")); return; }
                r.newSession();
                r.session.user = u;
                r.ok("/produk", "Selamat datang, " + u.name() + "!");
            }
            return;
        }
        if (p.equals("/daftar")) {
            if (get) { r.html(Pages.register(r, "")); return; }
            if (post) {
                String name = r.f("name"), email = r.f("email"), pw = r.form.getOrDefault("password", "");
                if (name.isEmpty() || !email.contains("@") || pw.length() < 6) { r.html(Pages.register(r, "Data tidak valid. Password minimal 6 karakter.")); return; }
                User u = Store.register(name, email, pw);
                if (u == null) { r.html(Pages.register(r, "Email sudah terdaftar.")); return; }
                r.newSession();
                r.session.user = u;
                r.ok("/produk", "Akun berhasil dibuat. Selamat berbelanja!");
            }
            return;
        }

        // ---------- login admin ----------
        if (p.equals("/admin/login")) {
            if (get) {
                if (isAdmin(r)) { r.redirect("/admin"); return; }
                r.html(Pages.adminLogin(r, ""));
            } else if (post) {
                User u = Store.authenticate(r.f("email"), r.form.get("password"), Store.ADMIN);
                if (u == null) { r.html(Pages.adminLogin(r, "Email atau password admin salah.")); return; }
                r.newSession();
                r.session.user = u;
                r.redirect("/admin");
            }
            return;
        }
        if (get && p.equals("/logout")) {
            r.newSession();
            r.ok("/", "Kamu sudah keluar.");
            return;
        }

        // ---------- area pembeli ----------
        if (p.equals("/keranjang") || p.startsWith("/keranjang/") || p.equals("/checkout") || p.equals("/pesanan")) {
            if (!isBuyer(r)) { r.err("/login", "Silakan masuk sebagai pembeli dahulu."); return; }
            if (get && p.equals("/keranjang")) { r.html(Pages.cart(r)); return; }
            if (get && p.equals("/pesanan")) { r.html(Pages.myOrders(r)); return; }
            if (post && p.equals("/keranjang/tambah")) {
                Product pr = Store.product(r.fi("id", -1));
                String back = r.f("back");
                if (!back.startsWith("/") || back.startsWith("//")) back = "/produk";
                if (pr == null) { r.err(back, "Produk tidak ditemukan."); return; }
                int have = r.session.cart.getOrDefault(pr.id, 0);
                if (have + 1 > pr.stock) { r.err(back, "Stok tidak mencukupi."); return; }
                r.session.cart.put(pr.id, have + 1);
                r.ok(back, "\"" + pr.name + "\" ditambahkan ke keranjang.");
                return;
            }
            if (post && p.equals("/keranjang/ubah")) {
                Product pr = Store.product(r.fi("id", -1));
                int qty = r.fi("qty", 1);
                if (pr != null) {
                    if (qty < 1) qty = 1;
                    if (qty > pr.stock) { r.err("/keranjang", "Stok hanya tersisa " + pr.stock + "."); return; }
                    r.session.cart.put(pr.id, qty);
                }
                r.redirect("/keranjang");
                return;
            }
            if (post && p.equals("/keranjang/hapus")) {
                r.session.cart.remove(r.fi("id", -1));
                r.ok("/keranjang", "Produk dihapus dari keranjang.");
                return;
            }
            if (post && p.equals("/checkout")) {
                String addr = r.f("address"), pay = r.f("payment");
                if (addr.isEmpty()) { r.err("/keranjang", "Alamat wajib diisi."); return; }
                if (!Arrays.asList(Store.PAYMENTS).contains(pay)) pay = Store.PAYMENTS[0];
                try {
                    Order o = Store.createOrder(r.user(), r.session.cart, addr, pay);
                    r.session.cart.clear();
                    r.ok("/pesanan", "Pesanan #" + o.id + " berhasil dibuat. Terima kasih!");
                } catch (IllegalStateException e) {
                    r.err("/keranjang", e.getMessage());
                }
                return;
            }
        }

        // ---------- area admin ----------
        if (p.equals("/admin") || p.startsWith("/admin/")) {
            if (!isAdmin(r)) { r.redirect("/admin/login"); return; }
            if (get && p.equals("/admin")) { r.html(Pages.dashboard(r)); return; }
            if (get && p.equals("/admin/produk")) { r.html(Pages.adminProducts(r)); return; }
            if (get && p.equals("/admin/produk/baru")) { r.html(Pages.productForm(r, null)); return; }
            if (get && p.equals("/admin/produk/edit")) {
                Product pr = null;
                try { pr = Store.product(Integer.parseInt(r.q("id"))); } catch (Exception ignored) { }
                if (pr == null) { r.err("/admin/produk", "Produk tidak ditemukan."); return; }
                r.html(Pages.productForm(r, pr));
                return;
            }
            if (post && p.equals("/admin/produk/simpan")) {
                int id = r.fi("id", 0);
                String name = r.f("name"), cat = r.f("category"), c1 = r.f("c1"), c2 = r.f("c2"), desc = r.f("desc");
                long price = 0;
                try { price = Long.parseLong(r.f("price")); } catch (Exception ignored) { }
                int stock = Math.max(0, r.fi("stock", 0));
                if (name.isEmpty() || !Arrays.asList(Store.CATEGORIES).contains(cat) || !Svg.validColor(c1) || !Svg.validColor(c2) || price < 0) {
                    r.err("/admin/produk", "Data produk tidak valid.");
                    return;
                }
                if (id > 0 && Store.product(id) != null) {
                    Store.updateProduct(id, name, cat, price, stock, c1, c2, desc);
                    r.ok("/admin/produk", "Produk berhasil diperbarui.");
                } else {
                    Store.addProduct(name, cat, price, stock, c1, c2, desc);
                    r.ok("/admin/produk", "Produk baru berhasil ditambahkan.");
                }
                return;
            }
            if (post && p.equals("/admin/produk/hapus")) {
                Store.deleteProduct(r.fi("id", -1));
                r.ok("/admin/produk", "Produk dihapus.");
                return;
            }
            if (get && p.equals("/admin/pesanan")) { r.html(Pages.adminOrders(r)); return; }
            if (post && p.equals("/admin/pesanan/status")) {
                String st = r.f("status");
                if (Arrays.asList(Store.STATUSES).contains(st)) Store.updateStatus(r.fi("id", -1), st);
                r.ok("/admin/pesanan", "Status pesanan diperbarui.");
                return;
            }
        }

        r.send(404, "text/html; charset=utf-8", Pages.notFound(r));
    }
}
