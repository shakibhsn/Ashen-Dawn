package com.ashendawn.animation;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

/**
 * Plays a single horizontal sprite-strip animation with per-frame durations,
 * looping control, and bottom-center anchor alignment.
 */
public class SpriteAnimation {

    private final Image spriteSheet;
    private final int frameWidth;
    private final int frameHeight;
    private final double anchorX;
    private final double anchorY;
    private final boolean loop;
    private final double[] frameDurationsSec;

    private int currentFrame = 0;
    private double elapsedTime = 0.0;
    private boolean finished = false;

    public SpriteAnimation(
            Image spriteSheet,
            int frameWidth,
            int frameHeight,
            double anchorX,
            double anchorY,
            boolean loop,
            double[] frameDurationsSec
    ) {
        this.spriteSheet = spriteSheet;
        this.frameWidth = frameWidth;
        this.frameHeight = frameHeight;
        this.anchorX = anchorX;
        this.anchorY = anchorY;
        this.loop = loop;
        this.frameDurationsSec = frameDurationsSec;
    }

    /**
     * Advances the animation timer by deltaSeconds at normal speed (1.0x).
     */
    public void update(double deltaSeconds) {
        update(deltaSeconds, 1.0);
    }

    /**
     * Advances the animation timer by deltaSeconds scaled by speedMultiplier.
     */
    public void update(double deltaSeconds, double speedMultiplier) {
        if (finished || frameDurationsSec.length <= 1 || speedMultiplier <= 0.0) {
            return;
        }

        elapsedTime += deltaSeconds * speedMultiplier;
        while (elapsedTime >= frameDurationsSec[currentFrame]) {
            elapsedTime -= frameDurationsSec[currentFrame];
            if (currentFrame + 1 < frameDurationsSec.length) {
                currentFrame++;
            } else if (loop) {
                currentFrame = 0;
            } else {
                finished = true;
                elapsedTime = 0.0;
                break;
            }
        }
    }

    /**
     * Resets the animation back to frame 0.
     */
    public void reset() {
        currentFrame = 0;
        elapsedTime = 0.0;
        finished = false;
    }

    /** Jumps to the frame shown this long after starting. Once it has played through, back to the first. */
    public void seek(double seconds) {
        reset();
        if (seconds < getTotalSeconds()) {
            update(seconds);
        }
    }

    /** Plays from the current frame back to the first. Returns true once the first frame has had its time. */
    public boolean stepBackwards(double deltaSeconds) {
        finished = false;   // so it can play forwards again if interrupted
        elapsedTime += deltaSeconds;
        while (elapsedTime >= frameDurationsSec[currentFrame]) {
            elapsedTime -= frameDurationsSec[currentFrame];
            if (currentFrame == 0) {
                return true;
            }
            currentFrame--;
        }
        return false;
    }

    public double getTotalSeconds() {
        double total = 0;
        for (double duration : frameDurationsSec) {
            total += duration;
        }
        return total;
    }

    public boolean isFinished() {
        return finished;
    }

    public int getCurrentFrameIndex() {
        return currentFrame;
    }

    public int getFrameCount() {
        return frameDurationsSec.length;
    }

    public int getFrameWidth() {
        return frameWidth;
    }

    public int getFrameHeight() {
        return frameHeight;
    }

    /**
     * Draws the current frame anchored at (worldX, worldY) where worldY is the feet baseline.
     */
    public void draw(GraphicsContext gc, double worldX, double worldY, double scale, boolean facingRight) {
        double srcX = currentFrame * frameWidth;
        double drawW = frameWidth * scale;
        double drawH = frameHeight * scale;
        double offsetX = -anchorX * scale;
        double offsetY = -anchorY * scale;

        if (facingRight) {
            gc.drawImage(
                    spriteSheet,
                    srcX, 0, frameWidth, frameHeight,
                    worldX + offsetX, worldY + offsetY, drawW, drawH
            );
        } else {
            gc.save();
            gc.translate(worldX, worldY);
            gc.scale(-1, 1);
            gc.drawImage(
                    spriteSheet,
                    srcX, 0, frameWidth, frameHeight,
                    offsetX, offsetY, drawW, drawH
            );
            gc.restore();
        }
    }
}
