package com.ashendawn.assets;

import javafx.scene.image.Image;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Loads and caches classpath images and text resources so assets are
 * only read from disk once.
 */
public final class AssetManager {

    private static final Map<String, Image> IMAGE_CACHE = new HashMap<>();

    private AssetManager() {
    }

    /**
     * Returns a cached Image for the given classpath resource, loading it on first request.
     */
    public static Image getImage(String resourcePath) {
        Image cached = IMAGE_CACHE.get(resourcePath);
        if (cached != null) {
            return cached;
        }

        try (InputStream in = AssetManager.class.getResourceAsStream(resourcePath)) {
            if (in == null) {
                throw new IllegalStateException("Image asset not found on classpath: " + resourcePath);
            }
            Image image = new Image(in);
            if (image.isError()) {
                throw new IllegalStateException("Failed to decode image asset: " + resourcePath, image.getException());
            }
            IMAGE_CACHE.put(resourcePath, image);
            return image;
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load image asset: " + resourcePath, e);
        }
    }

    /** A cached copy of an image smoothly resized to {@code width}, keeping its proportions. */
    public static Image getImage(String resourcePath, double width) {
        String key = resourcePath + "@" + width;
        Image cached = IMAGE_CACHE.get(key);
        if (cached != null) {
            return cached;
        }

        try (InputStream in = AssetManager.class.getResourceAsStream(resourcePath)) {
            if (in == null) {
                throw new IllegalStateException("Image asset not found on classpath: " + resourcePath);
            }
            Image image = new Image(in, width, 0, true, true);
            if (image.isError()) {
                throw new IllegalStateException("Failed to decode image asset: " + resourcePath, image.getException());
            }
            IMAGE_CACHE.put(key, image);
            return image;
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load image asset: " + resourcePath, e);
        }
    }

    /**
     * Checks whether a classpath resource exists without throwing.
     */
    public static boolean resourceExists(String resourcePath) {
        return AssetManager.class.getResource(resourcePath) != null;
    }

    /**
     * Reads a UTF-8 text resource (such as a JSON atlas) from the classpath.
     */
    public static String readText(String resourcePath) {
        try (InputStream in = AssetManager.class.getResourceAsStream(resourcePath)) {
            if (in == null) {
                throw new IllegalStateException("Text resource not found on classpath: " + resourcePath);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read text resource: " + resourcePath, e);
        }
    }
}
