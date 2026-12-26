package com.downtowndriver.world;

import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.IntMap;
import com.downtowndriver.GameConfig;
import com.downtowndriver.gfx.Archetype;
import com.downtowndriver.gfx.ModelFactory;

import java.util.Random;

/**
 * Streams the procedurally populated city boulevard in 40 m chunks. Chunks are
 * generated deterministically from their index, then recycled once they fall
 * behind the camera.
 */
public final class CityWorld {
    /** Enough chunks to cover [focusZ - 80, focusZ + 560] at 40 m each. */
    private static final int CHUNK_COUNT = 17;

    private static final class Chunk {
        int index;
        boolean inUse;
        final Array<ModelInstance> instances = new Array<>();
    }

    private final ModelFactory models;
    private final Chunk[] chunks = new Chunk[CHUNK_COUNT];
    private final IntMap<Chunk> active = new IntMap<>();
    private final Array<ModelInstance> instances = new Array<>();

    private int minIndex = Integer.MIN_VALUE;
    private int maxIndex = Integer.MIN_VALUE;

    public CityWorld(ModelFactory models) {
        this.models = models;
        for (int i = 0; i < CHUNK_COUNT; i++) {
            chunks[i] = new Chunk();
        }
    }

    public Array<ModelInstance> getInstances() {
        return instances;
    }

    public void reset(float focusZ) {
        active.clear();
        instances.clear();
        for (Chunk c : chunks) {
            c.inUse = false;
            c.index = Integer.MIN_VALUE;
            c.instances.clear();
        }
        minIndex = Integer.MIN_VALUE;
        maxIndex = Integer.MIN_VALUE;
        update(focusZ);
    }

    public void update(float focusZ) {
        int min = (int) Math.floor((focusZ - GameConfig.CHUNKS_BEHIND) / GameConfig.CHUNK_LENGTH);
        int max = (int) Math.floor((focusZ + GameConfig.CHUNKS_AHEAD) / GameConfig.CHUNK_LENGTH);
        if (min == minIndex && max == maxIndex) {
            return;
        }

        boolean changed = false;
        for (Chunk c : chunks) {
            if (c.inUse && (c.index < min || c.index > max)) {
                active.remove(c.index);
                c.inUse = false;
                c.instances.clear();
                changed = true;
            }
        }
        for (int i = min; i <= max; i++) {
            if (active.containsKey(i)) {
                continue;
            }
            Chunk free = null;
            for (Chunk c : chunks) {
                if (!c.inUse) {
                    free = c;
                    break;
                }
            }
            if (free == null) {
                break;
            }
            buildChunk(free, i);
            active.put(i, free);
            changed = true;
        }
        if (changed || minIndex == Integer.MIN_VALUE) {
            minIndex = min;
            maxIndex = max;
            refreshInstances();
        }
    }

    private void refreshInstances() {
        instances.clear();
        for (int i = minIndex; i <= maxIndex; i++) {
            Chunk c = active.get(i);
            if (c != null) {
                instances.addAll(c.instances);
            }
        }
    }

    private void buildChunk(Chunk chunk, int index) {
        chunk.index = index;
        chunk.inUse = true;
        chunk.instances.clear();

        Random rng = new Random(index * 0x9E3779B97F4A7C15L + 0x51ED270B1L);
        float z0 = index * GameConfig.CHUNK_LENGTH;

        // Road, markings, sidewalks and lawns.
        ModelInstance road = new ModelInstance(models.roadTileModel);
        road.transform.setToTranslation(0f, 0f, z0);
        chunk.instances.add(road);

        // Distant skyline towers behind the street-front buildings.
        for (int side = -1; side <= 1; side += 2) {
            addTower(chunk, rng, side, z0, 0.86f, 31f, 10f);
            if (rng.nextFloat() < 0.34f) {
                addTower(chunk, rng, side, z0, 1.0f, 53f, 14f);
            }
        }

        // Street-front lots: two 20 m plots per side, mostly buildings with pocket parks.
        int lastBuilding = -1;
        for (int side = -1; side <= 1; side += 2) {
            boolean parkFirst = rng.nextFloat() < 0.24f;
            for (int lot = 0; lot < 2; lot++) {
                float lotZ = z0 + 10f + lot * 20f;
                boolean park = lot == 0 ? parkFirst : (!parkFirst && rng.nextFloat() < 0.22f);
                if (park) {
                    Archetype arch = models.park;
                    ModelInstance mi = new ModelInstance(arch.model);
                    placeFrontLot(mi, side, arch, lotZ);
                    chunk.instances.add(mi);
                } else {
                    int count = models.buildings.length;
                    int idx = rng.nextInt(count);
                    if (idx == lastBuilding) {
                        idx = (idx + 1 + rng.nextInt(count - 1)) % count;
                    }
                    lastBuilding = idx;
                    Archetype arch = models.buildings[idx];
                    ModelInstance mi = new ModelInstance(arch.model);
                    placeFrontLot(mi, side, arch, lotZ + (rng.nextFloat() - 0.5f) * 0.6f);
                    chunk.instances.add(mi);
                }
            }
        }

        // Sidewalk trees and street lamps.
        for (int side = -1; side <= 1; side += 2) {
            for (int k = 0; k < 2; k++) {
                float treeZ = z0 + k * 20f;
                int treeIdx = rng.nextInt(models.treeModels.length);
                ModelInstance tree = new ModelInstance(models.treeModels[treeIdx]);
                tree.transform.setToTranslation(side * 9.55f, 0.14f, treeZ)
                    .rotate(Vector3.Y, rng.nextInt(4) * 90f);
                chunk.instances.add(tree);

                float lampZ = z0 + 10f + k * 20f;
                ModelInstance lamp = new ModelInstance(models.lampModel);
                lamp.transform.setToTranslation(side * 7.95f, 0.14f, lampZ);
                if (side < 0) {
                    lamp.transform.rotate(Vector3.Y, 180f);
                }
                chunk.instances.add(lamp);
            }
        }
    }

    private void addTower(Chunk chunk, Random rng, int side, float z0, float probability,
                          float baseX, float extraX) {
        if (rng.nextFloat() >= probability) {
            return;
        }
        Archetype arch = models.towers[rng.nextInt(models.towers.length)];
        float x = side * (baseX + rng.nextFloat() * extraX);
        float z = z0 + 4f + rng.nextFloat() * (GameConfig.CHUNK_LENGTH - 8f);
        ModelInstance mi = new ModelInstance(arch.model);
        mi.transform.setToTranslation(x, 0f, z).rotate(Vector3.Y, rng.nextInt(4) * 90f);
        chunk.instances.add(mi);
    }

    private static void placeFrontLot(ModelInstance mi, int side, Archetype arch, float lotZ) {
        float x = side * (GameConfig.BUILDING_LINE + arch.depth * 0.5f);
        mi.transform.setToTranslation(x, 0f, lotZ);
        if (side < 0) {
            mi.transform.rotate(Vector3.Y, 180f);
        }
    }
}
