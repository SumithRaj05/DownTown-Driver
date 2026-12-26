package com.downtowndriver.gameplay;

import com.downtowndriver.GameConfig;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerPhysicsTest {
    private static void simulate(PlayerPhysics p, float seconds, boolean throttle, boolean brake,
                                 float steer, boolean handbrake) {
        int steps = Math.round(seconds * 120f);
        for (int i = 0; i < steps; i++) {
            p.update(1f / 120f, throttle, brake, steer, handbrake);
        }
    }

    @Test
    void acceleratesForwardAndReachesTopSpeed() {
        PlayerPhysics p = new PlayerPhysics();
        simulate(p, 3f, true, false, 0f, false);
        assertTrue(p.speed > 25f, "Should be well past 90 km/h after 3 seconds");
        assertTrue(p.z > 30f);
        simulate(p, 15f, true, false, 0f, false);
        assertEquals(GameConfig.MAX_SPEED, p.speed, 0.01f);
        assertTrue(p.speedKmh() > 190f);
    }

    @Test
    void brakesToStopThenReverses() {
        PlayerPhysics p = new PlayerPhysics();
        simulate(p, 1f, true, false, 0f, false);
        float before = p.speed;
        p.update(0.05f, false, true, 0f, false);
        assertTrue(p.speed < before);
        // Holding brake past a standstill should engage reverse.
        simulate(p, 0.6f, false, true, 0f, false);
        assertTrue(p.speed < 0f, "Holding brake at rest should reverse");
        simulate(p, 3f, false, true, 0f, false);
        assertTrue(p.speed >= -GameConfig.REVERSE_MAX_SPEED - 0.01f);
        assertTrue(p.isReversing());
    }

    @Test
    void coastsToRest() {
        PlayerPhysics p = new PlayerPhysics();
        simulate(p, 3f, true, false, 0f, false);
        float moving = p.speed;
        simulate(p, 1f, false, false, 0f, false);
        assertTrue(p.speed < moving && p.speed > 0f, "Coasting should slow the car gently");
        simulate(p, 20f, false, false, 0f, false);
        assertEquals(0f, p.speed, 0.001f);
    }

    @Test
    void steeringIsSpeedSensitiveAndReturnsToCentre() {
        PlayerPhysics slow = new PlayerPhysics();
        simulate(slow, 1f, true, false, 1f, false);
        float slowYaw = Math.abs(slow.yaw);

        PlayerPhysics fast = new PlayerPhysics();
        simulate(fast, 12f, true, false, 0f, false);
        simulate(fast, 1f, true, false, 1f, false);
        float fastYaw = Math.abs(fast.yaw);

        assertTrue(slowYaw > fastYaw, "Low-speed steering angle should be larger");
        assertTrue(fastYaw > 0.05f);
        assertTrue(fast.x > GameConfig.PLAYER_START_X, "Positive steering input should move toward +X");
        simulate(fast, 1f, true, false, 0f, false);
        assertTrue(Math.abs(fast.yaw) < 0.01f, "Steering should self-centre");
    }

    @Test
    void handbrakeSlowsAndTightensTurn() {
        PlayerPhysics normal = new PlayerPhysics();
        PlayerPhysics drift = new PlayerPhysics();
        simulate(normal, 8f, true, false, 0f, false);
        simulate(drift, 8f, true, false, 0f, false);
        float startSpeed = normal.speed;

        simulate(normal, 0.5f, false, false, 1f, false);
        simulate(drift, 0.5f, false, false, 1f, true);

        assertTrue(drift.speed < normal.speed * 0.8f);
        assertTrue(Math.abs(drift.yaw) > Math.abs(normal.yaw));
        assertTrue(startSpeed > 40f);
    }

    @Test
    void roadEdgesClampTheCarAndScrubSpeed() {
        PlayerPhysics p = new PlayerPhysics();
        simulate(p, 5f, true, false, 1f, false);
        assertTrue(p.x <= GameConfig.MAX_PLAYER_X + 0.0001f);
        assertTrue(p.scrapingEdge);
        float before = p.speed;
        simulate(p, 0.5f, true, false, 1f, false);
        assertTrue(p.speed <= before, "Scraping the kerb should bleed speed");
    }

    @Test
    void curbImpactFiresOncePerContact() {
        PlayerPhysics p = new PlayerPhysics();
        simulate(p, 4f, true, false, 1f, false);
        boolean impact = p.update(0.016f, true, false, 1f, false);
        assertFalse(impact, "Already scraping, so this is not a new impact");
        PlayerPhysics fresh = new PlayerPhysics();
        boolean hit = false;
        for (int i = 0; i < 600 && !hit; i++) {
            hit = fresh.update(1f / 120f, true, false, 1f, false);
        }
        assertTrue(hit, "Expected a curb impact when steering into the edge");
    }
}
