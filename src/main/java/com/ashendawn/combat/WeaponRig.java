package com.ashendawn.combat;

import com.ashendawn.assets.AssetManager;
import com.ashendawn.player.PlayerCharacter;
import com.ashendawn.player.PlayerConfiguration;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Where a survivor's weapon sits during the shoot animation. Positions only: no drawing.
 *
 * <p>All world results are relative to the body anchor (between the feet), the same point the body sprite
 * is drawn from, so facing left is an exact mirror of facing right.
 *
 * <p>The male body has no gun, so a separate arm sprite is placed on his shoulder. The female rifle is part
 * of her body art, so she has no arm sprite and only a muzzle point.
 */
public final class WeaponRig {

    public record Point(double x, double y) { }

    /** World rectangle of an arm sprite; {@code mirrored} means it must be flipped horizontally. */
    public record Placement(double x, double y, double width, double height,
                            boolean mirrored, Point pivot, Point muzzle) { }

    /** Where the male arm's pivot goes in the aim frame, in body-frame pixels. Chosen to cover the arm stub. */
    private static final Point MALE_SHOULDER = new Point(42, 66.5);

    /** Barrel tip of the painted female rifle in each of her six shoot frames, in body-frame pixels. */
    private static final List<Point> FEMALE_MUZZLES = List.of(
            new Point(127, 61), new Point(122, 61), new Point(120, 62),
            new Point(123, 62), new Point(125, 61), new Point(128, 61));

    private static final Pattern ANCHOR = Pattern.compile(
            "\"anchor\"\\s*:\\s*\\{\\s*\"x\"\\s*:\\s*([\\d.]+)\\s*,\\s*\"y\"\\s*:\\s*([\\d.]+)");
    private static final Pattern SOCKET = Pattern.compile(
            "\"weapon_socket\"\\s*:\\s*\\{\\s*\"x\"\\s*:\\s*([\\d.]+)\\s*,\\s*\"y\"\\s*:\\s*([\\d.]+)");

    private final Point anchor;
    private final double scale;
    private final Map<WeaponType, WeaponArm> arms = new EnumMap<>(WeaponType.class);
    /** Per male shoot frame: how far the upper body moves from the aim frame (recoil), in whole pixels. */
    private final List<Point> recoil = new ArrayList<>();
    private final boolean female;

    public WeaponRig(PlayerConfiguration config) {
        female = config.getCharacter() == PlayerCharacter.FEMALE;
        scale = config.getSpriteScale();
        String folder = config.getAtlasBasePath();
        String atlas = AssetManager.readText(folder + "player_shoot_atlas.json");

        Matcher found = ANCHOR.matcher(atlas);
        if (!found.find()) {
            throw new IllegalStateException("Missing anchor in the shoot atlas in " + folder);
        }
        anchor = point(found);

        if (!female) {
            for (WeaponType type : WeaponType.values()) {
                arms.put(type, WeaponArm.load(folder, type));
            }
            Point aim = null;
            Matcher socket = SOCKET.matcher(atlas);
            while (socket.find()) {
                Point here = point(socket);
                aim = aim == null ? here : aim;
                recoil.add(new Point(Math.round(here.x() - aim.x()), Math.round(here.y() - aim.y())));
            }
            if (recoil.isEmpty()) {
                throw new IllegalStateException("No weapon_socket in the shoot atlas in " + folder);
            }
        }
    }

    private static Point point(Matcher matcher) {
        return new Point(Double.parseDouble(matcher.group(1)), Double.parseDouble(matcher.group(2)));
    }

    public int frameCount() {
        return female ? FEMALE_MUZZLES.size() : recoil.size();
    }

    /** The arm sprite for a weapon, if this survivor draws one. */
    public Optional<WeaponArm> arm(WeaponType type) {
        return Optional.ofNullable(arms.get(type));
    }

    /** Where to draw the arm for a shoot frame, for a body anchored at {@code (x, y)}. */
    public Optional<Placement> place(WeaponType type, int frame, double x, double y, boolean facingRight) {
        return arm(type).map(arm -> {
            double left = MALE_SHOULDER.x() + recoil.get(frame).x() - arm.pivotX();
            double top = MALE_SHOULDER.y() + recoil.get(frame).y() - arm.pivotY();
            Point corner = world(left, top, x, y, facingRight);
            double width = arm.width() * scale;
            return new Placement(facingRight ? corner.x() : corner.x() - width, corner.y(),
                    width, arm.height() * scale, !facingRight,
                    world(left + arm.pivotX(), top + arm.pivotY(), x, y, facingRight),
                    world(left + arm.muzzleX(), top + arm.muzzleY(), x, y, facingRight));
        });
    }

    /** Where shots leave from. Empty if this survivor cannot use the weapon. */
    public Optional<Point> muzzle(WeaponType type, int frame, double x, double y, boolean facingRight) {
        if (!female) {
            return place(type, frame, x, y, facingRight).map(Placement::muzzle);
        }
        if (type != WeaponType.RIFLE) {
            return Optional.empty();
        }
        Point tip = FEMALE_MUZZLES.get(frame);
        return Optional.of(world(tip.x(), tip.y(), x, y, facingRight));
    }

    /** Body-frame pixel to world position, mirrored about the anchor exactly as the body sprite is. */
    private Point world(double frameX, double frameY, double x, double y, boolean facingRight) {
        double side = facingRight ? 1 : -1;
        return new Point(x + side * (frameX - anchor.x()) * scale, y + (frameY - anchor.y()) * scale);
    }
}
