package com.ashendawn;

import com.ashendawn.combat.PracticeTarget;
import com.ashendawn.combat.Projectile;
import com.ashendawn.combat.WeaponDefinition;
import com.ashendawn.combat.WeaponRig;
import com.ashendawn.combat.WeaponState;
import com.ashendawn.combat.WeaponType;
import com.ashendawn.player.Hitbox;
import com.ashendawn.player.Player;
import com.ashendawn.player.PlayerCharacter;
import com.ashendawn.player.PlayerConfiguration;
import com.ashendawn.player.PlayerState;
import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Shooting and reloading through the real session, driven by the same input as the game. */
class ShootingSessionTest {
    private static final double FRAME = 1.0 / 60.0;
    private final GameSession session = new GameSession(true);
    private Player player;

    private void start(PlayerCharacter character) {
        session.selection().select(character);
        session.startGame();
        player = session.player();
    }

    private void run(double seconds) {
        for (int i = 0; i < Math.round(seconds / FRAME); i++) {
            session.update(FRAME);
        }
    }

    private void tap(KeyCode key) {
        session.input().press(key);
        session.update(FRAME);
        session.input().release(key);
    }

    private void equip(WeaponType type) {
        tap(KeyCode.F5);
        while (weapon().definition().type() != type) {
            tap(KeyCode.Q);
        }
        run(0.3);
    }

    private void faceLeft() {
        session.input().press(KeyCode.A);
        run(0.5);
        session.input().release(KeyCode.A);
        run(0.5);
    }

    private WeaponState weapon() {
        return player.weapons().inventory().equipped();
    }

    private int shotsInFlight() {
        return session.projectiles().live().size();
    }

    @ParameterizedTest
    @EnumSource(PlayerCharacter.class)
    void jAndLeftClickBothFire(PlayerCharacter character) {
        start(character);
        int full = weapon().magazine();
        tap(KeyCode.J);
        assertEquals(full - 1, weapon().magazine());
        assertEquals(1, shotsInFlight());
        run(0.5);
        session.input().pressMouse();
        session.update(FRAME);
        session.input().releaseMouse();
        assertEquals(full - 2, weapon().magazine());
    }

    @Test
    void theClickThatStartsTheGameDoesNotFire() {
        session.selection().select(PlayerCharacter.MALE);
        session.input().pressMouse();
        session.input().releaseMouse();
        session.click(640, 640);
        run(0.2);
        assertEquals(12, session.player().weapons().inventory().equipped().magazine());
    }

    @ParameterizedTest
    @CsvSource({"MALE,PISTOL", "MALE,SMG", "MALE,SHOTGUN", "MALE,RIFLE", "FEMALE,RIFLE"})
    void shotsLeaveFromTheRigMuzzleInBothDirections(PlayerCharacter character, WeaponType type) {
        start(character);
        equip(type);
        WeaponRig rig = new WeaponRig(PlayerConfiguration.forCharacter(character));
        for (boolean right : new boolean[]{true, false}) {
            if (!right) {
                faceLeft();
            }
            session.projectiles().clear();
            tap(KeyCode.J);
            WeaponRig.Point muzzle = rig.muzzle(type, 0, player.getX(), player.getY(), right).orElseThrow();
            Projectile first = session.projectiles().live().get(0);
            assertEquals(muzzle.x(), first.x(), 1e-9);
            assertEquals(muzzle.y(), first.y(), 1e-9);
            assertEquals(right ? 1 : -1, Math.signum(first.directionX()));
            run(1.0);
        }
    }

    @ParameterizedTest
    @CsvSource({"MALE,PISTOL,25", "MALE,SMG,14", "MALE,SHOTGUN,72", "MALE,RIFLE,30", "FEMALE,RIFLE,30"})
    void aTargetTakesTheWeaponsDamage(PlayerCharacter character, WeaponType type, int damage) {
        start(character);
        equip(type);
        double x = player.getX() + 140;
        PracticeTarget target = new PracticeTarget(new Hitbox(x, GameConfig.GROUND_Y - 132, 60, 132), 500);
        session.addTarget(target);
        tap(KeyCode.J);
        run(0.5);
        assertEquals(500 - damage, target.health());
        assertEquals(0, shotsInFlight());
    }

    @Test
    void aKilledTargetLeavesTheLevel() {
        start(PlayerCharacter.MALE);
        tap(KeyCode.F6);
        assertEquals(1, session.targets().size());
        for (int i = 0; i < 4; i++) {
            tap(KeyCode.J);
            run(0.5);
        }
        assertTrue(session.targets().isEmpty());
    }

    @Test
    void theCooldownLimitsHowFastThePistolFires() {
        start(PlayerCharacter.MALE);
        for (int i = 0; i < 30; i++) {      // a fresh press every other frame for one second
            tap(KeyCode.J);
            session.update(FRAME);
        }
        assertEquals(12 - 4, weapon().magazine());
    }

    @Test
    void onlyStandingSurvivorsShoot() {
        start(PlayerCharacter.MALE);
        for (KeyCode busy : new KeyCode[]{KeyCode.D, KeyCode.S}) {
            session.input().press(busy);
            run(0.1);
            tap(KeyCode.J);
            session.input().release(busy);
            run(0.5);
        }
        tap(KeyCode.SPACE);
        run(0.1);
        tap(KeyCode.J);
        run(1.0);
        tap(KeyCode.F4);
        tap(KeyCode.J);
        assertEquals(12, weapon().magazine());
    }

