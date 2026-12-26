package com.downtowndriver.gameplay;

/** 2D oriented-bounding-box helpers for the XZ road plane. */
public final class Collision {
    private Collision() {
    }

    /**
     * Separating Axis Theorem test for two rectangles rotated around the Y axis.
     * A yaw of zero points along +Z, matching {@link PlayerPhysics}.
     */
    public static boolean obbOverlap(float ax, float az, float aYaw, float aHalfW, float aHalfL,
                                     float bx, float bz, float bYaw, float bHalfW, float bHalfL) {
        float aSin = (float) Math.sin(aYaw);
        float aCos = (float) Math.cos(aYaw);
        float bSin = (float) Math.sin(bYaw);
        float bCos = (float) Math.cos(bYaw);

        // Local axes in world XZ. Local X is the car's width axis, local Z its length axis.
        float[] axes = {
            aCos, -aSin,   // A's width axis (rotate X by yaw)
            aSin, aCos,    // A's length axis
            bCos, -bSin,   // B's width axis
            bSin, bCos     // B's length axis
        };

        float dx = bx - ax;
        float dz = bz - az;

        for (int i = 0; i < 4; i++) {
            float ux = axes[i * 2];
            float uz = axes[i * 2 + 1];
            float dist = Math.abs(dx * ux + dz * uz);
            float radiusA = aHalfW * Math.abs(ux * aCos + uz * (-aSin))
                + aHalfL * Math.abs(ux * aSin + uz * aCos);
            float radiusB = bHalfW * Math.abs(ux * bCos + uz * (-bSin))
                + bHalfL * Math.abs(ux * bSin + uz * bCos);
            if (dist > radiusA + radiusB) {
                return false;
            }
        }
        return true;
    }

    /**
     * Gap between two vehicles measured along the lateral (X) axis at the moment
     * one passes the other. Negative means the bodies overlap laterally.
     */
    public static float lateralGap(float ax, float bx, float aHalfW, float bHalfW) {
        return Math.abs(ax - bx) - aHalfW - bHalfW;
    }
}
