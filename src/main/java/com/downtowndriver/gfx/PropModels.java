package com.downtowndriver.gfx;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.graphics.g3d.utils.MeshPartBuilder;
import com.downtowndriver.GameConfig;

/** Road tiles, parks, trees, lamps and other street furniture. */
final class PropModels {
    private static final Color ASPHALT = Colors.rgb(0x3B3F48);
    private static final Color ASPHALT_WEAR = Colors.rgb(0x424651);
    private static final Color ASPHALT_PATCH = Colors.rgb(0x343841);
    private static final Color LANE_WHITE = Colors.rgb(0xF1F1EA);
    private static final Color LANE_YELLOW = Colors.rgb(0xF4C430);
    private static final Color CURB = Colors.rgb(0xB9B4AA);
    private static final Color SIDEWALK = Colors.rgb(0xDAD4C8);
    private static final Color SIDEWALK_JOINT = Colors.rgb(0xBDB6A7);
    private static final Color PLAZA = Colors.rgb(0xC8C1B2);
    private static final Color GRASS = Colors.rgb(0x98BD72);

    private static final Color TRUNK = Colors.rgb(0x7A563A);
    private static final Color PLANTER = Colors.rgb(0x5B6068);
    private static final Color SOIL = Colors.rgb(0x5C4633);

    private static final Color LAMP_METAL = Colors.rgb(0x3E4956);
    private static final Color LAMP_LENS = Colors.rgb(0xFFF1B8);
    private static final Color BANNER_RED = Colors.rgb(0xE8505B);
    private static final Color BANNER_TEAL = Colors.rgb(0x1FB5A6);
    private static final Color BANNER_CREAM = Colors.rgb(0xFFF4E0);

    private PropModels() {
    }

    // ==================================================================
    // Road tile: 40 m long, local Z from 0 to 40
    // ==================================================================

    static Model buildRoadTile() {
        return Geom.create("road_tile", PropModels::paintRoadTile);
    }

    private static void paintRoadTile(MeshPartBuilder b) {
        float len = GameConfig.CHUNK_LENGTH; // 40
        float halfRoad = GameConfig.ROAD_HALF_WIDTH; // 7

        // Carriageway.
        Geom.box(b, ASPHALT, 0f, -0.05f, len * 0.5f, halfRoad * 2f, 0.10f, len);
        // Polished wheel tracks and a few tarmac repair patches.
        for (float lane : GameConfig.LANE_X) {
            Geom.box(b, ASPHALT_WEAR, lane, 0.001f, len * 0.5f, 1.35f, 0.006f, len - 4f);
        }
        Geom.box(b, ASPHALT_PATCH, -4.9f, 0.003f, 8.5f, 1.8f, 0.006f, 3.4f);
        Geom.box(b, ASPHALT_PATCH, 3.0f, 0.003f, 26.0f, 2.2f, 0.006f, 4.2f);
        Geom.box(b, ASPHALT_PATCH, -0.9f, 0.003f, 35.5f, 1.5f, 0.006f, 2.8f);

        // Double yellow centre line.
        Geom.box(b, LANE_YELLOW, -0.13f, 0.006f, len * 0.5f, 0.11f, 0.012f, len);
        Geom.box(b, LANE_YELLOW, 0.13f, 0.006f, len * 0.5f, 0.11f, 0.012f, len);

        // Solid white edge lines.
        Geom.box(b, LANE_WHITE, halfRoad - 0.45f, 0.006f, len * 0.5f, 0.13f, 0.012f, len);
        Geom.box(b, LANE_WHITE, -(halfRoad - 0.45f), 0.006f, len * 0.5f, 0.13f, 0.012f, len);

        // Dashed lane dividers (period 6.25 m).
        for (int i = 0; i < 7; i++) {
            float z = 1.25f + i * 6.25f;
            Geom.box(b, LANE_WHITE, -3.5f, 0.006f, z, 0.14f, 0.012f, 2.5f);
            Geom.box(b, LANE_WHITE, 3.5f, 0.006f, z, 0.14f, 0.012f, 2.5f);
        }

        // Direction arrows in the player's two lanes.
        for (float lane : new float[]{1.75f, 5.25f}) {
            paintArrow(b, lane, 14.5f);
            paintArrow(b, lane, 34.5f);
        }

        // Curbs.
        for (float sx : new float[]{-1f, 1f}) {
            Geom.box(b, CURB, sx * (halfRoad + 0.11f), 0.02f, len * 0.5f, 0.24f, 0.22f, len);
        }

        // Sidewalks with expansion joints.
        float swInner = halfRoad + 0.23f;
        float swOuter = GameConfig.SIDEWALK_OUTER;
        float swWidth = swOuter - swInner;
        float swCenter = (swInner + swOuter) * 0.5f;
        for (float sx : new float[]{-1f, 1f}) {
            Geom.box(b, SIDEWALK, sx * swCenter, 0.04f, len * 0.5f, swWidth, 0.20f, len);
            for (int i = 0; i < 10; i++) {
                float z = 2f + i * 4f;
                Geom.box(b, SIDEWALK_JOINT, sx * swCenter, 0.141f, z, swWidth - 0.04f, 0.006f, 0.08f);
            }
            // Roadside gutter strip.
            Geom.box(b, SIDEWALK_JOINT, sx * (swInner + 0.16f), 0.142f, len * 0.5f, 0.26f, 0.006f, len);
        }

        // Frontage pavement and endless lawns beyond the buildings.
        for (float sx : new float[]{-1f, 1f}) {
            Geom.box(b, PLAZA, sx * (swOuter + 2.4f), 0.0f, len * 0.5f, 4.8f, 0.10f, len);
            Geom.box(b, GRASS, sx * (swOuter + 4.8f + 165f), -0.02f, len * 0.5f, 330f, 0.10f, len);
        }
    }

