package com.downtowndriver.gfx;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g3d.utils.MeshPartBuilder;

/** Procedural low-poly car painters. Vehicles face +Z; origin sits on the road surface. */
final class CarModels {
    private static final Color TIRE = Colors.rgb(0x15171A);
    private static final Color HUB = Colors.rgb(0xC9D0D9);
    private static final Color DARK = Colors.rgb(0x23272E);
    private static final Color GLASS = Colors.rgb(0x1D3C5E);
    private static final Color HEADLIGHT = Colors.rgb(0xFFF4BF);
    private static final Color TAILLIGHT = Colors.rgb(0xFF3535);
    private static final Color PLATE = Colors.rgb(0xF4F4F0);

    private CarModels() {
    }

    static void paintPlayer(MeshPartBuilder b) {
        Color body = Colors.rgb(0xE8322C);
        Color bodyShade = Colors.rgb(0xC2221F);
        Color stripe = Colors.rgb(0xFFF6E8);
        Color carbon = Colors.rgb(0x20242B);
        Color glass = Colors.rgb(0x152A44);
        Color rim = Colors.rgb(0xDDE3EB);

        // Underbody and side skirts.
        Geom.box(b, carbon, 0f, 0.28f, 0f, 1.76f, 0.16f, 4.18f);
        Geom.box(b, carbon, 0.945f, 0.34f, 0f, 0.06f, 0.14f, 2.45f);
        Geom.box(b, carbon, -0.945f, 0.34f, 0f, 0.06f, 0.14f, 2.45f);

        // Sculpted main body.
        Geom.box(b, body, 0f, 0.54f, 0f, 1.90f, 0.40f, 4.40f);
        Geom.box(b, body, 0f, 0.63f, 2.02f, 1.82f, 0.24f, 0.44f);
        Geom.box(b, body, 0f, 0.74f, 1.42f, 1.78f, 0.13f, 1.42f);
        Geom.box(b, body, 0f, 0.76f, -1.56f, 1.82f, 0.15f, 1.24f);
        Geom.box(b, bodyShade, 0f, 0.56f, -2.16f, 1.70f, 0.28f, 0.14f);

        // Glasshouse.
        Geom.box(b, glass, 0f, 0.99f, -0.20f, 1.56f, 0.44f, 1.88f);
        Geom.box(b, body, 0f, 1.23f, -0.22f, 1.50f, 0.09f, 1.46f);
        // Raked windscreen and fastback rear window.
        Geom.boxRot(b, glass, 1f, 0f, 0f, 38f, 0f, 1.03f, 0.80f, 1.50f, 0.06f, 0.62f);
        Geom.boxRot(b, glass, 1f, 0f, 0f, -54f, 0f, 1.02f, -1.09f, 1.46f, 0.06f, 0.48f);
        // Pillars.
        for (float sx : new float[]{-0.775f, 0.775f}) {
            Geom.box(b, body, sx, 0.99f, -0.18f, 0.075f, 0.44f, 0.14f);
            Geom.box(b, body, sx, 0.99f, -1.00f, 0.075f, 0.44f, 0.20f);
            Geom.box(b, body, sx, 1.205f, -0.22f, 0.07f, 0.06f, 1.46f);
        }

        // Twin racing stripes over hood, roof and rear deck.
        for (float sx : new float[]{-0.20f, 0.20f}) {
            Geom.box(b, stripe, sx, 0.807f, 1.40f, 0.17f, 0.012f, 1.30f);
            Geom.box(b, stripe, sx, 1.276f, -0.22f, 0.17f, 0.012f, 1.40f);
            Geom.box(b, stripe, sx, 0.838f, -1.60f, 0.17f, 0.012f, 1.10f);
        }
        // Bonnet vent.
        Geom.box(b, carbon, 0f, 0.808f, 1.22f, 0.20f, 0.02f, 0.46f);
        Geom.box(b, carbon, 0f, 0.808f, 1.56f, 0.10f, 0.02f, 0.34f);

        // Front fascia.
        Geom.box(b, carbon, 0f, 0.44f, 2.20f, 1.86f, 0.22f, 0.18f);
        Geom.box(b, carbon, 0f, 0.33f, 2.24f, 1.92f, 0.06f, 0.16f);
        Geom.box(b, carbon, 0f, 0.57f, 2.222f, 0.86f, 0.15f, 0.05f);
        Geom.box(b, HEADLIGHT, 0.62f, 0.60f, 2.205f, 0.44f, 0.10f, 0.08f);
        Geom.box(b, HEADLIGHT, -0.62f, 0.60f, 2.205f, 0.44f, 0.10f, 0.08f);
        Geom.box(b, Colors.rgb(0xFFE08A), 0.72f, 0.44f, 2.25f, 0.16f, 0.06f, 0.08f);
        Geom.box(b, Colors.rgb(0xFFE08A), -0.72f, 0.44f, 2.25f, 0.16f, 0.06f, 0.08f);

        // Rear fascia, diffuser, exhausts and wing.
        Geom.box(b, carbon, 0f, 0.46f, -2.20f, 1.86f, 0.22f, 0.18f);
        Geom.box(b, carbon, 0f, 0.36f, -2.22f, 1.56f, 0.12f, 0.12f);
        Geom.box(b, TAILLIGHT, 0.58f, 0.69f, -2.207f, 0.50f, 0.10f, 0.06f);
        Geom.box(b, TAILLIGHT, -0.58f, 0.69f, -2.207f, 0.50f, 0.10f, 0.06f);
        Geom.box(b, Colors.rgb(0xFF7A6E), 0f, 0.69f, -2.207f, 0.42f, 0.05f, 0.055f);
        Geom.box(b, PLATE, 0f, 0.51f, -2.305f, 0.42f, 0.12f, 0.03f);
        Geom.cylZ(b, Colors.rgb(0x9AA3AD), 0.42f, 0.35f, -2.24f, 0.12f, 0.16f, 10);
        Geom.cylZ(b, Colors.rgb(0x9AA3AD), -0.42f, 0.35f, -2.24f, 0.12f, 0.16f, 10);
        Geom.box(b, carbon, 0f, 0.99f, -2.04f, 1.74f, 0.065f, 0.36f);
        Geom.box(b, body, 0.87f, 0.97f, -2.04f, 0.055f, 0.18f, 0.42f);
        Geom.box(b, body, -0.87f, 0.97f, -2.04f, 0.055f, 0.18f, 0.42f);
        Geom.box(b, carbon, 0.56f, 0.90f, -1.98f, 0.08f, 0.18f, 0.12f);
        Geom.box(b, carbon, -0.56f, 0.90f, -1.98f, 0.08f, 0.18f, 0.12f);

        // Wing mirrors.
        Geom.box(b, body, 0.99f, 0.93f, 0.60f, 0.16f, 0.08f, 0.12f);
        Geom.box(b, body, -0.99f, 0.93f, 0.60f, 0.16f, 0.08f, 0.12f);

        // Wide stance wheels.
        wheel(b, 0.88f, 1.42f, 0.34f, 0.28f, rim);
        wheel(b, -0.88f, 1.42f, 0.34f, 0.28f, rim);
        wheel(b, 0.88f, -1.38f, 0.36f, 0.31f, rim);
        wheel(b, -0.88f, -1.38f, 0.36f, 0.31f, rim);
    }

