package com.ashendawn.combat;

/** Fixed data for one weapon. Starting values, to be tuned in play. Speed and range are in pixels. */
public record WeaponDefinition(
        WeaponType type,
        int damagePerPellet,
        int pellets,
        double fireInterval,
        int magazineSize,
        int maxReserve,
        double reloadSeconds,
        double projectileSpeed,
        double range,
        boolean automatic) {

    public static WeaponDefinition of(WeaponType type) {
        return switch (type) {
            case PISTOL -> new WeaponDefinition(type, 25, 1, 0.30, 12, 60, 1.0, 1400, 900, false);
            case SMG -> new WeaponDefinition(type, 14, 1, 0.09, 30, 150, 1.4, 1400, 800, true);
            case SHOTGUN -> new WeaponDefinition(type, 12, 6, 0.80, 6, 30, 1.8, 1200, 450, false);
            case RIFLE -> new WeaponDefinition(type, 30, 1, 0.15, 30, 90, 1.6, 1600, 1100, true);
        };
    }
}
