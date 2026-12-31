package com.ashendawn.combat;

import com.ashendawn.player.Hitbox;

/** Anything a shot can hit. Zombies will implement this. */
public interface Target {
    Hitbox bounds();

    boolean isAlive();

    void hit(int damage);
}
