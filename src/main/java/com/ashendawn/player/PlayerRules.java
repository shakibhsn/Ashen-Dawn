package com.ashendawn.player;

/** Gameplay values shared by every survivor. Artwork differs between characters; these do not. */
public record PlayerRules(
        int maxHealth,
        double hurtSeconds,
        double invulnerabilitySeconds,
        double knockbackSpeed,
        double deathHoldSeconds,
        double deathClearance,
        double standingWidth,
        double standingHeight,
        double crouchHeight,
        boolean crouchEnabled,
        String crouchAtlas) {

    /**
     * Crouching stays off until approved <em>unarmed</em> crouch art exists for both survivors.
     * The armed female crouch atlas is deliberately not referenced.
     */
    public static final PlayerRules SURVIVOR = new PlayerRules(
            100,     // max health
            0.3,     // no control after a hit
            1.0,     // invulnerable after a hit
            250.0,   // knockback speed, about 12px on the ground
            1.0,     // last death frame held before Game Over
            48.0,    // extra distance from the level ends so a fallen body stays visible
            60.0, 132.0, 104.0,
            false,
            "player_crouch_unarmed_atlas.json");
}
