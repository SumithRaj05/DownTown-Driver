package com.downtowndriver.gameplay;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CollisionTest {
    @Test
    void detectsSameLaneOverlap() {
        assertTrue(Collision.obbOverlap(0f, 0f, 0f, 0.9f, 2f,
            0.2f, 3.5f, 0f, 0.95f, 2.2f));
    }

    @Test
    void separatedCarsInAdjacentLanesDoNotCollide() {
        assertFalse(Collision.obbOverlap(1.75f, 0f, 0f, 0.9f, 2f,
            5.25f, 0f, 0f, 0.95f, 2.2f));
    }

    @Test
    void handlesOppositeDirectionRotation() {
        // Oncoming cars are rotated 180 degrees; the rectangle is symmetric.
        assertTrue(Collision.obbOverlap(-1.75f, 10f, 0f, 0.9f, 2f,
            -1.5f, 8.5f, (float) Math.PI, 0.95f, 2.2f));
        assertFalse(Collision.obbOverlap(-1.75f, 10f, 0f, 0.9f, 2f,
            -1.75f, 15f, (float) Math.PI, 0.95f, 2.2f));
    }

    @Test
    void rotatedCarBoundingBoxCanOverlapAcrossALaneLine() {
        float yaw = 0.35f; // ~20 degrees to the right
        assertTrue(Collision.obbOverlap(3.4f, 0f, yaw, 0.9f, 2f,
            1.75f, 2.2f, 0f, 0.95f, 2.2f));
        assertFalse(Collision.obbOverlap(5.0f, 0f, yaw, 0.9f, 2f,
            1.75f, 2.2f, 0f, 0.95f, 2.2f));
    }

    @Test
    void lateralGapUsesCombinedHalfWidths() {
        assertEquals(1.6f, Collision.lateralGap(1.75f, 5.25f, 0.9f, 1.0f), 0.0001f);
        assertEquals(-0.1f, Collision.lateralGap(0f, 1.8f, 0.9f, 1.0f), 0.0001f);
    }
}
