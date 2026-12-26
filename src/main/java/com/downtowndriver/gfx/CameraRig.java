package com.downtowndriver.gfx;

import com.badlogic.gdx.graphics.PerspectiveCamera;
import com.downtowndriver.GameConfig;

/**
 * Third-person chase camera with a cinematic menu preview, speed-based FOV
 * and distance feedback, plus decaying impact shake.
 */
public final class CameraRig {
    public final PerspectiveCamera camera =
        new PerspectiveCamera(GameConfig.CAM_BASE_FOV, GameConfig.VIRTUAL_WIDTH, GameConfig.VIRTUAL_HEIGHT);

    private float camX;
    private float camY;
    private float camZ;
    private float lookX;
    private float lookY;
    private float lookZ;
    private float fov;
    private float shake;
    private float time;
    private boolean initialised;

    /** Fraction of the window height (from the bottom) where the horizon sits. */
    public float horizonFraction = 0.64f;

    public CameraRig() {
        camera.near = GameConfig.CAM_NEAR;
        camera.far = GameConfig.CAM_FAR;
        camera.up.set(0f, 1f, 0f);
        camera.position.set(0f, 4.4f, -9.4f);
        camera.lookAt(0f, 1.25f, 10.5f);
        camera.update();
    }

    public void resize(int width, int height) {
        camera.viewportWidth = width;
        camera.viewportHeight = height;
        camera.update();
    }

    /** Snap the camera to its resting pose on the next update. */
    public void reset() {
        initialised = false;
        shake = 0f;
    }

    public void addShake(float amount) {
        shake = Math.min(1.1f, Math.max(shake, amount));
    }

    public float getShake() {
        return shake;
    }

    /**
     * @param driving   true while actively driving (chase cam)
     * @param gameOver  true on the crash screen (slightly pulled back, looking at the wreck)
     */
    public void update(float dt, float px, float pz, float speedNorm,
                       boolean driving, boolean gameOver) {
        time += dt;
        dt = Math.min(dt, 0.05f);

        if (!initialised) {
            initialised = true;
            if (driving || gameOver) {
                camX = px * 0.80f;
                camY = GameConfig.CAM_BASE_HEIGHT;
                camZ = pz - GameConfig.CAM_BASE_DISTANCE;
                lookX = px * 0.86f;
                lookY = 1.25f;
                lookZ = pz + 10.5f;
                fov = GameConfig.CAM_BASE_FOV;
            } else {
                // Looking down +Z mirrors the X axis on screen, so the camera sits
                // at +X (screen left) and aims diagonally across the parked hero car.
                camX = px + 5.4f;
                camY = 3.1f;
                camZ = pz - 8.4f;
                lookX = px + 1.9f;
                lookY = 1.15f;
                lookZ = pz + 10.5f;
                fov = GameConfig.CAM_MENU_FOV;
            }
        }

        float tx;
        float ty;
        float tz;
        float lx;
        float ly;
        float lz;
        float tfov;
        float kPos;
        float kZ;

        if (!driving && !gameOver) {
            // Menu preview: slow cinematic drift with the parked hero car framed on the right.
            tx = px + 5.4f + (float) Math.sin(time * 0.33f) * 0.45f;
            ty = 3.1f + (float) Math.sin(time * 0.47f) * 0.14f;
            tz = pz - 8.4f;
            lx = px + 1.9f + (float) Math.sin(time * 0.33f) * 0.25f;
            ly = 1.15f;
            lz = pz + 10.5f;
            tfov = GameConfig.CAM_MENU_FOV;
            kPos = 1f - (float) Math.exp(-3.5f * dt);
            kZ = kPos;
        } else if (gameOver) {
            // Crash aftermath: pull back and focus on the wrecked car.
            tx = px * 0.78f + 1.8f;
            ty = 5.1f;
            tz = pz - 11.4f;
            lx = px;
            ly = 0.9f;
            lz = pz + 1.0f;
            tfov = 66f;
            kPos = 1f - (float) Math.exp(-3.2f * dt);
            kZ = 1f - (float) Math.exp(-3.2f * dt);
        } else {
            float dist = GameConfig.CAM_BASE_DISTANCE + GameConfig.CAM_MAX_EXTRA_DISTANCE * speedNorm;
            float height = GameConfig.CAM_BASE_HEIGHT + GameConfig.CAM_MAX_EXTRA_HEIGHT * speedNorm;
            tx = px * 0.80f;
            ty = height;
            tz = pz - dist;
            lx = px * 0.86f;
            ly = 1.25f;
            lz = pz + 10.5f;
            tfov = GameConfig.CAM_BASE_FOV + (GameConfig.CAM_MAX_FOV - GameConfig.CAM_BASE_FOV) * speedNorm;
            kPos = 1f - (float) Math.exp(-7.5f * dt);
            kZ = 1f; // crisp longitudinal tracking so speed feels direct
        }

        if (kPos >= 1f) {
            camX = tx;
            camY = ty;
        } else {
            camX += (tx - camX) * kPos;
            camY += (ty - camY) * kPos;
        }
        if (kZ >= 1f) {
            camZ = tz;
            lookZ = lz;
            lookX = lx;
            lookY = ly;
        } else {
            camZ += (tz - camZ) * kZ;
            lookX += (lx - lookX) * kPos;
            lookY += (ly - lookY) * kPos;
            lookZ += (lz - lookZ) * (1f - (float) Math.exp(-9f * dt));
        }
        fov += (tfov - fov) * (1f - (float) Math.exp(-4.5f * dt));

        // Decaying impact shake.
        float shakeAmount = shake;
        shake *= (float) Math.exp(-5.5f * dt);
        if (shake < 0.002f) {
            shake = 0f;
        }
        float ox = ((float) Math.sin(time * 47f) * 0.6f + (float) Math.sin(time * 29.3f) * 0.4f) * shakeAmount * 0.38f;
        float oy = (float) Math.sin(time * 53.7f + 1.3f) * shakeAmount * 0.30f;

        camera.position.set(camX + ox, camY + oy, camZ);
        camera.up.set((float) Math.sin(time * 37f) * shakeAmount * 0.035f, 1f, 0f);
        camera.lookAt(lookX + ox * 0.4f, lookY + oy * 0.5f, lookZ);
        camera.fieldOfView = Math.min(92f, Math.max(40f, fov + shakeAmount * 4.5f));
        camera.update();

        // Where the horizon falls on screen for the current pitch/FOV.
        float pitch = (float) Math.asin(Math.max(-0.95f, Math.min(0.95f, -camera.direction.y)));
        float halfFov = (float) Math.toRadians(camera.fieldOfView * 0.5f);
        float frac = 0.5f + (float) (Math.tan(pitch) / (2.0 * Math.tan(halfFov)));
        horizonFraction = Math.max(0.40f, Math.min(0.86f, frac));
    }
}
