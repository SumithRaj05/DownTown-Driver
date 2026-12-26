package com.downtowndriver.gfx;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.VertexAttributes.Usage;
import com.badlogic.gdx.graphics.g3d.Material;
import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.utils.MeshPartBuilder;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.badlogic.gdx.math.Matrix4;

import java.util.function.Consumer;

/**
 * Tiny wrapper around {@link MeshPartBuilder} that adds translations/rotations
 * around the otherwise origin-centred primitives.
 */
@SuppressWarnings("deprecation")
final class Geom {
    static final long ATTRS = Usage.Position | Usage.Normal | Usage.ColorUnpacked;

    private static final Matrix4 TMP = new Matrix4();

    private Geom() {
    }

    /** Build a single-part, vertex-coloured, lit model. */
    static Model create(String id, Consumer<MeshPartBuilder> painter) {
        ModelBuilder mb = new ModelBuilder();
        mb.begin();
        Material material = new Material(ColorAttribute.createDiffuse(Color.WHITE));
        MeshPartBuilder b = mb.part(id, GL20.GL_TRIANGLES, ATTRS, material);
        painter.accept(b);
        return mb.end();
    }

    static void box(MeshPartBuilder b, Color c, float cx, float cy, float cz,
                    float w, float h, float d) {
        b.setColor(c);
        b.box(cx, cy, cz, w, h, d);
    }

    /** A box rotated around the given axis by {@code degrees} before being translated to its centre. */
    static void boxRot(MeshPartBuilder b, Color c, float ax, float ay, float az, float degrees,
                       float cx, float cy, float cz, float w, float h, float d) {
        TMP.idt().setToTranslation(cx, cy, cz).rotate(ax, ay, az, degrees);
        b.setVertexTransform(TMP);
        b.setColor(c);
        b.box(0f, 0f, 0f, w, h, d);
        b.setVertexTransform((Matrix4) null);
    }

    static void cylY(MeshPartBuilder b, Color c, float cx, float cy, float cz,
                     float diameter, float height, int divisions) {
        TMP.idt().setToTranslation(cx, cy, cz);
        b.setVertexTransform(TMP);
        b.setColor(c);
        b.cylinder(diameter, height, diameter, divisions);
        b.setVertexTransform((Matrix4) null);
    }

    /** Cylinder with its axis along X (used for wheels). */
    static void cylX(MeshPartBuilder b, Color c, float cx, float cy, float cz,
                     float diameter, float length, int divisions) {
        TMP.idt().setToTranslation(cx, cy, cz).rotate(0f, 0f, 1f, 90f);
        b.setVertexTransform(TMP);
        b.setColor(c);
        b.cylinder(diameter, length, diameter, divisions);
        b.setVertexTransform((Matrix4) null);
    }

    /** Cylinder with its axis along Z (exhausts, posts). */
    static void cylZ(MeshPartBuilder b, Color c, float cx, float cy, float cz,
                     float diameter, float length, int divisions) {
        TMP.idt().setToTranslation(cx, cy, cz).rotate(1f, 0f, 0f, 90f);
        b.setVertexTransform(TMP);
        b.setColor(c);
        b.cylinder(diameter, length, diameter, divisions);
        b.setVertexTransform((Matrix4) null);
    }

    static void sphere(MeshPartBuilder b, Color c, float cx, float cy, float cz,
                       float w, float h, float d, int divisionsU, int divisionsV) {
        TMP.idt().setToTranslation(cx, cy, cz);
        b.setVertexTransform(TMP);
        b.setColor(c);
        b.sphere(w, h, d, divisionsU, divisionsV);
        b.setVertexTransform((Matrix4) null);
    }

    static void coneY(MeshPartBuilder b, Color c, float cx, float cy, float cz,
                      float diameter, float height, int divisions) {
        TMP.idt().setToTranslation(cx, cy, cz);
        b.setVertexTransform(TMP);
        b.setColor(c);
        b.cone(diameter, height, diameter, divisions);
        b.setVertexTransform((Matrix4) null);
    }
}
