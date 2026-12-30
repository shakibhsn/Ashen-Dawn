package com.ashendawn;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GameConfigTest {
    @Test
    void usesRequestedWindowDimensions() {
        assertEquals(1280, GameConfig.WIDTH);
        assertEquals(720, GameConfig.HEIGHT);
    }
}
