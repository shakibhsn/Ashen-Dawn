package com.ashendawn.player;

/** World rectangle the player occupies; {@code y} is the top edge. For future collisions. */
public record Hitbox(double x, double y, double width, double height) {
    public boolean intersects(Hitbox other) {
        return x < other.x + other.width && other.x < x + width
                && y < other.y + other.height && other.y < y + height;
    }
}
