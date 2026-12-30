package com.ashendawn;

import com.ashendawn.player.PlayerCharacter;
import javafx.scene.input.KeyCode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LevelBoundaryTest {
    private final GameSession session = new GameSession();

    private void hold(KeyCode key, double seconds) {
        session.input().press(key);
        for (int i = 0; i < seconds * 60; i++) {
            session.update(1.0 / 60.0);
            double x = session.player().getX();
            double onScreen = x - session.camera().x();
            assertTrue(x >= 48 && x <= 5120 - 48, "left the level at " + x);
            assertTrue(onScreen >= 47 && onScreen <= 1280 - 47, "left the screen at " + onScreen);
        }
        session.input().release(key);
    }

    @ParameterizedTest
    @EnumSource(PlayerCharacter.class)
    void playerAndCameraStopAtBothEnds(PlayerCharacter character) {
        session.selection().select(character);
        session.startGame();
        assertEquals(0, session.camera().x());

        hold(KeyCode.D, 25);
        assertEquals(5120 - 48, session.player().getX());
        assertEquals(5120 - 1280, session.camera().x());

        hold(KeyCode.A, 25);
        assertEquals(48, session.player().getX());
        assertEquals(0, session.camera().x());
    }
}
