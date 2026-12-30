package com.ashendawn.level;

/** Arithmetic for horizontally repeating layers. */
public final class Parallax {
    private Parallax() { }

    /** Screen x of the first copy to draw, in the range (-tileWidth, 0]. */
    public static double firstTileX(double cameraX, double factor, double tileWidth) {
        double offset = Math.floor(cameraX * factor) % tileWidth;
        if (offset < 0) {
            offset += tileWidth;
        }
        return offset == 0 ? 0 : -offset;
    }
}
