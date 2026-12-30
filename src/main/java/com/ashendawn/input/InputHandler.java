package com.ashendawn.input;

import javafx.scene.Scene;
import javafx.scene.input.KeyCode;

/**
 * Tracks keyboard input state without allocating objects per frame.
 */
public class InputHandler {

    private boolean moveLeft;
    private boolean moveRight;
    private boolean jump;
    private boolean selectFemaleRequested;
    private boolean selectMaleRequested;
    private boolean toggleCharacterRequested;

    public void attach(Scene scene) {
        scene.setOnKeyPressed(event -> onKeyPressed(event.getCode()));
        scene.setOnKeyReleased(event -> onKeyReleased(event.getCode()));
    }

    private void onKeyPressed(KeyCode code) {
        switch (code) {
            case A, LEFT -> moveLeft = true;
            case D, RIGHT -> moveRight = true;
            case SPACE -> jump = true;
            case DIGIT1, NUMPAD1 -> selectFemaleRequested = true;
            case DIGIT2, NUMPAD2 -> selectMaleRequested = true;
            case C -> toggleCharacterRequested = true;
            default -> {
            }
        }
    }

    private void onKeyReleased(KeyCode code) {
        switch (code) {
            case A, LEFT -> moveLeft = false;
            case D, RIGHT -> moveRight = false;
            case SPACE -> jump = false;
            default -> {
            }
        }
    }

    public boolean isMoveLeft() {
        return moveLeft;
    }

    public boolean isMoveRight() {
        return moveRight;
    }

    public boolean isJump() {
        return jump;
    }

    public boolean consumeSelectFemale() {
        boolean requested = selectFemaleRequested;
        selectFemaleRequested = false;
        return requested;
    }

    public boolean consumeSelectMale() {
        boolean requested = selectMaleRequested;
        selectMaleRequested = false;
        return requested;
    }

    public boolean consumeToggleCharacter() {
        boolean requested = toggleCharacterRequested;
        toggleCharacterRequested = false;
        return requested;
    }
}
