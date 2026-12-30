package com.ashendawn.level;

/** Horizontal camera: follows a target once it leaves a central dead zone and never shows past the level ends. */
public final class Camera {
    public static final double DEAD_ZONE_LEFT = 560;
    public static final double DEAD_ZONE_RIGHT = 720;

    private final double viewWidth;
    private final double levelWidth;
    private double x;

    public Camera(double viewWidth, double levelWidth) {
        this.viewWidth = viewWidth;
        this.levelWidth = levelWidth;
    }

    public void follow(double targetX) {
        double onScreen = targetX - x;
        if (onScreen > DEAD_ZONE_RIGHT) {
            x = targetX - DEAD_ZONE_RIGHT;
        } else if (onScreen < DEAD_ZONE_LEFT) {
            x = targetX - DEAD_ZONE_LEFT;
        }
        x = Math.max(0, Math.min(x, Math.max(0, levelWidth - viewWidth)));
    }

    /** Left edge of the view in whole pixels, so layers never land between pixels and show hairline seams. */
    public double x() {
        return Math.floor(x);
    }
}
