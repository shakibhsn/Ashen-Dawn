package com.ashendawn.player;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Hits, death and crouching on one player, without the rest of the game. */
class PlayerDamageTest {
    private static final double FRAME = 1.0 / 60.0;
    private static final double GROUND = 580;
    private static final PlayerIntent RIGHT = new PlayerIntent(1, false, false);
    private static final PlayerIntent JUMP = new PlayerIntent(0, true, false);
    private static final PlayerIntent CROUCH = new PlayerIntent(0, false, true);

    private static Player player(PlayerCharacter character) {
        return new Player(character, 1000, GROUND);
    }

    private static void run(Player player, PlayerIntent intent, int frames) {
        for (int i = 0; i < frames; i++) {
            player.update(FRAME, intent, GROUND, 48, 5072);
        }
    }

    /**
     * Crouching is off in the game. This switches it on against the female rifle strip, only to prove
     * the logic works before the unarmed strips exist.
     */
    private static Player crouchTestPlayer() {
        PlayerRules r = PlayerRules.SURVIVOR;
        PlayerRules on = new PlayerRules(r.maxHealth(), r.hurtSeconds(), r.invulnerabilitySeconds(),
                r.knockbackSpeed(), r.deathHoldSeconds(), r.deathClearance(), r.standingWidth(),
                r.standingHeight(), r.crouchHeight(), true, "player_crouch_atlas.json");
        return new Player(PlayerConfiguration.forCharacter(PlayerCharacter.FEMALE).withRules(on), 1000, GROUND);
    }

    @ParameterizedTest
    @EnumSource(PlayerCharacter.class)
    void damageHurtsAndKnocksAwayFromTheSource(PlayerCharacter chosen) {
        Player player = player(chosen);
        assertTrue(player.takeDamage(25, 1100));
        assertEquals(75, player.health().current());
        assertEquals(PlayerState.HURT, player.getCurrentState());
        run(player, PlayerIntent.NONE, 18);
        assertTrue(player.getX() < 1000 && player.getX() > 975, "small knockback, x=" + player.getX());

        Player other = player(chosen);
        other.takeDamage(25, 900);
        run(other, PlayerIntent.NONE, 18);
        assertTrue(other.getX() > 1000);
    }

    @ParameterizedTest
    @EnumSource(PlayerCharacter.class)
    void secondHitIsIgnoredForOneSecond(PlayerCharacter chosen) {
        Player player = player(chosen);
        player.takeDamage(25, 0);
        run(player, PlayerIntent.NONE, 30);
        assertFalse(player.takeDamage(25, 0));
        run(player, PlayerIntent.NONE, 29);
        assertFalse(player.takeDamage(25, 0), "still protected at 59/60 s");
        assertEquals(75, player.health().current());
        run(player, PlayerIntent.NONE, 1);
        assertTrue(player.takeDamage(25, 0));
        assertEquals(50, player.health().current());
    }

    @ParameterizedTest
    @EnumSource(PlayerCharacter.class)
    void inputIsIgnoredForPointThreeSecondsThenReturns(PlayerCharacter chosen) {
        Player player = player(chosen);
        player.takeDamage(25, 1100);
        run(player, new PlayerIntent(1, true, false), 17);
        assertEquals(PlayerState.HURT, player.getCurrentState());
        assertEquals(GROUND, player.getY());
        assertTrue(player.getX() < 1000);
        double x = player.getX();
        run(player, RIGHT, 20);
        assertEquals(PlayerState.RUN, player.getCurrentState());
        assertTrue(player.getX() > x);
    }

    @Test
    void damageNeverGoesBelowZeroAndNothingFollowsDeath() {
        Player player = player(PlayerCharacter.MALE);
        assertTrue(player.takeDamage(250, 0));
        assertEquals(0, player.health().current());
        assertEquals(PlayerState.DEATH, player.getCurrentState());
        run(player, PlayerIntent.NONE, 90);
        assertFalse(player.takeDamage(25, 0));
        assertEquals(0, player.health().current());
        assertEquals(PlayerState.DEATH, player.getCurrentState());
        assertTrue(player.isDeathAnimationFinished());
    }

    @Test
    void zeroOrNegativeDamageDoesNothing() {
        Player player = player(PlayerCharacter.MALE);
        assertFalse(player.takeDamage(0, 0));
        assertFalse(player.takeDamage(-10, 0));
        assertEquals(100, player.health().current());
        assertFalse(player.health().isInvulnerable());
    }

