package com.downtowndriver.gfx;

import com.badlogic.gdx.graphics.g3d.Model;

/** A reusable building/park model together with its footprint in metres. */
public final class Archetype {
    public final Model model;
    /** Extent along the road (local Z) in metres. */
    public final float width;
    /** Extent away from the road (local X) in metres. */
    public final float depth;
    /** Nominal height of the main roofline in metres. */
    public final float height;

    public Archetype(Model model, float width, float depth, float height) {
        this.model = model;
        this.width = width;
        this.depth = depth;
        this.height = height;
    }
}
