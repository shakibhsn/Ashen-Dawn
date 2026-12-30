package com.ashendawn;

import com.ashendawn.player.Player;
import com.ashendawn.player.PlayerCharacter;
import com.ashendawn.player.PlayerState;
import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameSessionTest {
    private static final double FRAME = 1.0 / 60.0;
    private final GameSession session = new GameSession();

    private void tap(KeyCode key) {
        session.input().press(key);
        session.update(FRAME);
        session.input().release(key);
    }

    private void run(int frames) {
        for (int i = 0; i < frames; i++) {
            session.update(FRAME);
        }
    }

    private Player start(PlayerCharacter character) {
        session.selection().select(character);
        session.startGame();
        return session.player();
    }

    @Test
    void enterDoesNothingUntilACharacterIsChosen() {
        tap(KeyCode.ENTER);
        assertFalse(session.isPlaying());
        assertNull(session.player());
    }

    @Test
    void keyboardChoiceCarriesIntoGameplay() {
        tap(KeyCode.LEFT);
        tap(KeyCode.ENTER);
        assertEquals(PlayerCharacter.MALE, session.player().getConfiguration().getCharacter());
    }

    @Test
    void mouseChoiceCarriesIntoGameplay() {
        session.click(850, 360);   // female card
        session.click(640, 640);   // Start Game
        assertEquals(PlayerCharacter.FEMALE, session.player().getConfiguration().getCharacter());
    }

    @Test
    void startButtonIsDisabledWithoutAChoice() {
        session.click(640, 640);
        assertFalse(session.isPlaying());
    }

    @ParameterizedTest
    @EnumSource(PlayerCharacter.class)
    void nothingChangesTheCharacterDuringGameplay(PlayerCharacter chosen) {
        Player player = start(chosen);
        for (KeyCode key : new KeyCode[]{KeyCode.DIGIT1, KeyCode.DIGIT2, KeyCode.NUMPAD1, KeyCode.NUMPAD2,
                KeyCode.C, KeyCode.LEFT, KeyCode.ENTER}) {
            tap(key);
        }
        session.click(430, 360);
        session.click(850, 360);
        session.click(640, 640);
        tap(KeyCode.F3);
        tap(KeyCode.DIGIT1);
        tap(KeyCode.C);
        assertSame(player, session.player());
        assertEquals(chosen, player.getConfiguration().getCharacter());
    }

    @ParameterizedTest
    @EnumSource(PlayerCharacter.class)
    void movesRunsAndStops(PlayerCharacter chosen) {
        Player player = start(chosen);
        double startX = player.getX();
        session.input().press(KeyCode.D);
        run(30);
        assertTrue(player.getX() > startX);
        assertEquals(PlayerState.RUN, player.getCurrentState());
        session.input().release(KeyCode.D);
        run(30);
        assertEquals(PlayerState.IDLE, player.getCurrentState());
    }

    @ParameterizedTest
    @EnumSource(PlayerCharacter.class)
    void holdingSpaceJumpsOnlyOnce(PlayerCharacter chosen) {
        Player player = start(chosen);
        session.input().press(KeyCode.SPACE);
        run(1);
        assertTrue(player.getY() < GameConfig.GROUND_Y);
        run(120);                  // long enough to land, with Space still held
        assertEquals(GameConfig.GROUND_Y, player.getY());
        session.input().release(KeyCode.SPACE);
        tap(KeyCode.SPACE);
        assertTrue(player.getY() < GameConfig.GROUND_Y);
    }

    @Test
    void jumpPressedInTheAirIsNotSavedForLanding() {
        Player player = start(PlayerCharacter.MALE);
        tap(KeyCode.SPACE);
        run(10);
        tap(KeyCode.SPACE);
        run(120);
        assertEquals(GameConfig.GROUND_Y, player.getY());
    }

    @Test
    void releasingAllKeysStopsTheRunner() {
        Player player = start(PlayerCharacter.FEMALE);
        session.input().press(KeyCode.D);
        run(30);
        session.input().releaseAll();
        run(30);
        double restingX = player.getX();
        run(30);
        assertEquals(restingX, player.getX());
    }
}
