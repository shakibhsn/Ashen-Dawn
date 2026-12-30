package com.ashendawn.player;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class PlayerConfigurationTest {
    private final PlayerConfiguration male = PlayerConfiguration.forCharacter(PlayerCharacter.MALE);
    private final PlayerConfiguration female = PlayerConfiguration.forCharacter(PlayerCharacter.FEMALE);

    @Test
    void bothSurvivorsShareGameplayValues() {
        assertEquals(female.getMaxMoveSpeed(), male.getMaxMoveSpeed());
        assertEquals(female.getGroundAcceleration(), male.getGroundAcceleration());
        assertEquals(female.getGroundDeceleration(), male.getGroundDeceleration());
        assertEquals(female.getAirAcceleration(), male.getAirAcceleration());
        assertEquals(female.getJumpVelocity(), male.getJumpVelocity());
        assertEquals(female.getGravity(), male.getGravity());
        assertEquals(female.getSpriteScale(), male.getSpriteScale());
    }

    @Test
    void eachSurvivorUsesItsOwnArtwork() {
        assertNotEquals(female.getAtlasBasePath(), male.getAtlasBasePath());
    }
}
