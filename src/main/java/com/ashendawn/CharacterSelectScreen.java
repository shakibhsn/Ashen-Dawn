package com.ashendawn;

import com.ashendawn.assets.AssetManager;
import com.ashendawn.player.PlayerAnimationController;
import com.ashendawn.player.PlayerCharacter;
import com.ashendawn.player.PlayerConfiguration;
import com.ashendawn.player.PlayerMovement;
import com.ashendawn.player.PlayerState;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

/** Draws the two survivors side by side. This is the only screen where both appear. */
public final class CharacterSelectScreen {
    private static final double CARD_Y = 140;
    private static final double CARD_WIDTH = 340;
    private static final double CARD_HEIGHT = 440;
    private static final double MALE_CARD_X = 260;
    private static final double FEMALE_CARD_X = 680;
    private static final double START_X = 500;
    private static final double START_Y = 612;
    private static final double START_WIDTH = 280;
    private static final double START_HEIGHT = 56;
    private static final double PREVIEW_SCALE = 2.0;

    private final Image backdrop =
            AssetManager.getImage("/assets/backgrounds/abandoned-city/01_concept/abandoned_city_concept.png");
    private final Map<PlayerCharacter, Preview> previews = new EnumMap<>(PlayerCharacter.class);

    private record Preview(PlayerConfiguration configuration, PlayerMovement movement,
                           PlayerAnimationController animation) { }

    public CharacterSelectScreen() {
        for (PlayerCharacter character : PlayerCharacter.values()) {
            PlayerConfiguration configuration = PlayerConfiguration.forCharacter(character);
            previews.put(character, new Preview(configuration, new PlayerMovement(0, 0),
                    new PlayerAnimationController(configuration)));
        }
    }

    private static double cardX(PlayerCharacter character) {
        return character == PlayerCharacter.MALE ? MALE_CARD_X : FEMALE_CARD_X;
    }

    private static boolean inside(double x, double y, double left, double top, double width, double height) {
        return x >= left && x <= left + width && y >= top && y <= top + height;
    }

    public static Optional<PlayerCharacter> cardAt(double x, double y) {
        for (PlayerCharacter character : PlayerCharacter.values()) {
            if (inside(x, y, cardX(character), CARD_Y, CARD_WIDTH, CARD_HEIGHT)) {
                return Optional.of(character);
            }
        }
        return Optional.empty();
    }

    public static boolean isStartButton(double x, double y) {
        return inside(x, y, START_X, START_Y, START_WIDTH, START_HEIGHT);
    }

    public void update(double deltaSeconds) {
        previews.values().forEach(p -> p.animation().update(deltaSeconds, PlayerState.IDLE, 0, p.configuration()));
    }

    public void render(GraphicsContext gc, CharacterSelection selection) {
        gc.drawImage(backdrop, 0, 0, GameConfig.WIDTH, GameConfig.HEIGHT);
        gc.setFill(Color.web("#0B0E14", 0.72));
        gc.fillRect(0, 0, GameConfig.WIDTH, GameConfig.HEIGHT);

        gc.save();
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.web("#E0E6ED"));
        gc.setFont(Font.font("System", FontWeight.BOLD, 40));
        gc.fillText("CHOOSE YOUR SURVIVOR", GameConfig.WIDTH / 2.0, 70);
        gc.setFont(Font.font(16));
        gc.setFill(Color.web("#9AA5B1"));
        gc.fillText("Click a survivor or use Left / Right, then press Enter or Start Game", GameConfig.WIDTH / 2.0, 104);

        for (Map.Entry<PlayerCharacter, Preview> entry : previews.entrySet()) {
            boolean chosen = selection.selected().filter(entry.getKey()::equals).isPresent();
            drawCard(gc, cardX(entry.getKey()), entry.getValue(), chosen);
        }

        boolean ready = selection.canStart();
        gc.setFill(Color.web(ready ? "#8E1F2F" : "#2A313D"));
        gc.fillRoundRect(START_X, START_Y, START_WIDTH, START_HEIGHT, 12, 12);
        gc.setFill(Color.web(ready ? "#FFFFFF" : "#6B7480"));
        gc.setFont(Font.font("System", FontWeight.BOLD, 22));
        gc.fillText("START GAME", START_X + START_WIDTH / 2, START_Y + 36);
        gc.setFont(Font.font(14));
        gc.setFill(Color.web("#9AA5B1"));
        gc.fillText("Both survivors move and jump identically.", GameConfig.WIDTH / 2.0, 698);
        gc.restore();
    }

    private void drawCard(GraphicsContext gc, double x, Preview preview, boolean chosen) {
        gc.setFill(Color.web(chosen ? "#2B3446" : "#161B24", 0.92));
        gc.fillRoundRect(x, CARD_Y, CARD_WIDTH, CARD_HEIGHT, 16, 16);
        gc.setStroke(Color.web(chosen ? "#F2B35D" : "#3B4659"));
        gc.setLineWidth(chosen ? 4 : 2);
        gc.strokeRoundRect(x, CARD_Y, CARD_WIDTH, CARD_HEIGHT, 16, 16);

        gc.save();
        gc.translate(x + CARD_WIDTH / 2, CARD_Y + 345);
        gc.scale(PREVIEW_SCALE, PREVIEW_SCALE);
        preview.animation().render(gc, preview.movement(), preview.configuration());
        gc.restore();

        gc.setFill(Color.web("#E0E6ED"));
        gc.setFont(Font.font("System", FontWeight.BOLD, 24));
        gc.fillText(preview.configuration().getDisplayName(), x + CARD_WIDTH / 2, CARD_Y + 390);
        gc.setFont(Font.font(15));
        gc.setFill(Color.web(chosen ? "#F2B35D" : "#6B7480"));
        gc.fillText(chosen ? "SELECTED" : "Click to select", x + CARD_WIDTH / 2, CARD_Y + 418);
    }
}
