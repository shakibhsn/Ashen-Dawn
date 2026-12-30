package com.ashendawn.player;

/**
 * Handles player horizontal movement, jumping, gravity, ground collision,
 * and world boundary clamping using delta time.
 */
public class PlayerMovement {

    private static final double STOP_THRESHOLD = 12.0;

    private double x;
    private double y;
    private double velocityX;
    private double velocityY;
    private boolean facingRight = true;
    private boolean onGround = true;

    public PlayerMovement(double startX, double startY) {
        this.x = startX;
        this.y = startY;
    }

    public void update(
            double deltaSeconds,
            int moveDir,
            boolean jumpPressed,
            PlayerConfiguration config,
            double groundY,
            double minX,
            double maxX
    ) {
        double targetVelocityX = moveDir * config.getMaxMoveSpeed();
        double accel = onGround
                ? (moveDir != 0 ? config.getGroundAcceleration() : config.getGroundDeceleration())
                : config.getAirAcceleration();

        velocityX = moveToward(velocityX, targetVelocityX, accel * deltaSeconds);
        if (moveDir == 0 && Math.abs(velocityX) < STOP_THRESHOLD) {
            velocityX = 0.0;
        }

        if (moveDir < 0) {
            facingRight = false;
        } else if (moveDir > 0) {
            facingRight = true;
        }

        if (jumpPressed && onGround) {
            velocityY = config.getJumpVelocity();
            onGround = false;
        }

        velocityY += config.getGravity() * deltaSeconds;
        x += velocityX * deltaSeconds;
        y += velocityY * deltaSeconds;

        if (x < minX) {
            x = minX;
            velocityX = 0.0;
        } else if (x > maxX) {
            x = maxX;
            velocityX = 0.0;
        }

        if (y >= groundY) {
            y = groundY;
            velocityY = 0.0;
            onGround = true;
        }
    }

    /** Halts horizontal travel at once, for crouching. */
    void stop() {
        velocityX = 0.0;
    }

    /** Sets a burst of horizontal speed that normal deceleration then removes. */
    void knockBack(double speed) {
        velocityX = speed;
    }

    void keepWithin(double minX, double maxX) {
        x = Math.max(minX, Math.min(x, maxX));
    }

    private static double moveToward(double current, double target, double maxDelta) {
        if (Math.abs(target - current) <= maxDelta) {
            return target;
        }
        return current + Math.signum(target - current) * maxDelta;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getVelocityX() {
        return velocityX;
    }

    public boolean isFacingRight() {
        return facingRight;
    }

    public boolean isOnGround() {
        return onGround;
    }

    public boolean isMoving() {
        return Math.abs(velocityX) > STOP_THRESHOLD;
    }
}
