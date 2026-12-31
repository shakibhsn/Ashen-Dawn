package com.ashendawn.combat;

import com.ashendawn.player.Hitbox;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * Moves shots and applies their damage. Each step is checked as a line from the old position to the new
 * one, so a fast projectile cannot jump over a target between two frames. No drawing here.
 */
public final class ProjectileSystem {
    /** Total vertical fan of a multi-pellet shot, in radians. */
    static final double PELLET_SPREAD = Math.toRadians(8);

    private final List<Projectile> live = new ArrayList<>();

    public void spawn(Shot shot) {
        int pellets = shot.weapon().pellets();
        for (int i = 0; i < pellets; i++) {
            double angle = pellets == 1 ? 0 : (i / (pellets - 1.0) - 0.5) * PELLET_SPREAD;
            live.add(new Projectile(shot, angle));
        }
    }

    public void update(double seconds, List<? extends Target> targets, double worldWidth) {
        for (Iterator<Projectile> it = live.iterator(); it.hasNext(); ) {
            Projectile p = it.next();
            double step = Math.min(p.weapon.projectileSpeed() * seconds, p.weapon.range() - p.travelled);
            double nextX = p.x + p.directionX * step;
            double nextY = p.y + p.directionY * step;
            Target struck = firstAlong(p.sweepX, p.y, nextX, nextY, targets);
            if (struck != null) {
                struck.hit(p.weapon.damagePerPellet());
                it.remove();
                continue;
            }
            p.x = nextX;
            p.y = nextY;
            p.sweepX = nextX;
            p.travelled += step;
            if (p.travelled >= p.weapon.range() - 1e-9 || p.x < 0 || p.x > worldWidth) {
                it.remove();
            }
        }
    }

    public List<Projectile> live() {
        return Collections.unmodifiableList(live);
    }

    public void clear() {
        live.clear();
    }

    private static Target firstAlong(double x0, double y0, double x1, double y1, List<? extends Target> targets) {
        Target first = null;
        double nearest = Double.MAX_VALUE;
        for (Target target : targets) {
            if (!target.isAlive()) {
                continue;
            }
            double at = entry(x0, y0, x1, y1, target.bounds());
            if (at < nearest) {
                nearest = at;
                first = target;
            }
        }
        return first;
    }

    /** How far along the line (0 to 1) it first touches the box, or infinity if it never does. */
    static double entry(double x0, double y0, double x1, double y1, Hitbox box) {
        double from = 0;
        double to = 1;
        double[][] axes = {{x0, x1 - x0, box.x(), box.x() + box.width()},
                {y0, y1 - y0, box.y(), box.y() + box.height()}};
        for (double[] axis : axes) {
            if (axis[1] == 0) {
                if (axis[0] < axis[2] || axis[0] > axis[3]) {
                    return Double.POSITIVE_INFINITY;
                }
                continue;
            }
            double a = (axis[2] - axis[0]) / axis[1];
            double b = (axis[3] - axis[0]) / axis[1];
            from = Math.max(from, Math.min(a, b));
            to = Math.min(to, Math.max(a, b));
        }
        return from <= to ? from : Double.POSITIVE_INFINITY;
    }
}
