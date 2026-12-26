package com.downtowndriver.gfx;

import com.badlogic.gdx.graphics.Color;

/** Immutable visual/physical description of a traffic vehicle. */
public final class VehicleStyle {
    public enum Kind {
        SEDAN,
        COMPACT,
        TAXI,
        VAN,
        SUV
    }

    public final String name;
    public final Kind kind;
    public final Color bodyColor;
    public final Color roofColor;
    public final Color accentColor;
    /** Visual body width in metres (excluding the wheels that poke out at the sides). */
    public final float width;
    /** Overall length in metres. */
    public final float length;
    /** Collision half extents (slightly tighter than the visuals for fair arcade play). */
    public final float halfWidth;
    public final float halfLength;

    public VehicleStyle(String name, Kind kind, int bodyHex, int roofHex, int accentHex,
                        float width, float length) {
        this.name = name;
        this.kind = kind;
        this.bodyColor = Colors.rgb(bodyHex);
        this.roofColor = Colors.rgb(roofHex);
        this.accentColor = Colors.rgb(accentHex);
        this.width = width;
        this.length = length;
        this.halfWidth = width * 0.5f - 0.03f;
        this.halfLength = length * 0.5f - 0.06f;
    }
}
