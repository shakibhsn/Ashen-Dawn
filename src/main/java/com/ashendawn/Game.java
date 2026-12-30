package com.ashendawn;

import com.ashendawn.player.Player;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

/** Owns the window and draws whatever the game session is currently showing. */
public final class Game {
    private final GameSession session = new GameSession();
    private CharacterSelectScreen selectScreen;
    private GraphicsContext graphics;

    public void start(Stage stage) {
        Canvas canvas = new Canvas(GameConfig.WIDTH, GameConfig.HEIGHT);
        graphics = canvas.getGraphicsContext2D();
        selectScreen = new CharacterSelectScreen();
        canvas.setOnMouseClicked(event -> session.click(event.getX(), event.getY()));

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

    public void update(double deltaSeconds) {
        if (!session.isPlaying()) {
            selectScreen.update(deltaSeconds);
        }
        session.update(deltaSeconds);
    }

    public void render() {
        if (session.isPlaying()) {
            renderGameplay(session.player());
        } else {
            selectScreen.render(graphics, session.selection());
        }
    }

    private void renderGameplay(Player player) {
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
        String modeLabel = session.isRunDiagnosticMode()
                ? "DIAGNOSTIC STATIONARY RUN (F3 to exit)"
                : "A/D or Left/Right: Move | Space: Jump | F3: Run Diagnostic";
        graphics.fillText(
                modeLabel + "   |   "
                        + player.getConfiguration().getDisplayName()
                        + " (" + player.getCurrentState()
                        + " frame " + player.getCurrentFrameIndex() + "/" + (player.getCurrentFrameCount() - 1) + ")",
                32,
                74
        );
    }
}
