package com.ashendawn;

import com.ashendawn.assets.AssetManager;
import com.ashendawn.combat.MuzzleFlashRenderer;
import com.ashendawn.combat.PickupArt;
import com.ashendawn.combat.PracticeTarget;
import com.ashendawn.combat.Projectile;
import com.ashendawn.combat.Target;
import com.ashendawn.combat.WeaponPickup;
import com.ashendawn.combat.WeaponRig;
import com.ashendawn.combat.WeaponState;
import com.ashendawn.combat.WeaponType;
import com.ashendawn.level.LevelAssets;
import com.ashendawn.level.LevelRenderer;
import com.ashendawn.player.Hitbox;
import com.ashendawn.player.Player;
import com.ashendawn.player.PlayerCharacter;
import com.ashendawn.player.PlayerConfiguration;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

/** Owns the window and draws whatever the game session is currently showing. */
public final class Game {
    private static final double GLOW_PERIOD_SECONDS = 1.8;
    private final GameSession session = new GameSession();
    private final List<String> assetProblems = new ArrayList<>();
    private CharacterSelectScreen selectScreen;
    private LevelRenderer levelRenderer;
    private GraphicsContext graphics;

    public void start(Stage stage) {
        Canvas canvas = new Canvas(GameConfig.WIDTH, GameConfig.HEIGHT);
        graphics = canvas.getGraphicsContext2D();
        loadAssets();
        canvas.setOnMouseClicked(event -> {
            if (assetProblems.isEmpty()) {
                session.click(event.getX(), event.getY());
            }
        });

        canvas.setOnMousePressed(event -> {
            if (event.getButton() == MouseButton.PRIMARY) {
                session.input().pressMouse();
            }
        });
        canvas.setOnMouseReleased(event -> {
            if (event.getButton() == MouseButton.PRIMARY) {
                session.input().releaseMouse();
            }
        });

        StackPane root = new StackPane(canvas);
        Scene scene = new Scene(root, GameConfig.WIDTH, GameConfig.HEIGHT);
        session.input().attach(scene);
        stage.focusedProperty().addListener((property, wasFocused, isFocused) -> {
            if (!isFocused) {
                session.input().releaseAll();
            }
        });

        stage.setTitle(GameConfig.TITLE);
        stage.setResizable(false);
        stage.setScene(scene);
        stage.show();

        new GameLoop(this).start();
    }

    /** Loads everything up front, so a missing file is reported before play rather than during it. */
    private void loadAssets() {
        LevelAssets levelAssets = LevelAssets.load(session.level());
        assetProblems.addAll(levelAssets.problems());
        try {
            selectScreen = new CharacterSelectScreen();   // also loads both survivors' animations
        } catch (IllegalStateException exception) {
            assetProblems.add(exception.getMessage());
        }
        try {
            loadWeaponArt();
        } catch (IllegalStateException | IllegalArgumentException exception) {
            assetProblems.add(exception.getMessage());
        }
        levelRenderer = new LevelRenderer(session.level(), levelAssets);
    }

    private void loadWeaponArt() {
        AssetManager.getImage(MuzzleFlashRenderer.IMAGE);
        for (WeaponType type : WeaponType.values()) {
            if (AssetManager.resourceExists(WeaponPickup.imagePath(type))) {
                PickupArt.of(type);
            }
        }
        for (PlayerCharacter character : PlayerCharacter.values()) {
            WeaponRig rig = new WeaponRig(PlayerConfiguration.forCharacter(character));
            for (WeaponType type : WeaponType.values()) {
                rig.arm(type).ifPresent(arm -> AssetManager.getImage(arm.imagePath()));
            }
        }
    }

    public void update(double deltaSeconds) {
        if (!assetProblems.isEmpty()) {
            return;
        }
        if (session.isSelecting()) {
            selectScreen.update(deltaSeconds);
        }
        session.update(deltaSeconds);
    }

    public void render() {
        if (!assetProblems.isEmpty()) {
            renderAssetProblems();
        } else if (session.isSelecting()) {
            selectScreen.render(graphics, session.selection());
        } else {
            renderGameplay(session.player());
            if (session.isGameOver()) {
                renderGameOver();
            }
        }
    }

    private void renderGameplay(Player player) {
        double cameraX = session.camera().x();
        double seconds = session.levelSeconds();
        levelRenderer.drawBehind(graphics, cameraX, seconds);
        graphics.save();
        graphics.translate(-cameraX, 0);
        renderPickups();
        player.render(graphics);
        renderTargets();
        renderProjectiles();
        graphics.restore();
        levelRenderer.drawInFront(graphics, cameraX, seconds);
        renderHud(player);
        renderAmmo(player);
    }

    /** Pickups use their art. One without art exists only in debug mode and is drawn as an outline. */
    private void renderPickups() {
        graphics.setStroke(Color.web("#7CE0A3"));
        graphics.setFill(Color.web("#7CE0A3"));
        graphics.setLineWidth(2);
        graphics.setLineDashes(6, 4);
        graphics.setFont(Font.font(14));
        for (WeaponPickup pickup : session.pickups()) {
            Hitbox box = pickup.bounds(GameConfig.GROUND_Y);
            if (AssetManager.resourceExists(WeaponPickup.imagePath(pickup.type()))) {
                PickupArt art = PickupArt.of(pickup.type());
                graphics.save();
                graphics.setEffect(pickupGlow(session.levelSeconds()));
                graphics.drawImage(art.image(), pickup.x() + art.offsetX(), GameConfig.GROUND_Y + art.offsetY());
                graphics.restore();
            } else {
                graphics.strokeRect(box.x(), box.y(), box.width(), box.height());
                graphics.fillText(pickup.type().name(), box.x(), box.y() - 6);
            }
        }
        graphics.setLineDashes();
    }

