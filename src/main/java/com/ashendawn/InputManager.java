package com.ashendawn;

import javafx.scene.Scene;
import javafx.scene.input.KeyCode;

import java.util.EnumSet;
import java.util.Set;

/** Tracks held keys and the most recent press or release for future game systems. */
public final class InputManager {
    private final Set<KeyCode> pressedKeys = EnumSet.noneOf(KeyCode.class);
    private final Set<KeyCode> justPressedKeys = EnumSet.noneOf(KeyCode.class);
    private String lastEvent = "Press a key to test input";

    public void attach(Scene scene) {
        scene.setOnKeyPressed(event -> {
            if (pressedKeys.add(event.getCode())) {
                justPressedKeys.add(event.getCode());
            }
            lastEvent = "Pressed: " + event.getCode().getName();
        });
        scene.setOnKeyReleased(event -> {
            pressedKeys.remove(event.getCode());
            lastEvent = "Released: " + event.getCode().getName();
        });
    }

    public boolean isDown(KeyCode key) { return pressedKeys.contains(key); }

    public boolean consumeJustPressed(KeyCode key) {
        return justPressedKeys.remove(key);
    }

    public String getLastEvent() { return lastEvent; }
}