    private static void paintArrow(MeshPartBuilder b, float x, float z) {
        float y = 0.008f;
        Geom.box(b, LANE_WHITE, x, y, z, 0.24f, 0.014f, 2.3f);
        float tip = z + 1.45f;
        Geom.boxRot(b, LANE_WHITE, 0f, 1f, 0f, -140f, x - 0.31f, y, tip - 0.37f, 0.22f, 0.014f, 0.98f);
        Geom.boxRot(b, LANE_WHITE, 0f, 1f, 0f, 140f, x + 0.31f, y, tip - 0.37f, 0.22f, 0.014f, 0.98f);
    }

    // ==================================================================
    // Trees
    // ==================================================================

    static Model[] buildTrees() {
        Model round = Geom.create("tree_round", b -> {
            paintPlanter(b);
            paintRoundTree(b, 0f, 0.2f, 0f, 1.0f);
        });
        Model blossom = Geom.create("tree_blossom", b -> {
            paintPlanter(b);
            paintBlossomTree(b, 0f, 0.2f, 0f, 1.0f);
        });
        Model pine = Geom.create("tree_pine", b -> {
            paintPlanter(b);
            paintPineTree(b, 0f, 0.2f, 0f, 1.0f);
        });
        return new Model[]{round, blossom, pine};
    }

    private static void paintPlanter(MeshPartBuilder b) {
        Geom.box(b, PLANTER, 0f, 0.10f, 0f, 1.25f, 0.20f, 1.25f);
        Geom.box(b, SOIL, 0f, 0.205f, 0f, 0.98f, 0.02f, 0.98f);
    }

