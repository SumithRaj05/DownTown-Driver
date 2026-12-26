package com.downtowndriver.gfx;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.graphics.g3d.utils.MeshPartBuilder;

/**
 * Procedural mid-rise buildings, skyscraper towers and their facade details.
 *
 * <p>Local coordinates: front facade at -X (facing the road), width along Z,
 * ground at y = 0. Right-hand lots are placed without rotation and left-hand
 * lots are rotated 180 degrees around Y.</p>
 */
final class CityModels {
    private static final Color ROOF_DECK = Colors.rgb(0x6F7680);
    private static final Color ROOF_UNIT = Colors.rgb(0xB7BEC7);
    private static final Color ROOF_UNIT_DARK = Colors.rgb(0x4B525C);
    private static final Color SHOP_GLASS = Colors.rgb(0x1E3A55);
    private static final Color SHOP_GLASS_LIGHT = Colors.rgb(0x38678C);
    private static final Color LIT_WINDOW = Colors.rgb(0xFFE7A6);
    private static final Color FRAME = Colors.rgb(0xEDE7DA);
    private static final Color TANK_WOOD = Colors.rgb(0x8C6B52);
    private static final Color TANK_DARK = Colors.rgb(0x4A4F58);
    private static final Color ANTENNA = Colors.rgb(0xD8DDE4);
    private static final Color BEACON = Colors.rgb(0xFF4040);

    private static final float GROUND_H = 4.2f;
    private static final float FLOOR_H = 3.1f;

    private CityModels() {
    }

    // ==================================================================
    // Mid-rise buildings
    // ==================================================================

    private static final class BuildingSpec {
        final String id;
        final float width;
        final float depth;
        final int floors;
        final int body;
        final int trim;
        final int glass;
        final int awning;
        final int sign;
        final int style;      // 0 = punched grid, 1 = ribbon, 2 = vertical strips
        final boolean balconies;
        final boolean waterTank;

        BuildingSpec(String id, float width, float depth, int floors, int body, int trim,
                     int glass, int awning, int sign, int style, boolean balconies,
                     boolean waterTank) {
            this.id = id;
            this.width = width;
            this.depth = depth;
            this.floors = floors;
            this.body = body;
            this.trim = trim;
            this.glass = glass;
            this.awning = awning;
            this.sign = sign;
            this.style = style;
            this.balconies = balconies;
            this.waterTank = waterTank;
        }
    }

    private static final BuildingSpec[] BUILDINGS = {
        new BuildingSpec("cream_classic", 16.6f, 14.0f, 4, 0xF3E2C7, 0xE0C7A2, 0x3F6A93, 0xD9534F, 0x2C6E8F, 0, true, true),
        new BuildingSpec("peach_modern", 17.4f, 13.6f, 6, 0xF5B48C, 0xE0966C, 0x376182, 0x2A9D8F, 0xE76F51, 1, false, false),
        new BuildingSpec("mint_classic", 15.6f, 15.0f, 3, 0x9FD8CB, 0x7EC1B3, 0x3B6488, 0xF4A261, 0x264653, 0, true, true),
        new BuildingSpec("sunny_grid", 17.0f, 13.2f, 5, 0xFFE08A, 0xEFC45A, 0x3F648E, 0xE76F51, 0x3D405B, 0, false, true),
        new BuildingSpec("sky_ribbon", 16.2f, 14.4f, 7, 0xA9CFF0, 0x86B2DE, 0x2F567C, 0xF4A261, 0xE63946, 1, false, false),
        new BuildingSpec("blush_classic", 16.8f, 13.4f, 4, 0xF6C6D0, 0xE7A6B6, 0x44688F, 0x6D597A, 0x355070, 0, true, true),
        new BuildingSpec("terracotta_vertical", 17.6f, 14.0f, 5, 0xF29E74, 0xDB8459, 0x2C4C6B, 0xF4E285, 0x264653, 2, false, false),
        new BuildingSpec("periwinkle_ribbon", 15.8f, 14.8f, 8, 0xB9C6F2, 0x9AAAE0, 0x2E5378, 0xFFB703, 0x023047, 1, false, false),
        new BuildingSpec("stone_classic", 17.2f, 13.8f, 4, 0xE9E5DC, 0xCFC8B9, 0x3E648C, 0x2A9D8F, 0xE63946, 0, true, true),
        new BuildingSpec("sage_modern", 16.4f, 14.2f, 6, 0xC6DEA0, 0xA8C680, 0x35597D, 0xE76F51, 0x3A5A40, 2, false, false),
    };

