import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/**
 * Turns raw generator output (crouch figures on magenta) into a 6 x 144px strip, measures it and
 * draws a contact sheet. The raw file is only read.
 *
 * java CrouchStrip.java <name> <raw.png> <approved idle frame.png> <output folder>
 */
public class CrouchStrip {
    static final int CELL = 144, BASELINE = 142, FRAMES = 6;
    static final List<String> report = new ArrayList<>();
    static final List<String> failures = new ArrayList<>();

    public static void main(String[] args) throws Exception {
        String name = args[0];
        File rawFile = new File(args[1]);
        BufferedImage raw = ImageIO.read(rawFile);
        BufferedImage idle = ImageIO.read(new File(args[2]));
        File out = new File(args[3]);
        out.mkdirs();
        report.add("Raw: " + rawFile.getName() + " " + raw.getWidth() + "x" + raw.getHeight() + " (read only)");

        // Art already at final size with transparency is copied pixel for pixel; only the baseline is adjusted.
        boolean native_ = raw.getWidth() == CELL * FRAMES && raw.getHeight() == CELL && raw.getRGB(0, 0) >>> 24 == 0;
        BufferedImage keyed = native_ ? raw : key(raw);
        List<int[]> figures = figures(keyed);
        check(figures.size() == FRAMES, "six separate figures (found " + figures.size() + ")");
        if (figures.size() != FRAMES) {
            finish(name, out);
            return;
        }

        boolean exact = raw.getWidth() == 5184 && raw.getHeight() == 864;
        double scale = native_ ? 1 : exact ? 1.0 / 6 : 132.0 / (figures.get(0)[3] - figures.get(0)[1]);
        report.add(native_ ? "Final-size transparent strip: pixels copied unchanged, positions kept" : exact ? "Canvas is exact: scale 1/6, generator positions kept"
                : "Canvas is NOT 5184x864: one scale " + String.format("%.4f", scale)
                + " for all frames (from frame 1 = 132px), feet centred. Absolute sliding cannot be measured");

        BufferedImage strip = new BufferedImage(CELL * FRAMES, CELL, BufferedImage.TYPE_INT_ARGB);
        int[] heights = new int[FRAMES], left = new int[FRAMES], right = new int[FRAMES], head = new int[FRAMES];
        for (int i = 0; i < FRAMES; i++) {
            int[] f = figures.get(i);
            if (native_) {
                check(f[0] >= i * CELL && f[2] < (i + 1) * CELL, "frame " + (i + 1) + " stays in its own cell");
            }
            BufferedImage small = native_ ? raw.getSubimage(i * CELL, 0, CELL, CELL)
                    : shrink(keyed.getSubimage(f[0], f[1], f[2] - f[0] + 1, f[3] - f[1] + 1), scale);
            int[] box = bounds(small);
            int[] feet = feet(small, box[3]);
            int x = native_ ? 0 : exact ? (int) Math.round((f[0] - i * 864) * scale)
                    : CELL / 2 - (feet[0] + feet[1]) / 2;
            int y = BASELINE - box[3];
            boolean fits = x >= 0 && box[1] + y >= 0 && x + small.getWidth() <= CELL;
            check(fits, "frame " + (i + 1) + " fits inside its 144px cell");
            Graphics2D g = strip.createGraphics();
            g.setClip(i * CELL, 0, CELL, CELL);
            g.drawImage(small, i * CELL + x, y, null);
            g.dispose();
            heights[i] = box[3] - box[1];
            left[i] = x + feet[0];
            right[i] = x + feet[1];
            head[i] = widthNearTop(small, box[1]);
            report.add(String.format("Frame %d: height %d, feet x %d..%d (spread %d), head width %d",
                    i + 1, heights[i], left[i], right[i], right[i] - left[i], head[i]));
        }

        check(Math.abs(heights[0] - 132) <= 4, "frame 1 height 132 +/-4 (" + heights[0] + ")");
        check(heights[5] >= 100 && heights[5] <= 108, "frame 6 height 100..108 (" + heights[5] + ")");
        for (int i = 1; i < FRAMES; i++) {
            check(heights[i] <= heights[i - 1] + 1, "frame " + (i + 1) + " does not rise");
            check(heights[i - 1] - heights[i] <= 12, "no jump in height into frame " + (i + 1));
            check(Math.abs(left[i] - left[0]) <= 4 && Math.abs(right[i] - right[0]) <= 4,
                    "feet of frame " + (i + 1) + " within 4px of frame 1");
            if (Math.abs(head[i] - head[0]) > 8) {
                report.add("LOOK: head width of frame " + (i + 1) + " differs from frame 1; check for scaling");
            }
        }

        ImageIO.write(strip, "png", new File(out, name + "_crouch_unarmed_strip.png"));
        ImageIO.write(sheet(strip, idle, heights), "png", new File(out, name + "_crouch_contact_sheet.png"));
        finish(name, out);
    }

    static void check(boolean ok, String what) {
        if (!ok) {
            failures.add(what);
        }
    }

    static void finish(String name, File out) throws Exception {
        report.add(failures.isEmpty() ? "Measurements: PASS (identity, clothing and face still need a visual check)"
                : "Measurements: REJECT");
        for (String failure : failures) {
            report.add("  failed: " + failure);
        }
        Files.write(new File(out, name + "_crouch_report.txt").toPath(), report);
        report.forEach(System.out::println);
    }

    static boolean magenta(int argb, int margin) {
        int r = argb >> 16 & 255, g = argb >> 8 & 255, b = argb & 255;
        return Math.min(r, b) - g > margin && Math.abs(r - b) < 70;
    }

