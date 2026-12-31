package com.ashendawn;

import com.ashendawn.level.LevelAssets;
import com.ashendawn.level.LevelRenderer;
import com.ashendawn.player.Player;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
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
        levelRenderer = new LevelRenderer(session.level(), levelAssets);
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
        player.render(graphics);
        graphics.restore();
        levelRenderer.drawInFront(graphics, cameraX, seconds);
        renderHud(player);
    }

    private void renderHud(Player player) {
        graphics.setFill(Color.web("#0B0E14", 0.65));   // keeps the text readable against the bright sky
        graphics.fillRoundRect(16, 14, 900, 74, 10, 10);
        graphics.setFill(Color.web("#E0E6ED"));
        graphics.setFont(Font.font(24));
        graphics.fillText(GameConfig.TITLE, 32, 46);
        graphics.setFont(Font.font(20));   // temporary text display until the HUD phase
        graphics.fillText("HP " + player.health().current() + " / " + player.health().max()
                + (session.isDebug() ? "     DEBUG: F4 damage" : ""), 250, 46);
        graphics.setFont(Font.font(15));
        graphics.setFill(Color.web("#C3CBD5"));
        String modeLabel = session.isRunDiagnosticMode()
                ? "DIAGNOSTIC STATIONARY RUN (F3 to exit)"
                : "A/D or Left/Right: Move | S/Down: Crouch | Space: Jump | F3: Run Diagnostic";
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
