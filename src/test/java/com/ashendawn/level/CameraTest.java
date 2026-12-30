package com.ashendawn.level;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CameraTest {
    private final Camera camera = new Camera(1280, 5120);

    @Test
    void staysStillInsideTheDeadZone() {
        camera.follow(2000);
        double settled = camera.x();
        camera.follow(2000 - 100);
        assertEquals(settled, camera.x());
    }

    @Test
    void followsOnceTheTargetLeavesTheDeadZone() {
        camera.follow(2000);
        assertEquals(2000 - Camera.DEAD_ZONE_RIGHT, camera.x());
        camera.follow(1500);
        assertEquals(1500 - Camera.DEAD_ZONE_LEFT, camera.x());
    }

    @Test
    void stopsAtTheLeftBoundary() {
        camera.follow(48);
        assertEquals(0, camera.x());
    }

    @Test
    void stopsAtTheRightBoundary() {
        camera.follow(5072);
        assertEquals(5120 - 1280, camera.x());
    }

    @Test
    void positionIsAlwaysAWholePixel() {
        camera.follow(2000.75);
        assertEquals(Math.floor(camera.x()), camera.x());
    }

    @Test
    void aLevelNarrowerThanTheViewDoesNotScroll() {
        Camera narrow = new Camera(1280, 800);
        narrow.follow(790);
        assertEquals(0, narrow.x());
    }
}
