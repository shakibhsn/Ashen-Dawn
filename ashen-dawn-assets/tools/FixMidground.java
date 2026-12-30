import javax.imageio.ImageIO; import java.awt.image.BufferedImage; import java.io.File;

/** Writes midground_city_v2.png: the left-edge brick wall, mirrored over the right end, so the wrap join is continuous. */
public class FixMidground {
    public static void main(String[] args) throws Exception {
        String dir = args[0] + "/midground/";
        BufferedImage src = ImageIO.read(new File(dir + "midground_city.png"));
        BufferedImage out = new BufferedImage(1280, 720, BufferedImage.TYPE_INT_ARGB);
        out.setRGB(0, 0, 1280, 720, src.getRGB(0, 0, 1280, 720, null, 0, 1280), 0, 1280);
        int width = 128, top = 441, feather = 8;   // wall coping starts at y=441; pole cross-arms above stay untouched
        for (int i = 0; i < width; i++) {
            int x = 1279 - i;
            double w = Math.min(1.0, (width - i) / (double) feather);
            for (int y = 360; y < 720; y++) {
                int mirrored = y >= top ? src.getRGB(i, y) : 0;
                // only the sidewalk is cross-faded at the inner end; upright shapes keep hard edges
                out.setRGB(x, y, y >= 522 ? mix(src.getRGB(x, y), mirrored, w) : mirrored);
            }
        }
        ImageIO.write(out, "png", new File(dir + "midground_city_v2.png"));
    }
    static int mix(int a, int b, double t) {
        int r = 0;
        for (int k = 0; k < 32; k += 8) r |= (int) Math.round(((a >>> k) & 255) * (1 - t) + ((b >>> k) & 255) * t) << k;
        return r;
    }
}
