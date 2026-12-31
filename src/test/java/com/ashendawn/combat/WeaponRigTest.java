package com.ashendawn.combat;

import com.ashendawn.assets.AssetManager;
import com.ashendawn.player.PlayerCharacter;
import com.ashendawn.player.PlayerConfiguration;
import javafx.scene.image.PixelReader;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WeaponRigTest {
    private static final double X = 500;
    private static final double Y = 580;

    private static final PlayerConfiguration MALE = PlayerConfiguration.forCharacter(PlayerCharacter.MALE);
    private static final PlayerConfiguration FEMALE = PlayerConfiguration.forCharacter(PlayerCharacter.FEMALE);
    private final WeaponRig male = new WeaponRig(MALE);
    private final WeaponRig female = new WeaponRig(FEMALE);

    private static PixelReader pixels(String path) {
        return AssetManager.getImage(path).getPixelReader();
    }

    private static boolean solid(PixelReader reader, int x, int y) {
        return reader.getArgb(x, y) >>> 24 > 127;
    }

    private static PixelReader maleShootStrip() {
        return pixels(MALE.getAtlasBasePath() + "../Shoot/player_shoot_strip.png");
    }

    @ParameterizedTest
    @CsvSource({"PISTOL,45,44.6,4.2", "SMG,57,56.9,8.3", "SHOTGUN,68,67.1,7.0", "RIFLE,71,70.5,7.9"})
    void armDataMatchesItsImage(WeaponType type, int width, double muzzleX, double muzzleY) {
        WeaponArm arm = male.arm(type).orElseThrow();
        assertEquals(width, arm.width());
        assertEquals(20, arm.height());
        assertEquals(width, AssetManager.getImage(arm.imagePath()).getWidth());
        assertEquals(20, AssetManager.getImage(arm.imagePath()).getHeight());
        assertEquals(0, arm.pivotX());
        assertEquals(14.5, arm.pivotY());
        assertEquals(muzzleX, arm.muzzleX());
        assertEquals(muzzleY, arm.muzzleY());
        PixelReader reader = pixels(arm.imagePath());
        assertTrue(solid(reader, 1, (int) arm.pivotY()), "pivot is on the sleeve");
        assertTrue(solid(reader, (int) muzzleX - 1, (int) muzzleY), "muzzle is on the barrel");
        for (int px = (int) muzzleX + 2; px < width; px++) {
            for (int py = (int) muzzleY - 2; py <= muzzleY + 2; py++) {
                assertTrue(!solid(reader, px, py), "muzzle is the barrel tip");
            }
        }
    }

    @ParameterizedTest
    @CsvSource({"PISTOL,538.6,494.2", "SMG,550.9,498.3", "SHOTGUN,561.1,497.0", "RIFLE,564.5,497.9"})
    void maleMuzzleFacingRightAndLeft(WeaponType type, double muzzleX, double muzzleY) {
        WeaponRig.Point right = male.muzzle(type, 0, X, Y, true).orElseThrow();
        WeaponRig.Point left = male.muzzle(type, 0, X, Y, false).orElseThrow();
        assertEquals(muzzleX, right.x(), 1e-9);
        assertEquals(muzzleY, right.y(), 1e-9);
        assertEquals(2 * X - muzzleX, left.x(), 1e-9);
        assertEquals(muzzleY, left.y(), 1e-9);
    }

    @ParameterizedTest
    @EnumSource(WeaponType.class)
    void fittedArmIsShorterThanTheOriginalArt(WeaponType type) {
        String name = "arm_" + type.name().toLowerCase(Locale.ROOT) + "@2x.png";
        double original = AssetManager.getImage(MALE.getAtlasBasePath() + "../Weapons/" + name).getWidth();
        assertTrue(male.arm(type).orElseThrow().width() < original);
    }

    @Test
    void everyWeaponIsHeldByTheSameHandAndTheyGrowInLength() {
        PixelReader pistol = pixels(male.arm(WeaponType.PISTOL).orElseThrow().imagePath());
        double shorter = 0;
        for (WeaponType type : WeaponType.values()) {
            WeaponArm arm = male.arm(type).orElseThrow();
            PixelReader reader = pixels(arm.imagePath());
            for (int y = 9; y < 20; y++) {
                for (int x = 0; x < 26; x++) {
                    assertEquals(pistol.getArgb(x, y), reader.getArgb(x, y), type + " pixel " + x + "," + y);
                }
            }
            assertTrue(arm.muzzleX() > shorter, type + " is longer than the weapon before it");
            shorter = arm.muzzleX();
        }
    }

    @ParameterizedTest
    @EnumSource(WeaponType.class)
    void facingLeftMirrorsTheWholeArm(WeaponType type) {
        for (int frame = 0; frame < male.frameCount(); frame++) {
            WeaponRig.Placement right = male.place(type, frame, X, Y, true).orElseThrow();
            WeaponRig.Placement left = male.place(type, frame, X, Y, false).orElseThrow();
            assertTrue(!right.mirrored() && left.mirrored());
            assertEquals(2 * X - (right.x() + right.width()), left.x(), 1e-9);
            assertEquals(right.y(), left.y());
            assertEquals(right.width(), left.width());
            assertEquals(2 * X - right.pivot().x(), left.pivot().x(), 1e-9);
            assertEquals(2 * X - right.muzzle().x(), left.muzzle().x(), 1e-9);
        }
    }

    @Test
    void recoilMovesTheArmWithTheUpperBody() {
        assertEquals(2, male.frameCount());
        for (WeaponType type : WeaponType.values()) {
            WeaponRig.Placement aim = male.place(type, 0, X, Y, true).orElseThrow();
            WeaponRig.Placement kick = male.place(type, 1, X, Y, true).orElseThrow();
            assertEquals(aim.x() - 2, kick.x());
            assertEquals(aim.y(), kick.y());
            assertEquals(aim.muzzle().x() - 2, kick.muzzle().x(), 1e-9);
        }
    }

    @Test
    void positionsFollowTheBodyAnchor() {
        WeaponRig.Placement here = male.place(WeaponType.SMG, 0, X, Y, true).orElseThrow();
        WeaponRig.Placement there = male.place(WeaponType.SMG, 0, X + 37.5, Y - 90, true).orElseThrow();
        assertEquals(here.x() + 37.5, there.x());
        assertEquals(here.y() - 90, there.y());
        assertEquals(here.muzzle().x() + 37.5, there.muzzle().x(), 1e-9);
    }

    @ParameterizedTest
    @EnumSource(WeaponType.class)
    void armOverlapsTheBodyInEveryFrame(WeaponType type) {
        WeaponArm arm = male.arm(type).orElseThrow();
        PixelReader armPixels = pixels(arm.imagePath());
        PixelReader body = maleShootStrip();
        for (int frame = 0; frame < male.frameCount(); frame++) {
            // with the anchor on the atlas anchor, world positions are frame pixels
            WeaponRig.Placement at = male.place(type, frame, 48, 142, true).orElseThrow();
            int overlap = 0;
            for (int y = 0; y < arm.height(); y++) {
                for (int x = 0; x < 24; x++) {
                    if (solid(armPixels, x, y) && solid(body, frame * 96 + (int) at.x() + x, (int) at.y() + y)) {
                        overlap++;
                    }
                }
            }
            assertTrue(overlap > 200, "sleeve sits on the body, overlap " + overlap);
        }
    }

    @Test
    void maleFeetDoNotMoveBetweenShootFrames() {
        PixelReader body = maleShootStrip();
        for (int y = 130; y < 144; y++) {
            for (int x = 0; x < 96; x++) {
                assertEquals(solid(body, x, y), solid(body, 96 + x, y), "pixel " + x + "," + y);
            }
        }
    }

    @Test
    void maleRearShoeIsNotCutOffInTheShootFrames() {
        PixelReader body = maleShootStrip();
        for (int frame = 0; frame < male.frameCount(); frame++) {
            int left = 96;
            int inThatColumn = 0;
            for (int x = 0; x < 96 && left == 96; x++) {
                for (int y = 0; y < 144; y++) {
                    if (solid(body, frame * 96 + x, y)) {
                        left = x;
                        inThatColumn++;
                    }
                }
            }
            assertTrue(left > 0, "space left of the shoe in frame " + frame);
            // a drawing tapers to its outline; a cropped one ends in a long straight edge
            assertTrue(inThatColumn < 10, "flat edge of " + inThatColumn + " pixels in frame " + frame);
        }
    }

    @Test
    void femaleHasNoArmSpritesAndOnlyARifleMuzzle() {
        for (WeaponType type : WeaponType.values()) {
            assertTrue(female.arm(type).isEmpty());
            for (int frame = 0; frame < female.frameCount(); frame++) {
                assertTrue(female.place(type, frame, X, Y, true).isEmpty());
                assertEquals(type == WeaponType.RIFLE, female.muzzle(type, frame, X, Y, true).isPresent());
            }
        }
    }

    @Test
    void femaleMuzzleIsTheTipOfThePaintedRifleInEveryFrame() {
        PixelReader strip = pixels(FEMALE.getAtlasBasePath() + "../Shoot/player_shoot_strip.png");
        assertEquals(6, female.frameCount());
        for (int frame = 0; frame < 6; frame++) {
            // anchor (72, 142) gives frame pixels back
            WeaponRig.Point tip = female.muzzle(WeaponType.RIFLE, frame, 72, 142, true).orElseThrow();
            int rightmost = -1;
            for (int x = 0; x < 144; x++) {
                for (int y = 0; y < 144; y++) {
                    rightmost = solid(strip, frame * 144 + x, y) ? x : rightmost;
                }
            }
            assertEquals(rightmost + 1, tip.x(), "frame " + frame);
            assertTrue(solid(strip, frame * 144 + rightmost, (int) tip.y()), "frame " + frame);
            WeaponRig.Point mirrored = female.muzzle(WeaponType.RIFLE, frame, 72, 142, false).orElseThrow();
            assertEquals(144 - tip.x(), mirrored.x());
        }
    }
}
