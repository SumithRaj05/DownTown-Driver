package com.downtowndriver.world;

import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.utils.Array;
import com.downtowndriver.GameConfig;
import com.downtowndriver.gameplay.Collision;

import java.util.Random;

/**
 * Pooled AI traffic: same-direction cars in the two right-hand lanes and
 * oncoming cars in the two left-hand lanes. Handles respawning, spacing,
 * close-pass detection events and collision queries.
 */
public final class TrafficManager {
    /** A single traffic report produced when a car passes the player. */
    public static final class PassEvent {
        public boolean oncoming;
        /** Lateral clearance between the car bodies in metres (negative if overlapping). */
        public float gap;
        public float carX;
        public float carZ;
    }

    public static final class Car {
        public boolean active;
        public int styleIndex;
        public boolean oncoming;
        public int lane;
        public float x;
        public float z;
        public float speed;
        public float baseSpeed;
        public float halfWidth;
        public float halfLength;
        public float prevRel;
        public ModelInstance instance;
    }

    private static final float[] INITIAL_OFFSETS = {64f, 140f, 215f, 292f, 370f};

    private final com.downtowndriver.gfx.ModelFactory models;
    private final Car[] cars = new Car[GameConfig.TRAFFIC_POOL_SIZE];
    private final Array<PassEvent> passes = new Array<>();
    private final Random rng = new Random(0xC0FFEE11L);

    private int activeCount;
    private int targetActive = GameConfig.INITIAL_TRAFFIC;
    private int level = 1;
    private int lastStyle = -1;
    private float spawnCooldown;
    private boolean previewMode;

    public TrafficManager(com.downtowndriver.gfx.ModelFactory models) {
        this.models = models;
        for (int i = 0; i < cars.length; i++) {
            cars[i] = new Car();
        }
    }

    public Array<PassEvent> getPasses() {
        return passes;
    }

    public int getActiveCount() {
        return activeCount;
    }

    public void setLevel(int level) {
        this.level = Math.max(1, level);
        this.targetActive = Math.min(GameConfig.MAX_TRAFFIC,
            GameConfig.INITIAL_TRAFFIC + (this.level - 1));
    }

    public int getLevel() {
        return level;
    }

    /** Clear the road and lay out the opening traffic pattern ahead of the player. */
    public void reset(float playerZ, boolean preview) {
        previewMode = preview;
        level = 1;
        targetActive = GameConfig.INITIAL_TRAFFIC;
        spawnCooldown = 0f;
        lastStyle = -1;
        passes.clear();
        activeCount = 0;
        for (Car c : cars) {
            c.active = false;
            c.instance = null;
        }
        for (int lane = 0; lane < GameConfig.LANES; lane++) {
            float x = GameConfig.LANE_X[lane];
            boolean oncoming = lane < GameConfig.ONCOMING_LANES;
            for (int i = 0; i < INITIAL_OFFSETS.length; i++) {
                Car slot = findFreeCar();
                if (slot == null) {
                    break;
                }
                float jitter = (rng.nextFloat() - 0.5f) * 16f;
                float z = playerZ + INITIAL_OFFSETS[i] + jitter;
                activate(slot, lane, oncoming, x, z, playerZ);
            }
        }
    }

    private Car findFreeCar() {
        for (Car c : cars) {
            if (!c.active) {
                return c;
            }
        }
        return null;
    }