    static void paintTraffic(MeshPartBuilder b, VehicleStyle s) {
        switch (s.kind) {
            case COMPACT:
                paintCompact(b, s);
                break;
            case TAXI:
                paintSedan(b, s, true);
                break;
            case VAN:
                paintVan(b, s);
                break;
            case SUV:
                paintSuv(b, s);
                break;
            case SEDAN:
            default:
                paintSedan(b, s, false);
                break;
        }
    }

    private static void wheel(MeshPartBuilder b, float x, float z, float radius,
                              float width, Color rim) {
        float side = Math.signum(x);
        Geom.cylX(b, TIRE, x, radius, z, radius * 2f, width, 12);
        Geom.cylX(b, rim, x + side * 0.015f, radius, z, radius * 1.16f, width + 0.03f, 10);
        Geom.cylX(b, TIRE, x + side * 0.03f, radius, z, radius * 0.42f, width + 0.055f, 8);
    }

    private static void paintSedan(MeshPartBuilder b, VehicleStyle s, boolean taxi) {
        float w = s.width;
        float l = s.length;
        Color body = s.bodyColor;
        float hw = w * 0.5f;
        float hl = l * 0.5f;

        Geom.box(b, DARK, 0f, 0.29f, 0f, w - 0.14f, 0.14f, l - 0.16f);
        Geom.box(b, body, 0f, 0.62f, 0f, w, 0.50f, l);
        Geom.box(b, body, 0f, 0.885f, l * 0.29f, w - 0.16f, 0.05f, l * 0.34f);
        Geom.box(b, body, 0f, 0.885f, -l * 0.375f, w - 0.14f, 0.05f, l * 0.20f);

        // Glasshouse.
        Geom.box(b, GLASS, 0f, 1.13f, -0.22f, w - 0.22f, 0.50f, 1.98f);
        Geom.box(b, s.roofColor, 0f, 1.405f, -0.24f, w - 0.26f, 0.075f, 1.74f);
        for (float sx : new float[]{-(hw - 0.13f), hw - 0.13f}) {
            Geom.box(b, body, sx, 1.13f, 0.70f, 0.085f, 0.50f, 0.14f);
            Geom.box(b, body, sx, 1.13f, -0.22f, 0.085f, 0.50f, 0.14f);
            Geom.box(b, body, sx, 1.13f, -1.12f, 0.085f, 0.50f, 0.16f);
        }
        Geom.box(b, DARK, hw - 0.02f, 0.38f, 0f, 0.06f, 0.13f, l * 0.56f);
        Geom.box(b, DARK, -(hw - 0.02f), 0.38f, 0f, 0.06f, 0.13f, l * 0.56f);

        // Bumpers, lights, plates.
        Geom.box(b, DARK, 0f, 0.47f, hl - 0.03f, w + 0.03f, 0.24f, 0.20f);
        Geom.box(b, DARK, 0f, 0.47f, -hl + 0.03f, w + 0.03f, 0.24f, 0.20f);
        Geom.box(b, DARK, 0f, 0.69f, hl + 0.005f, w * 0.38f, 0.15f, 0.06f);
        Geom.box(b, HEADLIGHT, hw - 0.34f, 0.72f, hl + 0.005f, 0.40f, 0.13f, 0.07f);
        Geom.box(b, HEADLIGHT, -(hw - 0.34f), 0.72f, hl + 0.005f, 0.40f, 0.13f, 0.07f);
        Geom.box(b, PLATE, 0f, 0.46f, hl + 0.06f, 0.44f, 0.12f, 0.035f);
        Geom.box(b, TAILLIGHT, hw - 0.33f, 0.74f, -hl - 0.005f, 0.40f, 0.12f, 0.07f);
        Geom.box(b, TAILLIGHT, -(hw - 0.33f), 0.74f, -hl - 0.005f, 0.40f, 0.12f, 0.07f);
        Geom.box(b, PLATE, 0f, 0.53f, -hl - 0.06f, 0.44f, 0.12f, 0.035f);
        Geom.box(b, body, hw + 0.07f, 1.00f, 0.55f, 0.17f, 0.09f, 0.13f);
        Geom.box(b, body, -(hw + 0.07f), 1.00f, 0.55f, 0.17f, 0.09f, 0.13f);

        if (taxi) {
            Color checkerDark = Colors.rgb(0x20242A);
            Color checkerLight = Colors.rgb(0xFFF4D6);
            for (int i = 0; i < 7; i++) {
                Color c = (i % 2 == 0) ? checkerDark : checkerLight;
                float z = -1.26f + i * 0.36f;
                Geom.box(b, c, hw + 0.014f, 0.80f, z, 0.028f, 0.15f, 0.30f);
                Geom.box(b, c, -(hw + 0.014f), 0.80f, z, 0.028f, 0.15f, 0.30f);
            }
            Geom.box(b, DARK, 0f, 1.465f, -0.22f, 0.50f, 0.06f, 0.24f);
            Geom.box(b, checkerLight, 0f, 1.565f, -0.22f, 0.58f, 0.17f, 0.28f);
            Geom.box(b, checkerDark, 0f, 1.565f, -0.075f, 0.34f, 0.07f, 0.02f);
            Geom.box(b, checkerDark, 0f, 1.565f, -0.365f, 0.34f, 0.07f, 0.02f);
        }

        float r = 0.33f;
        float wx = hw - 0.105f;
        wheel(b, wx, l * 0.30f, r, 0.24f, HUB);
        wheel(b, -wx, l * 0.30f, r, 0.24f, HUB);
        wheel(b, wx, -l * 0.30f, r, 0.24f, HUB);
        wheel(b, -wx, -l * 0.30f, r, 0.24f, HUB);
    }