    static Archetype[] buildBuildings() {
        Archetype[] out = new Archetype[BUILDINGS.length];
        for (int i = 0; i < BUILDINGS.length; i++) {
            BuildingSpec spec = BUILDINGS[i];
            final int index = i;
            Model model = Geom.create(spec.id, b -> paintBuilding(b, spec, index));
            float height = GROUND_H + spec.floors * FLOOR_H;
            out[i] = new Archetype(model, spec.width, spec.depth, height);
        }
        return out;
    }

    private static void paintBuilding(MeshPartBuilder b, BuildingSpec spec, int seed) {
        float w = spec.width;
        float d = spec.depth;
        float h = GROUND_H + spec.floors * FLOOR_H;
        float hw = w * 0.5f;
        float hd = d * 0.5f;
        Color body = Colors.rgb(spec.body);
        Color trim = Colors.rgb(spec.trim);
        Color glass = Colors.rgb(spec.glass);
        Color glassLight = Colors.mix(glass, Color.WHITE, 0.22f);
        Color awning = Colors.rgb(spec.awning);
        Color sign = Colors.rgb(spec.sign);

        // Main volume.
        Geom.box(b, body, 0f, h * 0.5f, 0f, d, h, w);
        // Corner quoins / pilasters for a crisp silhouette.
        for (float sx : new float[]{-1f, 1f}) {
            for (float sz : new float[]{-1f, 1f}) {
                Geom.box(b, trim, sx * (hd - 0.16f), h * 0.5f, sz * (hw - 0.16f),
                    0.62f, h + 0.05f, 0.62f);
            }
        }

        paintGroundFloor(b, spec, hw, hd, trim, awning, sign);
        paintUpperFloors(b, spec, hw, hd, h, glass, glassLight, trim, seed);
        paintRoofline(b, spec, hw, hd, h, body, trim);
    }

    private static void paintGroundFloor(MeshPartBuilder b, BuildingSpec spec, float hw, float hd,
                                         Color trim, Color awning, Color sign) {
        float w = spec.width;
        float bayCount = 3f;
        float bay = (w - 0.9f) / bayCount;
        float frontX = -hd - 0.05f;

        // Stone base course.
        Geom.box(b, trim, 0f, 0.35f, 0f, spec.depth + 0.22f, 0.7f, w + 0.22f);

        // Shop bays with pillars between them.
        for (int i = 0; i < 3; i++) {
            float z = -hw + 0.45f + bay * (i + 0.5f);
            Geom.box(b, SHOP_GLASS, frontX, 1.95f, z, 0.10f, 2.35f, bay - 0.34f);
            Geom.box(b, SHOP_GLASS_LIGHT, frontX - 0.04f, 2.1f, z - bay * 0.22f,
                0.04f, 1.8f, bay * 0.16f);
            // Door handle / mullion.
            Geom.box(b, trim, frontX - 0.07f, 1.95f, z, 0.08f, 2.4f, 0.12f);
        }
        for (int i = 0; i <= 3; i++) {
            float z = -hw + 0.45f + bay * i;
            Geom.box(b, trim, -hd - 0.14f, 2.05f, z, 0.34f, 3.1f, 0.38f);
        }
        Geom.box(b, trim, -hd - 0.14f, 3.62f, 0f, 0.36f, 0.36f, w + 0.05f);

        // Entrance step.
        Geom.box(b, trim, -hd - 0.55f, 0.10f, 0f, 1.0f, 0.2f, 2.4f);

        // Striped awning.
        float aw = w * 0.84f;
        float stripes = 8f;
        float stripeW = aw / stripes;
        for (int i = 0; i < (int) stripes; i++) {
            Color c = (i % 2 == 0) ? awning : FRAME;
            float z = -aw * 0.5f + stripeW * (i + 0.5f);
            Geom.box(b, c, -hd - 0.58f, 3.42f, z, 1.15f, 0.13f, stripeW + 0.005f);
            Geom.box(b, c, -hd - 1.16f, 3.24f, z, 0.06f, 0.30f, stripeW + 0.005f);
            Geom.boxRot(b, c, 0f, 0f, 1f, -28f, -hd - 0.88f, 3.33f, z, 0.32f, 0.10f, stripeW + 0.005f);
        }

        // Sign board with blocky "lettering".
        float sw = w * 0.56f;
        Geom.box(b, sign, -hd - 0.10f, 3.92f, 0f, 0.12f, 0.78f, sw + 0.14f);
        Geom.box(b, FRAME, -hd - 0.17f, 3.92f, 0f, 0.05f, 0.6f, sw);
        int letters = 5;
        float usable = sw * 0.80f;
        float letterW = usable / (letters * 1.5f);
        for (int i = 0; i < letters; i++) {
            float z = -usable * 0.5f + usable / letters * (i + 0.5f) + (i == 2 ? 0.12f : 0f);
            float lw = (i == 1 || i == 3) ? letterW * 0.55f : letterW * 0.9f;
            Geom.box(b, sign, -hd - 0.205f, 3.92f, z, 0.025f, 0.36f, lw);
        }
    }

