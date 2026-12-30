package com.ashendawn.player;

import com.ashendawn.InputManager;
import com.ashendawn.input.InputHandler;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;

/**
 * Coordinates player configuration, movement physics, and animation state.
 */
public class Player {

    private PlayerConfiguration configuration;
    private final PlayerMovement movement;
    private final PlayerAnimationController animationController;

    public Player(PlayerCharacter initialCharacter, double startX, double startY) {
        this.configuration = PlayerConfiguration.forCharacter(initialCharacter);
        this.movement = new PlayerMovement(startX, startY);
        this.animationController = new PlayerAnimationController(this.configuration);
    }

    public void update(double deltaSeconds, InputHandler input, double groundY, double minX, double maxX) {
        if (input.consumeSelectFemale()) {
            selectCharacter(PlayerCharacter.FEMALE);
        } else if (input.consumeSelectMale()) {
            selectCharacter(PlayerCharacter.MALE);
        } else if (input.consumeToggleCharacter()) {
            toggleCharacter();
        }

        int moveDir = 0;
        if (input.isMoveLeft()) {
            moveDir -= 1;
        }
        if (input.isMoveRight()) {
            moveDir += 1;
        }

        movement.update(deltaSeconds, moveDir, input.isJump(), configuration, groundY, minX, maxX);
        animationController.update(deltaSeconds, movement, configuration);
    }

    public void update(double deltaSeconds, InputManager input, double groundY, double minX, double maxX) {
        if (input.consumeJustPressed(KeyCode.DIGIT1) || input.consumeJustPressed(KeyCode.NUMPAD1)) {
            selectCharacter(PlayerCharacter.FEMALE);
        } else if (input.consumeJustPressed(KeyCode.DIGIT2) || input.consumeJustPressed(KeyCode.NUMPAD2)) {
            selectCharacter(PlayerCharacter.MALE);
        } else if (input.consumeJustPressed(KeyCode.C)) {
            toggleCharacter();
        }

        int moveDir = 0;
        if (input.isDown(KeyCode.A) || input.isDown(KeyCode.LEFT)) {
            moveDir -= 1;
        }
        if (input.isDown(KeyCode.D) || input.isDown(KeyCode.RIGHT)) {
            moveDir += 1;
        }

        boolean jumpPressed = input.isDown(KeyCode.SPACE);
        movement.update(deltaSeconds, moveDir, jumpPressed, configuration, groundY, minX, maxX);
        animationController.update(deltaSeconds, movement, configuration);
    }

    public void selectCharacter(PlayerCharacter character) {
        if (configuration.getCharacter() == character) {
            return;
        }
        configuration = PlayerConfiguration.forCharacter(character);
        animationController.loadForConfiguration(configuration);
    }

    public void toggleCharacter() {
        PlayerCharacter next = configuration.getCharacter() == PlayerCharacter.FEMALE
                ? PlayerCharacter.MALE
                : PlayerCharacter.FEMALE;
        selectCharacter(next);
    }

    public void render(GraphicsContext gc) {
        animationController.render(gc, movement, configuration);
    }

    public PlayerConfiguration getConfiguration() {
        return configuration;
    }

    public PlayerState getCurrentState() {
        return animationController.getCurrentState();
    }

    public int getCurrentFrameIndex() {
        return animationController.getCurrentFrameIndex();
    }

    public int getCurrentFrameCount() {
        return animationController.getCurrentFrameCount();
    }

    public void updateStationaryRunDiagnostic(double deltaSeconds, InputManager input) {
        if (input.consumeJustPressed(KeyCode.DIGIT1) || input.consumeJustPressed(KeyCode.NUMPAD1)) {
            selectCharacter(PlayerCharacter.FEMALE);
        } else if (input.consumeJustPressed(KeyCode.DIGIT2) || input.consumeJustPressed(KeyCode.NUMPAD2)) {
            selectCharacter(PlayerCharacter.MALE);
        } else if (input.consumeJustPressed(KeyCode.C)) {
            toggleCharacter();
        }
        animationController.updateStateDirect(PlayerState.RUN, deltaSeconds);
    }

    public boolean isFacingRight() {
        return movement.isFacingRight();
    }

    public double getX() {
        return movement.getX();
    }

    public double getY() {
        return movement.getY();
    }
}