    private static void paintRoundTree(MeshPartBuilder b, float x, float baseY, float z, float s) {
        Geom.cylY(b, TRUNK, x, baseY + 1.1f * s, z, 0.34f * s, 2.2f * s, 8);
        Geom.sphere(b, Colors.rgb(0x4A9F58), x, baseY + 3.15f * s, z, 2.7f * s, 2.4f * s, 2.7f * s, 8, 6);
        Geom.sphere(b, Colors.rgb(0x62B968), x + 0.6f * s, baseY + 3.85f * s, z + 0.3f * s,
            1.7f * s, 1.5f * s, 1.7f * s, 7, 5);
        Geom.sphere(b, Colors.rgb(0x3C8C4C), x - 0.6f * s, baseY + 3.45f * s, z - 0.35f * s,
            1.6f * s, 1.5f * s, 1.6f * s, 7, 5);
        Geom.sphere(b, Colors.rgb(0x78C873), x + 0.05f * s, baseY + 4.35f * s, z - 0.1f * s,
            1.35f * s, 1.2f * s, 1.35f * s, 7, 5);
    }

    private static void paintBlossomTree(MeshPartBuilder b, float x, float baseY, float z, float s) {
        Geom.cylY(b, Colors.rgb(0x6B4A3A), x, baseY + 1.0f * s, z, 0.30f * s, 2.0f * s, 8);
        Geom.sphere(b, Colors.rgb(0xE98FB4), x, baseY + 2.95f * s, z, 2.5f * s, 2.2f * s, 2.5f * s, 8, 6);
        Geom.sphere(b, Colors.rgb(0xF7BCD3), x - 0.55f * s, baseY + 3.5f * s, z + 0.35f * s,
            1.6f * s, 1.4f * s, 1.6f * s, 7, 5);
        Geom.sphere(b, Colors.rgb(0xDD7CA5), x + 0.65f * s, baseY + 3.25f * s, z - 0.3f * s,
            1.5f * s, 1.35f * s, 1.5f * s, 7, 5);
        Geom.sphere(b, Colors.rgb(0xFFD3E3), x + 0.15f * s, baseY + 4.0f * s, z + 0.1f * s,
            1.2f * s, 1.05f * s, 1.2f * s, 7, 5);
    }

    private static void paintPineTree(MeshPartBuilder b, float x, float baseY, float z, float s) {
        Geom.cylY(b, Colors.rgb(0x6E4C34), x, baseY + 1.2f * s, z, 0.32f * s, 2.4f * s, 8);
        Geom.coneY(b, Colors.rgb(0x35815A), x, baseY + 3.0f * s, z, 2.7f * s, 2.2f * s, 9);
        Geom.coneY(b, Colors.rgb(0x429766), x, baseY + 4.35f * s, z, 2.1f * s, 2.0f * s, 9);
        Geom.coneY(b, Colors.rgb(0x52AB76), x, baseY + 5.55f * s, z, 1.45f * s, 1.7f * s, 9);
    }

    private static void paintBush(MeshPartBuilder b, float x, float baseY, float z, float s) {
        Geom.sphere(b, Colors.rgb(0x4B9A55), x, baseY + 0.45f * s, z, 1.3f * s, 0.95f * s, 1.3f * s, 7, 4);
        Geom.sphere(b, Colors.rgb(0x60B566), x + 0.45f * s, baseY + 0.4f * s, z + 0.2f * s,
            0.9f * s, 0.8f * s, 0.9f * s, 6, 4);
    }

    // ==================================================================
    // Street lamps with banners
    // ==================================================================

    static Model buildLamp() {
        return Geom.create("street_lamp", PropModels::paintLamp);
    }