    private static void paintUpperFloors(MeshPartBuilder b, BuildingSpec spec, float hw, float hd,
                                         float h, Color glass, Color glassLight, Color trim, int seed) {
        float w = spec.width;
        float d = spec.depth;
        if (spec.style == 0) {
            int cols = Math.max(3, Math.round(w / 2.45f));
            int colsSide = Math.max(2, Math.round(d / 3.4f));
            float cell = w / cols;
            float winW = cell * 0.56f;
            float winH = FLOOR_H * 0.52f;
            float sideCell = d / colsSide;
            float sideW = sideCell * 0.52f;
            for (int f = 0; f < spec.floors; f++) {
                float base = GROUND_H + f * FLOOR_H;
                float wy = base + FLOOR_H * 0.55f;
                for (int c = 0; c < cols; c++) {
                    float z = -hw + cell * (c + 0.5f);
                    boolean lit = ((f * 13 + c * 7 + seed * 5) % 11) == 0;
                    Geom.box(b, lit ? LIT_WINDOW : glass, -hd - 0.035f, wy, z,
                        0.09f, winH, winW);
                    Geom.box(b, trim, -hd - 0.085f, wy - winH * 0.5f - 0.05f, z,
                        0.14f, 0.10f, winW + 0.24f);
                    // Window mullion cross.
                    Geom.box(b, glassLight, -hd - 0.085f, wy, z, 0.025f, winH, 0.07f);
                }
                for (int side = -1; side <= 1; side += 2) {
                    for (int c = 0; c < colsSide; c++) {
                        float x = -hd + sideCell * (c + 0.5f);
                        if (x > hd - 0.7f) {
                            continue;
                        }
                        boolean lit = ((f * 17 + c * 5 + side * 3 + seed * 7) % 13) == 0;
                        Geom.box(b, lit ? LIT_WINDOW : glass, x, wy, side * (hw + 0.035f),
                            sideW, winH, 0.09f);
                        Geom.box(b, glassLight, x, wy, side * (hw + 0.085f),
                            0.07f, winH, 0.025f);
                    }
                }
                addFloorBand(b, d, w, base, trim);
                if (spec.balconies) {
                    addBalcony(b, hd, -hw + cell * 1.5f, base, trim, spec);
                    addBalcony(b, hd, hw - cell * 1.5f, base, trim, spec);
                }
            }
        } else if (spec.style == 1) {
            float winH = FLOOR_H * 0.48f;
            float stripW = w * 0.80f;
            float sideStrip = d * 0.72f;
            int mullions = Math.max(2, Math.round(stripW / 3.2f));
            for (int f = 0; f < spec.floors; f++) {
                float base = GROUND_H + f * FLOOR_H;
                float wy = base + FLOOR_H * 0.55f;
                Geom.box(b, glass, -hd - 0.035f, wy, 0f, 0.09f, winH, stripW);
                for (int m = 1; m < mullions; m++) {
                    float z = -stripW * 0.5f + stripW * m / mullions;
                    Geom.box(b, trim, -hd - 0.085f, wy, z, 0.10f, winH + 0.04f, 0.18f);
                }
                // Potted plants / lit office strips break up the glazing.
                int litCols = Math.max(2, Math.round(stripW / 2.6f));
                for (int c = 0; c < litCols; c++) {
                    if (((f * 19 + c * 11 + seed * 3) % 12) == 0) {
                        float z = -stripW * 0.5f + stripW * (c + 0.5f) / litCols;
                        Geom.box(b, LIT_WINDOW, -hd - 0.086f, wy, z,
                            0.018f, winH * 0.86f, stripW / litCols * 0.62f);
                    }
                }
                for (int side = -1; side <= 1; side += 2) {
                    Geom.box(b, glass, 0f, wy, side * (hw + 0.035f), sideStrip, winH, 0.09f);
                    Geom.box(b, trim, 0f, wy, side * (hw + 0.085f), 0.20f, winH + 0.04f, 0.10f);
                    if (((f * 5 + side * 3 + seed) % 7) == 0) {
                        float x = -sideStrip * 0.25f + (f % 3) * sideStrip * 0.2f;
                        Geom.box(b, LIT_WINDOW, x, wy, side * (hw + 0.087f),
                            sideStrip * 0.2f, winH * 0.86f, 0.018f);
                    }
                }
                addFloorBand(b, d, w, base, trim);
            }
        } else {
            // Vertical curtain-wall fins.
            float top = h - 0.4f;
            float y0 = GROUND_H + 0.15f;
            float colH = top - y0;
            float cy = (top + y0) * 0.5f;
            int strips = Math.max(3, Math.round(w / 4.1f));
            float cell = w / strips;
            float stripW = cell * 0.62f;
            for (int c = 0; c < strips; c++) {
                float z = -hw + cell * (c + 0.5f);
                Geom.box(b, glass, -hd - 0.035f, cy, z, 0.09f, colH, stripW);
                Geom.box(b, trim, -hd - 0.10f, cy, z + cell * 0.5f, 0.18f, colH, 0.34f);
                for (int f = 0; f < spec.floors; f++) {
                    if (((f * 11 + c * 7 + seed * 5) % 13) == 0) {
                        float base = GROUND_H + f * FLOOR_H;
                        Geom.box(b, LIT_WINDOW, -hd - 0.086f, base + FLOOR_H * 0.55f, z,
                            0.02f, FLOOR_H * 0.5f, stripW * 0.8f);
                    }
                }
            }
            int sideStrips = Math.max(2, Math.round(d / 4.8f));
            float sideCell = d / sideStrips;
            float sideW = sideCell * 0.56f;
            for (int side = -1; side <= 1; side += 2) {
                for (int c = 0; c < sideStrips; c++) {
                    float x = -hd + sideCell * (c + 0.5f);
                    if (x > hd - 0.6f) {
                        continue;
                    }
                    Geom.box(b, glass, x, cy, side * (hw + 0.035f), sideW, colH, 0.09f);
                }
                for (int c = 0; c <= sideStrips; c++) {
                    float x = -hd + sideCell * c;
                    if (x > hd - 0.4f) {
                        continue;
                    }
                    Geom.box(b, trim, x + 0.05f, cy, side * (hw + 0.10f), 0.34f, colH, 0.18f);
                }
            }
            for (int f = 0; f < spec.floors; f++) {
                addFloorBand(b, d, w, GROUND_H + f * FLOOR_H, trim);
            }
        }
    }

