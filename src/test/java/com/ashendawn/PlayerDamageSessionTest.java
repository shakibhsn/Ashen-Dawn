package com.ashendawn;

import com.ashendawn.player.Player;
import com.ashendawn.player.PlayerCharacter;
import com.ashendawn.player.PlayerIntent;
import com.ashendawn.player.PlayerState;
import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Health, death, Game Over and debug damage, driven through the game session. */
class PlayerDamageSessionTest {
    private static final double FRAME = 1.0 / 60.0;
    private final GameSession session = new GameSession(true);

    private static Player start(GameSession game, PlayerCharacter character) {
        game.selection().select(character);
        game.startGame();
        return game.player();
    }

    private void run(int frames) {
        for (int i = 0; i < frames; i++) {
            session.update(FRAME);
        }
    }

    private void tap(KeyCode key) {
        session.input().press(key);
        session.update(FRAME);
        session.input().release(key);
    }

    /** Frames until Game Over, failing if it never comes. */
    private int runUntilGameOver() {
        for (int frames = 1; frames <= 600; frames++) {
            session.update(FRAME);
            if (session.isGameOver()) {
                return frames;
            }
        }
        throw new AssertionError("Game Over never appeared");
    }

    @ParameterizedTest
    @EnumSource(PlayerCharacter.class)
    void newGameStartsAtFullHealthAndIdle(PlayerCharacter chosen) {
        Player player = start(session, chosen);
        run(1);
        assertEquals(100, player.health().current());
        assertEquals(100, player.health().max());
        assertEquals(PlayerState.IDLE, player.getCurrentState());
        assertTrue(player.isVisible());
    }

    @ParameterizedTest
    @EnumSource(PlayerCharacter.class)
    void gameOverAppearsOneSecondAfterTheDeathAnimation(PlayerCharacter chosen) {
        Player player = start(session, chosen);
        player.takeDamage(100, player.getX() + 100);
        double seconds = runUntilGameOver() * FRAME;
        assertEquals(1.31 + 1.0, seconds, 0.05);
        assertTrue(player.isDeathAnimationFinished());
        assertEquals(player.getCurrentFrameCount() - 1, player.getCurrentFrameIndex());
        run(120);
        assertTrue(session.isGameOver(), "stays on Game Over until Enter");
        assertSame(player, session.player());
    }

    @Test
    void movementAndJumpDoNothingAfterDeath() {
        Player player = start(session, PlayerCharacter.MALE);
        player.takeDamage(100, player.getX() + 100);
        run(30);
        double x = player.getX();
        session.input().press(KeyCode.D);
        tap(KeyCode.SPACE);
        run(30);
        assertEquals(x, player.getX());
        assertEquals(GameConfig.GROUND_Y, player.getY());
        assertEquals(PlayerState.DEATH, player.getCurrentState());
    }

    @Test
    void enterDoesNotSkipTheDeathAnimation() {
        Player player = start(session, PlayerCharacter.FEMALE);
        player.takeDamage(100, 0);
        tap(KeyCode.ENTER);
        assertTrue(session.isPlaying());
        assertSame(player, session.player());
    }

    @ParameterizedTest
    @EnumSource(PlayerCharacter.class)
    void enterReturnsToSelectionAndEitherCharacterStartsFresh(PlayerCharacter first) {
        Player dead = start(session, first);
        dead.takeDamage(100, 0);
        runUntilGameOver();
        session.input().press(KeyCode.ENTER);
        session.update(FRAME);
        assertTrue(session.isSelecting());
        assertNull(session.player());
        assertTrue(session.selection().selected().isEmpty(), "nothing preselected");
        run(10);                                        // Enter still held
        assertTrue(session.isSelecting());

        PlayerCharacter other = first == PlayerCharacter.MALE ? PlayerCharacter.FEMALE : PlayerCharacter.MALE;
        tap(other == PlayerCharacter.MALE ? KeyCode.LEFT : KeyCode.RIGHT);
        tap(KeyCode.ENTER);
        assertNotSame(dead, session.player());
        assertEquals(other, session.player().getConfiguration().getCharacter());
        assertEquals(100, session.player().health().current());
        assertEquals(GameSession.PLAYER_START_X, session.player().getX(), 0.01);
        assertEquals(0, session.camera().x());
    }

    @ParameterizedTest
    @EnumSource(PlayerCharacter.class)
    void dyingAtEitherEndOfTheLevelKeepsTheBodyInside(PlayerCharacter chosen) {
        for (KeyCode direction : new KeyCode[]{KeyCode.A, KeyCode.D}) {
            GameSession game = new GameSession(false);
            Player player = start(game, chosen);
            game.input().press(direction);
            for (int i = 0; i < 1500; i++) {
                game.update(FRAME);
            }
            player.takeDamage(100, player.getX() + (direction == KeyCode.A ? 100 : -100));
            for (int i = 0; i < 90; i++) {
                game.update(FRAME);
            }
            // the widest death frame is 192px, anchored at its centre
            assertTrue(player.getX() - 96 >= 0, "left edge " + player.getX());
            assertTrue(player.getX() + 96 <= game.level().width(), "right edge " + player.getX());
        }
    }

    @Test
    void f4DamagesOnlyInDebugMode() {
        Player player = start(session, PlayerCharacter.MALE);
        double x = player.getX();
        tap(KeyCode.F4);
        assertEquals(75, player.health().current());
        run(30);
        assertTrue(player.getX() < x, "knocked away from a source in front");

        GameSession release = new GameSession(false);
        Player safe = start(release, PlayerCharacter.MALE);
        release.input().press(KeyCode.F4);
        release.update(FRAME);
        assertEquals(100, safe.health().current());
        assertFalse(release.isDebug());
    }

    @Test
    void debugIsOffUnlessAskedFor() {
        String previous = System.clearProperty("ashendawn.debug");
        try {
            boolean fromEnvironment = "true".equalsIgnoreCase(System.getenv("ASHENDAWN_DEBUG"));
            assertEquals(fromEnvironment, DebugSettings.enabled());
            System.setProperty("ashendawn.debug", "true");
            assertTrue(DebugSettings.enabled());
        } finally {
            if (previous == null) {
                System.clearProperty("ashendawn.debug");
            } else {
                System.setProperty("ashendawn.debug", previous);
            }
        }
    }

    @Test
    void repeatedDebugDamageIsBlockedByInvulnerability() {
        Player player = start(session, PlayerCharacter.FEMALE);
        for (int i = 0; i < 30; i++) {
            tap(KeyCode.F4);
        }
        assertEquals(75, player.health().current());
    }

    @Test
    void theRunDiagnosticDoesNotFreezeTheHitTimers() {
        Player player = start(session, PlayerCharacter.MALE);
        tap(KeyCode.F3);
        tap(KeyCode.F4);
        run(70);
        assertFalse(player.health().isInvulnerable());
        tap(KeyCode.F4);
        assertEquals(50, player.health().current());
    }

    @Test
    void losingFocusLetsGoOfCrouch() {
        start(session, PlayerCharacter.FEMALE);
        session.input().press(KeyCode.S);
        assertTrue(session.readIntent().crouch());
        session.input().releaseAll();   // what the window does when it loses focus
        assertEquals(PlayerIntent.NONE, session.readIntent());
    }
}
