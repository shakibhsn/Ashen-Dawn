package com.ashendawn.combat;

import com.ashendawn.player.Hitbox;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProjectileSystemTest {
    private static final double STEP = 1.0 / 60;
    private static final double WORLD = 5120;
    private static final double Y = 500;

    private final ProjectileSystem system = new ProjectileSystem();

    private static Shot shot(WeaponType type, boolean right) {
        double muzzle = right ? 1050 : 950;
        return new Shot(WeaponDefinition.of(type), new WeaponRig.Point(muzzle, Y), 1000, right);
    }

    private static PracticeTarget box(double left, double width) {
        return new PracticeTarget(new Hitbox(left, Y - 50, width, 100), 1000);
    }

    private void run(List<? extends Target> targets, double seconds, double step) {
        for (int i = 0; i < Math.round(seconds / step); i++) {
            system.update(step, targets, WORLD);
        }
    }

    @ParameterizedTest
    @CsvSource({"true,1", "false,-1"})
    void movesAtWeaponSpeedTheWayTheShooterFaces(boolean right, int direction) {
        system.spawn(shot(WeaponType.PISTOL, right));
        double start = system.live().get(0).x();
        system.update(STEP, List.of(), WORLD);
        Projectile p = system.live().get(0);
        assertEquals(start + direction * 1400 * STEP, p.x(), 1e-9);
        assertEquals(Y, p.y(), 1e-9);
    }

    @ParameterizedTest
    @EnumSource(WeaponType.class)
    void stopsAtTheWeaponsRange(WeaponType type) {
        WeaponDefinition weapon = WeaponDefinition.of(type);
        PracticeTarget beyond = box(1050 + weapon.range() + 40, 20);
        system.spawn(shot(type, true));
        run(List.of(beyond), 2.0, STEP);
        assertTrue(system.live().isEmpty());
        assertEquals(1000, beyond.health());
    }

    @ParameterizedTest
    @CsvSource({"true,1300", "false,698"})
    void aThinTargetIsNotSkippedInOneLargeStep(boolean right, double left) {
        PracticeTarget thin = box(left, 2);
        system.spawn(shot(WeaponType.RIFLE, right));
        system.update(0.5, List.of(thin), WORLD);    // 800 pixels in a single step
        assertEquals(1000 - 30, thin.health());
        assertTrue(system.live().isEmpty());
    }

    @Test
    void onlyTheNearestTargetIsHitWhateverTheListOrder() {
        PracticeTarget near = box(1200, 20);
        PracticeTarget far = box(1400, 20);
        system.spawn(shot(WeaponType.PISTOL, true));
        run(List.of(far, near), 1.0, 0.25);
        assertEquals(975, near.health());
        assertEquals(1000, far.health());
    }

    @Test
    void aTargetCloserThanTheBarrelIsStillHit() {
        PracticeTarget touching = box(1020, 20);    // between the shooter and the muzzle
        system.spawn(shot(WeaponType.PISTOL, true));
        system.update(STEP, List.of(touching), WORLD);
        assertEquals(975, touching.health());
    }

    @Test
    void aTargetBehindTheShooterOrOffTheLineIsNotHit() {
        PracticeTarget behind = box(850, 20);
        PracticeTarget above = new PracticeTarget(new Hitbox(1200, Y - 200, 50, 100), 1000);
        system.spawn(shot(WeaponType.RIFLE, true));
        run(List.of(behind, above), 1.0, STEP);
        assertEquals(1000, behind.health());
        assertEquals(1000, above.health());
    }

    @ParameterizedTest
    @CsvSource({"PISTOL,25", "SMG,14", "SHOTGUN,72", "RIFLE,30"})
    void eachWeaponDoesItsOwnDamage(WeaponType type, int damage) {
        PracticeTarget target = box(1150, 40);
        system.spawn(shot(type, true));
        run(List.of(target), 1.0, STEP);
        assertEquals(1000 - damage, target.health());
    }

    @Test
    void shotgunPelletsFanOutEvenlyAroundTheAim() {
        system.spawn(shot(WeaponType.SHOTGUN, true));
        assertEquals(6, system.live().size());
        double total = system.live().stream().mapToDouble(Projectile::directionY).sum();
        assertEquals(0, total, 1e-9);
        assertTrue(system.live().get(0).directionY() < 0 && system.live().get(5).directionY() > 0);
    }

    @Test
    void deadTargetsLetShotsPass() {
        PracticeTarget dead = new PracticeTarget(new Hitbox(1200, Y - 50, 20, 100), 0);
        PracticeTarget behindIt = box(1300, 20);
        system.spawn(shot(WeaponType.PISTOL, true));
        run(List.of(dead, behindIt), 1.0, STEP);
        assertEquals(975, behindIt.health());
    }
}
