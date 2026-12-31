package com.ashendawn;

import com.ashendawn.combat.WeaponPickup;
import com.ashendawn.combat.WeaponState;
import com.ashendawn.combat.WeaponType;
import com.ashendawn.level.Level01;
import com.ashendawn.level.LevelDefinition;
import com.ashendawn.player.Player;
import com.ashendawn.player.PlayerCharacter;
import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Unlocking weapons by walking into pickups placed by the level. */
class WeaponPickupTest {
    private static final double FRAME = 1.0 / 60.0;
    /** A little ahead of the start position, out of reach until the survivor walks. */
    private static final double NEAR = GameSession.PLAYER_START_X + 150;

    private GameSession session;
    private Player player;

    private static LevelDefinition levelWith(WeaponPickup... pickups) {
        LevelDefinition base = Level01.DEFINITION;
        return new LevelDefinition(base.name(), base.assetRoot(), base.width(), base.backLayers(),
                base.groundSegments(), base.frontLayers(), base.props(), base.effects(), List.of(pickups));
    }

    /** A normal game in which the pickup artwork exists. */
    private void start(PlayerCharacter character, WeaponPickup... pickups) {
        session = new GameSession(false, levelWith(pickups), type -> true);
        choose(character);
    }

    private void choose(PlayerCharacter character) {
        session.selection().select(character);
        session.startGame();
        player = session.player();
    }

