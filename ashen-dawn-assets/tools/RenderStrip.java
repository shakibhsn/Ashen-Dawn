import javax.imageio.ImageIO; import java.awt.image.BufferedImage; import java.awt.Graphics2D; import java.io.File;

/** Three screens of Level 1 side by side, using the layer versions awaiting approval. */
public class RenderStrip {
    public static void main(String[] args) throws Exception {
        BufferedImage out = new BufferedImage(3840, 720, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        String[] ground = {"ground_road_layer_v2", "ground_road_var_cracked", "ground_road_var_overgrown"};
        for (int i = 0; i < 3; i++) {
            String[] layers = {"background/bg_sky_dawn", "background/bg_skyline_far", "midground/midground_city_v2",
                               "ground/" + ground[i], "foreground/foreground_debris"};
            for (String n : layers) g.drawImage(ImageIO.read(new File(args[0] + "/" + n + ".png")), i * 1280, 0, null);
        }
        ImageIO.write(out, "png", new File(args[0] + "/preview/level01_strip_3840x720.png"));
    }
}
