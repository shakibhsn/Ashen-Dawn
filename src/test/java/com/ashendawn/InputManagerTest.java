package com.ashendawn;

import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InputManagerTest {
    private final InputManager input = new InputManager();

    @Test
    void keyRepeatIsNotANewPress() {
        input.press(KeyCode.SPACE);
        assertTrue(input.consumeJustPressed(KeyCode.SPACE));
        input.press(KeyCode.SPACE);
        assertFalse(input.consumeJustPressed(KeyCode.SPACE));
        assertTrue(input.isDown(KeyCode.SPACE));
    }

    @Test
    void unusedPressExpiresAtEndOfFrame() {
        input.press(KeyCode.SPACE);
        input.endFrame();
        assertFalse(input.consumeJustPressed(KeyCode.SPACE));
    }

    @Test
    void losingFocusReleasesEveryKey() {
        input.press(KeyCode.D);
        input.press(KeyCode.SPACE);
        input.releaseAll();
        assertFalse(input.isDown(KeyCode.D));
        assertFalse(input.isDown(KeyCode.SPACE));
        assertFalse(input.consumeJustPressed(KeyCode.SPACE));
    }
}
