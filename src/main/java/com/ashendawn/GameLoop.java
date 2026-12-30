package com.ashendawn;

import javafx.animation.AnimationTimer;

/** Keeps time-step updates separate from drawing. */
public final class GameLoop extends AnimationTimer {
    private static final double MAX_DELTA_SECONDS = 0.05;
    private final Game game;
    private long previousFrameNanos = -1;

    public GameLoop(Game game) { this.game = game; }

    @Override
    public void handle(long now) {
        if (previousFrameNanos < 0) {
            previousFrameNanos = now;
            game.render();
            return;
        }
        double deltaSeconds = Math.min((now - previousFrameNanos) / 1_000_000_000.0, MAX_DELTA_SECONDS);
        previousFrameNanos = now;
        game.update(deltaSeconds);
        game.render();
    }
}