    private static void paintLamp(MeshPartBuilder b) {
        // Built for the right-hand sidewalk (arm pointing toward -X / the road).
        Geom.box(b, LAMP_METAL, 0f, 0.28f, 0f, 0.52f, 0.56f, 0.52f);
        Geom.cylY(b, LAMP_METAL, 0f, 0.85f, 0f, 0.34f, 0.62f, 10);
        Geom.cylY(b, LAMP_METAL, 0f, 3.9f, 0f, 0.17f, 6.1f, 8);
        Geom.cylY(b, LAMP_METAL, 0f, 6.75f, 0f, 0.26f, 0.22f, 8);

        // Arm arching over the carriageway.
        Geom.boxRot(b, LAMP_METAL, 0f, 0f, 1f, 28f, -0.42f, 6.95f, 0f, 0.16f, 0.96f, 0.16f);
        Geom.box(b, LAMP_METAL, -1.15f, 7.16f, 0f, 1.35f, 0.15f, 0.16f);
        Geom.box(b, LAMP_METAL, -1.72f, 7.08f, 0f, 0.78f, 0.22f, 0.44f);
        Geom.box(b, LAMP_LENS, -1.72f, 6.95f, 0f, 0.58f, 0.05f, 0.32f);

        // Twin banners.
        for (float side : new float[]{-1f, 1f}) {
            Color banner = side < 0 ? BANNER_RED : BANNER_TEAL;
            Geom.box(b, LAMP_METAL, side * 0.28f, 5.55f, 0f, 0.62f, 0.07f, 0.07f);
            Geom.box(b, banner, side * 0.55f, 4.82f, 0f, 0.56f, 1.42f, 0.05f);
            Geom.box(b, BANNER_CREAM, side * 0.55f, 4.82f, 0f, 0.22f, 0.22f, 0.06f);
            Geom.box(b, BANNER_CREAM, side * 0.55f, 4.35f, 0f, 0.40f, 0.08f, 0.062f);
            Geom.box(b, BANNER_CREAM, side * 0.55f, 4.14f, 0f, 0.30f, 0.07f, 0.062f);
        }
    }

    // ==================================================================
    // Park / pocket plaza
    // ==================================================================

    static Model buildPark() {
        return Geom.create("pocket_park", PropModels::paintPark);
    }

    private static void paintPark(MeshPartBuilder b) {
        float baseY = 0.19f;
        Color path = Colors.rgb(0xEFE3CC);
        Color hedge = Colors.rgb(0x3F8A4A);
        Color wood = Colors.rgb(0xB5773F);
        Color woodDark = Colors.rgb(0x8C5A2E);

        // Lawn and base trim.
        Geom.box(b, Colors.rgb(0x76BC5E), 0f, 0.11f, 0f, 11.6f, 0.16f, 19.2f);
        // Cross paths.
        Geom.box(b, path, 0f, baseY + 0.01f, 0f, 11.0f, 0.03f, 2.0f);
        Geom.cylY(b, path, 2.2f, baseY + 0.012f, 0f, 5.4f, 0.035f, 20);

        // Fountain.
        float fx = 2.2f;
        Geom.cylY(b, Colors.rgb(0xD7D0C3), fx, baseY + 0.26f, 0f, 3.6f, 0.5f, 16);
        Geom.cylY(b, Colors.rgb(0x57B8E8), fx, baseY + 0.30f, 0f, 3.0f, 0.52f, 16);
        Geom.cylY(b, Colors.rgb(0xE6DFD2), fx, baseY + 0.85f, 0f, 0.52f, 1.15f, 10);
        Geom.cylY(b, Colors.rgb(0xE6DFD2), fx, baseY + 1.42f, 0f, 1.25f, 0.22f, 12);
        Geom.cylY(b, Colors.rgb(0x57B8E8), fx, baseY + 1.535f, 0f, 1.05f, 0.04f, 12);
        Geom.sphere(b, Colors.rgb(0xC9EEFF), fx, baseY + 1.90f, 0f, 0.52f, 0.85f, 0.52f, 7, 5);
        Geom.sphere(b, Colors.rgb(0xE6F8FF), fx, baseY + 2.30f, 0f, 0.30f, 0.42f, 0.30f, 6, 4);

        // Hedges around the perimeter, leaving the front and path open.
        Geom.box(b, hedge, -5.4f, baseY + 0.36f, 5.35f, 0.55f, 0.72f, 8.1f);
        Geom.box(b, hedge, -5.4f, baseY + 0.36f, -5.35f, 0.55f, 0.72f, 8.1f);
        Geom.box(b, hedge, 5.4f, baseY + 0.36f, 5.25f, 0.55f, 0.72f, 8.4f);
        Geom.box(b, hedge, 5.4f, baseY + 0.36f, -5.25f, 0.55f, 0.72f, 8.4f);
        Geom.box(b, hedge, 0f, baseY + 0.36f, 9.3f, 10.3f, 0.72f, 0.55f);
        Geom.box(b, hedge, 0f, baseY + 0.36f, -9.3f, 10.3f, 0.72f, 0.55f);

        // Trees (avoiding the central path).
        paintRoundTree(b, -3.3f, baseY, 5.9f, 0.92f);
        paintPineTree(b, -3.5f, baseY, -5.7f, 0.88f);
        paintBlossomTree(b, 3.6f, baseY, 6.4f, 0.88f);
        paintRoundTree(b, -3.9f, baseY, 3.0f, 0.72f);

        // Benches facing the path.
        paintBench(b, -2.2f, baseY, 1.55f, 1f, wood, woodDark);
        paintBench(b, -2.2f, baseY, -1.55f, -1f, wood, woodDark);
        paintBench(b, 4.5f, baseY, -1.55f, -1f, wood, woodDark);

        // Flower beds.
        paintFlowers(b, -3.4f, baseY, -3.2f, 0xFF5D73, 0xFFD23F);
        paintFlowers(b, 0.6f, baseY, 4.6f, 0xFFD23F, 0xFF8FA3);
        paintFlowers(b, 0.4f, baseY, -4.9f, 0xB58CFF, 0xFFFFFF);
        paintBush(b, -1.2f, baseY, 7.6f, 1.0f);
        paintBush(b, 1.4f, baseY, -7.7f, 0.95f);
        paintBush(b, -4.3f, baseY, 7.9f, 0.85f);
    }

