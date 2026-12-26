package com.downtowndriver.gfx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.Disposable;

/**
 * 2D backdrop drawn behind the 3D scene: daylight gradient, sun glow, drifting
 * clouds and radial speed streaks at high velocity.
 */
public final class SkyRenderer implements Disposable {
    private final ShapeRenderer shapes = new ShapeRenderer();
    private final Matrix4 projection = new Matrix4();
    private float animTime;

    private static final float[][] CLOUDS = {
        // u (0..1), height above horizon (0..1), scale, drift speed, layer alpha
        {0.12f, 0.42f, 0.85f, 0.0040f, 0.88f},
        {0.42f, 0.30f, 0.55f, 0.0024f, 0.62f},
        {0.64f, 0.55f, 1.00f, 0.0032f, 0.92f},
        {0.86f, 0.36f, 0.62f, 0.0028f, 0.70f},
        {0.28f, 0.68f, 0.52f, 0.0018f, 0.55f},
        {0.03f, 0.22f, 0.46f, 0.0036f, 0.75f},
    };

    public void render(float width, float height, float dt, float horizonFraction,
                       float speedNorm, boolean driving) {
        if (width <= 0f || height <= 0f) {
            return;
        }
        animTime += Math.min(dt, 0.05f);
        projection.setToOrtho2D(0f, width, 0f, height);
        shapes.setProjectionMatrix(projection);

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        Gdx.gl.glDisable(GL20.GL_DEPTH_TEST);
        Gdx.gl.glDepthMask(false);

        shapes.begin(ShapeRenderer.ShapeType.Filled);
        drawGradient(width, height, horizonFraction);
        drawSun(width, height, horizonFraction);
        drawClouds(width, height, horizonFraction);
        if (driving && speedNorm > 0.42f) {
            drawSpeedLines(width, height, horizonFraction, speedNorm);
        }
        shapes.end();

        Gdx.gl.glDepthMask(true);
        Gdx.gl.glEnable(GL20.GL_DEPTH_TEST);
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    private void drawGradient(float w, float h, float hz) {
        float hzY = hz * h;
        float midY = Math.min(h * 0.97f, hzY + h * 0.17f);
        float topY = h;
        // Warm ground haze -> horizon cream -> light sky blue -> deep zenith blue.
        float[] stops = {0f, 0.32f, hzY, midY, topY};
        float[][] colors = {
            {0.93f, 0.83f, 0.72f},
            {0.98f, 0.88f, 0.76f},
            {1.00f, 0.91f, 0.79f},
            {0.47f, 0.77f, 0.99f},
            {0.14f, 0.43f, 0.87f}
        };
        int strips = 72;
        for (int i = 0; i < strips; i++) {
            float y0 = h * i / strips;
            float y1 = h * (i + 1) / strips;
            float ym = (y0 + y1) * 0.5f;
            float[] c = sampleStops(stops, colors, ym);
            shapes.setColor(c[0], c[1], c[2], 1f);
            shapes.rect(0f, y0, w, (y1 - y0) + 1f);
        }
    }

    private static float[] sampleStops(float[] stops, float[][] colors, float y) {
        if (y <= stops[0]) {
            return colors[0];
        }
        for (int i = 1; i < stops.length; i++) {
            if (y <= stops[i]) {
                float t = (y - stops[i - 1]) / Math.max(0.0001f, stops[i] - stops[i - 1]);
                float[] a = colors[i - 1];
                float[] b = colors[i];
                return new float[]{
                    a[0] + (b[0] - a[0]) * t,
                    a[1] + (b[1] - a[1]) * t,
                    a[2] + (b[2] - a[2]) * t
                };
            }
        }
        return colors[colors.length - 1];
    }

    private void drawSun(float w, float h, float hz) {
        float cx = w * 0.77f;
        float cy = Math.min(h * 0.93f, (hz + 0.26f) * h);
        float r = h * 0.048f;
        // Soft halo layers.
        shapes.setColor(1f, 0.95f, 0.78f, 0.07f);
        shapes.circle(cx, cy, r * 5.2f, 40);
        shapes.setColor(1f, 0.95f, 0.78f, 0.12f);
        shapes.circle(cx, cy, r * 3.2f, 36);
        shapes.setColor(1f, 0.96f, 0.82f, 0.24f);
        shapes.circle(cx, cy, r * 2.0f, 32);
        shapes.setColor(1f, 0.97f, 0.86f, 0.97f);
        shapes.circle(cx, cy, r, 30);
        shapes.setColor(1f, 1f, 0.95f, 0.9f);
        shapes.circle(cx, cy, r * 0.68f, 24);
    }

    private void drawClouds(float w, float h, float hz) {
        for (int i = 0; i < CLOUDS.length; i++) {
            float[] c = CLOUDS[i];
            float u = c[0] + animTime * c[3];
            u = u - (float) Math.floor(u);
            // Keep clouds inside a soft 10% margin so wrap-around is off-screen.
            float cx = (u * 1.2f - 0.1f) * w;
            float span = Math.max(0.11f, (1f - hz - 0.06f));
            float cy = (hz + 0.10f + c[1] * span * 0.72f) * h;
            float scale = c[2] * h * 0.062f;
            float alpha = c[4];
            drawCloud(cx, cy, scale, alpha);
        }
    }

    private void drawCloud(float cx, float cy, float s, float alpha) {
        // Cool underside shadow.
        shapes.setColor(0.80f, 0.88f, 0.97f, alpha * 0.55f);
        shapes.ellipse(cx - s * 1.55f, cy - s * 0.75f, s * 4.1f, s * 1.05f, 22);
        shapes.ellipse(cx - s * 0.55f, cy - s * 0.85f, s * 2.4f, s * 1.1f, 20);
        // Main puffs.
        shapes.setColor(1f, 1f, 1f, alpha);
        shapes.ellipse(cx - s * 2.1f, cy - s * 0.45f, s * 1.9f, s * 1.1f, 20);
        shapes.ellipse(cx - s * 1.05f, cy - s * 0.25f, s * 2.1f, s * 1.7f, 22);
        shapes.ellipse(cx - s * 0.25f, cy - s * 0.05f, s * 2.5f, s * 2.15f, 24);
        shapes.ellipse(cx + s * 0.95f, cy - s * 0.35f, s * 2.0f, s * 1.6f, 22);
        shapes.ellipse(cx + s * 1.9f, cy - s * 0.45f, s * 1.35f, s * 1.0f, 20);
        shapes.ellipse(cx - s * 0.9f, cy - s * 0.62f, s * 3.6f, s * 1.05f, 24);
    }

    private void drawSpeedLines(float w, float h, float hz, float speedNorm) {
        float strength = Math.max(0f, Math.min(1f, (speedNorm - 0.42f) / 0.58f));
        if (strength <= 0.01f) {
            return;
        }
        float cx = w * 0.5f;
        float cy = hz * h + h * 0.01f;
        float maxR = (float) Math.sqrt(w * w + h * h) * 0.52f;
        int perSide = 9;
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i < perSide; i++) {
                float frac = (animTime * (1.25f + 0.11f * i) + i * 0.37f) % 1f;
                float angle = -0.30f + (i / (float) (perSide - 1)) * 0.64f + 0.06f * (float) Math.sin(i * 12.9f);
                float dx = side * (float) Math.cos(angle);
                float dy = (float) Math.sin(angle);
                float r0 = (0.24f + frac * 0.5f) * maxR;
                float len = (0.07f + 0.05f * i % 3 * 0.02f + 0.05f * strength) * (0.8f + frac * 0.9f) * w * 0.22f;
                float x0 = cx + dx * r0;
                float y0 = cy + dy * r0;
                float x1 = cx + dx * (r0 + len);
                float y1 = cy + dy * (r0 + len);
                float alpha = strength * 0.42f * (float) Math.sin(Math.PI * frac);
                shapes.setColor(1f, 1f, 1f, alpha);
                shapes.rectLine(x0, y0, x1, y1, Math.max(1.2f, h * 0.0022f * (0.6f + frac)));
            }
        }
    }

    @Override
    public void dispose() {
        shapes.dispose();
    }
}
