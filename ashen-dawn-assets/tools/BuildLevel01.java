import javax.imageio.ImageIO; import java.awt.image.BufferedImage; import java.awt.Graphics2D; import java.io.File; import java.util.Random;

/** Derives Level 1 ground variations, fire frames and weathered props from existing art. Never writes over a source file. */
public class BuildLevel01 {
    static String root;
    static BufferedImage read(String p) throws Exception { return ImageIO.read(new File(root + p)); }
    static void write(BufferedImage im, String p) throws Exception { ImageIO.write(im, "png", new File(root + p)); }
    static BufferedImage copy(BufferedImage s) {
        BufferedImage c = new BufferedImage(s.getWidth(), s.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = c.createGraphics(); g.drawImage(s, 0, 0, null); g.dispose(); return c;
    }
    static int ch(int p, int s) { return (p >>> s) & 255; }
    static int clamp(double v) { return (int) Math.max(0, Math.min(255, Math.round(v))); }
    static double lum(int p) { return .299 * ch(p, 16) + .587 * ch(p, 8) + .114 * ch(p, 0); }

    /** Transfers only the detail (difference from the patch average), so the destination keeps its own base colour. */
    static void detail(BufferedImage src, BufferedImage dst, int sx, int sy, int w, int h, int dx, int dy, boolean mirror) {
        double[] mean = new double[3];
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) for (int k = 0; k < 3; k++) mean[k] += ch(src.getRGB(sx + x, sy + y), k * 8) / (double) (w * h);
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
            if (dy + y >= dst.getHeight()) continue;
            int s = src.getRGB(sx + (mirror ? w - 1 - x : x), sy + y), d = dst.getRGB(dx + x, dy + y), out = d & 0xff000000;
            double edge = Math.min(Math.min(x, w - 1 - x), Math.min(y, h - 1 - y)), m = Math.min(1, edge / 10);
            for (int k = 0; k < 3; k++) { double diff = ch(s, k * 8) - mean[k]; if (Math.abs(diff) < 9) diff = 0; out |= clamp(ch(d, k * 8) + m * diff) << (k * 8); }
            dst.setRGB(dx + x, dy + y, out);
        }
    }
    /** Copies a grass tuft: green pixels plus the outline pixels touching them. */
    static void tuft(BufferedImage src, BufferedImage dst, int sx, int sy, int w, int h, int dx, int dy, boolean mirror) {
        boolean[][] green = new boolean[w][h];
        for (int x = 0; x < w; x++) for (int y = 0; y < h; y++) { int p = src.getRGB(sx + x, sy + y); green[x][y] = ch(p, 8) - ch(p, 0) > 12 && ch(p, 16) - ch(p, 0) > 4; }
        for (int x = 0; x < w; x++) for (int y = 0; y < h; y++) {
            boolean near = false;
            for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) if (x + i >= 0 && x + i < w && y + j >= 0 && y + j < h) near |= green[x + i][y + j];
            if (near) dst.setRGB(dx + (mirror ? w - 1 - x : x), dy + y, src.getRGB(sx + x, sy + y));
        }
    }

    static void ground() throws Exception {
        BufferedImage base = read("ground/ground_road_layer.png"), mid = read("midground/midground_city_v2.png");
        BufferedImage v2 = copy(base);
        for (int y = 525; y < 541; y++) for (int x = 0; x < 1280; x++) {
            int p = v2.getRGB(x, y);
            if ((mid.getRGB(x, y) >>> 24) < 250) continue;   // never open a hole where the midground has no sidewalk
            double t = Math.max(0, Math.min(1, (y - 528) / 12.0));
            v2.setRGB(x, y, (p & 0xffffff) | clamp((p >>> 24) * t) << 24);
        }
        write(v2, "ground/ground_road_layer_v2.png");

        BufferedImage a = copy(v2);   // more cracking
        detail(base, a, 360, 648, 180, 70, 130, 646, true);  detail(base, a, 850, 650, 120, 68, 1010, 604, false);
        detail(base, a, 360, 648, 180, 70, 640, 590, false); detail(base, a, 850, 650, 120, 68, 420, 600, true);
        BufferedImage b = copy(v2);   // overgrown kerb
        int[][] spots = {{120, 563}, {236, 546}, {350, 565}, {560, 548}, {690, 564}, {930, 547}, {1130, 564}};
        for (int i = 0; i < spots.length; i++) {
            if (i % 2 == 0) tuft(base, b, 1012, 562, 68, 17, spots[i][0], spots[i][1], i % 4 == 0);
            else tuft(base, b, 768, 545, 56, 19, spots[i][0], spots[i][1], i % 4 == 1);
        }
        BufferedImage c = copy(v2);   // loose stones
        int[][] stones = {{150, 600}, {330, 668}, {520, 596}, {760, 672}, {1040, 590}, {1110, 660}};
        for (int i = 0; i < stones.length; i++) {
            if (i % 2 == 0) detail(base, c, 225, 682, 52, 34, stones[i][0], stones[i][1], i % 4 == 0);
            else detail(base, c, 890, 585, 56, 26, stones[i][0], stones[i][1], i % 4 == 1);
        }
        BufferedImage[] all = {v2, a, b, c}; String[] names = {"base", "cracked", "overgrown", "stones"};
        for (int i = 0; i < 4; i++) {
            if (i > 0) write(all[i], "ground/ground_road_var_" + names[i] + ".png");
            write(all[i].getSubimage(0, 525, 1280, 195), "ground/ground_tile_" + names[i] + "_1280x195.png");
        }
    }

    static int sample(BufferedImage s, double x, double y) {   // bilinear, premultiplied alpha
        int x0 = (int) Math.floor(x), y0 = (int) Math.floor(y); double fx = x - x0, fy = y - y0, a = 0; double[] c = new double[3];
        for (int i = 0; i < 2; i++) for (int j = 0; j < 2; j++) {
            int px = x0 + i, py = y0 + j; if (px < 0 || py < 0 || px >= s.getWidth() || py >= s.getHeight()) continue;
            int p = s.getRGB(px, py); double w = (i == 0 ? 1 - fx : fx) * (j == 0 ? 1 - fy : fy), pa = (p >>> 24) * w;
            a += pa; for (int k = 0; k < 3; k++) c[k] += ch(p, k * 8) * pa;
        }
        if (a < .5) return 0; int out = clamp(a) << 24; for (int k = 0; k < 3; k++) out |= clamp(c[k] / a) << (k * 8); return out;
    }
    static void fire() throws Exception {
        BufferedImage src = read("effects/fx_small_fire.png");
        int w = src.getWidth(), h = src.getHeight(), n = 8; double foot = 196;
        BufferedImage strip = new BufferedImage(w * n, h, BufferedImage.TYPE_INT_ARGB);
        for (int f = 0; f < n; f++) {
            double ph = 2 * Math.PI * f / n, stretch = 1 + .07 * Math.sin(ph) + .03 * Math.sin(2 * ph);
            for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
                double up = Math.max(0, (foot - y) / 170.0);
                double dx = up * (7 * Math.sin(ph + y / 22.0) + 2.5 * Math.sin(2 * ph + y / 11.0));
                strip.setRGB(f * w + x, y, sample(src, x - dx, y < foot ? foot - (foot - y) / stretch : y));
            }
        }
        write(strip, "effects/fx_small_fire_anim_strip.png");
    }

    static void props() throws Exception {
        BufferedImage mid = read("ground/ground_road_layer.png");
        int tx = 1120, ty = 668, tw = 140, th = 48;   // plain asphalt in the road layer: source of painted grain
        String[] names = {"broken_concrete_wall", "destroyed_shop_sign", "fire_hydrant", "metal_barrels", "road_debris", "traffic_cone", "trash_bin", "wooden_crates"};
        for (String name : names) {
            BufferedImage s = read("objects/obj_" + name + ".png"), o = copy(s); Random r = new Random(name.hashCode());
            int w = s.getWidth(), h = s.getHeight(); double[][] blot = new double[w / 24 + 2][h / 24 + 2];
            for (double[] col : blot) for (int i = 0; i < col.length; i++) col[i] = r.nextDouble() - .5;
            for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
                int p = s.getRGB(x, y); if ((p >>> 24) == 0 || lum(p) < 48) continue;   // leave the dark outlines alone
                int mx = x % (2 * tw), my = y % (2 * th); mx = mx < tw ? mx : 2 * tw - 1 - mx; my = my < th ? my : 2 * th - 1 - my;
                double mean = 0; int count = 0;
                for (int i = -4; i <= 4; i += 2) for (int j = -4; j <= 4; j += 2) { mean += lum(mid.getRGB(tx + Math.max(0, Math.min(tw - 1, mx + i)), ty + Math.max(0, Math.min(th - 1, my + j)))); count++; }
                double grain = Math.max(-7, Math.min(7, lum(mid.getRGB(tx + mx, ty + my)) - mean / count));
                double fx = x / 24.0, fy = y / 24.0; int ix = (int) fx, iy = (int) fy; fx -= ix; fy -= iy;
                double shade = (blot[ix][iy] * (1 - fx) + blot[ix + 1][iy] * fx) * (1 - fy) + (blot[ix][iy + 1] * (1 - fx) + blot[ix + 1][iy + 1] * fx) * fy;
                double grime = 1 + .22 * shade - .16 * Math.pow(y / (double) h, 3), l = lum(p); int out = p & 0xff000000;
                for (int k = 0; k < 3; k++) out |= clamp((l + (ch(p, k * 8) - l) * .86) * grime + .9 * grain) << (k * 8);
                o.setRGB(x, y, out);
            }
            write(o, "objects/obj_" + name + "_v2.png");
        }
    }
    public static void main(String[] args) throws Exception { root = args[0] + "/"; ground(); fire(); props(); System.out.println("done"); }
}