    private static void addFloorBand(MeshPartBuilder b, float d, float w, float base, Color trim) {
        Geom.box(b, trim, 0f, base + 0.02f, 0f, d + 0.16f, 0.20f, w + 0.16f);
    }

    private static void addBalcony(MeshPartBuilder b, float hd, float zc, float base,
                                   Color trim, BuildingSpec spec) {
        Color rail = Colors.shade(spec.trim, 0.78f);
        float x = -hd - 0.62f;
        float y = base + 0.16f;
        // Slab, front rail, side rails and two brackets.
        Geom.box(b, trim, x, y, zc, 1.24f, 0.14f, 2.35f);
        Geom.box(b, rail, x - 0.56f, y + 0.50f, zc, 0.07f, 0.82f, 2.35f);
        Geom.box(b, rail, x, y + 0.50f, zc - 1.14f, 1.24f, 0.82f, 0.07f);
        Geom.box(b, rail, x, y + 0.50f, zc + 1.14f, 1.24f, 0.82f, 0.07f);
        Geom.box(b, rail, x - 0.56f, y + 0.90f, zc, 0.12f, 0.07f, 2.42f);
        Geom.box(b, trim, x - 0.28f, y - 0.20f, zc - 0.95f, 0.70f, 0.22f, 0.16f);
        Geom.box(b, trim, x - 0.28f, y - 0.20f, zc + 0.95f, 0.70f, 0.22f, 0.16f);
    }

