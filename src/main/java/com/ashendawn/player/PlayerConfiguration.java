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
            case FEMALE -> new PlayerConfiguration(
                    PlayerCharacter.FEMALE,
                    "Female Survivor",
                    "/assets/player/DeadZone_Female_Production_Assets/JSON/",
                    290.0,
                    2100.0,
                    2500.0,
                    1400.0,
                    -520.0,
                    1350.0,
                    1.0
            );
            case MALE -> new PlayerConfiguration(
                    PlayerCharacter.MALE,
                    "Male Survivor",
                    "/assets/player/DeadZone_Player_Production_Assets/JSON/",
                    290.0,
                    2100.0,
                    2500.0,
                    1400.0,
                    -520.0,
                    1350.0,
                    1.0
            );
        };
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
