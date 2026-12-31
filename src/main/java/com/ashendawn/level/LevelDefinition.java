package com.ashendawn.level;

import com.ashendawn.combat.WeaponPickup;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Everything a level is made of. File names are relative to {@code assetRoot}. */
public record LevelDefinition(
        String name,
        String assetRoot,
        double width,
        List<Layer> backLayers,
        List<String> groundSegments,
        List<Layer> frontLayers,
        List<Prop> props,
        Effects effects,
        List<WeaponPickup> weaponPickups) {

    public LevelDefinition {
        for (WeaponPickup pickup : weaponPickups) {
            if (pickup.x() < 0 || pickup.x() > width) {
                throw new IllegalArgumentException("Pickup outside the level: " + pickup);
            }
        }
    }

    /** A repeating full-screen layer. A factor of 1.0 moves with the ground. */
    public record Layer(String file, int width, int height, double factor) { }

    /** A still object standing in the level behind the player. */
    public record Prop(String file, int width, int height, double x, double scale,
                       int contentBottom, double baseline) { }

    public record Effects(String fire, double fireX, String smoke, double smokeX, String fog, String ash) { }

    public static final int SCREEN_WIDTH = 1280;
    public static final int SCREEN_HEIGHT = 720;

    /** Every image the level needs, as resource path to {width, height}. */
    public Map<String, int[]> requiredAssets() {
        Map<String, int[]> required = new LinkedHashMap<>();
        backLayers.forEach(l -> required.put(assetRoot + l.file(), new int[]{l.width(), l.height()}));
        groundSegments.forEach(f -> required.put(assetRoot + f, new int[]{SCREEN_WIDTH, SCREEN_HEIGHT}));
        frontLayers.forEach(l -> required.put(assetRoot + l.file(), new int[]{l.width(), l.height()}));
        props.forEach(p -> required.put(assetRoot + p.file(), new int[]{p.width(), p.height()}));
        required.put(assetRoot + effects.fire(), new int[]{1440, 220});
        required.put(assetRoot + effects.smoke(), new int[]{280, 360});
        required.put(assetRoot + effects.fog(), new int[]{1280, 260});
        required.put(assetRoot + effects.ash(), new int[]{512, 512});
        return required;
    }
}
