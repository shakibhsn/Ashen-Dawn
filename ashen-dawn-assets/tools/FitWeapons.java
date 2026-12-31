import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.util.ArrayDeque;
import java.util.Locale;

/**
 * Builds the male "fitted" weapon arms from the approved arm sprites. Nothing is painted and the originals
 * are only read: each gun is separated from its sprite and reduced about the grip, and the sleeve and hand
 * from the pistol sprite are put on top.
 *
 * java FitWeapons.java <character folder> [pistol smg shotgun rifle gun scales]
 */
public class FitWeapons {
    static final String[] NAMES = {"pistol", "smg", "shotgun", "rifle"};
    /** Per weapon, chosen by eye against the body; 1.0 is the original size. */
    static double[] scales = {0.80, 0.70, 0.82, 0.76};
    /** The point inside the fist that stays still while a gun is reduced. */
    static final double GRIP_X = 31, GRIP_Y = 9;
    static final int MIN_WIDTH = 36, HEIGHT = 20, HAND_END = 40;

    public static void main(String[] args) throws Exception {
        String root = args[0] + "/";
        for (int i = 1; i < args.length; i++) {
            scales[i - 1] = Double.parseDouble(args[i]);
        }
        BufferedImage[] art = new BufferedImage[4];
        for (int i = 0; i < 4; i++) {
            art[i] = ImageIO.read(new File(root + "Weapons/arm_" + NAMES[i] + "@2x.png"));
        }
        // The pistol sprite holds the complete hand on its grip; the same hand is used for all four weapons.
        BufferedImage fist = new BufferedImage(art[0].getWidth(), HEIGHT, BufferedImage.TYPE_INT_ARGB);
        for (int x = 0; x < art[0].getWidth(); x++) {
            for (int y = 0; y < HEIGHT; y++) {
                if (!isSlide(art[0].getRGB(x, y), x, y)) {
                    fist.setRGB(x, y, art[0].getRGB(x, y));
                }
            }
        }
        keepLargestPiece(fist);
        new File(root + "Weapons/fitted").mkdirs();
        for (int i = 0; i < 4; i++) {
            BufferedImage gun = gunOf(art[i], i == 0);
            double muzzleX = 0, muzzleY = 0;
            String json = Files.readString(new File(root + "JSON/arm_" + NAMES[i] + ".json").toPath());
            int at = json.indexOf("\"muzzle_2x\"");
            String[] numbers = json.substring(json.indexOf('{', at) + 1, json.indexOf('}', at)).split(",");
            muzzleX = Double.parseDouble(numbers[0].split(":")[1].trim());
            muzzleY = Double.parseDouble(numbers[1].split(":")[1].trim());
            double newX = GRIP_X + scales[i] * (muzzleX - GRIP_X);
            double newY = GRIP_Y + scales[i] * (muzzleY - GRIP_Y);

            BufferedImage small = reduce(gun, scales[i]);
            int width = Math.max(MIN_WIDTH, lastColumn(small) + 1);
            BufferedImage out = new BufferedImage(width, HEIGHT, BufferedImage.TYPE_INT_ARGB);
            var g = out.createGraphics();
            g.drawImage(small, 0, 0, null);
            g.drawImage(fist, 0, 0, null);
            g.dispose();
            ImageIO.write(out, "png", new File(root + "Weapons/fitted/arm_" + NAMES[i] + "@2x.png"));
            Files.writeString(new File(root + "JSON/fitted_arm_" + NAMES[i] + ".json").toPath(), String.format(Locale.ROOT,
                    "{\n  \"weapon\": \"%s\",\n  \"source\": \"arm_%s@2x.png, gun reduced by tools/FitWeapons\",\n"
                    + "  \"image_2x\": \"../Weapons/fitted/arm_%s@2x.png\",\n  \"size_2x\": [%d, %d],\n"
                    + "  \"shoulder_pivot_2x\": {\"x\": 0.0, \"y\": 14.5},\n"
                    + "  \"muzzle_2x\": {\"x\": %.1f, \"y\": %.1f},\n  \"gun_scale\": %.2f\n}\n",
                    NAMES[i], NAMES[i], NAMES[i], width, HEIGHT, newX, newY, scales[i]));
            System.out.printf("%s: scale %.2f, width %d, muzzle %.1f,%.1f%n", NAMES[i], scales[i], width, newX, newY);
        }
    }

