import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayDeque;
import javax.imageio.ImageIO;

/**
 * Restores the rear shoe and leg that the male shoot frames lost at the left edge of their cell.
 *
 * <p>The aim pose is cut from the approved sprite sheet again at the original scale (133/155, the same
 * premultiplied Lanczos resampling as {@code build_set2.py}) and lined up with the existing frame. Only the
 * missing columns are copied in, so every pixel that was already there stays as approved. The tool stops
 * if the re-cut does not match the existing legs, or if the missing part would not fit in the 96x144 cell.
 *
 * <p>Usage: {@code java RepairShootFrames.java <sheet.png> <character folder> [--write]}
 */
public class RepairShootFrames {
    static final int W = 96, H = 144;
    static final int CLIP_X = 15;      // first column the old frames kept
    static final int LEGS_Y = 112;     // from here down the old frames are unprocessed sheet pixels
    static final double SCALE = 133.0 / 155.0;

    public static void main(String[] args) throws Exception {
        BufferedImage sheet = ImageIO.read(new File(args[0]));
        String root = args[1];
        File[] frames = {new File(root, "Shoot/frames/shoot_00.png"), new File(root, "Shoot/frames/shoot_01.png")};
        BufferedImage old = argb(ImageIO.read(frames[0]));

        // the aim pose is the drawing that starts near (400, 270) on the sheet
        boolean[] mask = blob(sheet, 375, 265, 460, 430);
        int[] box = bounds(mask, sheet.getWidth());

        // the original crop edges are not recorded: try the neighbouring ones and keep the exact match
        BufferedImage best = null;
        double bestError = Double.MAX_VALUE;
        for (int l = -3; l <= 1; l++) for (int t = -3; t <= 1; t++)
        for (int r = -1; r <= 3; r++) for (int b = -1; b <= 3; b++) {
            BufferedImage part = resize(crop(sheet, mask, box[0] + l, box[1] + t, box[2] + r, box[3] + b));
            int bottom = lastRow(part);
            for (int oy = 141 - bottom; oy <= 143 - bottom; oy++) for (int ox = -30; ox <= 50; ox++) {
                double error = error(old, part, ox, oy, bestError);
                if (error < bestError) {
                    bestError = error;
                    best = place(part, ox, oy);
                    if (leftOf(part, ox) < 0) {
                        best = null;
                        System.out.println("does not fit: would need " + -leftOf(part, ox) + " more columns");
                    }
                }
            }
        }
        System.out.printf("mean difference on the existing legs: %.3f of 255%n", bestError);
        if (best == null || bestError > 2.0) {
            throw new IllegalStateException("The sheet does not reproduce the existing frame; nothing written");
        }
        for (int y = 0; y < LEGS_Y; y++) for (int x = 0; x < CLIP_X; x++) {
            if (best.getRGB(x, y) >>> 24 > 24) {
                throw new IllegalStateException("Something is also missing above the legs at " + x + "," + y);
            }
        }

        BufferedImage strip = new BufferedImage(W * frames.length, H, BufferedImage.TYPE_INT_ARGB);
        for (int i = 0; i < frames.length; i++) {
            BufferedImage frame = argb(ImageIO.read(frames[i]));
            int added = 0, left = W, lowest = 0;
            for (int y = LEGS_Y; y < H; y++) for (int x = 0; x < CLIP_X; x++) {
                if (frame.getRGB(x, y) >>> 24 == 0 && best.getRGB(x, y) >>> 24 > 0) {
                    frame.setRGB(x, y, best.getRGB(x, y));
                    added++;
                }
            }
            for (int y = 0; y < H; y++) for (int x = 0; x < W; x++) {
                if (frame.getRGB(x, y) >>> 24 > 24) {
                    left = Math.min(left, x);
                    lowest = y;
                }
                strip.setRGB(i * W + x, y, frame.getRGB(x, y));
            }
            System.out.println(frames[i].getName() + ": " + added + " pixels restored, leftmost column " + left
                    + ", lowest row " + lowest);
            if (args.length > 2) ImageIO.write(frame, "png", frames[i]);
        }
        if (args.length > 2) ImageIO.write(strip, "png", new File(root, "Shoot/player_shoot_strip.png"));
        else ImageIO.write(strip, "png", File.createTempFile("shoot_trial", ".png"));
    }

    static BufferedImage argb(BufferedImage in) {
        BufferedImage out = new BufferedImage(in.getWidth(), in.getHeight(), BufferedImage.TYPE_INT_ARGB);
        out.setRGB(0, 0, in.getWidth(), in.getHeight(),
                in.getRGB(0, 0, in.getWidth(), in.getHeight(), null, 0, in.getWidth()), 0, in.getWidth());
        return out;
    }

    /** The largest connected drawing inside the window, with its soft edge. */
    static boolean[] blob(BufferedImage img, int x0, int y0, int x1, int y1) {
        int w = img.getWidth();
        boolean[] seen = new boolean[w * img.getHeight()], best = null;
        int bestSize = 0;
        for (int sy = y0; sy < y1; sy++) for (int sx = x0; sx < x1; sx++) {
            if (seen[sy * w + sx] || img.getRGB(sx, sy) >>> 24 <= 40) continue;
            boolean[] here = new boolean[seen.length];
            ArrayDeque<int[]> queue = new ArrayDeque<>();
            queue.add(new int[]{sx, sy});
            seen[sy * w + sx] = here[sy * w + sx] = true;
            int size = 0;
            while (!queue.isEmpty()) {
                int[] p = queue.poll();
                size++;
                for (int dx = -1; dx <= 1; dx++) for (int dy = -1; dy <= 1; dy++) {
                    int x = p[0] + dx, y = p[1] + dy, i = y * w + x;
                    if (x < 0 || y < 0 || x >= w || y >= img.getHeight()) continue;
                    if (img.getRGB(x, y) >>> 24 > 40 && !seen[i]) {
                        seen[i] = here[i] = true;
                        queue.add(new int[]{x, y});
                    }
                }
            }
            if (size > bestSize) {
                bestSize = size;
                best = here;
            }
        }
        boolean[] grown = best.clone();
        for (int i = 0; i < best.length; i++) {
            if (best[i]) for (int dx = -1; dx <= 1; dx++) for (int dy = -1; dy <= 1; dy++) grown[i + dy * w + dx] = true;
        }
        return grown;
    }

