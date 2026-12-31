package com.ashendawn.level;

import com.ashendawn.combat.WeaponPickup;
import com.ashendawn.combat.WeaponType;
import com.ashendawn.level.LevelDefinition.Effects;
import com.ashendawn.level.LevelDefinition.Layer;
import com.ashendawn.level.LevelDefinition.Prop;

import java.util.List;

/** Level 1, the Abandoned City. Temporary artwork is listed in TEMPORARY_ASSETS.md beside the images. */
public final class Level01 {
    private Level01() { }

    public static final LevelDefinition DEFINITION = new LevelDefinition(
            "Abandoned City",
            "/assets/levels/level-01/",
            5120,
            List.of(new Layer("background/bg_sky_dawn.png", 1280, 720, 0.05),
                    new Layer("background/bg_skyline_far.png", 1280, 720, 0.25),
                    new Layer("midground/midground_city_v2.png", 1280, 720, 1.0)),
            // one road version per screen; their edges match, so they join without a seam
            List.of("ground/ground_road_layer_v2.png",
                    "ground/ground_road_var_cracked.png",
                    "ground/ground_road_var_overgrown.png",
                    "ground/ground_road_var_stones.png"),
            List.of(new Layer("foreground/foreground_debris.png", 1280, 720, 1.25)),
            List.of(prop("abandoned_car", 536, 183, 420, 0.60, 175, 562),
                    prop("traffic_cone_v2", 100, 130, 820, 0.45, 120, 566),
                    prop("metal_barrels_v2", 240, 210, 1060, 0.50, 196, 558),
                    prop("road_barricade", 276, 162, 1400, 0.55, 154, 564),
                    prop("wooden_crates_v2", 260, 220, 1860, 0.50, 204, 558),
                    prop("damaged_car", 536, 176, 2200, 0.60, 168, 562),
                    prop("fire_hydrant_v2", 110, 150, 2700, 0.50, 138, 556),
                    prop("garbage_pile", 276, 201, 3050, 0.45, 193, 558),
                    prop("broken_concrete_wall_v2", 280, 190, 3500, 0.60, 174, 558),
                    prop("trash_bin_v2", 180, 120, 3950, 0.50, 108, 560),
                    prop("road_debris_v2", 240, 110, 4400, 0.55, 99, 566),
                    prop("road_barricade", 276, 162, 4860, 0.55, 154, 564)),
            new Effects("effects/fx_small_fire_anim_strip.png", 1120,
                    "effects/fx_smoke.png", 2300,
                    "effects/fx_ground_fog.png",
                    "effects/fx_floating_ash.png"),
            // Weapon pickups, in the order the survivor reaches them, each on open road between props.
            // A normal game shows one only if its art exists (WeaponPickup.imagePath).
            List.of(new WeaponPickup(WeaponType.SMG, 1700),        // barricade to crates
                    new WeaponPickup(WeaponType.SHOTGUN, 2900),    // hydrant to garbage pile
                    new WeaponPickup(WeaponType.RIFLE, 4220)));    // trash bin to road debris

    private static Prop prop(String name, int width, int height, double x, double scale,
                             int contentBottom, double baseline) {
        return new Prop("objects/obj_" + name + ".png", width, height, x, scale, contentBottom, baseline);
    }
}