    static boolean skinOrSleeve(int c) {
        int r = c >> 16 & 255, g = c >> 8 & 255, b = c & 255;
        return r > 150 && r - b > 45 && g > 70 || r > g + 35 && r > b + 15;
    }

    /** The pistol slide: what sits above the knuckles in the pistol sprite. */
    static boolean isSlide(int c, int x, int y) {
        return x >= 29 && y <= 8 && !skinOrSleeve(c);
    }

    /** The weapon alone: its pixels ahead of the wrist that are not skin or sleeve. Past HAND_END nothing is hand, so warm highlights stay. */
    static BufferedImage gunOf(BufferedImage arm, boolean pistol) {
        BufferedImage gun = new BufferedImage(arm.getWidth(), HEIGHT, BufferedImage.TYPE_INT_ARGB);
        for (int x = 0; x < arm.getWidth(); x++) {
            for (int y = 0; y < HEIGHT; y++) {
                int c = arm.getRGB(x, y);
                boolean part = pistol ? isSlide(c, x, y) : x >= 26 && (x >= HAND_END || !skinOrSleeve(c));
                if (c >>> 24 > 0 && part) {
                    gun.setRGB(x, y, c);
                }
            }
        }
        keepLargestPiece(gun);
        return gun;
    }

    static void keepLargestPiece(BufferedImage image) {
        int w = image.getWidth(), h = image.getHeight(), best = 0, bestLabel = 0, label = 0;
        int[][] labels = new int[w][h];
        for (int sx = 0; sx < w; sx++) {
            for (int sy = 0; sy < h; sy++) {
                if (labels[sx][sy] != 0 || image.getRGB(sx, sy) >>> 24 == 0) {
                    continue;
                }
                int size = 0;
                label++;
                var queue = new ArrayDeque<int[]>();
                queue.add(new int[]{sx, sy});
                labels[sx][sy] = label;
                while (!queue.isEmpty()) {
                    int[] p = queue.poll();
                    size++;
                    for (int dx = -1; dx <= 1; dx++) {
                        for (int dy = -1; dy <= 1; dy++) {
                            int x = p[0] + dx, y = p[1] + dy;
                            if (x >= 0 && y >= 0 && x < w && y < h && labels[x][y] == 0 && image.getRGB(x, y) >>> 24 > 0) {
                                labels[x][y] = label;
                                queue.add(new int[]{x, y});
                            }
                        }
                    }
                }
                if (size > best) {
                    best = size;
                    bestLabel = label;
                }
            }
        }
        for (int x = 0; x < w; x++) {
            for (int y = 0; y < h; y++) {
                if (labels[x][y] != bestLabel) {
                    image.setRGB(x, y, 0);
                }
            }
        }
    }

    /** Reduces about the grip point, averaging source area so thin outlines survive. */
    static BufferedImage reduce(BufferedImage in, double scale) {
        BufferedImage out = new BufferedImage(in.getWidth(), HEIGHT, BufferedImage.TYPE_INT_ARGB);
        int n = 8;
        for (int x = 0; x < out.getWidth(); x++) {
            for (int y = 0; y < HEIGHT; y++) {
                double a = 0, r = 0, g = 0, b = 0;
                for (int i = 0; i < n; i++) {
                    for (int j = 0; j < n; j++) {
                        int sx = (int) Math.floor(GRIP_X + (x + (i + 0.5) / n - GRIP_X) / scale);
                        int sy = (int) Math.floor(GRIP_Y + (y + (j + 0.5) / n - GRIP_Y) / scale);
                        if (sx >= 0 && sy >= 0 && sx < in.getWidth() && sy < HEIGHT) {
                            int c = in.getRGB(sx, sy);
                            double alpha = (c >>> 24) / 255.0;
                            a += alpha;
                            r += alpha * (c >> 16 & 255);
                            g += alpha * (c >> 8 & 255);
                            b += alpha * (c & 255);
                        }
                    }
                }
                if (a > 0.5) {
                    int alpha = (int) Math.round(255 * a / (n * n));
                    out.setRGB(x, y, alpha << 24 | (int) (r / a) << 16 | (int) (g / a) << 8 | (int) (b / a));
                }
            }
        }
        return out;
    }

    static int lastColumn(BufferedImage image) {
        for (int x = image.getWidth() - 1; x >= 0; x--) {
            for (int y = 0; y < HEIGHT; y++) {
                if (image.getRGB(x, y) >>> 24 > 127) {
                    return x;
                }
            }
        }
        return 0;
    }
}