    private static void paintCompact(MeshPartBuilder b, VehicleStyle s) {
        float w = s.width;
        float l = s.length;
        Color body = s.bodyColor;
        float hw = w * 0.5f;
        float hl = l * 0.5f;

        Geom.box(b, DARK, 0f, 0.27f, 0f, w - 0.14f, 0.13f, l - 0.16f);
        Geom.box(b, body, 0f, 0.57f, 0f, w, 0.46f, l);
        Geom.box(b, body, 0f, 0.815f, l * 0.33f, w - 0.14f, 0.04f, l * 0.24f);

        Geom.box(b, GLASS, 0f, 1.08f, -l * 0.12f, w - 0.20f, 0.54f, l * 0.56f);
        Geom.box(b, s.roofColor, 0f, 1.385f, -l * 0.125f, w - 0.24f, 0.075f, l * 0.50f);
        for (float sx : new float[]{-(hw - 0.12f), hw - 0.12f}) {
            Geom.box(b, body, sx, 1.08f, 0.54f, 0.08f, 0.54f, 0.13f);
            Geom.box(b, body, sx, 1.08f, -0.42f, 0.08f, 0.54f, 0.13f);
            Geom.box(b, body, sx, 1.08f, -1.36f, 0.08f, 0.54f, 0.15f);
        }
        Geom.box(b, DARK, hw - 0.02f, 0.36f, 0f, 0.06f, 0.12f, l * 0.52f);
        Geom.box(b, DARK, -(hw - 0.02f), 0.36f, 0f, 0.06f, 0.12f, l * 0.52f);

        Geom.box(b, DARK, 0f, 0.44f, hl - 0.03f, w + 0.03f, 0.22f, 0.18f);
        Geom.box(b, DARK, 0f, 0.44f, -hl + 0.03f, w + 0.03f, 0.22f, 0.18f);
        Geom.box(b, DARK, 0f, 0.64f, hl + 0.005f, w * 0.36f, 0.12f, 0.055f);
        Geom.box(b, HEADLIGHT, hw - 0.30f, 0.68f, hl + 0.005f, 0.34f, 0.13f, 0.065f);
        Geom.box(b, HEADLIGHT, -(hw - 0.30f), 0.68f, hl + 0.005f, 0.34f, 0.13f, 0.065f);
        Geom.box(b, PLATE, 0f, 0.43f, hl + 0.055f, 0.40f, 0.11f, 0.035f);
        Geom.box(b, TAILLIGHT, hw - 0.28f, 0.70f, -hl - 0.005f, 0.32f, 0.16f, 0.065f);
        Geom.box(b, TAILLIGHT, -(hw - 0.28f), 0.70f, -hl - 0.005f, 0.32f, 0.16f, 0.065f);
        Geom.box(b, PLATE, 0f, 0.50f, -hl - 0.055f, 0.40f, 0.11f, 0.035f);
        Geom.box(b, body, hw + 0.06f, 0.96f, 0.42f, 0.15f, 0.085f, 0.12f);
        Geom.box(b, body, -(hw + 0.06f), 0.96f, 0.42f, 0.15f, 0.085f, 0.12f);

        float r = 0.30f;
        float wx = hw - 0.10f;
        wheel(b, wx, l * 0.31f, r, 0.22f, HUB);
        wheel(b, -wx, l * 0.31f, r, 0.22f, HUB);
        wheel(b, wx, -l * 0.31f, r, 0.22f, HUB);
        wheel(b, -wx, -l * 0.31f, r, 0.22f, HUB);
    }