    /** A soft warm halo around the gun's outline that slowly brightens and fades. */
    private static DropShadow pickupGlow(double seconds) {
        double pulse = 0.5 + 0.5 * Math.sin(2 * Math.PI * seconds / GLOW_PERIOD_SECONDS);
        DropShadow glow = new DropShadow(9 + 5 * pulse, Color.web("#FFE08A", 0.65 + 0.35 * pulse));
        glow.setSpread(0.45);
        return glow;
    }

    /** Practice targets only exist in debug mode, so they are drawn as plain outlines. */
    private void renderTargets() {
        graphics.setStroke(Color.web("#FFD166"));
        graphics.setLineWidth(2);
        graphics.setFill(Color.web("#FFD166"));
        graphics.setFont(Font.font(16));
        for (Target target : session.targets()) {
            Hitbox box = target.bounds();
            graphics.strokeRect(box.x(), box.y(), box.width(), box.height());
            if (target instanceof PracticeTarget practice) {
                graphics.fillText("HP " + practice.health(), box.x(), box.y() - 6);
            }
        }
    }

    /** A short bright streak behind each shot, never longer than the distance it has flown. */
    private void renderProjectiles() {
        graphics.setStroke(Color.web("#FFE9A8"));
        graphics.setLineWidth(2);
        for (Projectile p : session.projectiles().live()) {
            double length = Math.min(22, p.travelled());
            graphics.strokeLine(p.x() - p.directionX() * length, p.y() - p.directionY() * length, p.x(), p.y());
        }
    }

    private void renderAmmo(Player player) {
        WeaponState weapon = player.weapons().inventory().equipped();
        double left = GameConfig.WIDTH - 236;
        graphics.setFill(Color.web("#0B0E14", 0.65));
        graphics.fillRoundRect(left, 14, 220, 74, 10, 10);
        graphics.setFill(Color.web("#C3CBD5"));
        graphics.setFont(Font.font(15));
        graphics.fillText(weapon.definition().type().name(), left + 14, 36);
        boolean empty = weapon.magazine() == 0;
        graphics.setFill(Color.web(empty ? "#FF8A8A" : "#E0E6ED"));
        graphics.setFont(Font.font("System", FontWeight.BOLD, 30));
        graphics.fillText(weapon.magazine() + " / " + weapon.reserve(), left + 14, 68);
        graphics.setFont(Font.font(14));
        if (player.weapons().isReloading()) {
            graphics.fillText("RELOADING", left + 130, 36);
            graphics.fillRect(left + 14, 76, 192 * player.weapons().reloadProgress(), 6);
        } else if (empty) {
            graphics.fillText(weapon.reserve() > 0 ? "R: reload" : "NO AMMO", left + 130, 36);
        }
    }

    private void renderHud(Player player) {
        graphics.setFill(Color.web("#0B0E14", 0.65));   // keeps the text readable against the bright sky
        graphics.fillRoundRect(16, 14, 900, 74, 10, 10);
        graphics.setFill(Color.web("#E0E6ED"));
        graphics.setFont(Font.font(24));
        graphics.fillText(GameConfig.TITLE, 32, 46);
        graphics.setFont(Font.font(20));   // temporary text display until the HUD phase
        graphics.fillText("HP " + player.health().current() + " / " + player.health().max()
                + (session.isDebug() ? "     DEBUG: F4 damage, F5 all weapons, F6 target, F7 pickup" : ""), 250, 46);
        graphics.setFont(Font.font(15));
        graphics.setFill(Color.web("#C3CBD5"));
        String modeLabel = session.isRunDiagnosticMode()
                ? "DIAGNOSTIC STATIONARY RUN (F3 to exit)"
                : "A/D: Move | S: Crouch | Space: Jump | J/Click: Fire | R: Reload | Q: Switch | F3: Diagnostic";
        graphics.fillText(
                modeLabel + "   |   "
                        + player.getConfiguration().getDisplayName()
                        + " (" + player.getCurrentState()
                        + " frame " + player.getCurrentFrameIndex() + "/" + (player.getCurrentFrameCount() - 1) + ")",
                32,
                74
        );
    }

    private void renderGameOver() {
        graphics.setFill(Color.web("#0B0E14", 0.65));
        graphics.fillRect(0, 0, GameConfig.WIDTH, GameConfig.HEIGHT);
        graphics.save();
        graphics.setTextAlign(TextAlignment.CENTER);
        graphics.setFill(Color.web("#E0E6ED"));
        graphics.setFont(Font.font("System", FontWeight.BOLD, 64));
        graphics.fillText("GAME OVER", GameConfig.WIDTH / 2.0, 320);
        graphics.setFont(Font.font(20));
        graphics.fillText("Press Enter to return to character selection", GameConfig.WIDTH / 2.0, 372);
        graphics.restore();
    }

    private void renderAssetProblems() {
        graphics.setFill(Color.web("#141820"));
        graphics.fillRect(0, 0, GameConfig.WIDTH, GameConfig.HEIGHT);
        graphics.setFill(Color.web("#FF8A8A"));
        graphics.setFont(Font.font(26));
        graphics.fillText("The game cannot start: " + assetProblems.size() + " asset problem(s)", 40, 60);
        graphics.setFont(Font.font("Monospaced", 14));
        for (int i = 0; i < assetProblems.size(); i++) {
            graphics.fillText(assetProblems.get(i), 40, 100 + i * 22);
        }
    }
}