    @ParameterizedTest
    @EnumSource(PlayerCharacter.class)
    void hitInTheAirReactsAfterLanding(PlayerCharacter chosen) {
        Player player = player(chosen);
        run(player, JUMP, 1);
        run(player, PlayerIntent.NONE, 10);
        player.takeDamage(25, 1100);
        assertEquals(PlayerState.JUMP, player.getCurrentState());
        int frames = 0;
        while (player.getY() < GROUND && frames++ < 200) {
            run(player, PlayerIntent.NONE, 1);
        }
        assertEquals(PlayerState.HURT, player.getCurrentState());
        run(player, PlayerIntent.NONE, 20);
        assertEquals(PlayerState.IDLE, player.getCurrentState());
    }

    @Test
    void deathInTheAirFallsFirstThenPlays() {
        Player player = player(PlayerCharacter.FEMALE);
        run(player, JUMP, 1);
        player.takeDamage(100, 1100);
        assertEquals(PlayerState.JUMP, player.getCurrentState());
        run(player, PlayerIntent.NONE, 60);
        assertEquals(GROUND, player.getY());
        assertEquals(PlayerState.DEATH, player.getCurrentState());
    }

    @ParameterizedTest
    @EnumSource(PlayerCharacter.class)
    void bothHurtAnimationsFillTheSameReactionTime(PlayerCharacter chosen) {
        Player player = player(chosen);
        player.takeDamage(25, 0);
        run(player, PlayerIntent.NONE, 17);
        assertEquals(player.getCurrentFrameCount() - 1, player.getCurrentFrameIndex());
    }

    @ParameterizedTest
    @EnumSource(PlayerCharacter.class)
    void blinksOnlyWhileInvulnerableAndAlive(PlayerCharacter chosen) {
        Player player = player(chosen);
        player.takeDamage(25, 0);
        boolean hidden = false;
        for (int i = 0; i < 60; i++) {
            run(player, PlayerIntent.NONE, 1);
            hidden |= !player.isVisible();
        }
        assertTrue(hidden);
        assertTrue(player.isVisible());
        player.takeDamage(100, 0);
        for (int i = 0; i < 60; i++) {
            run(player, PlayerIntent.NONE, 1);
            assertTrue(player.isVisible(), "a dead player never blinks");
        }
    }

    @ParameterizedTest
    @EnumSource(PlayerCharacter.class)
    void theHurtReactionIsNeverHiddenByTheBlink(PlayerCharacter chosen) {
        Player player = player(chosen);
        player.takeDamage(25, 0);
        for (int i = 0; i < 17; i++) {
            run(player, PlayerIntent.NONE, 1);
            assertTrue(player.isVisible());
        }
    }

    @Test
    void crouchStopsMovementAndShrinksTheHitbox() {
        Player player = crouchTestPlayer();
        run(player, RIGHT, 30);
        run(player, new PlayerIntent(1, true, true), 1);
        double x = player.getX();
        run(player, new PlayerIntent(1, true, true), 40);
        assertEquals(PlayerState.CROUCH, player.getCurrentState());
        assertEquals(x, player.getX());
        assertEquals(GROUND, player.getY());
        assertEquals(104, player.hitbox().height());
        assertEquals(GROUND, player.hitbox().y() + player.hitbox().height());
        assertEquals(player.getCurrentFrameCount() - 1, player.getCurrentFrameIndex());
    }

    @Test
    void releasingCrouchStandsUpByPlayingBackwards() {
        Player player = crouchTestPlayer();
        run(player, CROUCH, 40);
        int lowest = player.getCurrentFrameIndex();
        run(player, PlayerIntent.NONE, 12);
        assertEquals(PlayerState.IDLE, player.getCurrentState());
        assertEquals(PlayerState.CROUCH, player.getShownAnimation());
        assertTrue(player.getCurrentFrameIndex() < lowest);
        assertEquals(132, player.hitbox().height());
        run(player, PlayerIntent.NONE, 60);
        assertEquals(PlayerState.IDLE, player.getShownAnimation());
        assertEquals(GROUND, player.getY());
    }

