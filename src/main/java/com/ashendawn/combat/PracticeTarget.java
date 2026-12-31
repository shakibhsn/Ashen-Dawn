package com.ashendawn.combat;

import com.ashendawn.player.Hitbox;

/** A plain box with health, for trying weapons in debug mode until there are enemies. */
public final class PracticeTarget implements Target {
    private final Hitbox bounds;
    private int health;

    public PracticeTarget(Hitbox bounds, int health) {
        this.bounds = bounds;
        this.health = health;
    }

    @Override
    public Hitbox bounds() {
        return bounds;
    }

    @Override
    public boolean isAlive() {
        return health > 0;
    }

    @Override
    public void hit(int damage) {
        health = Math.max(0, health - damage);
    }

    public int health() {
        return health;
    }
}
