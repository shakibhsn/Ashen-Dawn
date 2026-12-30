package com.ashendawn;

import com.ashendawn.player.Player;
import com.ashendawn.player.PlayerCharacter;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

/** Owns the window, the input manager, and the Phase 2 player scene. */
public final class Game {
    private static final double PLAYER_MARGIN_X = 48.0;

    private final InputManager input = new InputManager();
    private GraphicsContext graphics;
    private Player player;
    private boolean runDiagnosticMode = false;

    public void start(Stage stage) {
        Canvas canvas = new Canvas(GameConfig.WIDTH, GameConfig.HEIGHT);
        graphics = canvas.getGraphicsContext2D();
        player = new Player(PlayerCharacter.FEMALE, GameConfig.WIDTH / 2.0, GameConfig.GROUND_Y);

        StackPane root = new StackPane(canvas);
        Scene scene = new Scene(root, GameConfig.WIDTH, GameConfig.HEIGHT);
        input.attach(scene);

        stage.setTitle(GameConfig.TITLE);
        stage.setResizable(false);
        stage.setScene(scene);
        stage.show();

        new GameLoop(this).start();
    }

    public void update(double deltaSeconds) {
        if (input.consumeJustPressed(KeyCode.F3)) {
            runDiagnosticMode = !runDiagnosticMode;
        }
        if (runDiagnosticMode) {
            player.updateStationaryRunDiagnostic(deltaSeconds, input);
        } else {
            player.update(deltaSeconds, input, GameConfig.GROUND_Y, PLAYER_MARGIN_X, GameConfig.WIDTH - PLAYER_MARGIN_X);
        }
    }

    public void render() {
        graphics.setFill(Color.web("#141820"));
        graphics.fillRect(0, 0, GameConfig.WIDTH, GameConfig.GROUND_Y);
        graphics.setFill(Color.web("#232A36"));
        graphics.fillRect(0, GameConfig.GROUND_Y, GameConfig.WIDTH, GameConfig.HEIGHT - GameConfig.GROUND_Y);
        graphics.setStroke(Color.web("#3B4659"));
        graphics.setLineWidth(2);
        graphics.strokeLine(0, GameConfig.GROUND_Y, GameConfig.WIDTH, GameConfig.GROUND_Y);

        player.render(graphics);

        graphics.setFill(Color.web("#E0E6ED"));
        graphics.setFont(Font.font(24));
        graphics.fillText(GameConfig.TITLE, 32, 46);
        graphics.setFont(Font.font(15));
        graphics.setFill(Color.web("#9AA5B1"));
        String modeLabel = runDiagnosticMode ? "DIAGNOSTIC STATIONARY RUN (F3 to exit)" : "A/D or Left/Right: Move | Space: Jump | F3: Run Diagnostic";
        graphics.fillText(
                modeLabel + "   |   1/2 or C: Switch   |   "
                        + player.getConfiguration().getDisplayName()
                        + " (" + player.getCurrentState()
                        + " frame " + player.getCurrentFrameIndex() + "/" + (player.getCurrentFrameCount() - 1) + ")",
                32,
                74
        );
    }
}
