package com.downtowndriver.gfx;

import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Array;

import java.util.Random;

/**
 * Pooled 3D cube particles for crash explosions, sparks and smoke. Four pools
 * of pre-built ModelInstances (one per colour) keep rendering allocation-free.
 */
public final class ParticleSystem {
    private static final int TYPES = 4;
    private static final int PER_TYPE = 44;

    private static final class Particle {
        float x;
        float y;
        float z;
        float vx;
        float vy;
        float vz;
        float life;
        float maxLife;
        float size;
        float gravity;
        float drag;
        float spin;
        float rot;
        boolean active;
        ModelInstance instance;
    }

    private final Particle[][] groups = new Particle[TYPES][PER_TYPE];
    private final int[] cursor = new int[TYPES];
    private final Array<ModelInstance> renderList = new Array<>();
    private final Random rng = new Random(0x5EED5EEDL);

    public ParticleSystem(ModelFactory models) {
        for (int t = 0; t < TYPES; t++) {
            for (int i = 0; i < PER_TYPE; i++) {
                Particle p = new Particle();
                p.instance = new ModelInstance(models.particleModels[t]);
                groups[t][i] = p;
            }
        }
    }

    public void clear() {
        for (int t = 0; t < TYPES; t++) {
            for (int i = 0; i < PER_TYPE; i++) {
                groups[t][i].active = false;
            }
        }
        renderList.clear();
    }

    private void spawn(int type, float x, float y, float z, float vx, float vy, float vz,
                       float life, float size, float gravity, float drag, float spin) {
        Particle[] group = groups[type];
        int idx = cursor[type];
        cursor[type] = (idx + 1) % PER_TYPE;
        Particle p = group[idx];
        p.active = true;
        p.x = x;
        p.y = y;
        p.z = z;
        p.vx = vx;
        p.vy = vy;
        p.vz = vz;
        p.life = life;
        p.maxLife = life;
        p.size = size;
        p.gravity = gravity;
        p.drag = drag;
        p.spin = spin;
        p.rot = rng.nextFloat() * 360f;
    }

    /** Small shower of sparks thrown from a curb scrape. */
    public void emitScrape(float x, float z, float dirX, float dirZ) {
        for (int i = 0; i < 3; i++) {
            int type = (i % 2 == 0) ? ModelFactory.PARTICLE_SPARK : ModelFactory.PARTICLE_ORANGE;
            float spread = (rng.nextFloat() - 0.5f) * 4.5f;
            float vx = dirX * (2.5f + rng.nextFloat() * 3.5f) + spread;
            float vz = dirZ * (2.0f + rng.nextFloat() * 3.0f) + (rng.nextFloat() - 0.5f) * 2.0f;
            float vy = 1.6f + rng.nextFloat() * 3.0f;
            spawn(type, x, 0.22f, z, vx, vy, vz, 0.28f + rng.nextFloat() * 0.25f,
                0.075f + rng.nextFloat() * 0.05f, 13f, 1.4f, 260f + rng.nextFloat() * 240f);
        }
    }

