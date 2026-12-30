package com.ashendawn.level;

import com.ashendawn.level.LevelDefinition.Layer;
import com.ashendawn.level.LevelDefinition.Prop;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

/** Draws a level around the player: {@link #drawBehind} first, then the player, then {@link #drawInFront}. */
public final class LevelRenderer {
    private static final int SCREEN = LevelDefinition.SCREEN_WIDTH;

    private final LevelDefinition level;
    private final LevelAssets assets;

    public LevelRenderer(LevelDefinition level, LevelAssets assets) {
        this.level = level;
        this.assets = assets;
    }

    public void drawBehind(GraphicsContext gc, double cameraX, double seconds) {
        level.backLayers().forEach(layer -> drawLayer(gc, layer, cameraX));
        for (int i = 0; i < level.groundSegments().size(); i++) {
            double x = i * SCREEN - cameraX;
            if (x > -SCREEN && x < SCREEN) {
                gc.drawImage(assets.image(level.groundSegments().get(i)), x, 0);
            }
        }
        for (Prop prop : level.props()) {
            gc.drawImage(assets.image(prop.file()), prop.x() - cameraX,
                    prop.baseline() - prop.contentBottom() * prop.scale(),
                    prop.width() * prop.scale(), prop.height() * prop.scale());
        }
        int frame = (int) (seconds / 0.09) % 8;
        gc.drawImage(assets.image(level.effects().fire()), frame * 180, 0, 180, 220,
                level.effects().fireX() - cameraX, 414, 90, 110);
        double rise = (seconds / 4.0) % 1.0;
        gc.setGlobalAlpha(0.7 * Math.sin(Math.PI * rise));
        gc.drawImage(assets.image(level.effects().smoke()),
                level.effects().smokeX() - cameraX, 330 - rise * 80, 140, 180);
        gc.setGlobalAlpha(1.0);
    }

    public void drawInFront(GraphicsContext gc, double cameraX, double seconds) {
        level.frontLayers().forEach(layer -> drawLayer(gc, layer, cameraX));

        Image fog = assets.image(level.effects().fog());
        gc.setGlobalAlpha(0.45);
        for (double x = Parallax.firstTileX(cameraX * 1.1 + seconds * 16, 1.0, fog.getWidth()); x < SCREEN; x += fog.getWidth()) {
            gc.drawImage(fog, x, 400);
        }
        Image ash = assets.image(level.effects().ash());
        gc.setGlobalAlpha(0.4);
        double fall = (seconds * 18) % ash.getHeight();
        for (double x = Parallax.firstTileX(cameraX * 1.1 + seconds * 20, 1.0, ash.getWidth()); x < SCREEN; x += ash.getWidth()) {
            for (double y = fall - ash.getHeight(); y < LevelDefinition.SCREEN_HEIGHT; y += ash.getHeight()) {
                gc.drawImage(ash, x, y);
            }
        }
        gc.setGlobalAlpha(1.0);
    }

    private void drawLayer(GraphicsContext gc, Layer layer, double cameraX) {
        Image image = assets.image(layer.file());
        for (double x = Parallax.firstTileX(cameraX, layer.factor(), layer.width()); x < SCREEN; x += layer.width()) {
            gc.drawImage(image, x, 0);
        }
    }
}