    @Test
    void crouchingAgainHalfWayUpGoesBackDown() {
        Player player = crouchTestPlayer();
        run(player, CROUCH, 40);
        int lowest = player.getCurrentFrameIndex();
        run(player, PlayerIntent.NONE, 15);
        run(player, CROUCH, 40);
        assertEquals(PlayerState.CROUCH, player.getShownAnimation());
        assertEquals(lowest, player.getCurrentFrameIndex());
    }

    @Test
    void crouchInTheAirWaitsForLanding() {
        Player player = crouchTestPlayer();
        run(player, JUMP, 1);
        run(player, CROUCH, 5);
        assertEquals(PlayerState.JUMP, player.getCurrentState());
        run(player, CROUCH, 60);
        assertEquals(PlayerState.CROUCH, player.getCurrentState());
    }

    @Test
    void hitWhileCrouchingStandsTheHitboxUp() {
        Player player = crouchTestPlayer();
        run(player, CROUCH, 40);
        player.takeDamage(25, 0);
        assertEquals(PlayerState.HURT, player.getCurrentState());
        assertEquals(132, player.hitbox().height());
    }

    @ParameterizedTest
    @EnumSource(PlayerCharacter.class)
    void crouchIsDisabledForBothCharacters(PlayerCharacter chosen) {
        Player player = player(chosen);
        assertFalse(player.canCrouch());
        run(player, CROUCH, 40);
        assertEquals(PlayerState.IDLE, player.getCurrentState());
        assertEquals(132, player.hitbox().height());
        double x = player.getX();
        run(player, new PlayerIntent(1, false, true), 30);
        assertTrue(player.getX() > x, "movement is unaffected while the key is held");
    }

    @Test
    void missingCrouchArtIsIgnoredWithoutError() {
        PlayerRules r = PlayerRules.SURVIVOR;
        PlayerRules on = new PlayerRules(r.maxHealth(), r.hurtSeconds(), r.invulnerabilitySeconds(),
                r.knockbackSpeed(), r.deathHoldSeconds(), r.deathClearance(), r.standingWidth(),
                r.standingHeight(), r.crouchHeight(), true, r.crouchAtlas());
        Player player = new Player(PlayerConfiguration.forCharacter(PlayerCharacter.MALE).withRules(on),
                1000, GROUND);
        assertFalse(player.canCrouch());
        run(player, CROUCH, 10);
        assertEquals(PlayerState.IDLE, player.getCurrentState());
    }

    @Test
    void armedCrouchArtIsNeverTheGameplayCrouch() {
        assertNotEquals("player_crouch_atlas.json", PlayerRules.SURVIVOR.crouchAtlas());
    }

    @Test
    void crouchCanOnlyBeEnabledWithUnarmedArtForBoth() {
        for (PlayerCharacter character : PlayerCharacter.values()) {
            PlayerConfiguration config = PlayerConfiguration.forCharacter(character);
            String path = config.getAtlasBasePath() + config.rules().crouchAtlas();
            assertTrue(!config.rules().crouchEnabled() || PlayerDamageTest.class.getResource(path) != null,
                    "crouch enabled without " + path);
        }
    }

    @Test
    void bothCharactersShareEveryRuleAndHitbox() {
        assertEquals(PlayerConfiguration.forCharacter(PlayerCharacter.MALE).rules(),
                PlayerConfiguration.forCharacter(PlayerCharacter.FEMALE).rules());
        assertEquals(player(PlayerCharacter.MALE).hitbox(), player(PlayerCharacter.FEMALE).hitbox());
    }

    @Test
    void statePriority() {
        assertEquals(PlayerState.JUMP, PlayerStateMachine.resolve(true, true, false, true, true));
        assertEquals(PlayerState.DEATH, PlayerStateMachine.resolve(true, true, true, true, true));
        assertEquals(PlayerState.HURT, PlayerStateMachine.resolve(false, true, true, true, true));
        assertEquals(PlayerState.CROUCH, PlayerStateMachine.resolve(false, false, true, true, true));
        assertEquals(PlayerState.RUN, PlayerStateMachine.resolve(false, false, true, false, true));
        assertEquals(PlayerState.IDLE, PlayerStateMachine.resolve(false, false, true, false, false));
    }

    @Test
    void hitboxesOverlapOnlyWhenTheyTouchInside() {
        Hitbox box = new Hitbox(0, 0, 10, 10);
        assertTrue(box.intersects(new Hitbox(9, 9, 5, 5)));
        assertFalse(box.intersects(new Hitbox(10, 0, 5, 5)));
    }
}
