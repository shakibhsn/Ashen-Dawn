package com.ashendawn.level;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ParallaxTest {
    @Test
    void level01UsesTheApprovedSpeeds() {
        assertEquals(List.of(0.05, 0.25, 1.0),
                Level01.DEFINITION.backLayers().stream().map(LevelDefinition.Layer::factor).toList());
        assertEquals(List.of(1.25),
                Level01.DEFINITION.frontLayers().stream().map(LevelDefinition.Layer::factor).toList());
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.05, 0.25, 1.0, 1.25})
    void theScreenStaysCoveredAcrossTheWholeLevel(double factor) {
        for (int cameraX = 0; cameraX <= 3840; cameraX++) {
            double first = Parallax.firstTileX(cameraX, factor, 1280);
            assertTrue(first <= 0 && first > -1280, "camera " + cameraX + " starts at " + first);
            assertEquals(Math.floor(first), first);
        }
    }

    @Test
    void layersMoveInProportionToTheCamera() {
        assertEquals(-50, Parallax.firstTileX(1000, 0.05, 1280));
        assertEquals(-250, Parallax.firstTileX(1000, 0.25, 1280));
        assertEquals(-1000, Parallax.firstTileX(1000, 1.0, 1280));
        assertEquals(-1250, Parallax.firstTileX(1000, 1.25, 1280));
    }
}
