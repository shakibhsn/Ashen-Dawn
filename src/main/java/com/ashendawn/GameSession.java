package com.ashendawn;

import com.ashendawn.level.Camera;
import com.ashendawn.level.Level01;
import com.ashendawn.level.LevelDefinition;
import com.ashendawn.player.Player;
import com.ashendawn.player.PlayerCharacter;
import com.ashendawn.player.PlayerIntent;
import javafx.scene.input.KeyCode;

/**
 * Game state without any drawing: character selection, then gameplay with exactly one player, then Game Over.
 * The character can never change during play; a new choice is only possible after Game Over.
 */
public final class GameSession {
    static final double PLAYER_MARGIN_X = 48.0;
    static final double PLAYER_START_X = 240.0;
    static final int DEBUG_DAMAGE = 25;

    private enum Screen { SELECTION, PLAYING, GAME_OVER }

    private final InputManager input = new InputManager();
    private final CharacterSelection selection = new CharacterSelection();
    private final LevelDefinition level = Level01.DEFINITION;
    private final Camera camera = new Camera(GameConfig.WIDTH, level.width());
    private Player player;
    private double levelSeconds;
    private boolean runDiagnosticMode;
    private final boolean debug;
    private Screen screen = Screen.SELECTION;
    private double deadSeconds;

    public GameSession() {
        this(DebugSettings.enabled());
    }

    GameSession(boolean debug) {
        this.debug = debug;
    }

    public boolean isDebug() {
        return debug;
    }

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

    public boolean isSelecting() {
        return screen == Screen.SELECTION;
    }

    public boolean isPlaying() {
        return screen == Screen.PLAYING;
    }

    public boolean isGameOver() {
        return screen == Screen.GAME_OVER;
    }

    public boolean isRunDiagnosticMode() {
        return runDiagnosticMode;
    }

    public void update(double deltaSeconds) {
        switch (screen) {
            case SELECTION -> updateSelection();
            case PLAYING -> updateGameplay(deltaSeconds);
            case GAME_OVER -> updateGameOver(deltaSeconds);
        }
        input.endFrame();
    }

    /** Handles a mouse click at canvas coordinates. Only the selection screen uses the mouse. */
    public void click(double x, double y) {
        if (!isSelecting()) {
            return;
        }
        CharacterSelectScreen.cardAt(x, y).ifPresent(selection::select);
        if (CharacterSelectScreen.isStartButton(x, y)) {
            startGame();
        }
    }

    public void startGame() {
        if (!isSelecting() || !selection.canStart()) {
            return;
        }
        player = new Player(selection.selected().orElseThrow(), PLAYER_START_X, GameConfig.GROUND_Y);
        camera.follow(player.getX());
        screen = Screen.PLAYING;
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
        if (debug && input.consumeJustPressed(KeyCode.F4)) {
            // as if something just in front of the player hit it
            player.takeDamage(DEBUG_DAMAGE, player.getX() + (player.isFacingRight() ? 100 : -100));
        }
        // a hit or death needs the normal update, so the diagnostic pauses while either is in progress
        if (runDiagnosticMode && !player.health().isDead() && !player.health().isInvulnerable()) {
            player.updateStationaryRunDiagnostic(deltaSeconds);
        } else {
            player.update(deltaSeconds, readIntent(), GameConfig.GROUND_Y,
                    PLAYER_MARGIN_X, level.width() - PLAYER_MARGIN_X);
        }
        camera.follow(player.getX());

        if (player.isDeathAnimationFinished()) {
            deadSeconds += deltaSeconds;
            if (deadSeconds >= player.getConfiguration().rules().deathHoldSeconds()) {
                screen = Screen.GAME_OVER;
            }
        }
    }

    PlayerIntent readIntent() {
        int move = 0;
        if (input.isDown(KeyCode.A) || input.isDown(KeyCode.LEFT)) {
            move -= 1;
        }
        if (input.isDown(KeyCode.D) || input.isDown(KeyCode.RIGHT)) {
            move += 1;
        }
        // a jump needs a fresh press, so holding Space does not jump again on landing
        boolean jump = input.consumeJustPressed(KeyCode.SPACE);
        boolean crouch = input.isDown(KeyCode.S) || input.isDown(KeyCode.DOWN);
        return new PlayerIntent(move, jump, crouch);
    }

    private void updateGameOver(double deltaSeconds) {
        levelSeconds += deltaSeconds;
        if (input.consumeJustPressed(KeyCode.ENTER)) {
            returnToSelection();
        }
    }

    private void returnToSelection() {
        screen = Screen.SELECTION;
        player = null;
        selection.clear();
        input.releaseAll();
        levelSeconds = 0;
        deadSeconds = 0;
        runDiagnosticMode = false;
    }
}
