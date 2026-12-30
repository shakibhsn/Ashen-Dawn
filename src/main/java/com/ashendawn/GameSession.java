package com.ashendawn;

import com.ashendawn.level.Camera;
import com.ashendawn.level.Level01;
import com.ashendawn.level.LevelDefinition;
import com.ashendawn.player.Player;
import com.ashendawn.player.PlayerCharacter;
import javafx.scene.input.KeyCode;

/**
 * Game state without any drawing: first the character selection, then gameplay with exactly one player.
 * There is deliberately no way back to selection and no way to change character once play has started.
 */
public final class GameSession {
    static final double PLAYER_MARGIN_X = 48.0;
    static final double PLAYER_START_X = 240.0;

    private final InputManager input = new InputManager();
    private final CharacterSelection selection = new CharacterSelection();
    private final LevelDefinition level = Level01.DEFINITION;
    private final Camera camera = new Camera(GameConfig.WIDTH, level.width());
    private Player player;
    private double levelSeconds;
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

    public LevelDefinition level() {
        return level;
    }

    public Camera camera() {
        return camera;
    }

    /** Time spent in the level, used to animate effects. */
    public double levelSeconds() {
        return levelSeconds;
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
        player = new Player(selection.selected().orElseThrow(), PLAYER_START_X, GameConfig.GROUND_Y);
        camera.follow(player.getX());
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
        levelSeconds += deltaSeconds;
        if (input.consumeJustPressed(KeyCode.F3)) {
            runDiagnosticMode = !runDiagnosticMode;
        }
        if (runDiagnosticMode) {
            player.updateStationaryRunDiagnostic(deltaSeconds);
        } else {
            player.update(deltaSeconds, input, GameConfig.GROUND_Y, PLAYER_MARGIN_X, level.width() - PLAYER_MARGIN_X);
        }
        camera.follow(player.getX());
    }
}