    private static void paintRoofline(MeshPartBuilder b, BuildingSpec spec, float hw, float hd,
                                      float h, Color body, Color trim) {
        // Parapet ring.
        float ph = 0.85f;
        float py = h + ph * 0.5f;
        float t = 0.42f;
        Geom.box(b, body, -hd + t * 0.5f, py, 0f, t, ph, spec.width);
        Geom.box(b, body, hd - t * 0.5f, py, 0f, t, ph, spec.width);
        Geom.box(b, body, 0f, py, -hw + t * 0.5f, spec.depth - t * 2f, ph, t);
        Geom.box(b, body, 0f, py, hw - t * 0.5f, spec.depth - t * 2f, ph, t);
        // Coping strips.
        Geom.box(b, trim, -hd + t * 0.5f, h + ph + 0.07f, 0f, t + 0.18f, 0.14f, spec.width + 0.18f);
        Geom.box(b, trim, hd - t * 0.5f, h + ph + 0.07f, 0f, t + 0.18f, 0.14f, spec.width + 0.18f);
        Geom.box(b, trim, 0f, h + ph + 0.07f, -hw + t * 0.5f, spec.depth - t * 2f, 0.14f, t + 0.18f);
        Geom.box(b, trim, 0f, h + ph + 0.07f, hw - t * 0.5f, spec.depth - t * 2f, 0.14f, t + 0.18f);

        // Roof deck.
        Geom.box(b, ROOF_DECK, 0f, h + 0.08f, 0f, spec.depth - 0.6f, 0.12f, spec.width - 0.6f);

        // Stair bulkhead.
        float bx = hd - 3.0f;
        float bz = -hw + 4.2f;
        Geom.box(b, body, bx, h + 1.35f, bz, 3.0f, 2.5f, 3.6f);
        Geom.box(b, ROOF_UNIT_DARK, bx, h + 2.66f, bz, 3.25f, 0.18f, 3.85f);
        Geom.box(b, SHOP_GLASS, bx - 1.53f, h + 1.45f, bz, 0.06f, 1.75f, 0.9f);

        // Air-conditioning units.
        float ax = -hd + 3.6f;
        float az = hw - 4.0f;
        Geom.box(b, ROOF_UNIT, ax, h + 0.72f, az, 2.2f, 1.1f, 1.7f);
        Geom.box(b, ROOF_UNIT_DARK, ax, h + 1.29f, az, 1.5f, 0.08f, 1.1f);
        Geom.box(b, ROOF_UNIT, ax + 3.2f, h + 0.62f, az - 0.5f, 1.6f, 0.9f, 1.4f);
        Geom.box(b, ROOF_UNIT_DARK, ax + 3.2f, h + 1.09f, az - 0.5f, 1.0f, 0.06f, 0.9f);

        if (spec.waterTank) {
            float tx = hd - 3.8f;
            float tz = hw - 4.2f;
            for (float ox : new float[]{-0.7f, 0.7f}) {
                for (float oz : new float[]{-0.7f, 0.7f}) {
                    Geom.box(b, TANK_DARK, tx + ox, h + 1.25f, tz + oz, 0.16f, 2.3f, 0.16f);
                }
            }
            Geom.box(b, TANK_DARK, tx, h + 2.45f, tz, 2.1f, 0.16f, 2.1f);
            Geom.cylY(b, TANK_WOOD, tx, h + 3.65f, tz, 2.3f, 2.3f, 10);
            Geom.cylY(b, TANK_DARK, tx, h + 4.45f, tz, 2.42f, 0.18f, 10);
            Geom.cylY(b, TANK_DARK, tx, h + 4.55f, tz, 2.42f, 0.18f, 10);
            Geom.coneY(b, Colors.rgb(0x6B4E3D), tx, h + 5.25f, tz, 2.65f, 0.95f, 10);
        } else if (spec.floors >= 6) {
            float tx = hd - 2.2f;
            float tz = hw - 2.4f;
            Geom.box(b, ANTENNA, tx, h + 3.2f, tz, 0.14f, 5.4f, 0.14f);
            Geom.box(b, ANTENNA, tx, h + 4.6f, tz, 1.3f, 0.09f, 0.09f);
            Geom.box(b, ANTENNA, tx, h + 5.2f, tz, 0.8f, 0.09f, 0.09f);
            Geom.box(b, BEACON, tx, h + 5.98f, tz, 0.28f, 0.28f, 0.28f);
        }
    }

