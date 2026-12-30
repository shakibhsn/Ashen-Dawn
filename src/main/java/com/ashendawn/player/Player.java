package com.ashendawn.player;

import com.ashendawn.InputManager;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;

/**
 * Coordinates player configuration, movement physics, and animation state.
 */
public class Player {

    private final PlayerConfiguration configuration;
    private final PlayerMovement movement;
    private final PlayerAnimationController animationController;

    public Player(PlayerCharacter character, double startX, double startY) {
        this.configuration = PlayerConfiguration.forCharacter(character);
        this.movement = new PlayerMovement(startX, startY);
        this.animationController = new PlayerAnimationController(this.configuration);
    }

    public void update(double deltaSeconds, InputManager input, double groundY, double minX, double maxX) {
        int moveDir = 0;
        if (input.isDown(KeyCode.A) || input.isDown(KeyCode.LEFT)) {
            moveDir -= 1;
        }
        if (input.isDown(KeyCode.D) || input.isDown(KeyCode.RIGHT)) {
            moveDir += 1;
        }

        // A jump needs a fresh press, so holding Space does not jump again on landing.
        boolean jumpPressed = input.consumeJustPressed(KeyCode.SPACE);
        movement.update(deltaSeconds, moveDir, jumpPressed, configuration, groundY, minX, maxX);
        animationController.update(deltaSeconds, movement, configuration);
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

    public void updateStationaryRunDiagnostic(double deltaSeconds) {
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