    /** Removes the flat background, then eats the purple fringe next to it, stopping at the outline. */
    static BufferedImage key(BufferedImage in) {
        int w = in.getWidth(), h = in.getHeight();
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int c = in.getRGB(x, y);
                boolean background = (c >>> 24) < 128 || magenta(c, 140);
                out.setRGB(x, y, background ? 0 : c | 0xFF000000);
            }
        }
        for (int pass = 0; pass < 10; pass++) {
            List<int[]> fringe = new ArrayList<>();
            for (int y = 1; y < h - 1; y++) {
                for (int x = 1; x < w - 1; x++) {
                    if (out.getRGB(x, y) != 0 && magenta(out.getRGB(x, y), 25)
                            && (out.getRGB(x - 1, y) == 0 || out.getRGB(x + 1, y) == 0
                            || out.getRGB(x, y - 1) == 0 || out.getRGB(x, y + 1) == 0)) {
                        fringe.add(new int[]{x, y});
                    }
                }
            }
            fringe.forEach(p -> out.setRGB(p[0], p[1], 0));
        }
        return out;
    }

    /** Figures are runs of occupied columns; runs narrower than 2% of the canvas are specks. */
    static List<int[]> figures(BufferedImage image) {
        List<int[]> found = new ArrayList<>();
        int start = -1;
        for (int x = 0; x <= image.getWidth(); x++) {
            boolean used = false;
            for (int y = 0; x < image.getWidth() && y < image.getHeight() && !used; y++) {
                used = image.getRGB(x, y) != 0;
            }
            if (used && start < 0) {
                start = x;
            } else if (!used && start >= 0) {
                if (x - start > image.getWidth() / 50) {
                    int[] box = bounds(image.getSubimage(start, 0, x - start, image.getHeight()));
                    found.add(new int[]{start, box[1], x - 1, box[3]});
                }
                start = -1;
            }
        }
        return found;
    }

    /** Area-averaged reduction with a hard alpha edge, so no background colour bleeds in. */
    static BufferedImage shrink(BufferedImage in, double scale) {
        int w = Math.max(1, (int) Math.round(in.getWidth() * scale));
        int h = Math.max(1, (int) Math.round(in.getHeight() * scale));
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int x0 = x * in.getWidth() / w, x1 = Math.max(x0 + 1, (x + 1) * in.getWidth() / w);
                int y0 = y * in.getHeight() / h, y1 = Math.max(y0 + 1, (y + 1) * in.getHeight() / h);
                long r = 0, g = 0, b = 0, solid = 0;
                for (int j = y0; j < y1; j++) {
                    for (int i = x0; i < x1; i++) {
                        int c = in.getRGB(i, j);
                        if (c != 0) {
                            r += c >> 16 & 255;
                            g += c >> 8 & 255;
                            b += c & 255;
                            solid++;
                        }
                    }
                }
                if (solid * 2 >= (long) (x1 - x0) * (y1 - y0)) {
                    out.setRGB(x, y, (int) (0xFF000000L | r / solid << 16 | g / solid << 8 | b / solid));
                }
            }
        }
        return out;
    }

    /** left, top, right, bottom of the opaque pixels. */
    static int[] bounds(BufferedImage image) {
        int[] box = {image.getWidth(), image.getHeight(), -1, -1};
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                if (image.getRGB(x, y) >>> 24 > 127) {
                    box[0] = Math.min(box[0], x);
                    box[1] = Math.min(box[1], y);
                    box[2] = Math.max(box[2], x);
                    box[3] = Math.max(box[3], y);
                }
            }
        }
        return box;
    }

    /** Leftmost and rightmost pixel in the bottom five rows: where the figure meets the ground. */
    static int[] feet(BufferedImage image, int bottom) {
        int[] box = bounds(image.getSubimage(0, Math.max(0, bottom - 4), image.getWidth(), Math.min(5, bottom + 1)));
        return new int[]{box[0], box[2]};
    }

    static int widthNearTop(BufferedImage image, int top) {
        int[] box = bounds(image.getSubimage(0, top, image.getWidth(), Math.min(24, image.getHeight() - top)));
        return box[2] - box[0] + 1;
    }

    /** The approved idle frame, then the six frames, all at 4x with baseline and crouch height guides. */
    static BufferedImage sheet(BufferedImage strip, BufferedImage idle, int[] heights) {
        int zoom = 4, size = CELL * zoom, columns = 4;
        BufferedImage out = new BufferedImage(size * columns, (size + 24) * 2, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.setColor(new Color(180, 190, 200));
        g.fillRect(0, 0, out.getWidth(), out.getHeight());
        g.setFont(new Font("SansSerif", Font.BOLD, 18));
        for (int i = 0; i <= FRAMES; i++) {
            int x = i % columns * size, y = i / columns * (size + 24);
            g.setColor(new Color(90, 100, 120));
            g.drawRect(x, y, size - 1, size + 23);
            g.setColor(new Color(200, 40, 40));
            g.drawLine(x, y + BASELINE * zoom + zoom - 1, x + size, y + BASELINE * zoom + zoom - 1);
            g.setColor(new Color(30, 110, 200));
            for (int h : new int[]{100, 108}) {
                g.drawLine(x, y + (BASELINE - h) * zoom, x + size, y + (BASELINE - h) * zoom);
            }
            if (i == 0) {
                g.drawImage(idle, x + (CELL - idle.getWidth()) / 2 * zoom, y,
                        idle.getWidth() * zoom, idle.getHeight() * zoom, null);
            } else {
                g.drawImage(strip.getSubimage((i - 1) * CELL, 0, CELL, CELL), x, y, size, size, null);
            }
            g.setColor(Color.BLACK);
            g.drawString(i == 0 ? "approved idle (reference)" : "frame " + i + "  height " + heights[i - 1],
                    x + 10, y + size + 18);
        }
        g.dispose();
        return out;
    }
}
