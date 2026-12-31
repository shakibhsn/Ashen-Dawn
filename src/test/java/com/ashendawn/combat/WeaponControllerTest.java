package com.ashendawn.combat;

import com.ashendawn.player.PlayerCharacter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WeaponControllerTest {

    private static final double STEP = 1.0 / 60;
    private static final WeaponIntent PRESS = new WeaponIntent(true, true, false, false);
    private static final WeaponIntent HOLD = new WeaponIntent(false, true, false, false);
    private static final WeaponIntent RELOAD = new WeaponIntent(false, false, true, false);
    private static final WeaponIntent SWITCH = new WeaponIntent(false, false, false, true);

    private static WeaponController male() {
        return new WeaponController(new WeaponInventory(PlayerCharacter.MALE));
    }

    private static WeaponController female() {
        return new WeaponController(new WeaponInventory(PlayerCharacter.FEMALE));
    }

    private static int run(WeaponController c, WeaponIntent intent, double seconds, double step) {
        int shots = 0;
        for (int i = 0; i < Math.round(seconds / step); i++) {
            shots += c.update(step, intent, true) ? 1 : 0;
        }
        return shots;
    }

    private static WeaponState weapon(WeaponController c) {
        return c.inventory().equipped();
    }

    @Test
    void survivorsStartWithTheirOwnWeapon() {
        assertEquals(WeaponType.PISTOL, weapon(male()).definition().type());
        assertEquals(WeaponType.RIFLE, weapon(female()).definition().type());
    }

    @Test
    void holdingFireDoesNotRepeatASemiAutomaticWeapon() {
        WeaponController c = male();
        assertTrue(c.update(STEP, PRESS, true));
        assertEquals(0, run(c, HOLD, 1.0, STEP));
    }

    @Test
    void pressingAgainTooSoonDoesNotFire() {
        WeaponController c = male();
        c.update(STEP, PRESS, true);
        assertFalse(c.update(STEP, PRESS, true));
    }

    @Test
    void automaticFireRateIsTheSameAtDifferentFrameRates() {
        int fast = run(female(), HOLD, 3.0, 1.0 / 144);
        int slow = run(female(), HOLD, 3.0, 1.0 / 30);
        assertTrue(Math.abs(fast - slow) <= 1);
        assertTrue(fast >= 20 && fast <= 21);
    }

    @Test
    void emptyMagazineStopsFiringAndReloadingMovesRounds() {
        WeaponController c = female();
        assertEquals(30, run(c, HOLD, 10.0, STEP));
        assertEquals(0, weapon(c).magazine());
        c.update(STEP, RELOAD, true);
        run(c, WeaponIntent.NONE, 2.0, STEP);
        assertEquals(30, weapon(c).magazine());
        assertEquals(15, weapon(c).reserve());
    }

    @Test
    void partialReloadTakesOnlyWhatIsMissing() {
        WeaponController c = male();
        c.update(STEP, PRESS, true);
        c.update(STEP, RELOAD, true);
        run(c, WeaponIntent.NONE, 1.2, STEP);
        assertEquals(12, weapon(c).magazine());
        assertEquals(29, weapon(c).reserve());
    }

    @Test
    void interruptedReloadChangesNothing() {
        WeaponController c = male();
        c.update(STEP, PRESS, true);
        c.update(STEP, RELOAD, true);
        c.update(STEP, WeaponIntent.NONE, false);
        assertFalse(c.isReloading());
        run(c, WeaponIntent.NONE, 2.0, STEP);
        assertEquals(11, weapon(c).magazine());
        assertEquals(30, weapon(c).reserve());
    }

    @Test
    void switchingKeepsEachWeaponsAmmoAndCancelsReload() {
        WeaponController c = male();
        assertTrue(c.inventory().give(WeaponType.SMG));
        c.update(STEP, PRESS, true);
        c.update(STEP, RELOAD, true);
        c.update(STEP, SWITCH, true);
        assertFalse(c.isReloading());
        assertEquals(WeaponType.SMG, weapon(c).definition().type());
        assertEquals(30, weapon(c).magazine());
        c.update(STEP, SWITCH, true);
        assertEquals(11, weapon(c).magazine());
    }

    @Test
    void switchingHasAShortDelayBeforeFiring() {
        WeaponController c = male();
        c.inventory().give(WeaponType.SMG);
        c.update(STEP, SWITCH, true);
        assertFalse(c.update(STEP, PRESS, true));
        run(c, WeaponIntent.NONE, 0.3, STEP);
        assertTrue(c.update(STEP, PRESS, true));
    }

    @Test
    void femaleCannotTakeAWeaponWithoutArt() {
        WeaponController c = female();
        assertFalse(c.inventory().give(WeaponType.PISTOL));
        c.update(STEP, SWITCH, true);
        assertEquals(WeaponType.RIFLE, weapon(c).definition().type());
    }

    @Test
    void reserveNeverExceedsItsMaximum() {
        WeaponController c = male();
        assertEquals(30, c.inventory().addAmmo(WeaponType.PISTOL, 500));
        assertEquals(0, c.inventory().addAmmo(WeaponType.PISTOL, 1));
        assertEquals(60, weapon(c).reserve());
    }

    @Test
    void cannotFireWhenUnableToAct() {
        WeaponController c = male();
        assertFalse(c.update(STEP, PRESS, false));
        assertEquals(12, weapon(c).magazine());
    }
}