    private static void paintVan(MeshPartBuilder b, VehicleStyle s) {
        float w = s.width;
        float l = s.length;
        Color body = s.bodyColor;
        Color accent = s.accentColor;
        float hw = w * 0.5f;
        float hl = l * 0.5f;

        Geom.box(b, DARK, 0f, 0.31f, 0f, w - 0.14f, 0.14f, l - 0.14f);
        Geom.box(b, body, 0f, 0.95f, 0f, w, 1.14f, l);
        Geom.box(b, s.roofColor, 0f, 1.555f, -0.10f, w - 0.10f, 0.08f, l - 0.55f);

        // Glazing.
        Geom.box(b, GLASS, 0f, 1.19f, hl + 0.005f, w - 0.34f, 0.52f, 0.06f);
        for (float sx : new float[]{-(hw + 0.006f), hw + 0.006f}) {
            Geom.box(b, GLASS, sx, 1.23f, 1.45f, 0.04f, 0.44f, 1.00f);
            Geom.box(b, GLASS, sx, 1.23f, 0.22f, 0.04f, 0.44f, 0.92f);
            Geom.box(b, accent, sx, 0.86f, 0f, 0.035f, 0.24f, l - 0.5f);
            Geom.box(b, DARK, sx + Math.signum(sx) * 0.004f, 0.94f, 0.95f, 0.02f, 0.96f, 0.045f);
            Geom.box(b, DARK, sx + Math.signum(sx) * 0.004f, 0.94f, -0.25f, 0.02f, 0.96f, 0.045f);
        }
        Geom.box(b, GLASS, 0.42f, 1.23f, -hl - 0.005f, 0.62f, 0.46f, 0.05f);
        Geom.box(b, GLASS, -0.42f, 1.23f, -hl - 0.005f, 0.62f, 0.46f, 0.05f);

        // Bumpers and fascia.
        Geom.box(b, DARK, 0f, 0.48f, hl - 0.02f, w + 0.04f, 0.30f, 0.22f);
        Geom.box(b, DARK, 0f, 0.48f, -hl + 0.02f, w + 0.04f, 0.30f, 0.22f);
        Geom.box(b, DARK, 0f, 0.78f, hl + 0.01f, w * 0.42f, 0.20f, 0.06f);
        Geom.box(b, HEADLIGHT, hw - 0.30f, 0.83f, hl + 0.01f, 0.42f, 0.16f, 0.07f);
        Geom.box(b, HEADLIGHT, -(hw - 0.30f), 0.83f, hl + 0.01f, 0.42f, 0.16f, 0.07f);
        Geom.box(b, PLATE, 0f, 0.48f, hl + 0.07f, 0.44f, 0.13f, 0.035f);
        Geom.box(b, TAILLIGHT, hw - 0.13f, 0.98f, -hl - 0.008f, 0.14f, 0.50f, 0.06f);
        Geom.box(b, TAILLIGHT, -(hw - 0.13f), 0.98f, -hl - 0.008f, 0.14f, 0.50f, 0.06f);
        Geom.box(b, PLATE, 0f, 0.62f, -hl - 0.07f, 0.44f, 0.13f, 0.035f);
        Geom.box(b, body, hw + 0.09f, 1.28f, 1.75f, 0.20f, 0.14f, 0.14f);
        Geom.box(b, body, -(hw + 0.09f), 1.28f, 1.75f, 0.20f, 0.14f, 0.14f);

        float r = 0.36f;
        float wx = hw - 0.11f;
        wheel(b, wx, l * 0.31f, r, 0.26f, HUB);
        wheel(b, -wx, l * 0.31f, r, 0.26f, HUB);
        wheel(b, wx, -l * 0.31f, r, 0.26f, HUB);
        wheel(b, -wx, -l * 0.31f, r, 0.26f, HUB);
    }

