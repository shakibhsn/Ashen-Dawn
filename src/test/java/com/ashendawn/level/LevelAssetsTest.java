package com.ashendawn.level;

import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LevelAssetsTest {
    private static final LevelDefinition LEVEL = Level01.DEFINITION;

    private static InputStream resource(String path) {
        return LevelAssetsTest.class.getResourceAsStream(path);
    }

    private static BufferedImage read(String file) throws IOException {
        try (InputStream in = resource(LEVEL.assetRoot() + file)) {
            return ImageIO.read(in);
        }
    }

    @Test
    void everyLevelFileIsPresentWithTheExpectedSize() {
        assertEquals(List.of(), LevelAssets.load(LEVEL).problems());
    }

    @Test
    void aMissingFileIsReportedByItsExactName() {
        String gone = "/assets/levels/level-01/objects/obj_garbage_pile.png";
        LevelAssets assets = LevelAssets.load(LEVEL, path -> path.equals(gone) ? null : resource(path));
        assertEquals(List.of("MISSING  " + gone), assets.problems());
    }

    @Test
    void aWrongSizedFileIsReportedAndNotUsed() throws IOException {
        ByteArrayOutputStream small = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(8, 8, BufferedImage.TYPE_INT_ARGB), "png", small);
        String swapped = "/assets/levels/level-01/effects/fx_smoke.png";
        LevelAssets assets = LevelAssets.load(LEVEL,
                path -> path.equals(swapped) ? new ByteArrayInputStream(small.toByteArray()) : resource(path));
        assertEquals(List.of("WRONG SIZE  " + swapped + "  is 8x8, expected 280x360"), assets.problems());
    }

    @Test
    void aDamagedFileIsReported() {
        String broken = "/assets/levels/level-01/effects/fx_smoke.png";
        LevelAssets assets = LevelAssets.load(LEVEL,
                path -> path.equals(broken) ? new ByteArrayInputStream(new byte[]{1, 2, 3}) : resource(path));
        assertEquals(1, assets.problems().size());
        assertTrue(assets.problems().get(0).startsWith("UNREADABLE  " + broken));
    }

    @Test
    void roadSegmentsFillTheLevelExactly() {
        assertEquals(5120, LEVEL.width());
        assertEquals(LEVEL.width(), LEVEL.groundSegments().size() * 1280.0);
    }

    @Test
    void neighbouringRoadSegmentsJoinWithoutGapsOrSteps() throws IOException {
        List<String> segments = LEVEL.groundSegments();
        for (int i = 0; i + 1 < segments.size(); i++) {
            BufferedImage left = read(segments.get(i));
            BufferedImage right = read(segments.get(i + 1));
            double difference = 0;
            for (int y = 545; y < 720; y++) {
                int a = left.getRGB(1279, y);
                int b = right.getRGB(0, y);
                assertEquals(255, a >>> 24, "gap at the right edge of " + segments.get(i) + " row " + y);
                assertEquals(255, b >>> 24, "gap at the left edge of " + segments.get(i + 1) + " row " + y);
                for (int shift = 0; shift < 24; shift += 8) {
                    difference += Math.abs(((a >> shift) & 255) - ((b >> shift) & 255));
                }
            }
            assertTrue(difference / (175 * 3) < 6, "visible step after " + segments.get(i));
        }
    }

    @Test
    void propsStandInsideTheLevel() {
        LEVEL.props().forEach(p -> assertTrue(p.x() >= 0 && p.x() + p.width() * p.scale() <= LEVEL.width(), p.file()));
    }
}
