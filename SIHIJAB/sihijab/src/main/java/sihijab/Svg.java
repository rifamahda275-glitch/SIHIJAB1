package sihijab;

/** Pembuat gambar ilustrasi hijab (SVG) - tidak perlu file gambar eksternal. */
final class Svg {
    static final String[] SKINS = {"#f1c9a5", "#e3b08a", "#d29b73", "#f6d7bd"};

    static String styleOf(String category) {
        switch (category) {
            case "Pashmina": return "pashmina";
            case "Segi Empat": return "segiempat";
            case "Instan": return "instan";
            default: return "bergo";
        }
    }

    static boolean validColor(String c) { return c != null && c.matches("^#[0-9a-fA-F]{6}$"); }

    static boolean validStyle(String s) {
        return "pashmina".equals(s) || "segiempat".equals(s) || "instan".equals(s) || "bergo".equals(s);
    }

    /** Campur warna hex dengan warna lain; t = proporsi warna "with". */
    static String mix(String hex, String with, double t) {
        int a = Integer.parseInt(hex.substring(1), 16), b = Integer.parseInt(with.substring(1), 16);
        int r = (int) Math.round(((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
        int g = (int) Math.round(((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
        int bl = (int) Math.round((a & 255) * (1 - t) + (b & 255) * t);
        return String.format("#%02x%02x%02x", r, g, bl);
    }

    private static String star(double x, double y, double s, String fill, double op) {
        return "<path d='M" + x + " " + (y - s) + " Q" + x + " " + y + " " + (x + s) + " " + y + " Q" + x + " " + y + " " + x + " " + (y + s)
                + " Q" + x + " " + y + " " + (x - s) + " " + y + " Q" + x + " " + y + " " + x + " " + (y - s) + "Z' fill='" + fill + "' opacity='" + op + "'/>";
    }

    /** Gambar lengkap satu model (400x480). */
    static String hijab(String style, String c1, String c2, String skin, boolean bg) {
        return "<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 400 480' width='400' height='480'>"
                + defs("a", c1, bg ? c1 : c1)
                + (bg ? background(c1, c2) : "")
                + figure(style, c1, c2, skin, "a")
                + "</svg>";
    }

    private static String defs(String p, String c1, String ignore) {
        String bgA = mix(c1, "#ffffff", .86), bgB = mix(c1, "#ffffff", .62);
        return "<defs>"
                + "<linearGradient id='bg" + p + "' x1='0' y1='0' x2='1' y2='1'><stop offset='0' stop-color='" + bgA + "'/><stop offset='1' stop-color='" + bgB + "'/></linearGradient>"
                + "</defs>";
    }

    private static String background(String c1, String c2) {
        return "<rect width='400' height='480' fill='url(#bga)'/>"
                + "<circle cx='60' cy='90' r='70' fill='" + c1 + "' opacity='.14'/>"
                + "<circle cx='350' cy='400' r='110' fill='" + c2 + "' opacity='.12'/>"
                + "<circle cx='335' cy='80' r='26' fill='#ffffff' opacity='.55'/>"
                + "<circle cx='45' cy='350' r='16' fill='#ffffff' opacity='.5'/>"
                + star(330, 150, 14, "#ffffff", .9) + star(70, 230, 10, "#ffffff", .8) + star(300, 300, 8, "#ffffff", .7);
    }

    /** Sosok perempuan berhijab (tanpa background), koordinat 400x480. */
    static String figure(String style, String c1, String c2, String skin, String p) {
        String dark = mix(c1, "#000000", .28), light = mix(c1, "#ffffff", .38);
        String skinDk = mix(skin, "#000000", .13);
        String dress = style.equals("pashmina") ? mix(c2, "#000000", .12) : c2;
        StringBuilder s = new StringBuilder();
        s.append("<defs><linearGradient id='h").append(p).append("' x1='0' y1='0' x2='0.3' y2='1'>")
                .append("<stop offset='0' stop-color='").append(light).append("'/>")
                .append("<stop offset='.35' stop-color='").append(c1).append("'/>")
                .append("<stop offset='1' stop-color='").append(dark).append("'/></linearGradient></defs>");

        // badan + leher
        s.append("<path d='M40 480 C40 392 110 352 200 352 C290 352 360 392 360 480 Z' fill='").append(dress).append("'/>");
        s.append("<rect x='176' y='280' width='48' height='90' rx='20' fill='").append(skinDk).append("'/>");

        String fill = "fill='url(#h" + p + ")'";
        switch (style) {
            case "pashmina":
                s.append("<path d='M200 48 C118 48 84 128 88 214 C91 280 66 340 38 480 L362 480 C334 340 309 280 312 214 C316 128 282 48 200 48 Z' ").append(fill).append("/>");
                s.append("<path d='M92 372 C160 428 250 388 312 326 C320 384 298 432 312 480 L88 480 C104 436 98 404 92 372 Z' fill='").append(c2).append("' opacity='.42'/>");
                s.append("<path d='M118 300 C150 380 120 430 100 480' stroke='").append(dark).append("' stroke-width='3' fill='none' opacity='.35'/>");
                s.append("<path d='M282 300 C250 380 280 430 300 480' stroke='").append(dark).append("' stroke-width='3' fill='none' opacity='.35'/>");
                s.append("<path d='M92 372 C160 428 250 388 312 326' stroke='").append(light).append("' stroke-width='3' fill='none' opacity='.8'/>");
                break;
            case "segiempat":
                s.append("<path d='M200 48 C118 48 86 130 90 214 C92 262 118 300 158 328 L200 396 L242 328 C282 300 308 262 310 214 C314 130 282 48 200 48 Z' ").append(fill).append("/>");
                s.append("<path d='M200 396 L150 330' stroke='").append(dark).append("' stroke-width='3' opacity='.4'/>");
                s.append("<path d='M200 396 L250 330' stroke='").append(dark).append("' stroke-width='3' opacity='.4'/>");
                s.append("<path d='M200 396 L200 340' stroke='").append(light).append("' stroke-width='3' opacity='.6'/>");
                s.append("<circle cx='200' cy='340' r='11' fill='#c9a24b'/><circle cx='197' cy='337' r='4' fill='#f6e3a1'/>");
                break;
            case "instan":
                s.append("<path d='M200 48 C118 48 84 128 88 214 C90 270 70 310 60 366 C120 404 280 404 340 366 C330 310 310 270 312 214 C316 128 282 48 200 48 Z' ").append(fill).append("/>");
                s.append("<path d='M104 350 C170 384 230 384 296 350' stroke='").append(light).append("' stroke-width='3' fill='none' opacity='.8'/>");
                s.append("<path d='M120 290 C130 330 118 350 112 366' stroke='").append(dark).append("' stroke-width='3' fill='none' opacity='.3'/>");
                s.append("<path d='M280 290 C270 330 282 350 288 366' stroke='").append(dark).append("' stroke-width='3' fill='none' opacity='.3'/>");
                break;
            default: // bergo
                s.append("<path d='M200 48 C118 48 84 128 88 214 C90 290 82 360 96 424 C150 446 250 446 304 424 C318 360 310 290 312 214 C316 128 282 48 200 48 Z' ").append(fill).append("/>");
                s.append("<path d='M92 312 C150 346 250 346 308 312' stroke='").append(light).append("' stroke-width='3' fill='none' opacity='.8'/>");
                s.append("<path d='M130 360 C170 392 230 392 270 360' stroke='").append(dark).append("' stroke-width='3' fill='none' opacity='.28'/>");
                s.append("<circle cx='200' cy='372' r='7' fill='#c9a24b'/>");
        }

        // wajah
        s.append("<ellipse cx='200' cy='208' rx='76' ry='94' fill='").append(dark).append("'/>");
        s.append("<ellipse cx='200' cy='208' rx='76' ry='94' fill='none' stroke='").append(light).append("' stroke-width='3' opacity='.7'/>");
        s.append("<ellipse cx='200' cy='212' rx='64' ry='80' fill='").append(skin).append("'/>");
        // alis, mata, hidung, bibir, pipi
        s.append("<path d='M162 190 q14 -9 28 -2' stroke='#4a3030' stroke-width='3' fill='none' stroke-linecap='round'/>");
        s.append("<path d='M210 188 q14 -7 28 2' stroke='#4a3030' stroke-width='3' fill='none' stroke-linecap='round'/>");
        s.append("<path d='M165 208 q12 -11 26 0' stroke='#2d1b24' stroke-width='3.2' fill='none' stroke-linecap='round'/>");
        s.append("<path d='M209 208 q12 -11 26 0' stroke='#2d1b24' stroke-width='3.2' fill='none' stroke-linecap='round'/>");
        s.append("<circle cx='178' cy='212' r='4' fill='#2d1b24'/><circle cx='222' cy='212' r='4' fill='#2d1b24'/>");
        s.append("<circle cx='179.5' cy='210.5' r='1.3' fill='#fff'/><circle cx='223.5' cy='210.5' r='1.3' fill='#fff'/>");
        s.append("<path d='M200 220 q-6 18 3 22' stroke='").append(skinDk).append("' stroke-width='3' fill='none' stroke-linecap='round'/>");
        s.append("<path d='M184 254 q16 14 32 0 q-16 -5 -32 0 z' fill='#c4506a'/>");
        s.append("<circle cx='160' cy='240' r='11' fill='#ff8fa8' opacity='.32'/><circle cx='240' cy='240' r='11' fill='#ff8fa8' opacity='.32'/>");
        return s.toString();
    }

    /** Banner hero lebar (900x520) berisi tiga model. */
    static String hero() {
        StringBuilder s = new StringBuilder();
        s.append("<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 900 520' width='900' height='520'>");
        s.append("<defs><linearGradient id='hb' x1='0' y1='0' x2='1' y2='1'><stop offset='0' stop-color='#ffe3ec'/><stop offset='1' stop-color='#f6c1d3'/></linearGradient></defs>");
        s.append("<rect width='900' height='520' fill='url(#hb)'/>");
        s.append("<circle cx='120' cy='110' r='120' fill='#ffffff' opacity='.35'/>");
        s.append("<circle cx='780' cy='420' r='170' fill='#b0446a' opacity='.12'/>");
        s.append("<circle cx='450' cy='260' r='210' fill='#ffffff' opacity='.3'/>");
        s.append(star(150, 70, 16, "#ffffff", .95)).append(star(780, 90, 20, "#ffffff", .95)).append(star(700, 250, 10, "#ffffff", .8)).append(star(220, 330, 9, "#ffffff", .8));
        s.append("<g transform='translate(10,150) scale(.75)'>").append(figure("pashmina", "#d99aa8", "#8c4a5c", SKINS[1], "l")).append("</g>");
        s.append("<g transform='translate(590,150) scale(.75)'>").append(figure("bergo", "#3a9a96", "#f2e6d0", SKINS[3], "r")).append("</g>");
        s.append("<g transform='translate(240,16) scale(1.05)'>").append(figure("instan", "#8e2f45", "#e8d5b7", SKINS[0], "c")).append("</g>");
        s.append("</svg>");
        return s.toString();
    }

    /** Logo kecil. */
    static String logo() {
        return "<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 64 64' width='64' height='64'>"
                + "<defs><linearGradient id='lg' x1='0' y1='0' x2='1' y2='1'><stop offset='0' stop-color='#d4577f'/><stop offset='1' stop-color='#7a2e4d'/></linearGradient></defs>"
                + "<circle cx='32' cy='32' r='32' fill='url(#lg)'/>"
                + "<path d='M32 10 C20 10 15 22 16 33 C17 42 12 50 8 58 L56 58 C52 50 47 42 48 33 C49 22 44 10 32 10 Z' fill='#fff' opacity='.95'/>"
                + "<ellipse cx='32' cy='32' rx='9' ry='12' fill='#f1c9a5'/></svg>";
    }
}
