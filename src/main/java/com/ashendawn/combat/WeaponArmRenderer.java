package com.ashendawn.combat;

import com.ashendawn.assets.AssetManager;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

/** Draws a weapon arm where {@link WeaponRig} places it. Draw the body first. */
public final class WeaponArmRenderer {
    private WeaponArmRenderer() { }

    public static void draw(GraphicsContext gc, WeaponArm arm, WeaponRig.Placement at) {
        Image image = AssetManager.getImage(arm.imagePath());
        if (at.mirrored()) {
            gc.save();
            gc.translate(at.x() + at.width(), at.y());
            gc.scale(-1, 1);
            gc.drawImage(image, 0, 0, at.width(), at.height());
            gc.restore();
        } else {
            gc.drawImage(image, at.x(), at.y(), at.width(), at.height());
        }
    }
}
