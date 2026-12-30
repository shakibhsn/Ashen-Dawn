package com.ashendawn.animation;

import com.ashendawn.assets.AssetManager;
import javafx.scene.image.Image;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Loads a SpriteAnimation from a DeadZone JSON atlas file on the classpath.
 */
public final class SpriteAtlasLoader {

    private static final Pattern IMAGE_PATTERN = Pattern.compile("\"image\"\\s*:\\s*\"([^\"]+)\"");
    private static final Pattern LOOP_PATTERN = Pattern.compile("\"loop\"\\s*:\\s*(true|false)");
    private static final Pattern FRAME_WIDTH_PATTERN = Pattern.compile("\"frame_width\"\\s*:\\s*(\\d+)");
    private static final Pattern FRAME_HEIGHT_PATTERN = Pattern.compile("\"frame_height\"\\s*:\\s*(\\d+)");
    private static final Pattern ANCHOR_PATTERN = Pattern.compile(
            "\"anchor\"\\s*:\\s*\\{[^}]*\"x\"\\s*:\\s*(\\d+(?:\\.\\d+)?)[^}]*\"y\"\\s*:\\s*(\\d+(?:\\.\\d+)?)"
    );
    private static final Pattern DURATION_PATTERN = Pattern.compile("\"duration_ms\"\\s*:\\s*(\\d+)");

    private SpriteAtlasLoader() {
    }

    public static SpriteAnimation load(String jsonResourcePath) {
        String json = AssetManager.readText(jsonResourcePath);

        String relativeImage = extractGroup(IMAGE_PATTERN, json, "image", jsonResourcePath);
        boolean loop = Boolean.parseBoolean(extractGroup(LOOP_PATTERN, json, "loop", jsonResourcePath));
        int frameWidth = Integer.parseInt(extractGroup(FRAME_WIDTH_PATTERN, json, "frame_width", jsonResourcePath));
        int frameHeight = Integer.parseInt(extractGroup(FRAME_HEIGHT_PATTERN, json, "frame_height", jsonResourcePath));

        Matcher anchorMatcher = ANCHOR_PATTERN.matcher(json);
        if (!anchorMatcher.find()) {
            throw new IllegalStateException("Missing anchor metadata in " + jsonResourcePath);
        }
        double anchorX = Double.parseDouble(anchorMatcher.group(1));
        double anchorY = Double.parseDouble(anchorMatcher.group(2));

        List<Double> durations = new ArrayList<>();
        Matcher durationMatcher = DURATION_PATTERN.matcher(json);
        while (durationMatcher.find()) {
            durations.add(Double.parseDouble(durationMatcher.group(1)) / 1000.0);
        }
        if (durations.isEmpty()) {
            throw new IllegalStateException("No frame durations found in " + jsonResourcePath);
        }

        double[] frameDurationsSec = new double[durations.size()];
        for (int i = 0; i < durations.size(); i++) {
            frameDurationsSec[i] = durations.get(i);
        }

        String imageResourcePath = resolveRelativeResource(jsonResourcePath, relativeImage);
        Image stripImage = AssetManager.getImage(imageResourcePath);

        return new SpriteAnimation(
                stripImage,
                frameWidth,
                frameHeight,
                anchorX,
                anchorY,
                loop,
                frameDurationsSec
        );
    }

    private static String extractGroup(Pattern pattern, String input, String fieldName, String source) {
        Matcher matcher = pattern.matcher(input);
        if (!matcher.find()) {
            throw new IllegalStateException("Missing '" + fieldName + "' in " + source);
        }
        return matcher.group(1);
    }

    private static String resolveRelativeResource(String baseFile, String relativePath) {
        int lastSlash = baseFile.lastIndexOf('/');
        String dir = lastSlash >= 0 ? baseFile.substring(0, lastSlash) : "";
        String[] parts = (dir + "/" + relativePath).split("/");
        List<String> resolved = new ArrayList<>();
        for (String part : parts) {
            if (part.isEmpty() || ".".equals(part)) {
                continue;
            }
            if ("..".equals(part)) {
                if (!resolved.isEmpty()) {
                    resolved.remove(resolved.size() - 1);
                }
            } else {
                resolved.add(part);
            }
        }
        return "/" + String.join("/", resolved);
    }
}