    private static void paintSuv(MeshPartBuilder b, VehicleStyle s) {
        float w = s.width;
        float l = s.length;
        Color body = s.bodyColor;
        float hw = w * 0.5f;
        float hl = l * 0.5f;
        Color silver = Colors.rgb(0xB9C1CA);

        Geom.box(b, DARK, 0f, 0.36f, 0f, w - 0.12f, 0.20f, l - 0.2f);
        Geom.box(b, body, 0f, 0.72f, 0f, w, 0.62f, l);
        Geom.box(b, body, 0f, 1.045f, l * 0.30f, w - 0.16f, 0.04f, l * 0.28f);

        Geom.box(b, GLASS, 0f, 1.30f, -0.38f, w - 0.20f, 0.56f, 2.72f);
        Geom.box(b, s.roofColor, 0f, 1.60f, -0.42f, w - 0.25f, 0.08f, 2.42f);
        for (float sx : new float[]{-(hw - 0.115f), hw - 0.115f}) {
            Geom.box(b, body, sx, 1.30f, 0.90f, 0.09f, 0.56f, 0.16f);
            Geom.box(b, body, sx, 1.30f, -0.35f, 0.09f, 0.56f, 0.16f);
            Geom.box(b, body, sx, 1.30f, -1.25f, 0.09f, 0.56f, 0.15f);
            Geom.box(b, body, sx, 1.30f, -1.70f, 0.09f, 0.56f, 0.14f);
            Geom.box(b, DARK, sx + Math.signum(sx) * 0.06f, 1.665f, -0.42f, 0.06f, 0.06f, 2.10f);
            Geom.box(b, DARK, sx + Math.signum(sx) * 0.035f, 0.50f, 0f, 0.06f, 0.20f, l * 0.62f);
        }

        Geom.box(b, DARK, 0f, 0.60f, hl - 0.02f, w + 0.04f, 0.36f, 0.22f);
        Geom.box(b, DARK, 0f, 0.60f, -hl + 0.02f, w + 0.04f, 0.36f, 0.22f);
        Geom.box(b, silver, 0f, 0.44f, hl + 0.01f, 0.82f, 0.10f, 0.12f);
        Geom.box(b, silver, 0f, 0.44f, -hl - 0.01f, 0.82f, 0.10f, 0.12f);
        Geom.box(b, DARK, 0f, 0.86f, hl + 0.01f, w * 0.42f, 0.18f, 0.06f);
        Geom.box(b, HEADLIGHT, hw - 0.32f, 0.88f, hl + 0.01f, 0.42f, 0.14f, 0.07f);
        Geom.box(b, HEADLIGHT, -(hw - 0.32f), 0.88f, hl + 0.01f, 0.42f, 0.14f, 0.07f);
        Geom.box(b, PLATE, 0f, 0.58f, hl + 0.07f, 0.44f, 0.13f, 0.035f);
        Geom.box(b, TAILLIGHT, hw - 0.24f, 0.92f, -hl - 0.008f, 0.34f, 0.16f, 0.07f);
        Geom.box(b, TAILLIGHT, -(hw - 0.24f), 0.92f, -hl - 0.008f, 0.34f, 0.16f, 0.07f);
        Geom.box(b, PLATE, 0f, 0.64f, -hl - 0.07f, 0.44f, 0.13f, 0.035f);
        Geom.box(b, body, hw + 0.08f, 1.12f, 0.72f, 0.18f, 0.10f, 0.14f);
        Geom.box(b, body, -(hw + 0.08f), 1.12f, 0.72f, 0.18f, 0.10f, 0.14f);

        float r = 0.37f;
        float wx = hw - 0.11f;
        wheel(b, wx, l * 0.30f, r, 0.26f, HUB);
        wheel(b, -wx, l * 0.30f, r, 0.26f, HUB);
        wheel(b, wx, -l * 0.30f, r, 0.26f, HUB);
        wheel(b, -wx, -l * 0.30f, r, 0.26f, HUB);
    }
}