    private void hold(KeyCode key, double seconds) {
        session.input().press(key);
        run(seconds);
        session.input().release(key);
        run(0.3);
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

    private WeaponState equipped() {
        return player.weapons().inventory().equipped();
    }

    private boolean owns(WeaponType type) {
        return player.weapons().inventory().owns(type);
    }

    @ParameterizedTest
    @EnumSource(value = WeaponType.class, names = {"SMG", "SHOTGUN", "RIFLE"})
    void walkingIntoAPickupUnlocksTheWeaponWithItsStartingAmmunition(WeaponType type) {
        start(PlayerCharacter.MALE, new WeaponPickup(type, NEAR));
        tap(KeyCode.Q);
        assertEquals(WeaponType.PISTOL, equipped().definition().type());
        assertFalse(owns(type));

        hold(KeyCode.D, 0.8);
        assertTrue(owns(type));
        assertTrue(session.pickups().isEmpty());
        assertEquals(type, equipped().definition().type(), "a new weapon goes straight into the hands");
        assertEquals(equipped().definition().magazineSize(), equipped().magazine());
        assertEquals(equipped().definition().maxReserve() / 2, equipped().reserve());
    }

    @Test
    void qSkipsWeaponsThatAreStillLocked() {
        start(PlayerCharacter.MALE, new WeaponPickup(WeaponType.RIFLE, NEAR));
        hold(KeyCode.D, 0.8);
        tap(KeyCode.Q);
        assertEquals(WeaponType.PISTOL, equipped().definition().type());
        tap(KeyCode.Q);
        assertEquals(WeaponType.RIFLE, equipped().definition().type());
    }

    @Test
    void aRepeatPickupAddsOneMagazineToTheReserveAndKeepsTheWeaponInHand() {
        start(PlayerCharacter.MALE, new WeaponPickup(WeaponType.SMG, NEAR),
                new WeaponPickup(WeaponType.SMG, NEAR + 200));
        hold(KeyCode.D, 0.6);
        assertEquals(WeaponType.SMG, equipped().definition().type());
        tap(KeyCode.Q);                                   // back to the pistol before the second one
        hold(KeyCode.D, 1.0);
        assertTrue(session.pickups().isEmpty());
        assertEquals(WeaponType.PISTOL, equipped().definition().type());
        tap(KeyCode.Q);
        assertEquals(30, equipped().magazine());
        assertEquals(75 + 30, equipped().reserve());
        tap(KeyCode.Q);
        assertEquals(WeaponType.PISTOL, equipped().definition().type(), "no second copy to cycle through");
    }

    @Test
    void collectingANewWeaponDuringAReloadDoesNotReloadEitherWeaponForFree() {
        start(PlayerCharacter.MALE, new WeaponPickup(WeaponType.SMG, NEAR));
        tap(KeyCode.J);
        run(0.5);
        tap(KeyCode.R);
        player.weapons().collect(WeaponType.SMG);
        assertFalse(player.weapons().isReloading());
        run(2.0);
        assertEquals(WeaponType.SMG, equipped().definition().type());
        assertEquals(75, equipped().reserve());
        tap(KeyCode.Q);
        assertEquals(11, equipped().magazine());
        assertEquals(30, equipped().reserve());
    }

    @Test
    void withoutArtANormalGameLeavesThePickupOut() {
        session = new GameSession(false, levelWith(new WeaponPickup(WeaponType.SMG, NEAR),
                new WeaponPickup(WeaponType.RIFLE, NEAR + 100)), type -> type == WeaponType.RIFLE);
        choose(PlayerCharacter.MALE);
        assertEquals(List.of(new WeaponPickup(WeaponType.RIFLE, NEAR + 100)), session.pickups());
    }

    @Test
    void theRealGameShowsAllThreeLevelOnePickups() {
        session = new GameSession(false);
        choose(PlayerCharacter.MALE);
        assertEquals(Level01.DEFINITION.weaponPickups(), session.pickups());
    }

    @Test
    void aPickupCannotBePlacedOutsideTheLevel() {
        assertThrows(IllegalArgumentException.class,
                () -> levelWith(new WeaponPickup(WeaponType.SMG, Level01.DEFINITION.width() + 1)));
    }

    @Test
    void aPickupStaysWhenTheReserveIsFull() {
        start(PlayerCharacter.MALE, new WeaponPickup(WeaponType.PISTOL, NEAR),
                new WeaponPickup(WeaponType.PISTOL, NEAR + 100), new WeaponPickup(WeaponType.PISTOL, NEAR + 200),
                new WeaponPickup(WeaponType.PISTOL, NEAR + 300));
        hold(KeyCode.D, 1.8);
        assertEquals(60, equipped().reserve());          // 30 + 12 + 12 + 6
        assertEquals(1, session.pickups().size());
    }

    @Test
    void jumpingOverAPickupDoesNotCollectIt() {
        start(PlayerCharacter.MALE, new WeaponPickup(WeaponType.SMG, NEAR));
        session.input().press(KeyCode.D);
        run(0.25);
        session.input().press(KeyCode.SPACE);
        run(0.9);
        session.input().release(KeyCode.SPACE);
        session.input().release(KeyCode.D);
        assertTrue(player.getX() > NEAR + 60);
        assertFalse(owns(WeaponType.SMG));
    }

    @Test
    void theFemaleStaysRifleOnly() {
        start(PlayerCharacter.FEMALE, new WeaponPickup(WeaponType.SMG, NEAR),
                new WeaponPickup(WeaponType.RIFLE, NEAR + 120));
        hold(KeyCode.D, 1.2);
        assertFalse(owns(WeaponType.SMG));
        assertEquals(List.of(new WeaponPickup(WeaponType.SMG, NEAR)), session.pickups());
        assertEquals(45 + 30, equipped().reserve());
    }

    @Test
    void aNewGameLocksTheWeaponsAgainAndPutsThePickupsBack() {
        start(PlayerCharacter.MALE, new WeaponPickup(WeaponType.SHOTGUN, NEAR));
        hold(KeyCode.D, 0.8);
        assertTrue(owns(WeaponType.SHOTGUN));
        for (int i = 0; i < 4; i++) {
            player.takeDamage(25, 0);
            run(1.2);
        }
        run(4.0);
        tap(KeyCode.ENTER);
        assertTrue(session.pickups().isEmpty());

        choose(PlayerCharacter.MALE);
        assertFalse(owns(WeaponType.SHOTGUN));
        assertEquals(1, session.pickups().size());
        assertEquals(12, equipped().magazine());
        assertEquals(30, equipped().reserve());
    }

    @Test
    void f7DropsAPickupOnlyInDebugMode() {
        GameSession debug = new GameSession(true);
        GameSession normal = new GameSession(false);
        for (GameSession each : new GameSession[]{debug, normal}) {
            session = each;
            choose(PlayerCharacter.MALE);
            tap(KeyCode.F7);
        }
        int placed = Level01.DEFINITION.weaponPickups().size();
        assertEquals(placed + 1, debug.pickups().size());
        assertEquals(placed, normal.pickups().size());
        session = debug;
        player = debug.player();
        hold(KeyCode.D, 0.8);
        assertTrue(owns(WeaponType.SMG));
    }

    @Test
    void levelOnePlacesEachLockedWeaponOnceWellApartAndClearOfScenery() {
        LevelDefinition level = Level01.DEFINITION;
        List<WeaponPickup> placed = level.weaponPickups();
        assertEquals(List.of(WeaponType.SMG, WeaponType.SHOTGUN, WeaponType.RIFLE),
                placed.stream().map(WeaponPickup::type).toList());
        double previous = GameSession.PLAYER_START_X;
        for (WeaponPickup pickup : placed) {
            assertTrue(pickup.x() - previous >= 1000, "spacing before " + pickup);
            previous = pickup.x();
            assertTrue(pickup.x() < level.width() - GameSession.PLAYER_MARGIN_X, "reachable " + pickup);
            for (LevelDefinition.Prop prop : level.props()) {
                double end = prop.x() + prop.width() * prop.scale();
                assertTrue(pickup.x() + 40 < prop.x() || pickup.x() - 40 > end, pickup + " overlaps " + prop.file());
            }
            for (double effect : new double[]{level.effects().fireX(), level.effects().smokeX()}) {
                assertTrue(Math.abs(pickup.x() - effect) > 150, pickup + " is in an effect");
            }
        }
    }

    @Test
    void walkingTheLevelCollectsAllThreeAndANewGameRestoresThem() {
        session = new GameSession(false);
        choose(PlayerCharacter.MALE);
        hold(KeyCode.D, 18);
        assertTrue(session.pickups().isEmpty());
        for (WeaponType type : WeaponType.values()) {
            assertTrue(owns(type));
        }
        assertEquals(WeaponType.RIFLE, equipped().definition().type());

        for (int i = 0; i < 4; i++) {
            player.takeDamage(25, 0);
            run(1.2);
        }
        run(4.0);
        tap(KeyCode.ENTER);
        choose(PlayerCharacter.MALE);
        assertEquals(3, session.pickups().size());
        assertFalse(owns(WeaponType.SMG));
    }

    @Test
    void theFemaleTakesOnlyTheRifleAmmunitionFromLevelOne() {
        session = new GameSession(false);
        choose(PlayerCharacter.FEMALE);
        hold(KeyCode.D, 18);
        assertEquals(List.of(WeaponType.SMG, WeaponType.SHOTGUN),
                session.pickups().stream().map(WeaponPickup::type).toList());
        assertEquals(45 + 30, equipped().reserve());
    }
}
