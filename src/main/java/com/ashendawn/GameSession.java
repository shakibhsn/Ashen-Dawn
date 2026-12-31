package com.ashendawn;

import com.ashendawn.assets.AssetManager;
import com.ashendawn.combat.PracticeTarget;
import com.ashendawn.combat.ProjectileSystem;
import com.ashendawn.combat.Shot;
import com.ashendawn.combat.Target;
import com.ashendawn.combat.WeaponIntent;
import com.ashendawn.combat.WeaponPickup;
import com.ashendawn.combat.WeaponType;
import com.ashendawn.level.Camera;
import com.ashendawn.level.Level01;
import com.ashendawn.level.LevelDefinition;
import com.ashendawn.player.Hitbox;
import com.ashendawn.player.Player;
import com.ashendawn.player.PlayerCharacter;
import com.ashendawn.player.PlayerIntent;
import javafx.scene.input.KeyCode;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Game state without any drawing: character selection, then gameplay with exactly one player, then Game Over.
 * The character can never change during play; a new choice is only possible after Game Over.
 */
public final class GameSession {
    static final double PLAYER_MARGIN_X = 48.0;
    static final double PLAYER_START_X = 240.0;
    static final int DEBUG_DAMAGE = 25;
    static final int DEBUG_TARGET_HEALTH = 100;
    static final double DEBUG_TARGET_DISTANCE = 320;
    static final double DEBUG_PICKUP_DISTANCE = 140;

    private enum Screen { SELECTION, PLAYING, GAME_OVER }

    private final InputManager input = new InputManager();
    private final CharacterSelection selection = new CharacterSelection();
    private final LevelDefinition level;
    private final Camera camera;
    private Player player;
    private final ProjectileSystem projectiles = new ProjectileSystem();
    private final List<Target> targets = new ArrayList<>();
    private final List<WeaponPickup> pickups = new ArrayList<>();
    private int debugPickups;
    private final Predicate<WeaponType> pickupArt;
    private double levelSeconds;
    private boolean runDiagnosticMode;
    private final boolean debug;
    private Screen screen = Screen.SELECTION;
    private double deadSeconds;

    public GameSession() {
        this(DebugSettings.enabled());
    }

    GameSession(boolean debug) {
        this(debug, Level01.DEFINITION);
    }

    GameSession(boolean debug, LevelDefinition level) {
        this(debug, level, type -> AssetManager.resourceExists(WeaponPickup.imagePath(type)));
    }

    GameSession(boolean debug, LevelDefinition level, Predicate<WeaponType> pickupArt) {
        this.pickupArt = pickupArt;
        this.debug = debug;
        this.level = level;
        this.camera = new Camera(GameConfig.WIDTH, level.width());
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

    public ProjectileSystem projectiles() {
        return projectiles;
    }

    public List<Target> targets() {
        return Collections.unmodifiableList(targets);
    }

    /** Puts something in the level that shots can hit. */
    public void addTarget(Target target) {
        targets.add(target);
    }

    /** Weapon pickups still lying in the level. */
    public List<WeaponPickup> pickups() {
        return Collections.unmodifiableList(pickups);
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
        // a new player brings a new weapon inventory, with full magazines and starting reserves
        player = new Player(selection.selected().orElseThrow(), PLAYER_START_X, GameConfig.GROUND_Y);
        projectiles.clear();
        targets.clear();
        pickups.clear();
        // without art a pickup would be invisible, so only debug mode (which outlines it) keeps it
        level.weaponPickups().stream()
                .filter(pickup -> debug || pickupArt.test(pickup.type()))
                .forEach(pickups::add);
        debugPickups = 0;
        input.clearMouse();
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
        if (debug && input.consumeJustPressed(KeyCode.F5)) {
            // every weapon this survivor can use; pressing again adds ammunition
            for (WeaponType type : WeaponType.values()) {
                player.weapons().inventory().give(type);
            }
        }
        if (debug && input.consumeJustPressed(KeyCode.F6)) {
            double x = player.getX() + (player.isFacingRight() ? 1 : -1) * DEBUG_TARGET_DISTANCE;
            addTarget(new PracticeTarget(new Hitbox(x - 30, GameConfig.GROUND_Y - 132, 60, 132),
                    DEBUG_TARGET_HEALTH));
        }
        if (debug && input.consumeJustPressed(KeyCode.F7)) {
            // SMG, shotgun and rifle in turn, placed just ahead so they have to be walked into
            WeaponType[] types = WeaponType.values();
            WeaponType type = types[1 + debugPickups++ % (types.length - 1)];
            double x = player.getX() + (player.isFacingRight() ? 1 : -1) * DEBUG_PICKUP_DISTANCE;
            pickups.add(new WeaponPickup(type, x));
        }
        Optional<Shot> shot = Optional.empty();
        // a hit or death needs the normal update, so the diagnostic pauses while either is in progress
        if (runDiagnosticMode && !player.health().isDead() && !player.health().isInvulnerable()) {
            player.updateStationaryRunDiagnostic(deltaSeconds);
        } else {
            shot = player.update(deltaSeconds, readIntent(), readWeaponIntent(), GameConfig.GROUND_Y,
                    PLAYER_MARGIN_X, level.width() - PLAYER_MARGIN_X);
        }
        collectPickups();
        projectiles.update(deltaSeconds, targets, level.width());
        shot.ifPresent(projectiles::spawn);   // added after moving, so it is first seen at the muzzle
        targets.removeIf(target -> !target.isAlive());
        camera.follow(player.getX());

        if (player.isDeathAnimationFinished()) {
            deadSeconds += deltaSeconds;
            if (deadSeconds >= player.getConfiguration().rules().deathHoldSeconds()) {
                screen = Screen.GAME_OVER;
                projectiles.clear();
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

    /** A pickup that gives nothing (wrong survivor, or ammunition already full) stays where it is. */
    private void collectPickups() {
        if (player.health().isDead()) {
            return;
        }
        pickups.removeIf(pickup -> player.hitbox().intersects(pickup.bounds(GameConfig.GROUND_Y))
                && player.weapons().collect(pickup.type()));
    }

    private WeaponIntent readWeaponIntent() {
        // consume both, so neither press is left over for a later frame
        boolean pressed = input.consumeJustPressed(KeyCode.J) | input.consumeMouseJustPressed();
        boolean held = input.isDown(KeyCode.J) || input.isMouseDown();
        return new WeaponIntent(pressed, held,
                input.consumeJustPressed(KeyCode.R), input.consumeJustPressed(KeyCode.Q));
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
        projectiles.clear();
        targets.clear();
        pickups.clear();
        levelSeconds = 0;
        deadSeconds = 0;
        runDiagnosticMode = false;
    }
}