    private static void paintBench(MeshPartBuilder b, float x, float baseY, float z,
                                   float backSign, Color wood, Color woodDark) {
        // Two seat slats, a backrest slat and dark supports.
        Geom.box(b, wood, x, baseY + 0.48f, z + 0.14f * backSign, 1.95f, 0.10f, 0.24f);
        Geom.box(b, wood, x, baseY + 0.48f, z - 0.14f * backSign, 1.95f, 0.10f, 0.24f);
        Geom.box(b, wood, x, baseY + 0.88f, z + 0.34f * backSign, 1.95f, 0.36f, 0.09f);
        for (float ox : new float[]{-0.78f, 0.78f}) {
            Geom.box(b, woodDark, x + ox, baseY + 0.24f, z, 0.11f, 0.48f, 0.56f);
            Geom.box(b, woodDark, x + ox, baseY + 0.68f, z + 0.36f * backSign, 0.11f, 0.52f, 0.10f);
        }
    }

    private static void paintFlowers(MeshPartBuilder b, float x, float baseY, float z,
                                     int colorA, int colorB) {
        Geom.box(b, SOIL, x, baseY + 0.02f, z, 1.9f, 0.05f, 1.15f);
        Color a = Colors.rgb(colorA);
        Color bCol = Colors.rgb(colorB);
        float[] xs = {-0.68f, -0.34f, 0f, 0.34f, 0.68f, -0.5f, 0.18f, 0.52f};
        float[] zs = {-0.22f, 0.24f, -0.16f, 0.26f, -0.2f, 0.32f, 0.3f, 0.02f};
        for (int i = 0; i < xs.length; i++) {
            Color c = (i % 2 == 0) ? a : bCol;
            float size = 0.24f + (i % 3) * 0.045f;
            Geom.box(b, c, x + xs[i], baseY + 0.13f + (i % 2) * 0.05f, z + zs[i],
                size, size, size);
            Geom.box(b, Colors.rgb(0x4A9F58), x + xs[i], baseY + 0.06f, z + zs[i],
                0.08f, 0.12f, 0.08f);
        }
    }
}
