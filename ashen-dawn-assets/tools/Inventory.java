import javax.imageio.ImageIO; import java.awt.image.BufferedImage; import java.io.File; import java.nio.file.*; import java.security.MessageDigest; import java.util.*;

/** Writes documentation/ASSET_INVENTORY.md and checks the copied files against the approved originals. */
public class Inventory {
    public static void main(String[] args) throws Exception {
        Path level = Path.of(args[0]), originals = Path.of(args[1]), project = Path.of("").toAbsolutePath().getParent();
        Map<String, String> approved = new HashMap<>();
        try (var s = Files.walk(originals)) { for (Path p : s.filter(p -> p.toString().endsWith(".png")).toList()) approved.put(p.getFileName().toString(), hash(p)); }
        StringBuilder md = new StringBuilder("# Level 1 - Abandoned City: asset inventory\n\nPaths are relative to the project root `" + project + "`. Originals stay in `src/main/resources/assets/backgrounds/abandoned-city/`.\n\n"
            + "- **original**: byte-identical copy of an approved asset\n- **candidate**: new derived file, awaiting approval\n- **preview**: review image, not a game asset\n\n| File | Size | Alpha range | Status |\n|---|---|---|---|\n");
        int same = 0, fresh = 0;
        try (var s = Files.walk(level)) {
            for (Path p : s.filter(p -> p.toString().endsWith(".png")).sorted().toList()) {
                BufferedImage im = ImageIO.read(p.toFile()); int lo = 255, hi = 0;
                for (int c : im.getRGB(0, 0, im.getWidth(), im.getHeight(), null, 0, im.getWidth())) { lo = Math.min(lo, c >>> 24); hi = Math.max(hi, c >>> 24); }
                String name = p.getFileName().toString(), status;
                if (p.toString().contains("preview")) status = "preview";
                else if (approved.containsKey(name)) { if (!approved.get(name).equals(hash(p))) throw new IllegalStateException("changed original: " + p); status = "original"; same++; }
                else { status = "candidate"; fresh++; }
                md.append("| `").append(project.relativize(p.toAbsolutePath()).toString().replace('\\', '/')).append("` | ").append(im.getWidth()).append("x").append(im.getHeight()).append(" | ").append(lo).append("-").append(hi).append(" | ").append(status).append(" |\n");
            }
        }
        Files.writeString(level.resolve("documentation/ASSET_INVENTORY.md"), md);
        System.out.println("approved=" + approved.size() + " identicalCopies=" + same + " candidates=" + fresh);
    }
    static String hash(Path p) throws Exception { return Base64.getEncoder().encodeToString(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(p))); }
}