    @ParameterizedTest
    @EnumSource(PlayerCharacter.class)
    void theAimPoseShowsWhileShootingAndThenRelaxes(PlayerCharacter character) {
        start(character);
        tap(KeyCode.J);
        assertEquals(PlayerState.SHOOT, player.getCurrentState());
        assertEquals(PlayerState.SHOOT, player.getShownAnimation());
        assertEquals(0, player.getCurrentFrameIndex());
        run(0.1);
        assertTrue(player.getCurrentFrameIndex() > 0, "recoil frames play");
        run(0.6);
        assertEquals(PlayerState.IDLE, player.getCurrentState());
    }

    @ParameterizedTest
    @CsvSource({"PISTOL,1.0", "SMG,1.4", "SHOTGUN,1.8", "RIFLE,1.6"})
    void reloadTakesTheWeaponsTimeAndBlocksFiring(WeaponType type, double seconds) {
        start(PlayerCharacter.MALE);
        equip(type);
        WeaponDefinition definition = WeaponDefinition.of(type);
        tap(KeyCode.J);
        run(1.0);
        int reserve = weapon().reserve();
        tap(KeyCode.R);
        run(seconds - 0.1);
        assertTrue(player.weapons().isReloading());
        tap(KeyCode.J);
        assertEquals(definition.magazineSize() - 1, weapon().magazine());
        run(0.2);
        assertFalse(player.weapons().isReloading());
        assertEquals(definition.magazineSize(), weapon().magazine());
        assertEquals(reserve - 1, weapon().reserve());
    }

    @ParameterizedTest
    @CsvSource({"D", "S", "SPACE", "F4"})
    void movingCrouchingJumpingOrBeingHitCancelsAReload(KeyCode interruption) {
        start(PlayerCharacter.MALE);
        tap(KeyCode.J);
        run(0.5);
        tap(KeyCode.R);
        session.input().press(interruption);
        run(0.1);
        session.input().release(interruption);
        assertFalse(player.weapons().isReloading());
        run(2.0);
        assertEquals(11, weapon().magazine());
        assertEquals(30, weapon().reserve());
    }

    @Test
    void anEmptyMagazineDoesNotFireAndAShortReserveFillsWhatItCan() {
        start(PlayerCharacter.FEMALE);
        session.input().press(KeyCode.J);
        run(6.0);
        assertEquals(0, weapon().magazine());
        session.input().release(KeyCode.J);
        run(1.5);
        assertEquals(0, shotsInFlight());
        tap(KeyCode.R);                 // 45 spare: a full magazine
        run(2.0);
        session.input().press(KeyCode.J);
        run(6.0);
        session.input().release(KeyCode.J);
        tap(KeyCode.R);                 // 15 spare: a part magazine
        run(2.0);
        assertEquals(15, weapon().magazine());
        assertEquals(0, weapon().reserve());
        session.input().press(KeyCode.J);
        run(4.0);
        session.input().release(KeyCode.J);
        tap(KeyCode.R);                 // nothing left
        assertFalse(player.weapons().isReloading());
        run(1.5);
        tap(KeyCode.J);
        assertEquals(0, weapon().magazine());
        assertEquals(0, shotsInFlight());
    }

    @Test
    void femaleStaysRifleOnly() {
        start(PlayerCharacter.FEMALE);
        tap(KeyCode.F5);
        for (int i = 0; i < 4; i++) {
            tap(KeyCode.Q);
            assertEquals(WeaponType.RIFLE, weapon().definition().type());
        }
    }

    @Test
    void maleHasOnlyThePistolUntilAWeaponIsUnlocked() {
        start(PlayerCharacter.MALE);
        tap(KeyCode.Q);
        assertEquals(WeaponType.PISTOL, weapon().definition().type());
        for (WeaponType type : WeaponType.values()) {
            assertEquals(type == WeaponType.PISTOL, player.weapons().inventory().owns(type));
        }
    }

    @ParameterizedTest
    @EnumSource(PlayerCharacter.class)
    void aNewGameStartsWithFreshAmmunitionAndNoShots(PlayerCharacter character) {
        start(character);
        int full = weapon().magazine();
        int spare = weapon().reserve();
        tap(KeyCode.F5);
        tap(KeyCode.J);
        run(0.5);
        for (int i = 0; i < 4; i++) {
            tap(KeyCode.F4);
            run(1.2);
        }
        run(4.0);
        assertTrue(session.isGameOver());
        tap(KeyCode.ENTER);
        assertEquals(0, shotsInFlight());
        assertTrue(session.targets().isEmpty());

        start(character);
        assertEquals(full, weapon().magazine());
        assertEquals(spare, weapon().reserve());
        assertFalse(player.weapons().isReloading());
        assertEquals(character == PlayerCharacter.FEMALE, player.weapons().inventory().owns(WeaponType.RIFLE));
    }

    @Test
    void debugKeysDoNothingInANormalGame() {
        GameSession normal = new GameSession(false);
        normal.selection().select(PlayerCharacter.MALE);
        normal.startGame();
        for (KeyCode key : new KeyCode[]{KeyCode.F5, KeyCode.F6}) {
            normal.input().press(key);
            normal.update(FRAME);
            normal.input().release(key);
        }
        assertTrue(normal.targets().isEmpty());
        assertFalse(normal.player().weapons().inventory().owns(WeaponType.RIFLE));
    }
}
