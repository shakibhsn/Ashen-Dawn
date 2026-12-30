package com.ashendawn.player;

/** Hit points and the invulnerability window after a hit. */
public final class PlayerHealth {
    private static final double EPSILON = 1e-9;

    private final int max;
    private final double invulnerabilitySeconds;
    private int current;
    private double invulnerableRemaining;

    public PlayerHealth(int max, double invulnerabilitySeconds) {
        this.max = max;
        this.invulnerabilitySeconds = invulnerabilitySeconds;
        this.current = max;
    }

    /** Returns true only if the damage was applied. */
    public boolean damage(int amount) {
        if (amount <= 0 || isDead() || isInvulnerable()) {
            return false;
        }
        current = Math.max(0, current - amount);
        invulnerableRemaining = isDead() ? 0 : invulnerabilitySeconds;
        return true;
    }

    public void update(double deltaSeconds) {
        invulnerableRemaining -= deltaSeconds;
        if (invulnerableRemaining < EPSILON) {
            invulnerableRemaining = 0;
        }
    }

    public int current() {
        return current;
    }

    public int max() {
        return max;
    }

    public boolean isDead() {
        return current == 0;
    }

    public boolean isInvulnerable() {
        return invulnerableRemaining > 0;
    }

    public double invulnerableRemaining() {
        return invulnerableRemaining;
    }
}
