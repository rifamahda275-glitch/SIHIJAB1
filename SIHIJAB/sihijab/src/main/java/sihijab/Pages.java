package sihijab;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.NumberFormat;
import java.util.*;

/** Semua tampilan HTML (server-side rendering). */
final class Pages {

    static String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;");
    }

    static String rp(long v) { return "Rp " + NumberFormat.getInstance(Locale.forLanguageTag("id-ID")).format(v); }

    static String url(String s) { return URLEncoder.encode(s, StandardCharsets.UTF_8); }

    static String img(Product p) {
        return "/img/hijab.svg?style=" + p.style() + "&c1=" + url(p.c1) + "&c2=" + url(p.c2) + "&skin=" + url(p.skin);
    }

    static String badge(String status) {
        String cls = switch (status) {
            case "Selesai" -> "ok";
            case "Dikirim" -> "info";
            case "Diproses" -> "warn";
            case "Dibatalkan" -> "bad";
            default -> "wait";
        };
        return "<span class='badge " + cls + "'>" + esc(status) + "</span>";
    }

    // ===================================================== CSS
    static final String CSS = """
:root{--p:#b0446a;--p2:#7a2e4d;--soft:#fdecf1;--bg:#fff8fa;--ink:#2d1b24;--mut:#7d6672;--gold:#c9a24b;--ok:#2e9e6b;--line:#f1dce4;--r:18px}
*{box-sizing:border-box}
body{margin:0;font-family:'Poppins',system-ui,-apple-system,Segoe UI,sans-serif;background:var(--bg);color:var(--ink);line-height:1.55}
a{color:inherit;text-decoration:none}
img{max-width:100%;display:block}
h1,h2,h3{font-family:'Playfair Display',Georgia,serif;margin:0 0 .4em}
.wrap{max-width:1180px;margin:0 auto;padding:0 20px}
.nav{position:sticky;top:0;z-index:20;background:rgba(255,248,250,.92);backdrop-filter:blur(8px);border-bottom:1px solid var(--line)}
.nav .wrap{display:flex;align-items:center;justify-content:space-between;height:68px;gap:16px}
.brand{display:flex;align-items:center;gap:10px;font-family:'Playfair Display',serif;font-size:1.5rem;font-weight:700;color:var(--p2)}
.brand img{width:38px;height:38px}
.menu{display:flex;align-items:center;gap:6px;flex-wrap:wrap}
.menu a{padding:8px 14px;border-radius:999px;font-size:.92rem;font-weight:500;color:var(--ink)}
.menu a:hover{background:var(--soft)}
.menu .cta{background:var(--p);color:#fff}.menu .cta:hover{background:var(--p2)}
.menu .ghost{border:1.5px solid var(--p);color:var(--p)}
.cartc{background:var(--gold);color:#fff;border-radius:999px;padding:0 8px;font-size:.75rem;margin-left:4px}
.btn{display:inline-block;border:0;cursor:pointer;background:var(--p);color:#fff;padding:11px 22px;border-radius:999px;font:600 .92rem 'Poppins',sans-serif;transition:.2s}
.btn:hover{background:var(--p2);transform:translateY(-1px)}
.btn.line{background:#fff;color:var(--p);border:1.5px solid var(--p)}
.btn.sm{padding:7px 14px;font-size:.8rem}
.btn.red{background:#d64550}.btn.full{width:100%;text-align:center}
.flash{margin:18px auto 0;max-width:1140px;padding:12px 18px;border-radius:12px;font-size:.92rem}
.flash.ok{background:#e3f6ec;color:#17694a}.flash.err{background:#fde8ea;color:#a3202c}
.hero{display:grid;grid-template-columns:1.05fr 1fr;gap:30px;align-items:center;padding:46px 0}
.hero h1{font-size:3.1rem;line-height:1.1;color:var(--p2)}
.hero p{color:var(--mut);font-size:1.05rem;max-width:480px}
.hero .img{border-radius:32px;overflow:hidden;box-shadow:0 30px 60px -20px rgba(176,68,106,.45)}
.pill{display:inline-block;background:var(--soft);color:var(--p);padding:5px 14px;border-radius:999px;font-size:.8rem;font-weight:600;margin-bottom:14px}
.feat{display:grid;grid-template-columns:repeat(4,1fr);gap:16px;margin:10px 0 40px}
.feat div{background:#fff;border:1px solid var(--line);border-radius:var(--r);padding:18px;text-align:center;font-size:.88rem;color:var(--mut)}
.feat b{display:block;color:var(--p2);font-size:1rem}
.sec-title{display:flex;align-items:end;justify-content:space-between;margin:34px 0 18px}
.sec-title h2{font-size:2rem;color:var(--p2);margin:0}
.grid{display:grid;grid-template-columns:repeat(auto-fill,minmax(250px,1fr));gap:22px}
.card{background:#fff;border:1px solid var(--line);border-radius:var(--r);overflow:hidden;transition:.25s;display:flex;flex-direction:column}
.card:hover{transform:translateY(-5px);box-shadow:0 22px 40px -22px rgba(176,68,106,.5)}
.card .ph{aspect-ratio:5/6;overflow:hidden;position:relative;background:var(--soft)}
.card .ph img{width:100%;height:100%;object-fit:cover;transition:.4s}
.card:hover .ph img{transform:scale(1.05)}
.tag{position:absolute;top:12px;left:12px;background:#fff;color:var(--p);font-size:.72rem;font-weight:600;padding:4px 12px;border-radius:999px}
.card .bd{padding:16px;display:flex;flex-direction:column;gap:6px;flex:1}
.card h3{font-family:'Poppins',sans-serif;font-size:1rem;margin:0}
.card .pr{font-weight:700;color:var(--p);font-size:1.1rem}
.card small{color:var(--mut)}
.card form{margin-top:auto;padding-top:8px}
.filters{display:flex;gap:10px;flex-wrap:wrap;align-items:center;margin-bottom:22px}
.filters a{padding:8px 18px;border-radius:999px;background:#fff;border:1px solid var(--line);font-size:.88rem}
.filters a.on{background:var(--p);color:#fff;border-color:var(--p)}
.filters input{padding:10px 16px;border-radius:999px;border:1px solid var(--line);font:inherit;min-width:220px}
.panel{background:#fff;border:1px solid var(--line);border-radius:var(--r);padding:22px}
table{width:100%;border-collapse:collapse;font-size:.9rem}
th{text-align:left;color:var(--mut);font-weight:600;font-size:.78rem;text-transform:uppercase;letter-spacing:.04em;padding:10px 12px;border-bottom:1px solid var(--line)}
td{padding:12px;border-bottom:1px solid var(--line);vertical-align:middle}
tr:last-child td{border-bottom:0}
.thumb{width:54px;height:64px;border-radius:10px;object-fit:cover;background:var(--soft)}
.badge{display:inline-block;padding:3px 12px;border-radius:999px;font-size:.75rem;font-weight:600}
.badge.ok{background:#e3f6ec;color:#17694a}.badge.info{background:#e5f0ff;color:#1c4fa3}
.badge.warn{background:#fff3d9;color:#9a6a00}.badge.bad{background:#fde8ea;color:#a3202c}.badge.wait{background:#f1e8f5;color:#6b3a86}
label{display:block;font-size:.85rem;font-weight:600;margin:14px 0 6px}
input,select,textarea{width:100%;padding:11px 14px;border:1.5px solid var(--line);border-radius:12px;font:inherit;background:#fff}
input:focus,select:focus,textarea:focus{outline:0;border-color:var(--p)}
input[type=color]{padding:3px;height:44px}
.qty{width:70px;padding:7px 10px}
.two{display:grid;grid-template-columns:1fr 1fr;gap:16px}
.cart{display:grid;grid-template-columns:1.6fr 1fr;gap:24px;align-items:start}
.sum{display:flex;justify-content:space-between;padding:8px 0}
.sum.t{border-top:1px dashed var(--line);margin-top:8px;padding-top:14px;font-weight:700;font-size:1.15rem;color:var(--p2)}
.foot{margin-top:70px;background:var(--p2);color:#f6dbe5;padding:36px 0;font-size:.9rem}
.foot .wrap{display:flex;justify-content:space-between;gap:20px;flex-wrap:wrap}
.empty{text-align:center;padding:50px 10px;color:var(--mut)}
/* auth */
.auth{min-height:calc(100vh - 68px);display:grid;place-items:center;padding:30px 16px}
.authbox{display:grid;grid-template-columns:1fr 1fr;max-width:920px;width:100%;background:#fff;border-radius:28px;overflow:hidden;box-shadow:0 40px 80px -30px rgba(122,46,77,.45)}
.authbox .art{background:linear-gradient(160deg,#ffe3ec,#f6c1d3)}
.authbox .art img{width:100%;height:100%;object-fit:cover}
.authbox .fm{padding:44px 40px}
.authbox h1{color:var(--p2);font-size:2rem}
.hint{background:var(--soft);border-radius:12px;padding:10px 14px;font-size:.82rem;color:var(--p2);margin-top:16px}
.alt{margin-top:16px;font-size:.88rem;color:var(--mut)}.alt a{color:var(--p);font-weight:600}
body.adminlogin{background:radial-gradient(circle at 20% 10%,#4b1d33,#1f0d17 70%)}
body.adminlogin .authbox{background:#2a1520;color:#f6dbe5}
body.adminlogin .authbox h1{color:#fff}
body.adminlogin input{background:#1f0d17;border-color:#4b2a3c;color:#fff}
body.adminlogin .hint{background:#3a1d2c;color:#f4c3d5}
body.adminlogin .authbox .art{background:linear-gradient(160deg,#4b1d33,#7a2e4d)}
/* admin */
.adm{display:grid;grid-template-columns:250px 1fr;min-height:100vh}
.side{background:linear-gradient(180deg,#5b2039,#2a1220);color:#f6dbe5;padding:24px 16px;position:sticky;top:0;height:100vh;display:flex;flex-direction:column;gap:6px}
.side .brand{color:#fff;margin-bottom:22px;padding:0 8px}
.side a{display:block;padding:11px 16px;border-radius:12px;font-size:.92rem}
.side a:hover,.side a.on{background:rgba(255,255,255,.14)}
.side .sp{flex:1}
.main{padding:28px 32px;min-width:0}
.top{display:flex;justify-content:space-between;align-items:center;margin-bottom:22px;gap:12px;flex-wrap:wrap}
.top h1{margin:0;font-size:1.9rem;color:var(--p2)}
.banner{position:relative;border-radius:24px;overflow:hidden;background:linear-gradient(120deg,#7a2e4d,#b0446a);color:#fff;display:grid;grid-template-columns:1.2fr 1fr;align-items:center;margin-bottom:24px}
.banner .tx{padding:30px 34px}.banner h2{font-size:1.9rem;margin-bottom:6px}.banner p{margin:0;color:#ffd9e6}
.banner img{width:100%;height:100%;max-height:230px;object-fit:cover;object-position:center 30%}
.stats{display:grid;grid-template-columns:repeat(4,1fr);gap:18px;margin-bottom:24px}
.stat{background:#fff;border:1px solid var(--line);border-radius:var(--r);padding:20px;display:flex;gap:14px;align-items:center}
.stat .ic{width:48px;height:48px;border-radius:14px;display:grid;place-items:center;font-size:1.4rem;background:var(--soft)}
.stat small{color:var(--mut);display:block}.stat b{font-size:1.3rem;color:var(--p2)}
.cols{display:grid;grid-template-columns:1.2fr 1fr;gap:22px;margin-bottom:22px}
.bar{display:grid;grid-template-columns:100px 1fr 110px;gap:12px;align-items:center;margin:14px 0;font-size:.88rem}
.bar .tr{background:var(--soft);border-radius:999px;height:14px;overflow:hidden}
.bar .fl{height:100%;border-radius:999px;background:linear-gradient(90deg,#d4577f,#7a2e4d)}
.top3{display:flex;align-items:center;gap:12px;padding:10px 0;border-bottom:1px solid var(--line)}
.top3:last-child{border:0}.top3 img{width:46px;height:56px;border-radius:10px;object-fit:cover}
.preview{border-radius:var(--r);overflow:hidden;background:var(--soft);max-width:300px}
@media(max-width:900px){.hero,.cart,.cols,.banner,.authbox{grid-template-columns:1fr}.feat,.stats{grid-template-columns:1fr 1fr}.hero h1{font-size:2.3rem}
.adm{grid-template-columns:1fr}.side{position:static;height:auto;flex-direction:row;flex-wrap:wrap}.authbox .art{display:none}.main{padding:18px}}
""";

    static final String FONTS = "<link rel='preconnect' href='https://fonts.googleapis.com'>"
            + "<link href='https://fonts.googleapis.com/css2?family=Playfair+Display:wght@600;700&family=Poppins:wght@400;500;600;700&display=swap' rel='stylesheet'>";

    static String head(String title, String bodyClass) {
        return "<!DOCTYPE html><html lang='id'><head><meta charset='utf-8'><meta name='viewport' content='width=device-width,initial-scale=1'>"
                + "<title>" + esc(title) + " | Si Hijab</title><link rel='icon' href='/img/logo.svg'>" + FONTS
                + "<style>" + CSS + "</style></head><body" + (bodyClass == null ? "" : " class='" + bodyClass + "'") + ">";
    }

    static String flash(Main.Req r) {
        String ok = r.q("msg"), err = r.q("err");
        if (!ok.isEmpty()) return "<div class='flash ok'>" + esc(ok) + "</div>";
        if (!err.isEmpty()) return "<div class='flash err'>" + esc(err) + "</div>";
        return "";
    }

    // ===================================================== LAYOUT PEMBELI
    static String shop(Main.Req r, String title, String body) {
        User u = r.user();
        StringBuilder s = new StringBuilder(head(title, null));
        s.append("<header class='nav'><div class='wrap'><a class='brand' href='/'><img src='/img/logo.svg' alt=''>Si Hijab</a><nav class='menu'>")
                .append("<a href='/'>Beranda</a><a href='/produk'>Produk</a>");
        if (u != null && u.role().equals(Store.BUYER)) {
            int n = r.cartCount();
            s.append("<a href='/keranjang'>Keranjang").append(n > 0 ? "<span class='cartc'>" + n + "</span>" : "").append("</a>")
                    .append("<a href='/pesanan'>Pesanan Saya</a><a class='ghost' href='/logout'>Keluar (").append(esc(u.name().split(" ")[0])).append(")</a>");
        } else if (u != null) {
            s.append("<a href='/admin'>Dashboard Admin</a><a class='ghost' href='/logout'>Keluar</a>");
        } else {
            s.append("<a class='ghost' href='/login'>Masuk</a><a class='cta' href='/daftar'>Daftar</a><a href='/admin/login'>Admin</a>");
        }
        s.append("</nav></div></header>").append(flash(r)).append("<main class='wrap'>").append(body).append("</main>")
                .append("<footer class='foot'><div class='wrap'><div><b style='font-family:Playfair Display,serif;font-size:1.3rem'>Si Hijab</b><br>Toko hijab cantik, nyaman, dan terjangkau.</div>")
                .append("<div>Pashmina &bull; Segi Empat &bull; Instan &bull; Bergo<br>&copy; 2026 Si Hijab. Dibuat dengan Java.</div></div></footer></body></html>");
        return s.toString();
    }

    // ===================================================== BERANDA
    static String home(Main.Req r) {
        StringBuilder b = new StringBuilder();
        b.append("<section class='hero'><div><span class='pill'>Koleksi Terbaru 2026</span><h1>Tampil anggun dengan hijab pilihan.</h1>")
                .append("<p>Pashmina, segi empat, instan, dan bergo dengan bahan adem dan warna yang cantik. Belanja mudah, kirim ke seluruh Indonesia.</p>")
                .append("<p><a class='btn' href='/produk'>Belanja Sekarang</a> &nbsp; <a class='btn line' href='/daftar'>Buat Akun</a></p></div>")
                .append("<div class='img'><img src='/img/hero.svg' alt='Koleksi hijab Si Hijab'></div></section>");
        b.append("<section class='feat'><div><b>Bahan Premium</b>Lembut &amp; tidak menerawang</div><div><b>Gratis Ongkir</b>Min. belanja Rp 150.000</div>")
                .append("<div><b>Garansi Tukar</b>7 hari jika ada cacat</div><div><b>Bayar Mudah</b>Transfer, QRIS, COD</div></section>");
        b.append("<div class='sec-title'><h2>Produk Pilihan</h2><a class='btn line sm' href='/produk'>Lihat semua</a></div><div class='grid'>");
        int i = 0;
        for (Product p : Store.products()) { if (i++ >= 6) break; b.append(card(r, p)); }
        b.append("</div>");
        return shop(r, "Beranda", b.toString());
    }

    static String card(Main.Req r, Product p) {
        StringBuilder b = new StringBuilder();
        b.append("<div class='card'><div class='ph'><img loading='lazy' src='").append(esc(img(p))).append("' alt='").append(esc(p.name)).append("'>")
                .append("<span class='tag'>").append(esc(p.category)).append("</span></div><div class='bd'><h3>").append(esc(p.name)).append("</h3>")
                .append("<small>").append(esc(p.desc)).append("</small><div class='pr'>").append(rp(p.price)).append("</div>")
                .append("<small>").append(p.stock > 0 ? "Stok: " + p.stock : "<b style='color:#d64550'>Stok habis</b>").append("</small>");
        if (p.stock > 0) {
            b.append("<form method='post' action='/keranjang/tambah'><input type='hidden' name='id' value='").append(p.id)
                    .append("'><input type='hidden' name='back' value='").append(esc(r.path + (r.rawQuery.isEmpty() ? "" : "?" + stripFlash(r.rawQuery))))
                    .append("'><button class='btn full'>+ Keranjang</button></form>");
        }
        return b.append("</div></div>").toString();
    }

    private static String stripFlash(String q) {
        StringBuilder sb = new StringBuilder();
        for (String part : q.split("&")) {
            if (part.startsWith("msg=") || part.startsWith("err=") || part.isEmpty()) continue;
            if (sb.length() > 0) sb.append('&');
            sb.append(part);
        }
        return sb.toString();
    }

    // ===================================================== KATALOG
    static String catalog(Main.Req r) {
        String cat = r.q("kategori"), q = r.q("q").toLowerCase();
        StringBuilder b = new StringBuilder("<div class='sec-title'><h2>Semua Produk</h2></div><div class='filters'>");
        b.append("<a class='").append(cat.isEmpty() ? "on" : "").append("' href='/produk'>Semua</a>");
        for (String c : Store.CATEGORIES)
            b.append("<a class='").append(c.equals(cat) ? "on" : "").append("' href='/produk?kategori=").append(url(c)).append("'>").append(esc(c)).append("</a>");
        b.append("<form method='get' action='/produk' style='margin-left:auto'><input name='q' placeholder='Cari hijab...' value='").append(esc(r.q("q"))).append("'></form></div><div class='grid'>");
        int n = 0;
        for (Product p : Store.products()) {
            if (!cat.isEmpty() && !p.category.equals(cat)) continue;
            if (!q.isEmpty() && !(p.name + " " + p.desc).toLowerCase().contains(q)) continue;
            b.append(card(r, p)); n++;
        }
        b.append("</div>");
        if (n == 0) b.append("<div class='empty'>Produk tidak ditemukan.</div>");
        return shop(r, "Produk", b.toString());
    }

    // ===================================================== AUTH
    static String buyerLogin(Main.Req r, String error) {
        StringBuilder b = new StringBuilder(head("Login Pembeli", null));
        b.append("<header class='nav'><div class='wrap'><a class='brand' href='/'><img src='/img/logo.svg' alt=''>Si Hijab</a><nav class='menu'><a href='/'>Beranda</a><a href='/admin/login'>Login Admin</a></nav></div></header>")
                .append("<div class='auth'><div class='authbox'><div class='art'><img src='/img/hero.svg' alt=''></div><div class='fm'>")
                .append("<h1>Selamat Datang</h1><p style='color:var(--mut);margin-top:0'>Masuk sebagai pembeli untuk mulai belanja.</p>");
        if (!error.isEmpty()) b.append("<div class='flash err' style='margin:0 0 6px'>").append(esc(error)).append("</div>");
        b.append("<form method='post' action='/login'><label>Email</label><input type='email' name='email' required placeholder='kamu@email.com'>")
                .append("<label>Password</label><input type='password' name='password' required placeholder='********'>")
                .append("<p><button class='btn full'>Masuk</button></p></form>")
                .append("<div class='hint'>Akun demo pembeli: <b>buyer@sihijab.com</b> / <b>buyer123</b></div>")
                .append("<div class='alt'>Belum punya akun? <a href='/daftar'>Daftar sekarang</a></div></div></div></div></body></html>");
        return b.toString();
    }

    static String register(Main.Req r, String error) {
        StringBuilder b = new StringBuilder(head("Daftar", null));
        b.append("<header class='nav'><div class='wrap'><a class='brand' href='/'><img src='/img/logo.svg' alt=''>Si Hijab</a><nav class='menu'><a href='/login'>Masuk</a></nav></div></header>")
                .append("<div class='auth'><div class='authbox'><div class='art'><img src='/img/hero.svg' alt=''></div><div class='fm'>")
                .append("<h1>Buat Akun</h1><p style='color:var(--mut);margin-top:0'>Gratis dan cuma 1 menit.</p>");
        if (!error.isEmpty()) b.append("<div class='flash err' style='margin:0 0 6px'>").append(esc(error)).append("</div>");
        b.append("<form method='post' action='/daftar'><label>Nama lengkap</label><input name='name' required>")
                .append("<label>Email</label><input type='email' name='email' required>")
                .append("<label>Password (min. 6 karakter)</label><input type='password' name='password' minlength='6' required>")
                .append("<p><button class='btn full'>Daftar</button></p></form>")
                .append("<div class='alt'>Sudah punya akun? <a href='/login'>Masuk</a></div></div></div></div></body></html>");
        return b.toString();
    }

    static String adminLogin(Main.Req r, String error) {
        StringBuilder b = new StringBuilder(head("Login Admin", "adminlogin"));
        b.append("<div class='auth'><div class='authbox'><div class='art'><img src='/img/hero.svg' alt='' style='opacity:.9'></div><div class='fm'>")
                .append("<a class='brand' href='/' style='color:#fff;margin-bottom:24px'><img src='/img/logo.svg' alt=''>Si Hijab</a>")
                .append("<h1>Login Admin</h1><p style='color:#d9a9bd;margin-top:0'>Area khusus pengelola toko.</p>");
        if (!error.isEmpty()) b.append("<div class='flash err' style='margin:0 0 6px'>").append(esc(error)).append("</div>");
        b.append("<form method='post' action='/admin/login'><label>Email admin</label><input type='email' name='email' required>")
                .append("<label>Password</label><input type='password' name='password' required>")
                .append("<p><button class='btn full'>Masuk ke Dashboard</button></p></form>")
                .append("<div class='hint'>Akun demo admin: <b>admin@sihijab.com</b> / <b>admin123</b></div>")
                .append("<div class='alt'><a href='/login' style='color:#f4a8c3'>&larr; Login sebagai pembeli</a></div></div></div></div></body></html>");
        return b.toString();
    }

    // ===================================================== KERANJANG
    static String cart(Main.Req r) {
        Map<Integer, Integer> cart = r.session.cart;
        StringBuilder b = new StringBuilder("<div class='sec-title'><h2>Keranjang Belanja</h2></div>");
        long total = 0;
        
        for (Map.Entry<Integer, Integer> e : cart.entrySet()) {
            Product p = Store.product(e.getKey());
            if (p == null) continue;
            total += p.price * e.getValue();
        }
        if (cart.isEmpty()) {
            b.append("<div class='panel empty'><p>Keranjangmu masih kosong.</p><a class='btn' href='/produk'>Mulai Belanja</a></div>");
            return shop(r, "Keranjang", b.toString());
        }
        b.append("<div class='cart'><div class='panel'><table><tr><th></th><th>Produk</th><th>Harga</th><th>Jumlah</th><th>Subtotal</th><th></th></tr>");
        for (Map.Entry<Integer, Integer> e : cart.entrySet()) {
            Product p = Store.product(e.getKey());
            if (p == null) continue;
            b.append("<tr><td><img class='thumb' src='").append(esc(img(p))).append("' alt=''></td><td><b>").append(esc(p.name)).append("</b><br><small style='color:var(--mut)'>")
                    .append(esc(p.category)).append("</small></td><td>").append(rp(p.price)).append("</td><td>")
                    .append("<form method='post' action='/keranjang/ubah' style='display:flex;gap:6px'><input type='hidden' name='id' value='").append(p.id)
                    .append("'><input class='qty' type='number' name='qty' min='1' max='").append(p.stock).append("' value='").append(e.getValue())
                    .append("'><button class='btn line sm'>Ubah</button></form></td><td><b>").append(rp(p.price * e.getValue())).append("</b></td><td>")
                    .append("<form method='post' action='/keranjang/hapus'><input type='hidden' name='id' value='").append(p.id).append("'><button class='btn red sm'>Hapus</button></form></td></tr>");
        }
        b.append("</table></div><div class='panel'><h3>Checkout</h3><div class='sum'><span>Total belanja</span><span>").append(rp(total)).append("</span></div>");
        long ongkir = total >= 150000 ? 0 : 15000;
        b.append("<div class='sum'><span>Ongkos kirim</span><span>").append(ongkir == 0 ? "Gratis" : rp(ongkir)).append("</span></div>")
                .append("<div class='sum t'><span>Total bayar</span><span>").append(rp(total + ongkir)).append("</span></div>")
                .append("<form method='post' action='/checkout'><label>Alamat pengiriman</label><textarea name='address' rows='3' required placeholder='Nama, alamat lengkap, kode pos, no. HP'></textarea>")
                .append("<label>Metode pembayaran</label><select name='payment'>");
        for (String p : Store.PAYMENTS) b.append("<option>").append(esc(p)).append("</option>");
        b.append("</select><p><button class='btn full'>Buat Pesanan</button></p></form></div></div>");
        return shop(r, "Keranjang", b.toString());
    }

    static String myOrders(Main.Req r) {
        StringBuilder b = new StringBuilder("<div class='sec-title'><h2>Pesanan Saya</h2></div>");
        List<Order> list = Store.ordersOf(r.user().id());
        if (list.isEmpty()) b.append("<div class='panel empty'>Belum ada pesanan. <a href='/produk' style='color:var(--p);font-weight:600'>Belanja yuk</a></div>");
        for (Order o : list) {
            b.append("<div class='panel' style='margin-bottom:16px'><div style='display:flex;justify-content:space-between;flex-wrap:wrap;gap:8px'><div><b>Pesanan #")
                    .append(o.id).append("</b><br><small style='color:var(--mut)'>").append(esc(o.date)).append(" &bull; ").append(esc(o.payment)).append("</small></div><div>")
                    .append(badge(o.status)).append("</div></div><table style='margin-top:10px'>");
            for (Line l : o.lines) {
                Product p = Store.product(l.pid());
                b.append("<tr><td style='width:60px'>").append(p == null ? "" : "<img class='thumb' src='" + esc(img(p)) + "' alt=''>").append("</td><td>")
                        .append(esc(l.name())).append(" &times; ").append(l.qty()).append("</td><td style='text-align:right'>").append(rp(l.price() * l.qty())).append("</td></tr>");
            }
            b.append("</table><p style='text-align:right;margin:8px 0 0'><b>Total: ").append(rp(o.total)).append("</b></p><small style='color:var(--mut)'>Dikirim ke: ")
                    .append(esc(o.address)).append("</small></div>");
        }
        return shop(r, "Pesanan Saya", b.toString());
    }

    // ===================================================== ADMIN
    static String admin(Main.Req r, String active, String title, String body) {
        StringBuilder s = new StringBuilder(head(title + " - Admin", null));
        s.append("<div class='adm'><aside class='side'><a class='brand' href='/admin'><img src='/img/logo.svg' alt=''>Si Hijab</a>")
                .append("<a class='").append(active.equals("dash") ? "on" : "").append("' href='/admin'>Dashboard</a>")
                .append("<a class='").append(active.equals("prod") ? "on" : "").append("' href='/admin/produk'>Kelola Produk</a>")
                .append("<a class='").append(active.equals("ord") ? "on" : "").append("' href='/admin/pesanan'>Pesanan</a>")
                .append("<div class='sp'></div><a href='/' target='_blank'>Lihat Toko</a><a href='/logout'>Keluar</a></aside><main class='main'>")
                .append(flash(r)).append(body).append("</main></div></body></html>");
        return s.toString();
    }

    static String dashboard(Main.Req r) {
        List<Order> orders = Store.orders();
        List<Product> prods = Store.products();
        StringBuilder b = new StringBuilder();
        b.append("<div class='banner'><div class='tx'><h2>Halo, ").append(esc(r.user().name())).append("!</h2><p>Berikut ringkasan performa toko Si Hijab hari ini.</p>")
                .append("<p style='margin-top:16px'><a class='btn sm' style='background:#fff;color:var(--p2)' href='/admin/produk/baru'>+ Tambah Produk</a></p></div>")
                .append("<img src='/img/hero.svg' alt=''></div>");
        b.append("<div class='stats'>")
                .append(stat("Produk", String.valueOf(prods.size()), "Total produk", "#fdecf1"))
                .append(stat("Pesanan", String.valueOf(orders.size()), "Total pesanan", "#e5f0ff"))
                .append(stat("Rp", rp(Store.revenue()), "Pendapatan", "#e3f6ec"))
                .append(stat("Pembeli", String.valueOf(Store.countBuyers()), "Pembeli terdaftar", "#fff3d9")).append("</div>");

        Map<String, Long> cat = Store.revenueByCategory();
        long max = 1;
        for (long v : cat.values()) max = Math.max(max, v);
        b.append("<div class='cols'><div class='panel'><h3>Pendapatan per Kategori</h3>");
        for (Map.Entry<String, Long> e : cat.entrySet())
            b.append("<div class='bar'><span>").append(esc(e.getKey())).append("</span><div class='tr'><div class='fl' style='width:").append(e.getValue() * 100 / max)
                    .append("%'></div></div><b>").append(rp(e.getValue())).append("</b></div>");
        b.append("<h3 style='margin-top:26px'>Status Pesanan</h3><div style='display:flex;gap:8px;flex-wrap:wrap'>");
        for (String st : Store.STATUSES) {
            int n = 0;
            for (Order o : orders) if (o.status.equals(st)) n++;
            b.append(badge(st).replace("</span>", ": " + n + "</span>"));
        }
        b.append("</div></div><div class='panel'><h3>Produk Terlaris</h3>");
        Map<Integer, Integer> sold = Store.soldPerProduct();
        List<Product> sorted = new ArrayList<>(prods);
        sorted.sort((x, y) -> sold.getOrDefault(y.id, 0) - sold.getOrDefault(x.id, 0));
        for (int i = 0; i < Math.min(4, sorted.size()); i++) {
            Product p = sorted.get(i);
            b.append("<div class='top3'><img src='").append(esc(img(p))).append("' alt=''><div style='flex:1'><b>").append(esc(p.name)).append("</b><br><small style='color:var(--mut)'>")
                    .append(rp(p.price)).append("</small></div><span class='badge ok'>").append(sold.getOrDefault(p.id, 0)).append(" terjual</span></div>");
        }
        b.append("</div></div>");

        b.append("<div class='cols' style='grid-template-columns:1.5fr 1fr'><div class='panel'><h3>Pesanan Terbaru</h3><table><tr><th>No</th><th>Pembeli</th><th>Total</th><th>Status</th></tr>");
        for (int i = 0; i < Math.min(5, orders.size()); i++) {
            Order o = orders.get(i);
            b.append("<tr><td>#").append(o.id).append("</td><td>").append(esc(o.userName)).append("</td><td>").append(rp(o.total)).append("</td><td>").append(badge(o.status)).append("</td></tr>");
        }
        b.append("</table></div><div class='panel'><h3>Stok Menipis</h3>");
        boolean any = false;
        for (Product p : prods) {
            if (p.stock > 20) continue;
            any = true;
            b.append("<div class='top3'><img src='").append(esc(img(p))).append("' alt=''><div style='flex:1'><b>").append(esc(p.name)).append("</b></div><span class='badge ")
                    .append(p.stock <= 5 ? "bad" : "warn").append("'>Sisa ").append(p.stock).append("</span></div>");
        }
        if (!any) b.append("<p style='color:var(--mut)'>Semua stok aman.</p>");
        b.append("</div></div>");
        return admin(r, "dash", "Dashboard", "<div class='top'><h1>Dashboard</h1></div>" + b);
    }

    private static String stat(String icon, String val, String label, String bg) {
        return "<div class='stat'><div class='ic' style='background:" + bg + ";font-size:.9rem;font-weight:700;color:var(--p2)'>" + esc(icon) + "</div><div><small>" + esc(label) + "</small><b>" + val + "</b></div></div>";
    }

    static String adminProducts(Main.Req r) {
        StringBuilder b = new StringBuilder("<div class='top'><h1>Kelola Produk</h1><a class='btn' href='/admin/produk/baru'>+ Tambah Produk</a></div><div class='panel'><table>")
                .append("<tr><th>Gambar</th><th>Nama</th><th>Kategori</th><th>Harga</th><th>Stok</th><th>Aksi</th></tr>");
        for (Product p : Store.products()) {
            b.append("<tr><td><img class='thumb' src='").append(esc(img(p))).append("' alt=''></td><td><b>").append(esc(p.name)).append("</b></td><td>").append(esc(p.category))
                    .append("</td><td>").append(rp(p.price)).append("</td><td>").append(p.stock).append("</td><td style='white-space:nowrap'><a class='btn line sm' href='/admin/produk/edit?id=")
                    .append(p.id).append("'>Edit</a> <form method='post' action='/admin/produk/hapus' style='display:inline' onsubmit=\"return confirm('Hapus produk ini?')\"><input type='hidden' name='id' value='")
                    .append(p.id).append("'><button class='btn red sm'>Hapus</button></form></td></tr>");
        }
        b.append("</table></div>");
        return admin(r, "prod", "Kelola Produk", b.toString());
    }

    static String productForm(Main.Req r, Product p) {
        boolean edit = p != null;
        Product d = edit ? p : new Product(0, "", "Pashmina", 0, 0, "#d99aa8", "#8c4a5c", "");
        StringBuilder b = new StringBuilder("<div class='top'><h1>" + (edit ? "Edit Produk" : "Tambah Produk") + "</h1></div><div class='cart'><div class='panel'>");
        b.append("<form method='post' action='/admin/produk/simpan'><input type='hidden' name='id' value='").append(d.id).append("'>")
                .append("<label>Nama produk</label><input name='name' required value='").append(esc(d.name)).append("'>")
                .append("<div class='two'><div><label>Kategori</label><select name='category' id='cat'>");
        for (String c : Store.CATEGORIES) b.append("<option").append(c.equals(d.category) ? " selected" : "").append(">").append(esc(c)).append("</option>");
        b.append("</select></div><div><label>Harga (Rp)</label><input type='number' name='price' min='0' required value='").append(d.price).append("'></div></div>")
                .append("<div class='two'><div><label>Stok</label><input type='number' name='stock' min='0' required value='").append(d.stock).append("'></div><div></div></div>")
                .append("<div class='two'><div><label>Warna hijab</label><input type='color' name='c1' id='c1' value='").append(esc(d.c1)).append("'></div>")
                .append("<div><label>Warna pendamping</label><input type='color' name='c2' id='c2' value='").append(esc(d.c2)).append("'></div></div>")
                .append("<label>Deskripsi</label><textarea name='desc' rows='3'>").append(esc(d.desc)).append("</textarea>")
                .append("<p><button class='btn'>Simpan</button> <a class='btn line' href='/admin/produk'>Batal</a></p></form></div>")
                .append("<div class='panel'><h3>Pratinjau Gambar</h3><div class='preview'><img id='pv' src='").append(esc(img(d))).append("' alt=''></div>")
                .append("<p style='color:var(--mut);font-size:.85rem'>Gambar dibuat otomatis dari kategori dan warna yang dipilih.</p></div></div>")
                .append("<script>const st={'Pashmina':'pashmina','Segi Empat':'segiempat','Instan':'instan','Bergo':'bergo'};")
                .append("function up(){document.getElementById('pv').src='/img/hijab.svg?style='+st[document.getElementById('cat').value]+'&c1='+encodeURIComponent(document.getElementById('c1').value)+'&c2='+encodeURIComponent(document.getElementById('c2').value)+'&skin=%23f1c9a5';}")
                .append("['cat','c1','c2'].forEach(i=>document.getElementById(i).addEventListener('input',up));</script>");
        return admin(r, "prod", edit ? "Edit Produk" : "Tambah Produk", b.toString());
    }

    static String adminOrders(Main.Req r) {
        StringBuilder b = new StringBuilder("<div class='top'><h1>Pesanan Masuk</h1></div>");
        List<Order> list = Store.orders();
        if (list.isEmpty()) b.append("<div class='panel empty'>Belum ada pesanan.</div>");
        for (Order o : list) {
            b.append("<div class='panel' style='margin-bottom:16px'><div style='display:flex;justify-content:space-between;flex-wrap:wrap;gap:10px;align-items:center'><div><b>#")
                    .append(o.id).append(" &mdash; ").append(esc(o.userName)).append("</b><br><small style='color:var(--mut)'>").append(esc(o.date)).append(" &bull; ")
                    .append(esc(o.payment)).append("</small></div><form method='post' action='/admin/pesanan/status' style='display:flex;gap:8px;align-items:center'>")
                    .append(badge(o.status)).append("<input type='hidden' name='id' value='").append(o.id).append("'><select name='status' style='width:auto'>");
            for (String st : Store.STATUSES) b.append("<option").append(st.equals(o.status) ? " selected" : "").append(">").append(esc(st)).append("</option>");
            b.append("</select><button class='btn sm'>Ubah</button></form></div><table style='margin-top:8px'>");
            for (Line l : o.lines) {
                Product p = Store.product(l.pid());
                b.append("<tr><td style='width:60px'>").append(p == null ? "" : "<img class='thumb' src='" + esc(img(p)) + "' alt=''>").append("</td><td>").append(esc(l.name()))
                        .append(" &times; ").append(l.qty()).append("</td><td style='text-align:right'>").append(rp(l.price() * l.qty())).append("</td></tr>");
            }
            b.append("</table><p style='margin:6px 0 0;display:flex;justify-content:space-between;flex-wrap:wrap'><small style='color:var(--mut)'>Alamat: ").append(esc(o.address))
                    .append("</small><b>Total: ").append(rp(o.total)).append("</b></p></div>");
        }
        return admin(r, "ord", "Pesanan", b.toString());
    }

    static String notFound(Main.Req r) {
        return shop(r, "Tidak ditemukan", "<div class='panel empty' style='margin-top:40px'><h2>404</h2><p>Halaman tidak ditemukan.</p><a class='btn' href='/'>Kembali ke Beranda</a></div>");
    }
}
