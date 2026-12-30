package com.ashendawn.level;

import javafx.scene.image.Image;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/** Loads a level's images and records every problem by exact file name. Nothing is substituted. */
public final class LevelAssets {
    private final Map<String, Image> images = new HashMap<>();
    private final List<String> problems = new ArrayList<>();
    private final String root;

    private LevelAssets(String root) {
        this.root = root;
    }

    public static LevelAssets load(LevelDefinition level) {
        return load(level, LevelAssets.class::getResourceAsStream);
    }

    static LevelAssets load(LevelDefinition level, Function<String, InputStream> open) {
        LevelAssets assets = new LevelAssets(level.assetRoot());
        level.requiredAssets().forEach((path, size) -> assets.read(path, size, open));
        return assets;
    }

    private void read(String path, int[] size, Function<String, InputStream> open) {
        try (InputStream stream = open.apply(path)) {
            if (stream == null) {
                problems.add("MISSING  " + path);
                return;
            }
            Image image = new Image(stream);
            if (image.isError()) {
                problems.add("UNREADABLE  " + path);
            } else if (image.getWidth() != size[0] || image.getHeight() != size[1]) {
                problems.add("WRONG SIZE  " + path + "  is " + (int) image.getWidth() + "x" + (int) image.getHeight()
                        + ", expected " + size[0] + "x" + size[1]);
            } else {
                images.put(path, image);
            }
        } catch (Exception exception) {
            problems.add("UNREADABLE  " + path + "  (" + exception.getMessage() + ")");
        }
    }

    public List<String> problems() {
        return List.copyOf(problems);
    }

    /** Only valid when {@link #problems()} is empty. */
    public Image image(String file) {
        return images.get(root + file);
    }
}
