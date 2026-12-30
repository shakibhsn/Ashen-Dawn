package com.ashendawn.player;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PlayerAnimationControllerTest {
    private static final double MAX_SPEED = 290.0;

    @Test
    void runCycleMatchesActualSpeedDuringAccelerationAndDeceleration() {
        assertEquals(0.0, PlayerAnimationController.runSpeedMultiplier(0.0, MAX_SPEED));
        assertEquals(12.0 / MAX_SPEED, PlayerAnimationController.runSpeedMultiplier(12.0, MAX_SPEED));
        assertEquals(0.5, PlayerAnimationController.runSpeedMultiplier(145.0, MAX_SPEED));
        assertEquals(1.0, PlayerAnimationController.runSpeedMultiplier(MAX_SPEED, MAX_SPEED));
        assertEquals(0.5, PlayerAnimationController.runSpeedMultiplier(-145.0, MAX_SPEED));
        assertEquals(1.0, PlayerAnimationController.runSpeedMultiplier(400.0, MAX_SPEED));
    }
}
