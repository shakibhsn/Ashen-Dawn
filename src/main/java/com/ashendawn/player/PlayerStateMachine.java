package com.ashendawn.player;

/**
 * Chooses the one state the player is in. Priority: in the air, then DEATH, HURT, CROUCH, RUN, IDLE.
 * A hit or death in mid-air finishes falling first and then plays on the ground.
 */
public final class PlayerStateMachine {
    private PlayerStateMachine() { }

    public static PlayerState resolve(boolean dead, boolean hurt, boolean onGround,
                                      boolean crouching, boolean moving) {
        if (!onGround) {
            return PlayerState.JUMP;
        }
        if (dead) {
            return PlayerState.DEATH;
        }
        if (hurt) {
            return PlayerState.HURT;
        }
        if (crouching) {
            return PlayerState.CROUCH;
        }
        return moving ? PlayerState.RUN : PlayerState.IDLE;
    }
}