    private void activate(Car c, int lane, boolean oncoming, float x, float z, float playerZ) {
        int style = rng.nextInt(models.trafficStyles.length);
        if (style == lastStyle) {
            style = (style + 1 + rng.nextInt(models.trafficStyles.length - 1))
                % models.trafficStyles.length;
        }
        lastStyle = style;
        c.active = true;
        c.lane = lane;
        c.oncoming = oncoming;
        c.styleIndex = style;
        c.x = x;
        c.z = z;
        c.halfWidth = models.trafficStyles[style].halfWidth;
        c.halfLength = models.trafficStyles[style].halfLength;
        float scaling = (level - 1) * GameConfig.TRAFFIC_SPEED_PER_LEVEL;
        if (oncoming) {
            c.baseSpeed = Math.min(GameConfig.ONCOMING_SPEED_MAX,
                GameConfig.ONCOMING_SPEED_MIN + rng.nextFloat()
                    * (GameConfig.ONCOMING_SPEED_MAX - GameConfig.ONCOMING_SPEED_MIN) + scaling);
        } else {
            c.baseSpeed = Math.min(GameConfig.FORWARD_SPEED_MAX,
                GameConfig.FORWARD_SPEED_MIN + rng.nextFloat()
                    * (GameConfig.FORWARD_SPEED_MAX - GameConfig.FORWARD_SPEED_MIN) + scaling);
        }
        c.speed = c.baseSpeed;
        c.prevRel = z - playerZ;
        c.instance = new ModelInstance(models.trafficModels[style]);
        updateInstance(c);
        activeCount++;
    }

    private void deactivate(Car c) {
        if (c.active) {
            c.active = false;
            c.instance = null;
            activeCount--;
        }
    }

    private void updateInstance(Car c) {
        c.instance.transform.setToTranslation(c.x, 0f, c.z);
        if (c.oncoming) {
            c.instance.transform.rotate(0f, 1f, 0f, 180f);
        }
    }

    /**
     * Advance traffic. Fills {@link #getPasses()} with this frame's pass events.
     *
     * @param preview true while on the menu (no pass events, denser oncoming flow)
     */
    public void update(float dt, float playerX, float playerZ, float playerSpeed,
                       float playerHalfW, boolean preview) {
        previewMode = preview;
        passes.clear();
        if (dt > 0f) {
            dt = Math.min(dt, 0.05f);
            targetActive = Math.min(GameConfig.MAX_TRAFFIC,
                GameConfig.INITIAL_TRAFFIC + Math.max(0, level - 1));

            // Move cars with simple same-lane car-following.
            for (Car c : cars) {
                if (!c.active) {
                    continue;
                }
                float target = c.baseSpeed;
                float nearestGap = Float.MAX_VALUE;
                float aheadSpeed = 0f;
                for (Car other : cars) {
                    if (other == c || !other.active || other.lane != c.lane) {
                        continue;
                    }
                    float gap = c.oncoming ? (c.z - other.z) : (other.z - c.z);
                    if (gap > 0f && gap < nearestGap) {
                        nearestGap = gap;
                        aheadSpeed = other.speed;
                    }
                }
                if (nearestGap < 46f) {
                    target = Math.min(target, aheadSpeed + Math.max(0f, nearestGap - 9f) * 0.8f);
                }
                float delta = target - c.speed;
                c.speed += Math.max(-11f * dt, Math.min(3.2f * dt, delta));

                c.z += (c.oncoming ? -1f : 1f) * c.speed * dt;
                float rel = c.z - playerZ;
                if (!preview && c.prevRel > 0f && rel <= 0f) {
                    PassEvent e = new PassEvent();
                    e.oncoming = c.oncoming;
                    e.gap = Collision.lateralGap(playerX, c.x, playerHalfW, c.halfWidth);
                    e.carX = c.x;
                    e.carZ = c.z;
                    passes.add(e);
                }
                c.prevRel = rel;
            }

            // Despawn anything that slipped out of the streaming window.
            for (Car c : cars) {
                if (!c.active) {
                    continue;
                }
                if (c.z < playerZ - GameConfig.TRAFFIC_DESPAWN_BEHIND
                    || c.z > playerZ + GameConfig.TRAFFIC_DESPAWN_AHEAD) {
                    deactivate(c);
                }
            }

            // Top up the active count gradually.
            spawnCooldown -= dt;
            if (activeCount < targetActive && spawnCooldown <= 0f) {
                if (trySpawn(playerZ, playerSpeed, preview)) {
                    spawnCooldown = 0.12f;
                } else {
                    spawnCooldown = 0.05f;
                }
            }
            // Safety: if somehow well below target, attempt several spawns.
            int attempts = 0;
            while (activeCount < targetActive && attempts < 3) {
                if (trySpawn(playerZ, playerSpeed, preview)) {
                    attempts++;
                } else {
                    break;
                }
            }
        }
        for (Car c : cars) {
            if (c.active) {
                updateInstance(c);
            }
        }
    }