    // ==================================================================
    // Background skyscrapers
    // ==================================================================

    private static final class TowerSpec {
        final String id;
        final float width;
        final float depth;
        final float height;
        final int glass;
        final int trim;
        final boolean stepped;

        TowerSpec(String id, float width, float depth, float height, int glass, int trim,
                  boolean stepped) {
            this.id = id;
            this.width = width;
            this.depth = depth;
            this.height = height;
            this.glass = glass;
            this.trim = trim;
            this.stepped = stepped;
        }
    }

    private static final TowerSpec[] TOWERS = {
        new TowerSpec("tower_azure", 17f, 17f, 62f, 0x5D8FD6, 0xE4E8EF, false),
        new TowerSpec("tower_teal", 19f, 18f, 76f, 0x3FA7B8, 0xF0EDE4, false),
        new TowerSpec("tower_steel", 16f, 16f, 92f, 0x7C93B5, 0xDDE3EC, true),
        new TowerSpec("tower_gold", 20f, 19f, 108f, 0xC98F5E, 0xF1E3CF, true),
    };

    static Archetype[] buildTowers() {
        Archetype[] out = new Archetype[TOWERS.length];
        for (int i = 0; i < TOWERS.length; i++) {
            TowerSpec spec = TOWERS[i];
            final int index = i;
            Model model = Geom.create(spec.id, b -> paintTower(b, spec, index));
            out[i] = new Archetype(model, spec.width, spec.depth, spec.height);
        }
        return out;
    }

