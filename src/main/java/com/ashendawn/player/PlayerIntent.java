package com.ashendawn.player;

/** What the player wants to do this frame. Game logic reads this instead of the keyboard. */
public record PlayerIntent(int move, boolean jump, boolean crouch) {
    public static final PlayerIntent NONE = new PlayerIntent(0, false, false);
}
