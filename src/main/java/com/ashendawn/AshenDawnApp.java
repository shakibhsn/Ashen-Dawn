package com.ashendawn;

import com.ashendawn.input.InputHandler;
import com.ashendawn.player.Player;
import com.ashendawn.player.PlayerCharacter;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

/**
 * Main JavaFX application class for ASHEN DAWN.
 * Runs the AnimationTimer game loop and delegates input, player updates, and rendering.
 */
public class AshenDawnApp extends Application {

    public static final int WINDOW_WIDTH = 1280;
    public static final int WINDOW_HEIGHT = 720;
    private static final double GROUND_Y = 580.0;
    private static final double PLAYER_MARGIN_X = 48.0;

    private static final Color SKY_COLOR = Color.web("#141820");
    private static final Color GROUND_COLOR = Color.web("#232A36");
    private static final Color GROUND_LINE_COLOR = Color.web("#3B4659");
    private static final Color TEXT_PRIMARY = Color.web("#E0E6ED");
    private static final Color TEXT_SECONDARY = Color.web("#9AA5B1");
    private static final Font TITLE_FONT = Font.font(24);
    private static final Font HINT_FONT = Font.font(15);

    @Override
    public void start(Stage stage) {
        Canvas canvas = new Canvas(WINDOW_WIDTH, WINDOW_HEIGHT);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        StackPane root = new StackPane(canvas);
        Scene scene = new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT);

        InputHandler inputHandler = new InputHandler();
        inputHandler.attach(scene);

        Player player = new Player(PlayerCharacter.FEMALE, WINDOW_WIDTH / 2.0, GROUND_Y);

        AnimationTimer gameLoop = new AnimationTimer() {
            private long lastTimeNanos = -1;

            @Override
            public void handle(long now) {
                if (lastTimeNanos < 0) {
                    lastTimeNanos = now;
                    return;
                }
                double deltaSeconds = Math.min((now - lastTimeNanos) / 1_000_000_000.0, 0.05);
                lastTimeNanos = now;

                player.update(deltaSeconds, inputHandler, GROUND_Y, PLAYER_MARGIN_X, WINDOW_WIDTH - PLAYER_MARGIN_X);
                render(gc, player);
            }
        };

        stage.setTitle("ASHEN DAWN");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();

        gameLoop.start();
    }

    private void render(GraphicsContext gc, Player player) {
        gc.setFill(SKY_COLOR);
        gc.fillRect(0, 0, WINDOW_WIDTH, GROUND_Y);

        gc.setFill(GROUND_COLOR);
        gc.fillRect(0, GROUND_Y, WINDOW_WIDTH, WINDOW_HEIGHT - GROUND_Y);

        gc.setStroke(GROUND_LINE_COLOR);
        gc.setLineWidth(2.0);
        gc.strokeLine(0, GROUND_Y, WINDOW_WIDTH, GROUND_Y);

        player.render(gc);

        gc.setFill(TEXT_PRIMARY);
        gc.setFont(TITLE_FONT);
        gc.fillText("ASHEN DAWN", 32, 46);

        gc.setFill(TEXT_SECONDARY);
        gc.setFont(HINT_FONT);
        gc.fillText(
                "A/D or Left/Right: Move   |   Space: Jump   |   1/2 or C: Switch Character   |   Active: "
                        + player.getConfiguration().getDisplayName()
                        + " (" + player.getCurrentState() + ")",
                32,
                74
        );
    }

    public static void main(String[] args) {
        launch(args);
    }
}