    private boolean trySpawn(float playerZ, float playerSpeed, boolean preview) {
        for (int attempt = 0; attempt < 10; attempt++) {
            int lane = rng.nextInt(GameConfig.LANES);
            boolean oncoming = lane < GameConfig.ONCOMING_LANES;
            float z;
            if (oncoming) {
                float near = preview ? 110f : (playerSpeed > 22f ? 240f : 150f);
                z = playerZ + near + rng.nextFloat() * 200f;
            } else if (lane == GameConfig.PLAYER_LANE) {
                // Never spawn behind the player in their own lane: no unfair rear-end hits.
                z = playerZ + 115f + rng.nextFloat() * 325f;
            } else {
                // Adjacent forward lane: mix of cars ahead and cars joining from behind.
                if (!preview && rng.nextFloat() < 0.30f) {
                    z = playerZ - 44f + rng.nextFloat() * 14f;
                } else {
                    z = playerZ + 70f + rng.nextFloat() * 370f;
                }
            }
            if (z < playerZ - 45f || z > playerZ + 455f) {
                continue;
            }
            if (preview && lane == GameConfig.PLAYER_LANE && z < playerZ + 55f) {
                continue;
            }
            if (!isSpotClear(lane, z, playerZ)) {
                continue;
            }
            Car slot = findFreeCar();
            if (slot == null) {
                return false;
            }
            activate(slot, lane, oncoming, GameConfig.LANE_X[lane], z, playerZ);
            return true;
        }
        return false;
    }

    private boolean isSpotClear(int lane, float z, float playerZ) {
        int otherLanesNear = 0;
        boolean[] laneNear = new boolean[GameConfig.LANES];
        for (Car c : cars) {
            if (!c.active) {
                continue;
            }
            if (c.lane == lane) {
                if (Math.abs(c.z - z) < GameConfig.MIN_TRAFFIC_GAP) {
                    return false;
                }
            } else if (Math.abs(c.z - z) < 13f) {
                laneNear[c.lane] = true;
            }
        }
        if (Math.abs(z - playerZ) < 22f) {
            return false;
        }
        for (boolean near : laneNear) {
            if (near) {
                otherLanesNear++;
            }
        }
        // Avoid spawning into a three-lane wall that would leave no escape route.
        return otherLanesNear < 2;
    }

    /** Test the player's OBB against every active traffic car. */
    public Car findCollision(float px, float pz, float playerYaw, float pHalfW, float pHalfL) {
        for (Car c : cars) {
            if (!c.active) {
                continue;
            }
            if (Math.abs(c.z - pz) > c.halfLength + pHalfL + 0.5f) {
                continue;
            }
            if (Math.abs(c.x - px) > c.halfWidth + pHalfW + 1.2f) {
                continue;
            }
            float cYaw = c.oncoming ? (float) Math.PI : 0f;
            if (Collision.obbOverlap(px, pz, playerYaw, pHalfW, pHalfL,
                c.x, c.z, cYaw, c.halfWidth, c.halfLength)) {
                return c;
            }
        }
        return null;
    }

    /** Fill {@code out} with the instances that should be drawn this frame. */
    public void collectInstances(Array<ModelInstance> out) {
        out.clear();
        for (Car c : cars) {
            if (c.active) {
                out.add(c.instance);
            }
        }
    }

    public Car[] getCars() {
        return cars;
    }
}
