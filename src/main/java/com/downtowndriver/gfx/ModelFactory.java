package com.downtowndriver.gfx;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.VertexAttribute;
import com.badlogic.gdx.graphics.VertexAttributes.Usage;
import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.graphics.g3d.Material;
import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.graphics.g3d.Renderable;
import com.badlogic.gdx.graphics.g3d.attributes.BlendingAttribute;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.attributes.DepthTestAttribute;
import com.badlogic.gdx.graphics.g3d.attributes.TextureAttribute;
import com.badlogic.gdx.graphics.g3d.environment.DirectionalLight;
import com.badlogic.gdx.graphics.g3d.model.MeshPart;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;

/**
 * Owns every procedural model, texture and the shared lighting environment.
 */
public final class ModelFactory implements Disposable {
    public static final int SHADOW_SLOTS = 40;
    public static final int PARTICLE_SPARK = 0;
    public static final int PARTICLE_ORANGE = 1;
    public static final int PARTICLE_SMOKE = 2;
    public static final int PARTICLE_EMBER = 3;

    public final VehicleStyle[] trafficStyles;
    public final Model playerCarModel;
    public final Model[] trafficModels;
    public final Archetype[] buildings;
    public final Archetype[] towers;
    public final Archetype park;
    public final Model[] treeModels;
    public final Model lampModel;
    public final Model roadTileModel;
    public final Model[] particleModels;
    public final Environment environment;

    public final Mesh shadowMesh;
    public final Material shadowMaterial;
    public final Renderable[] shadowRenderables;

    private final Array<Disposable> disposables = new Array<>();

    public ModelFactory() {
        environment = new Environment();
        environment.set(new ColorAttribute(ColorAttribute.AmbientLight, 0.56f, 0.60f, 0.67f, 1f));
        DirectionalLight sun = new DirectionalLight().set(0.95f, 0.90f, 0.80f, 0.22f, -0.78f, 0.58f);
        environment.add(sun);
        DirectionalLight fill = new DirectionalLight().set(0.26f, 0.29f, 0.35f, -0.52f, -0.38f, -0.76f);
        environment.add(fill);

        // ---- Vehicles ----
        playerCarModel = track(Geom.create("player_car", CarModels::paintPlayer));
        trafficStyles = createTrafficStyles();
        trafficModels = new Model[trafficStyles.length];
        for (int i = 0; i < trafficStyles.length; i++) {
            final VehicleStyle style = trafficStyles[i];
            trafficModels[i] = track(Geom.create(style.name, b -> CarModels.paintTraffic(b, style)));
        }

        // ---- City ----
        buildings = trackAll(CityModels.buildBuildings());
        towers = trackAll(CityModels.buildTowers());
        park = new Archetype(track(PropModels.buildPark()), 19.2f, 11.6f, 6f);
        treeModels = trackAll(PropModels.buildTrees());
        lampModel = track(PropModels.buildLamp());
        roadTileModel = track(PropModels.buildRoadTile());

        // ---- Particles ----
        particleModels = new Model[4];
        particleModels[PARTICLE_SPARK] = track(createParticleBox(0xFFE066));
        particleModels[PARTICLE_ORANGE] = track(createParticleBox(0xFF8A3D));
        particleModels[PARTICLE_SMOKE] = track(createParticleBox(0xDDE1E6));
        particleModels[PARTICLE_EMBER] = track(createParticleBox(0xFF4B3E));

        // ---- Blob shadows ----
        Texture shadowTexture = new Texture(createShadowPixmap());
        shadowTexture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        disposables.add(shadowTexture);
        shadowMesh = new Mesh(true, 4, 6,
            VertexAttribute.Position(), VertexAttribute.TexCoords(0), VertexAttribute.Normal());
        shadowMesh.setVertices(new float[]{
            -0.5f, 0f, -0.5f, 0f, 0f, 0f, 1f, 0f,
            0.5f, 0f, -0.5f, 1f, 0f, 0f, 1f, 0f,
            0.5f, 0f, 0.5f, 1f, 1f, 0f, 1f, 0f,
            -0.5f, 0f, 0.5f, 0f, 1f, 0f, 1f, 0f
        });
        shadowMesh.setIndices(new short[]{0, 2, 1, 0, 3, 2});
        disposables.add(shadowMesh);
        shadowMaterial = new Material(
            TextureAttribute.createDiffuse(shadowTexture),
            new BlendingAttribute(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA),
            new DepthTestAttribute(false));
        shadowRenderables = new Renderable[SHADOW_SLOTS];
        for (int i = 0; i < SHADOW_SLOTS; i++) {
            Renderable r = new Renderable();
            MeshPart part = new MeshPart();
            part.set("shadow", shadowMesh, 0, 6, GL20.GL_TRIANGLES);
            part.update();
            r.meshPart.set(part);
            r.material = shadowMaterial;
            r.environment = environment;
            shadowRenderables[i] = r;
        }
    }

