package com.ashendawn.combat;

import com.ashendawn.assets.AssetManager;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * One weapon-arm sprite as described by its JSON file. The {@code @2x} image is used because it matches
 * the 96x144 body frames. Pivot and muzzle are pixel positions inside that image, facing right.
 * The sprites are the fitted ones that {@code FitWeapons.java} derives from the original arms.
 */
public record WeaponArm(String imagePath, int width, int height,
                        double pivotX, double pivotY, double muzzleX, double muzzleY) {

    private static final Pattern IMAGE = Pattern.compile("\"image_2x\"\\s*:\\s*\"\\.\\./([^\"]+)\"");
    private static final Pattern SIZE = Pattern.compile("\"size_2x\"\\s*:\\s*\\[\\s*(\\d+)\\s*,\\s*(\\d+)");
    private static final Pattern PIVOT = point("shoulder_pivot_2x");
    private static final Pattern MUZZLE = point("muzzle_2x");

    private static Pattern point(String key) {
        return Pattern.compile("\"" + key + "\"\\s*:\\s*\\{\\s*\"x\"\\s*:\\s*([\\d.]+)\\s*,\\s*\"y\"\\s*:\\s*([\\d.]+)");
    }

    /** Loads the arm for {@code type} from a character's {@code JSON/} folder. */
    public static WeaponArm load(String jsonFolder, WeaponType type) {
        String path = jsonFolder + "fitted_arm_" + type.name().toLowerCase(Locale.ROOT) + ".json";
        String json = AssetManager.readText(path);
        Matcher image = find(IMAGE, json, path);
        Matcher size = find(SIZE, json, path);
        Matcher pivot = find(PIVOT, json, path);
        Matcher muzzle = find(MUZZLE, json, path);
        // classpath lookups do not resolve "..", so step out of the JSON folder here
        String root = jsonFolder.substring(0, jsonFolder.lastIndexOf('/', jsonFolder.length() - 2) + 1);
        return new WeaponArm(root + image.group(1),
                Integer.parseInt(size.group(1)), Integer.parseInt(size.group(2)),
                Double.parseDouble(pivot.group(1)), Double.parseDouble(pivot.group(2)),
                Double.parseDouble(muzzle.group(1)), Double.parseDouble(muzzle.group(2)));
    }

    private static Matcher find(Pattern pattern, String json, String path) {
        Matcher matcher = pattern.matcher(json);
        if (!matcher.find()) {
            throw new IllegalStateException("Missing " + pattern.pattern() + " in " + path);
        }
        return matcher;
    }
}
