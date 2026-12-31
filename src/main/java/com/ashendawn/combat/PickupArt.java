package com.ashendawn.combat;

import com.ashendawn.assets.AssetManager;
import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;

import java.util.EnumMap;
import java.util.Map;

/**
 * A pickup image shrunk to game size, and where to draw it. The files are far larger than they appear in
 * the level, so all share one scale, which keeps their sizes relative to each other. The drawn part (gun and
 * shadow) is what gets centred and grounded, not the empty canvas around it.
 *
 * @param offsetX from the pickup's x to the left of the image
 * @param offsetY from the ground line to the top of the image
 */
public record PickupArt(Image image, double offsetX, double offsetY) {
    static final double SCALE = 0.13;
    /** The bottom of the shadow sits this far below the line the survivor's feet stand on. */
    private static final double SINK = 1;

    private static final Map<WeaponType, PickupArt> CACHE = new EnumMap<>(WeaponType.class);

    public static PickupArt of(WeaponType type) {
        return CACHE.computeIfAbsent(type, PickupArt::load);
    }

    private static PickupArt load(WeaponType type) {
        String path = WeaponPickup.imagePath(type);
        Image full = AssetManager.getImage(path);
        PixelReader pixels = full.getPixelReader();
        int left = (int) full.getWidth();
        int right = -1;
        int bottom = -1;
        for (int y = 0; y < full.getHeight(); y++) {
            for (int x = 0; x < full.getWidth(); x++) {
                if (pixels.getArgb(x, y) >>> 24 > 40) {
                    left = Math.min(left, x);
                    right = Math.max(right, x);
                    bottom = y;
                }
            }
        }
        if (right < 0) {
            throw new IllegalStateException("Pickup image is blank: " + path);
        }
        Image small = AssetManager.getImage(path, Math.round(full.getWidth() * SCALE));
        double scale = small.getWidth() / full.getWidth();
        return new PickupArt(small, -(left + right + 1) / 2.0 * scale, SINK - (bottom + 1) * scale);
    }
}
