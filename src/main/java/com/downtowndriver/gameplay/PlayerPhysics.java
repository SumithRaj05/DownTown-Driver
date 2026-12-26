package com.downtowndriver.gameplay;

import com.downtowndriver.GameConfig;

/**
 * Pure-Java arcade car model. Keeping this independent of LibGDX makes the
 * handling deterministic and easy to cover with unit tests.
 */
public final class PlayerPhysics {
    public float x;
    public float z;
    /** Yaw in radians. Zero faces +Z (down the boulevard); positive turns toward +X (screen-left). */
    public float yaw;
    /** Signed forward speed in m/s. Negative values mean reversing. */
    public float speed;
    /** Smoothed visual steering amount in [-1, 1]. */
    public float steerVisual;
    /** Forward distance travelled since the last reset. */
    public float distance;
    public float topSpeed;
    public boolean scrapingEdge;

    private boolean wasScrapingEdge;

    public PlayerPhysics() {
        reset(0f, 0f);
    }

    public void reset(float startX, float startZ) {
        x = startX;
        z = startZ;
        yaw = 0f;
        speed = 0f;
        steerVisual = 0f;
        distance = 0f;
        topSpeed = 0f;
        scrapingEdge = false;
        wasScrapingEdge = false;
    }

    /**
     * Advance the car by one step.
     *
     * @param steerInput +1 steers toward +X (screen-left when looking down +Z), -1 toward -X, 0 straight
     * @return true on the frame the car first hits a road edge (curb impact)
     */
    public boolean update(float dt, boolean throttle, boolean brake, float steerInput,
                          boolean handbrake) {
        dt = clamp(dt, 0f, 0.05f);
        if (dt <= 0f) {
            return false;
        }

        steerInput = clamp(steerInput, -1f, 1f);
        updateSpeed(dt, throttle, brake, handbrake);
        updateSteering(dt, steerInput, handbrake);

        float dirX = (float) Math.sin(yaw);
        float dirZ = (float) Math.cos(yaw);
        x += dirX * speed * dt;
        float dz = dirZ * speed * dt;
        z += dz;
        distance += Math.max(0f, dz);

        // Keep the car on the asphalt; riding the curb scrubs speed and throws sparks.
        boolean outward = (x >= GameConfig.MAX_PLAYER_X && dirX * speed > 0.25f)
            || (x <= -GameConfig.MAX_PLAYER_X && dirX * speed < -0.25f);
        boolean touchedEdge = Math.abs(x) > GameConfig.MAX_PLAYER_X || outward;
        if (x > GameConfig.MAX_PLAYER_X) {
            x = GameConfig.MAX_PLAYER_X;
        } else if (x < -GameConfig.MAX_PLAYER_X) {
            x = -GameConfig.MAX_PLAYER_X;
        }

        boolean edgeImpact = false;
        scrapingEdge = false;
        if (touchedEdge) {
            float side = Math.signum(x);
            // Pressing into the barrier keeps the car pinned; releasing lets it peel away.
            boolean pullingAway = steerInput * side < -0.05f;
            boolean pushingIn = steerInput * side > 0.05f || outward;
            scrapingEdge = pushingIn || !pullingAway;
            if (scrapingEdge) {
                if (Math.abs(speed) > 1.0f) {
                    speed -= Math.signum(speed) * Math.min(Math.abs(speed),
                        GameConfig.CURB_SCRAPE_DECEL * dt);
                }
                if (!wasScrapingEdge) {
                    speed *= GameConfig.CURB_IMPACT_SPEED_MULTIPLIER;
                    edgeImpact = true;
                }
            }
        }
        wasScrapingEdge = scrapingEdge;
        topSpeed = Math.max(topSpeed, speed);
        return edgeImpact;
    }

    private void updateSpeed(float dt, boolean throttle, boolean brake, boolean handbrake) {
        if (brake) {
            if (speed > 0.3f) {
                speed = Math.max(0f, speed - GameConfig.BRAKE_DECEL * dt);
            } else {
                speed = Math.max(-GameConfig.REVERSE_MAX_SPEED,
                    speed - GameConfig.REVERSE_ACCEL * dt);
            }
        } else if (throttle) {
            if (speed < -0.3f) {
                speed = Math.min(0f, speed + GameConfig.BRAKE_DECEL * dt);
            } else {
                float n = clamp(speed / GameConfig.MAX_SPEED, 0f, 1f);
                float accel = lerp(GameConfig.ACCEL_LOW, GameConfig.ACCEL_HIGH, n * n);
                speed = Math.min(GameConfig.MAX_SPEED, speed + accel * dt);
            }
        } else {
            float drag = GameConfig.COAST_DECEL_BASE
                + GameConfig.COAST_DECEL_FACTOR * Math.abs(speed);
            if (speed > 0f) {
                speed = Math.max(0f, speed - drag * dt);
            } else if (speed < 0f) {
                speed = Math.min(0f, speed + drag * dt);
            }
        }

        if (handbrake) {
            float decel = GameConfig.HANDBRAKE_DECEL + 0.08f * Math.abs(speed);
            if (speed > 0f) {
                speed = Math.max(0f, speed - decel * dt);
            } else if (speed < 0f) {
                speed = Math.min(0f, speed + decel * dt);
            }
        }

        speed = clamp(speed, -GameConfig.REVERSE_MAX_SPEED, GameConfig.MAX_SPEED);
    }

    private void updateSteering(float dt, float steerInput, boolean handbrake) {
        // Visual steering angle follows input quickly.
        float visualTarget = steerInput;
        float visualBlend = 1f - (float) Math.exp(-9f * dt);
        steerVisual += (visualTarget - steerVisual) * visualBlend;

        float speedNorm = speedNorm();
        float direction = speed >= 0f ? 1f : -1f;
        float maxYaw;
        if (speedNorm <= 0.08f) {
            // Tight turning circle while manoeuvring at low speed.
            maxYaw = GameConfig.MAX_YAW_LOW_SPEED;
        } else {
            float t = (float) Math.pow(clamp((speedNorm - 0.08f) / 0.92f, 0f, 1f), 0.7f);
            maxYaw = lerp(GameConfig.MAX_YAW_LOW_SPEED, GameConfig.MAX_YAW_HIGH_SPEED, t);
        }
        float targetYaw = steerInput * maxYaw * (handbrake ? GameConfig.HANDBRAKE_YAW_FACTOR : 1f);
        targetYaw *= direction * clamp(Math.abs(speed) / 2.5f, 0f, 1f);
        float response = GameConfig.YAW_RESPONSE * (handbrake ? 1.2f : 1f);
        yaw += (targetYaw - yaw) * (1f - (float) Math.exp(-response * dt));
    }

    /** 0..1 forward speed factor. */
    public float speedNorm() {
        return clamp(speed / GameConfig.MAX_SPEED, 0f, 1f);
    }

    public float speedKmh() {
        return Math.abs(speed) * 3.6f;
    }

    public boolean isReversing() {
        return speed < -0.25f;
    }

    private static float clamp(float v, float min, float max) {
        return v < min ? min : Math.min(v, max);
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }
}