    static int[] bounds(boolean[] mask, int w) {
        int[] b = {w, mask.length / w, 0, 0};
        for (int i = 0; i < mask.length; i++) {
            if (!mask[i]) continue;
            b[0] = Math.min(b[0], i % w);
            b[1] = Math.min(b[1], i / w);
            b[2] = Math.max(b[2], i % w + 1);
            b[3] = Math.max(b[3], i / w + 1);
        }
        return b;
    }

    /** Premultiplied channels of the masked crop, as PIL's RGBa mode stores them. */
    static int[][][] crop(BufferedImage img, boolean[] mask, int x0, int y0, int x1, int y1) {
        int[][][] out = new int[y1 - y0][x1 - x0][4];
        for (int y = y0; y < y1; y++) for (int x = x0; x < x1; x++) {
            if (!mask[y * img.getWidth() + x]) continue;
            int c = img.getRGB(x, y), a = c >>> 24;
            for (int k = 0; k < 3; k++) {
                int t = (c >> (16 - 8 * k) & 255) * a + 128;
                out[y - y0][x - x0][k] = (t >> 8) + t >> 8;
            }
            out[y - y0][x - x0][3] = a;
        }
        return out;
    }

    static double lanczos(double x) {
        if (x <= -3 || x >= 3) return 0;
        if (x == 0) return 1;
        double p = x * Math.PI;
        return Math.sin(p) / p * Math.sin(p / 3) / (p / 3);
    }

    /** One horizontal pass of PIL's fixed-point Lanczos, returning the result transposed. */
    static int[][][] pass(int[][][] in, int out) {
        int size = in[0].length;
        double scale = (double) size / out, filter = Math.max(scale, 1), support = 3 * filter;
        int[][][] result = new int[out][in.length][4];
        for (int i = 0; i < out; i++) {
            double centre = (i + 0.5) * scale;
            int from = Math.max((int) (centre - support + 0.5), 0), to = Math.min((int) (centre + support + 0.5), size);
            double[] weight = new double[to - from];
            double total = 0;
            for (int j = 0; j < weight.length; j++) total += weight[j] = lanczos((j + from - centre + 0.5) / filter);
            int[] fixed = new int[weight.length];
            for (int j = 0; j < weight.length; j++) {
                double v = weight[j] / total * (1 << 22);
                fixed[j] = (int) (v < 0 ? v - 0.5 : v + 0.5);
            }
            for (int row = 0; row < in.length; row++) for (int k = 0; k < 4; k++) {
                long sum = 1 << 21;
                for (int j = 0; j < fixed.length; j++) sum += (long) in[row][from + j][k] * fixed[j];
                result[i][row][k] = (int) Math.max(0, Math.min(255, sum >> 22));
            }
        }
        return result;
    }

    static BufferedImage resize(int[][][] in) {
        int w = (int) Math.rint(in[0].length * SCALE), h = (int) Math.rint(in.length * SCALE);
        int[][][] px = pass(pass(in, w), h);
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
            int a = px[y][x][3];
            if (a < 8) continue;
            int c = a << 24;
            for (int k = 0; k < 3; k++) c |= (a == 255 ? px[y][x][k] : Math.min(255, 255 * px[y][x][k] / a)) << (16 - 8 * k);
            out.setRGB(x, y, c);
        }
        return out;
    }

    static int lastRow(BufferedImage img) {
        for (int y = img.getHeight() - 1; y >= 0; y--)
            for (int x = 0; x < img.getWidth(); x++)
                if (img.getRGB(x, y) >>> 24 > 24) return y;
        return 0;
    }

    static int leftOf(BufferedImage part, int ox) {
        for (int x = 0; x < part.getWidth(); x++)
            for (int y = 0; y < part.getHeight(); y++)
                if (part.getRGB(x, y) >>> 24 > 24) return x + ox;
        return 0;
    }

    static int at(BufferedImage part, int x, int y) {
        return x < 0 || y < 0 || x >= part.getWidth() || y >= part.getHeight() ? 0 : part.getRGB(x, y);
    }

    /** Mean channel difference over the legs the old frame still has; gives up once it cannot beat {@code limit}. */
    static double error(BufferedImage old, BufferedImage part, int ox, int oy, double limit) {
        int count = (H - LEGS_Y) * (W - CLIP_X) * 4;
        double sum = 0, stop = limit * count;
        for (int y = LEGS_Y; y < H; y++) {
            for (int x = CLIP_X; x < W; x++) {
                int a = old.getRGB(x, y), b = at(part, x - ox, y - oy);
                if (a >>> 24 == 0 && b >>> 24 == 0) continue;
                for (int s = 0; s < 32; s += 8) sum += Math.abs((a >>> s & 255) - (b >>> s & 255));
            }
            if (sum >= stop) return Double.MAX_VALUE;
        }
        return sum / count;
    }

    static BufferedImage place(BufferedImage part, int ox, int oy) {
        BufferedImage cell = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < H; y++) for (int x = 0; x < W; x++) cell.setRGB(x, y, at(part, x - ox, y - oy));
        return cell;
    }
}
