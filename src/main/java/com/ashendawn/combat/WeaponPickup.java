package com.ashendawn.combat;

import com.ashendawn.player.Hitbox;

import java.util.Locale;

/**
 * A weapon lying in a level at {@code x} (its centre). Levels list where these go. Touching one unlocks
 * the weapon, or gives ammunition if it is already owned; see {@link WeaponInventory#give}.
 */
public record WeaponPickup(WeaponType type, double x) {
    public static final double WIDTH = 48;
    public static final double HEIGHT = 32;

    /**
     * Where the artwork for this kind of pickup belongs. Until the file exists the pickup is left out of
     * a normal game, so nothing invisible can be collected. It is drawn centred on x, standing on the ground.
     */
    public static String imagePath(WeaponType type) {
        return "/assets/weapons/pickup_" + type.name().toLowerCase(Locale.ROOT) + ".png";
    }

    /** The box the survivor has to touch, resting on the ground. */
    public Hitbox bounds(double groundY) {
        return new Hitbox(x - WIDTH / 2, groundY - HEIGHT, WIDTH, HEIGHT);
    }
}
