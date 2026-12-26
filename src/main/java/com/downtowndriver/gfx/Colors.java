package com.downtowndriver.gfx;

import com.badlogic.gdx.graphics.Color;

/** Small colour helpers shared by the procedural art and UI code. */
public final class Colors {
    private Colors() {
    }

    /** Build an opaque LibGDX colour from a 0xRRGGBB literal. */
    public static Color rgb(int hex) {
        return new Color(((hex & 0xFFFFFF) << 8) | 0xFF);
    }

    /** Build a colour from a 0xRRGGBB literal and an alpha in [0, 1]. */
    public static Color rgba(int hex, float alpha) {
        Color c = rgb(hex);
        c.a = alpha;
        return c;
    }

    public static Color shade(Color base, float multiplier, float alpha) {
        return new Color(
            Math.min(1f, base.r * multiplier),
            Math.min(1f, base.g * multiplier),
            Math.min(1f, base.b * multiplier),
            alpha);
    }

    public static Color shade(int hex, float multiplier) {
        Color base = rgb(hex);
        return shade(base, multiplier, 1f);
    }

    /** Linear blend between two colours; t = 0 returns a, t = 1 returns b. */
    public static Color mix(Color a, Color b, float t) {
        return new Color(
            a.r + (b.r - a.r) * t,
            a.g + (b.g - a.g) * t,
            a.b + (b.b - a.b) * t,
            a.a + (b.a - a.a) * t);
    }
}
