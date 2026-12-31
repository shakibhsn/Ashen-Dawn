package com.ashendawn;

import javafx.scene.Scene;
import javafx.scene.input.KeyCode;

import java.util.EnumSet;
import java.util.Set;

/** Tracks held keys and keys pressed since the last frame. */
public final class InputManager {
    private final Set<KeyCode> pressedKeys = EnumSet.noneOf(KeyCode.class);
    private final Set<KeyCode> justPressedKeys = EnumSet.noneOf(KeyCode.class);
    private boolean mouseDown;
    private boolean mouseJustPressed;

    public void attach(Scene scene) {
        scene.setOnKeyPressed(event -> press(event.getCode()));
        scene.setOnKeyReleased(event -> release(event.getCode()));
    }

    /** Records a key going down. Operating system key repeat does not count as a new press. */
    public void press(KeyCode key) {
        if (pressedKeys.add(key)) {
            justPressedKeys.add(key);
        }
    }

    public void release(KeyCode key) {
        pressedKeys.remove(key);
    }

    /** Records the primary mouse button going down. */
    public void pressMouse() {
        mouseJustPressed |= !mouseDown;
        mouseDown = true;
    }

    public void releaseMouse() {
        mouseDown = false;
    }

    /** Forgets the mouse entirely, so a click made on a menu does not carry into play. */
    public void clearMouse() {
        mouseDown = false;
        mouseJustPressed = false;
    }

    public boolean isMouseDown() {
        return mouseDown;
    }

    public boolean consumeMouseJustPressed() {
        boolean pressed = mouseJustPressed;
        mouseJustPressed = false;
        return pressed;
    }

    /** Forgets every key. Used when the window loses focus, because the release events never arrive. */
    public void releaseAll() {
        pressedKeys.clear();
        justPressedKeys.clear();
        clearMouse();
    }

    /** Call once at the end of each update so an unused press cannot act in a later frame. */
    public void endFrame() {
        justPressedKeys.clear();
        mouseJustPressed = false;
    }

    public boolean isDown(KeyCode key) {
        return pressedKeys.contains(key);
    }

    public boolean consumeJustPressed(KeyCode key) {
        return justPressedKeys.remove(key);
    }
}
