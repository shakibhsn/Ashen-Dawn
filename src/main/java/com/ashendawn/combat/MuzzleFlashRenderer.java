package com.ashendawn.combat;

import com.ashendawn.assets.AssetManager;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

/** Draws the approved muzzle flash art at a barrel tip. */
public final class MuzzleFlashRenderer {
    public static final String IMAGE =
            "/assets/player/DeadZone_Player_Production_Assets/Weapons/FX/fx_muzzle_flash.png";
    /** Columns of the source image skipped: they hold a stray scrap of the gun it was cut from. */
    private static final double SKIP = 7;
    private static final double SCALE = 0.75;

    private MuzzleFlashRenderer() { }

    public static void draw(GraphicsContext gc, WeaponRig.Point muzzle, boolean facingRight) {
        Image image = AssetManager.getImage(IMAGE);
        double width = image.getWidth() - SKIP;
        gc.save();
        gc.translate(muzzle.x(), muzzle.y());
        gc.scale(facingRight ? SCALE : -SCALE, SCALE);
        gc.drawImage(image, SKIP, 0, width, image.getHeight(), -2, -image.getHeight() / 2.0, width, image.getHeight());
        gc.restore();
    }
}
