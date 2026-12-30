package com.ashendawn;

import com.ashendawn.player.Player;
import com.ashendawn.player.PlayerCharacter;
import javafx.scene.input.KeyCode;

/**
 * Game state without any drawing: first the character selection, then gameplay with exactly one player.
 * There is deliberately no way back to selection and no way to change character once play has started.
 */
public final class GameSession {
    private static final double PLAYER_MARGIN_X = 48.0;

    private final InputManager input = new InputManager();
    private final CharacterSelection selection = new CharacterSelection();
    private Player player;
    private boolean runDiagnosticMode;

    public InputManager input() {
        return input;
    }

    public CharacterSelection selection() {
        return selection;
    }

    /** The only playable character in the game, or {@code null} while still selecting. */
    public Player player() {
        return player;
    }

    public boolean isPlaying() {
        return player != null;
    }

    public boolean isRunDiagnosticMode() {
        return runDiagnosticMode;
    }

    public void update(double deltaSeconds) {
        if (isPlaying()) {
            updateGameplay(deltaSeconds);
        } else {
            updateSelection();
        }
        input.endFrame();
    }

    /** Handles a mouse click at canvas coordinates. Only the selection screen uses the mouse. */
    public void click(double x, double y) {
        if (isPlaying()) {
            return;
        }
        CharacterSelectScreen.cardAt(x, y).ifPresent(selection::select);
        if (CharacterSelectScreen.isStartButton(x, y)) {
            startGame();
        }
    }

    public void startGame() {
        if (isPlaying() || !selection.canStart()) {
            return;
        }
        player = new Player(selection.selected().orElseThrow(), GameConfig.WIDTH / 2.0, GameConfig.GROUND_Y);
    }

    private void updateSelection() {
        // The male card is on the left and the female card on the right.
        if (input.consumeJustPressed(KeyCode.LEFT) || input.consumeJustPressed(KeyCode.A)) {
            selection.select(PlayerCharacter.MALE);
        }
        if (input.consumeJustPressed(KeyCode.RIGHT) || input.consumeJustPressed(KeyCode.D)) {
            selection.select(PlayerCharacter.FEMALE);
        }
        if (input.consumeJustPressed(KeyCode.ENTER)) {
            startGame();
        }
    }

    private void updateGameplay(double deltaSeconds) {
        if (input.consumeJustPressed(KeyCode.F3)) {
            runDiagnosticMode = !runDiagnosticMode;
        }
        if (runDiagnosticMode) {
            player.updateStationaryRunDiagnostic(deltaSeconds);
        } else {
            player.update(deltaSeconds, input, GameConfig.GROUND_Y, PLAYER_MARGIN_X, GameConfig.WIDTH - PLAYER_MARGIN_X);
        }
    }
}