    private Model track(Model model) {
        disposables.add(model);
        return model;
    }

    private Archetype[] trackAll(Archetype[] archetypes) {
        for (Archetype a : archetypes) {
            disposables.add(a.model);
        }
        return archetypes;
    }

    private Model[] trackAll(Model[] models) {
        for (Model m : models) {
            disposables.add(m);
        }
        return models;
    }

    @SuppressWarnings("deprecation")
    private static Model createParticleBox(int hex) {
        Material mat = new Material(ColorAttribute.createDiffuse(Colors.rgb(hex)));
        ModelBuilder mb = new ModelBuilder();
        mb.begin();
        mb.part("particle", GL20.GL_TRIANGLES, Usage.Position | Usage.Normal, mat).box(1f, 1f, 1f);
        return mb.end();
    }

    private static Pixmap createShadowPixmap() {
        int size = 64;
        Pixmap pm = new Pixmap(size, size, Pixmap.Format.RGBA8888);
        pm.setBlending(Pixmap.Blending.None);
        pm.setColor(0f, 0f, 0f, 0f);
        pm.fill();
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                float dx = (x + 0.5f) / size * 2f - 1f;
                float dy = (y + 0.5f) / size * 2f - 1f;
                float d = (float) Math.sqrt(dx * dx + dy * dy);
                float a = Math.max(0f, 1f - d);
                a = a * a * (3f - 2f * a);
                a *= 0.62f;
                pm.drawPixel(x, y, Color.rgba8888(0f, 0f, 0f, a));
            }
        }
        return pm;
    }

    private static VehicleStyle[] createTrafficStyles() {
        VehicleStyle.Kind sedan = VehicleStyle.Kind.SEDAN;
        VehicleStyle.Kind compact = VehicleStyle.Kind.COMPACT;
        return new VehicleStyle[]{
            new VehicleStyle("sedan_blue", sedan, 0x2F6FDE, 0x255FC4, 0xBFD4FF, 1.85f, 4.5f),
            new VehicleStyle("sedan_white", sedan, 0xF2F3F5, 0xE2E5EA, 0x9AA3AD, 1.85f, 4.5f),
            new VehicleStyle("compact_green", compact, 0x3DBE7B, 0x33AA6C, 0xD8F5E5, 1.70f, 3.7f),
            new VehicleStyle("compact_purple", compact, 0x8E5AD8, 0x7C4AC4, 0xE3D2FA, 1.70f, 3.7f),
            new VehicleStyle("taxi_yellow", VehicleStyle.Kind.TAXI, 0xFFC52E, 0xF5B91E, 0x2A2E36, 1.86f, 4.55f),
            new VehicleStyle("van_teal", VehicleStyle.Kind.VAN, 0x22B8B0, 0x1CA39C, 0xFFF4DC, 2.0f, 5.0f),
            new VehicleStyle("suv_orange", VehicleStyle.Kind.SUV, 0xF07A2B, 0xDE6C22, 0xFFE1C4, 1.95f, 4.75f),
            new VehicleStyle("sedan_silver", sedan, 0xB8C0CA, 0xA7B0BC, 0x6E7783, 1.85f, 4.5f),
            new VehicleStyle("compact_coral", compact, 0xF0606A, 0xDD4F5A, 0xFFE0E3, 1.70f, 3.7f),
        };
    }

    @Override
    public void dispose() {
        for (Disposable d : disposables) {
            d.dispose();
        }
        disposables.clear();
    }
}
