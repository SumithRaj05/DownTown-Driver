package com.downtowndriver.world;

import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector3;
import com.downtowndriver.GameConfig;
import com.downtowndriver.gameplay.PlayerPhysics;
import com.downtowndriver.gfx.ModelFactory;

/** The player's sports car: physics state plus animated visual transform. */
public final class PlayerCar {
    private static final Vector3 Y_AXIS = new Vector3(0f, 1f, 0f);

    public final PlayerPhysics physics = new PlayerPhysics();
    public final ModelInstance instance;

    private final Matrix4 shadowTransform = new Matrix4();
    /** Visual body roll in radians (leans into corners). */
    private float roll;
    /** Visual nose pitch in radians (squat under acceleration, dive under braking). */
    private float pitch;
    private float bobTime;
    /** Extra rotation applied around Y after a crash (radians), eased in on impact. */
    private float crashYaw;
    private float crashLift;
    private float crashRoll;

    public PlayerCar(ModelFactory models) {
        instance = new ModelInstance(models.playerCarModel);
        reset(GameConfig.PLAYER_START_X, 0f);
    }

    public void reset(float x, float z) {
        physics.reset(x, z);
        roll = 0f;
        pitch = 0f;
        bobTime = 0f;
        crashYaw = 0f;
        crashLift = 0f;
        crashRoll = 0f;
        applyTransform();
    }

    /**
     * Advance the cosmetic animation to match the physics state.
     *
     * @param steerInput  -1..1 steering input (+1 turns toward +X / screen-left)
     * @param throttle    throttle held (pitch squat)
     * @param brake       brake held (pitch dive)
     */
    public void updateVisual(float dt, float steerInput, boolean throttle, boolean brake,
                             boolean crashed, float speedNorm) {
        dt = Math.min(Math.max(dt, 0f), 0.05f);
        float grip = Math.min(1f, Math.abs(physics.speed) / 7f);
        // Positive roll around +Z drops the -X (screen-right) flank: the body leans
        // outward when cornering toward screen-left (+1 steering).
        float targetRoll = steerInput * (0.030f + 0.055f * speedNorm) * grip;
        float accelPitch = brake ? 0.032f : (throttle ? -0.018f : 0f);
        float targetPitch = accelPitch * grip;
        float k = 1f - (float) Math.exp(-8f * dt);
        roll += (targetRoll - roll) * k;
        pitch += (targetPitch - pitch) * k;
        bobTime += dt;

        if (crashed) {
            float ck = 1f - (float) Math.exp(-6f * dt);
            crashYaw += (0.24f - crashYaw) * ck;
            crashLift += (0.16f - crashLift) * ck;
            crashRoll += (-0.11f - crashRoll) * ck;
        } else {
            crashYaw = 0f;
            crashLift = 0f;
            crashRoll = 0f;
        }
        applyTransform();
    }

    private void applyTransform() {
        float bob = physics.speed > 1f && Math.abs(crashLift) < 0.001f
            ? (float) Math.sin(bobTime * 17f) * 0.012f * Math.min(1f, physics.speed / 30f)
            : 0f;
        instance.transform.setToTranslation(physics.x, crashLift + bob, physics.z)
            .rotate(Y_AXIS, (float) Math.toDegrees(physics.yaw + crashYaw))
            .rotate(Vector3.Z, (float) Math.toDegrees(roll + crashRoll))
            .rotate(Vector3.X, (float) Math.toDegrees(pitch));

        float yawDeg = (float) Math.toDegrees(physics.yaw + crashYaw);
        shadowTransform.setToTranslation(physics.x, 0.035f, physics.z)
            .rotate(Y_AXIS, yawDeg)
            .scale(2.7f, 1f, 5.2f);
    }

    public Matrix4 getShadowTransform() {
        return shadowTransform;
    }
}
