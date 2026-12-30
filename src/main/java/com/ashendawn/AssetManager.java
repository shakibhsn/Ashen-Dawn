package com.ashendawn;

import javafx.scene.image.Image;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Loads classpath images once and reuses them. Paths start with a slash. */
public final class AssetManager {
    private final Map<String, Optional<Image>> images = new HashMap<>();

    public Optional<Image> getImage(String resourcePath) {
        return images.computeIfAbsent(resourcePath, this::loadImage);
    }

    private Optional<Image> loadImage(String resourcePath) {
        try (InputStream stream = AssetManager.class.getResourceAsStream(resourcePath)) {
            if (stream == null) {
                System.err.println("Image resource not found: " + resourcePath);
                return Optional.empty();
            }
            Image image = new Image(stream);
            if (image.isError()) {
                System.err.println("Could not decode image resource: " + resourcePath);
                return Optional.empty();
            }
            return Optional.of(image);
        } catch (Exception exception) {
            System.err.println("Could not load image resource: " + resourcePath + " (" + exception.getMessage() + ")");
            return Optional.empty();
        }
    }
}
