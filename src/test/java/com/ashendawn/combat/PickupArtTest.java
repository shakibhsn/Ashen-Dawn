package com.ashendawn.combat;

import com.ashendawn.assets.AssetManager;
import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PickupArtTest {
    @ParameterizedTest
    @EnumSource(value = WeaponType.class, names = {"SMG", "SHOTGUN", "RIFLE"})
    void theSuppliedImageLoadsWithATransparentBackground(WeaponType type) {
        Image full = AssetManager.getImage(WeaponPickup.imagePath(type));
        assertEquals(560, full.getWidth());
        assertEquals(260, full.getHeight());
        PixelReader pixels = full.getPixelReader();
        for (int[] corner : new int[][]{{0, 0}, {559, 0}, {0, 259}, {559, 259}}) {
            assertEquals(0, pixels.getArgb(corner[0], corner[1]) >>> 24);
        }
    }

    @ParameterizedTest
    @EnumSource(value = WeaponType.class, names = {"SMG", "SHOTGUN", "RIFLE"})
    void itIsShrunkInProportionAndStandsCentredOnTheGround(WeaponType type) {
        PickupArt art = PickupArt.of(type);
        Image image = art.image();
        assertEquals(560.0 / 260, image.getWidth() / image.getHeight(), 0.05);
        PixelReader pixels = image.getPixelReader();
        int left = 1000;
        int right = -1;
        int bottom = -1;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                if (pixels.getArgb(x, y) >>> 24 > 40) {
                    left = Math.min(left, x);
                    right = Math.max(right, x);
                    bottom = y;
                }
            }
        }
        double length = right - left + 1;
        assertTrue(length >= 40 && length <= 72, "length in the level: " + length);
        assertEquals(0, art.offsetX() + (left + right + 1) / 2.0, 1.5, "centred on the pickup's x");
        assertEquals(1, art.offsetY() + bottom + 1, 1.5, "shadow on the ground line");
    }
}