    /** Full collision explosion: fireball, glowing embers and billowing smoke. */
    public void emitExplosion(float x, float z) {
        for (int i = 0; i < 20; i++) {
            float ang = rng.nextFloat() * 360f;
            float speed = 2.5f + rng.nextFloat() * 7.5f;
            float vx = (float) Math.cos(Math.toRadians(ang)) * speed;
            float vz = (float) Math.sin(Math.toRadians(ang)) * speed * 0.9f + 2.5f;
            float vy = 2.0f + rng.nextFloat() * 6.5f;
            int type = i % 3 == 0 ? ModelFactory.PARTICLE_EMBER
                : (i % 3 == 1 ? ModelFactory.PARTICLE_ORANGE : ModelFactory.PARTICLE_SPARK);
            spawn(type, x + (rng.nextFloat() - 0.5f) * 1.2f, 0.6f + rng.nextFloat() * 0.6f,
                z + (rng.nextFloat() - 0.5f) * 1.6f, vx, vy, vz,
                0.55f + rng.nextFloat() * 0.65f, 0.14f + rng.nextFloat() * 0.18f,
                11f, 0.9f, 200f + rng.nextFloat() * 400f);
        }
        for (int i = 0; i < 14; i++) {
            float ang = rng.nextFloat() * 360f;
            float speed = 0.6f + rng.nextFloat() * 2.4f;
            spawn(ModelFactory.PARTICLE_SMOKE,
                x + (rng.nextFloat() - 0.5f) * 1.6f, 0.7f + rng.nextFloat() * 1.0f,
                z + (rng.nextFloat() - 0.5f) * 1.8f,
                (float) Math.cos(Math.toRadians(ang)) * speed, 1.2f + rng.nextFloat() * 2.2f,
                (float) Math.sin(Math.toRadians(ang)) * speed,
                0.9f + rng.nextFloat() * 0.8f, 0.30f + rng.nextFloat() * 0.36f,
                -0.8f, 1.6f, 40f + rng.nextFloat() * 80f);
        }
    }

    /** A puff of smoke when the engine starts or a car respawns (cosmetic). */
    public void emitSmokePuff(float x, float z) {
        for (int i = 0; i < 4; i++) {
            spawn(ModelFactory.PARTICLE_SMOKE, x + (rng.nextFloat() - 0.5f) * 0.8f, 0.5f,
                z + (rng.nextFloat() - 0.5f) * 0.8f, (rng.nextFloat() - 0.5f) * 1.4f,
                1.0f + rng.nextFloat() * 0.8f, (rng.nextFloat() - 0.5f) * 1.4f,
                0.45f + rng.nextFloat() * 0.3f, 0.26f + rng.nextFloat() * 0.18f, -0.4f, 2.0f, 60f);
        }
    }

    public void update(float dt) {
        if (dt <= 0f) {
            return;
        }
        dt = Math.min(dt, 0.05f);
        for (int t = 0; t < TYPES; t++) {
            for (int i = 0; i < PER_TYPE; i++) {
                Particle p = groups[t][i];
                if (!p.active) {
                    continue;
                }
                p.life -= dt;
                if (p.life <= 0f) {
                    p.active = false;
                    continue;
                }
                p.vy -= p.gravity * dt;
                float dragFactor = Math.max(0f, 1f - p.drag * dt);
                p.vx *= dragFactor;
                p.vz *= dragFactor;
                p.x += p.vx * dt;
                p.y += p.vy * dt;
                p.z += p.vz * dt;
                p.rot += p.spin * dt;
                if (p.y < 0.06f) {
                    p.y = 0.06f;
                    p.vy = -p.vy * 0.32f;
                    p.vx *= 0.55f;
                    p.vz *= 0.55f;
                }
            }
        }
    }

    public void render(ModelBatch batch, Environment environment) {
        renderList.clear();
        for (int t = 0; t < TYPES; t++) {
            for (int i = 0; i < PER_TYPE; i++) {
                Particle p = groups[t][i];
                if (!p.active) {
                    continue;
                }
                float lifeFrac = Math.max(0f, p.life / p.maxLife);
                float scale = p.size;
                if (t == ModelFactory.PARTICLE_SMOKE) {
                    scale = p.size * (1.6f - lifeFrac * 0.75f);
                } else if (t <= ModelFactory.PARTICLE_ORANGE) {
                    scale = p.size * (0.35f + 0.65f * lifeFrac);
                }
                p.instance.transform.setToTranslation(p.x, Math.max(0.05f, p.y), p.z)
                    .rotate(Vector3.Y, p.rot)
                    .rotate(Vector3.X, p.rot * 0.6f)
                    .scale(scale, scale, scale);
                renderList.add(p.instance);
            }
        }
        if (renderList.size > 0) {
            batch.render(renderList, environment);
        }
    }
}
