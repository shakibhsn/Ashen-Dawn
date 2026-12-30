package com.ashendawn.player;

/**
 * Holds character-specific asset paths and movement/physics tuning constants.
 */
public final class PlayerConfiguration {

    private final PlayerCharacter character;
    private final String displayName;
    private final String atlasBasePath;
    private final double maxMoveSpeed;
    private final double groundAcceleration;
    private final double groundDeceleration;
    private final double airAcceleration;
    private final double jumpVelocity;
    private final double gravity;
    private final double spriteScale;
    private PlayerRules rules = PlayerRules.SURVIVOR;

    public PlayerConfiguration(
            PlayerCharacter character,
            String displayName,
            String atlasBasePath,
            double maxMoveSpeed,
            double groundAcceleration,
            double groundDeceleration,
            double airAcceleration,
            double jumpVelocity,
            double gravity,
            double spriteScale
    ) {
        this.character = character;
        this.displayName = displayName;
        this.atlasBasePath = atlasBasePath;
        this.maxMoveSpeed = maxMoveSpeed;
        this.groundAcceleration = groundAcceleration;
        this.groundDeceleration = groundDeceleration;
        this.airAcceleration = airAcceleration;
        this.jumpVelocity = jumpVelocity;
        this.gravity = gravity;
        this.spriteScale = spriteScale;
    }

    public static PlayerConfiguration forCharacter(PlayerCharacter character) {
        return switch (character) {
            case FEMALE -> survivor(character, "Female Survivor",
                    "/assets/player/DeadZone_Female_Production_Assets/JSON/");
            case MALE -> survivor(character, "Male Survivor",
                    "/assets/player/DeadZone_Player_Production_Assets/JSON/");
        };
    }

    /** Both survivors share every gameplay value; only their name and artwork differ. */
    private static PlayerConfiguration survivor(PlayerCharacter character, String displayName, String atlasBasePath) {
        return new PlayerConfiguration(character, displayName, atlasBasePath,
                290.0,    // max move speed
                2100.0,   // ground acceleration
                2500.0,   // ground deceleration
                1400.0,   // air acceleration
                -520.0,   // jump velocity
                1350.0,   // gravity
                1.0);     // sprite scale
    }

    public PlayerRules rules() {
        return rules;
    }

    /** A copy with different rules, used by tests to exercise features that are switched off. */
    PlayerConfiguration withRules(PlayerRules other) {
        PlayerConfiguration copy = new PlayerConfiguration(character, displayName, atlasBasePath, maxMoveSpeed,
                groundAcceleration, groundDeceleration, airAcceleration, jumpVelocity, gravity, spriteScale);
        copy.rules = other;
        return copy;
    }

    public PlayerCharacter getCharacter() {
        return character;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getAtlasBasePath() {
        return atlasBasePath;
    }

    public double getMaxMoveSpeed() {
        return maxMoveSpeed;
    }

    public double getGroundAcceleration() {
        return groundAcceleration;
    }

    public double getGroundDeceleration() {
        return groundDeceleration;
    }

    public double getAirAcceleration() {
        return airAcceleration;
    }

    public double getJumpVelocity() {
        return jumpVelocity;
    }

    public double getGravity() {
        return gravity;
    }

    public double getSpriteScale() {
        return spriteScale;
    }
}
