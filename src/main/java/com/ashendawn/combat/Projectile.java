package com.ashendawn.combat;

/** One bullet or pellet in flight. */
public final class Projectile {
    double x;
    double y;
    double sweepX;          // where the next collision check starts from
    double travelled;
    final double directionX;
    final double directionY;
    final WeaponDefinition weapon;

    Projectile(Shot shot, double angle) {
        x = shot.muzzle().x();
        y = shot.muzzle().y();
        sweepX = shot.originX();
        directionX = (shot.facingRight() ? 1 : -1) * Math.cos(angle);
        directionY = Math.sin(angle);
        weapon = shot.weapon();
    }

    public double x() {
        return x;
    }

    public double y() {
        return y;
    }

    public double directionX() {
        return directionX;
    }

    public double directionY() {
        return directionY;
    }

    public double travelled() {
        return travelled;
    }

    public WeaponDefinition weapon() {
        return weapon;
    }
}