    private static void paintTower(MeshPartBuilder b, TowerSpec spec, int seed) {
        float w = spec.width;
        float d = spec.depth;
        float h = spec.height;
        float hw = w * 0.5f;
        float hd = d * 0.5f;
        Color glass = Colors.rgb(spec.glass);
        Color glassLight = Colors.mix(glass, Color.WHITE, 0.28f);
        Color trim = Colors.rgb(spec.trim);
        Color trimDark = Colors.shade(spec.trim, 0.82f);

        // Podium.
        float podiumH = 8f;
        Geom.box(b, trimDark, 0f, podiumH * 0.5f, 0f, d + 2.6f, podiumH, w + 2.6f);
        Geom.box(b, Colors.rgb(0x1E3A55), -hd - 1.34f, 3.6f, 0f, 0.14f, 4.2f, w * 0.62f);
        Geom.box(b, trim, -hd - 1.55f, 7.6f, 0f, 2.9f, 0.45f, w + 3.2f);

        // Shaft.
        float shaftH = h - podiumH;
        float shaftY = podiumH + shaftH * 0.5f;
        Geom.box(b, glass, 0f, shaftY, 0f, d, shaftH, w);

        // Corner piers.
        float pier = 1.1f;
        for (float sx : new float[]{-1f, 1f}) {
            for (float sz : new float[]{-1f, 1f}) {
                Geom.box(b, trim, sx * (hd - 0.25f), shaftY, sz * (hw - 0.25f),
                    pier, shaftH + 0.4f, pier);
            }
        }
        // Vertical fins on all four faces.
        for (float sz : new float[]{-1f, 1f}) {
            Geom.box(b, trim, 0f, shaftY, sz * (hw + 0.12f), d + 0.2f, shaftH, 0.42f);
            for (float sx : new float[]{-1f, 1f}) {
                Geom.box(b, trim, sx * hd * 0.5f, shaftY, sz * (hw + 0.16f),
                    0.7f, shaftH, 0.48f);
            }
        }
        for (float sx : new float[]{-1f, 1f}) {
            Geom.box(b, trim, sx * (hd + 0.12f), shaftY, 0f, 0.42f, shaftH, w + 0.2f);
            for (float sz : new float[]{-1f, 1f}) {
                Geom.box(b, trim, sx * (hd + 0.16f), shaftY, sz * hw * 0.5f,
                    0.48f, shaftH, 0.7f);
            }
        }
        // Floor bands and occasional lit offices.
        int floors = (int) (shaftH / 4.2f);
        for (int f = 1; f <= floors; f++) {
            float y = podiumH + f * 4.2f;
            Geom.box(b, trim, 0f, y, 0f, d + 0.34f, 0.32f, w + 0.34f);
            if ((f + seed) % 3 == 0) {
                float side = ((f + seed) % 2 == 0) ? 1f : -1f;
                float z = side * w * 0.24f;
                Geom.box(b, glassLight, -hd - 0.035f, y - 2.1f, z, 0.06f, 2.7f, w * 0.15f);
                float x = -side * d * 0.24f;
                Geom.box(b, glassLight, x, y - 2.1f, -hw - 0.035f, d * 0.15f, 2.7f, 0.06f);
                Geom.box(b, glassLight, -x, y - 2.1f, hw + 0.035f, d * 0.15f, 2.7f, 0.06f);
            }
        }

        // Crown, step-back and spire.
        float top = h;
        if (spec.stepped) {
            float inset = 3.2f;
            float tierH = 9f;
            Geom.box(b, glass, 0f, h + tierH * 0.5f, 0f, d - inset, tierH, w - inset);
            Geom.box(b, trim, 0f, h + tierH + 0.2f, 0f, d - inset + 0.5f, 0.5f, w - inset + 0.5f);
            for (float sx : new float[]{-1f, 1f}) {
                for (float sz : new float[]{-1f, 1f}) {
                    Geom.box(b, trim, sx * (hd - inset * 0.5f - 0.1f),
                        h + tierH * 0.5f, sz * (hw - inset * 0.5f - 0.1f),
                        0.7f, tierH, 0.7f);
                }
            }
            top = h + tierH;
            Geom.box(b, trim, 0f, top + 1.4f, 0f, d - inset - 2.2f, 2.8f, w - inset - 2.2f);
            top += 2.8f;
        } else {
            Geom.box(b, trim, 0f, h + 1.2f, 0f, d - 2.0f, 2.4f, w - 2.0f);
            Geom.box(b, glass, 0f, h + 3.2f, 0f, d - 4.4f, 1.8f, w - 4.4f);
            top = h + 4.1f;
        }
        // Spire with aircraft beacon.
        Geom.box(b, trim, 0f, top + 5.0f, 0f, 0.55f, 10f, 0.55f);
        Geom.box(b, trim, 0f, top + 8.2f, 0f, 1.5f, 0.18f, 0.18f);
        Geom.box(b, BEACON, 0f, top + 10.3f, 0f, 0.55f, 0.55f, 0.55f);
    }
}
