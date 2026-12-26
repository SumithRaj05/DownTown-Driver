package com.downtowndriver;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.graphics.g3d.Renderable;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Array;
import com.downtowndriver.audio.AudioManager;
import com.downtowndriver.gameplay.GameSession;
import com.downtowndriver.gameplay.GameState;
import com.downtowndriver.gameplay.PlayerPhysics;
import com.downtowndriver.gfx.CameraRig;
import com.downtowndriver.gfx.ModelFactory;
import com.downtowndriver.gfx.ParticleSystem;
import com.downtowndriver.gfx.SkyRenderer;
import com.downtowndriver.ui.GameUi;
import com.downtowndriver.ui.UiTheme;
import com.downtowndriver.world.CityWorld;
import com.downtowndriver.world.PlayerCar;
import com.downtowndriver.world.TrafficManager;

/**
 * Main game controller: owns the simulation, rendering passes and screen flow
 * (menu -> driving -> pause / crash summary -> instant restart).
 */
public final class DowntownDriverGame extends ApplicationAdapter {
    private static final float GAME_OVER_OVERLAY_DELAY = 0.85f;

    private ModelFactory models;
    private SkyRenderer sky;
    private ParticleSystem particles;
    private CameraRig cameraRig;
    private ModelBatch batch;
    private AudioManager audio;
    private UiTheme theme;
    private GameUi ui;

    private CityWorld city;
    private PlayerCar player;
    private TrafficManager traffic;
    private GameSession session;

    private final Array<ModelInstance> trafficInstances = new Array<>();
    private Renderable[] shadowRenderables;
    private Preferences prefs;

    private GameState state = GameState.MENU;
    private int highScore;
    private float gameOverTimer;
    private boolean gameOverOverlayShown;
    private float wreckSmokeTimer;
    private float scrapeSparkTimer;
    private float stateTime;
    private boolean crashNewHigh;

    @Override
    public void create() {
        prefs = Gdx.app.getPreferences(GameConfig.PREFS_NAME);
        highScore = Math.max(0, prefs.getInteger("highScore", 0));

        models = new ModelFactory();
        shadowRenderables = models.shadowRenderables;
        sky = new SkyRenderer();
        particles = new ParticleSystem(models);
        cameraRig = new CameraRig();
        batch = new ModelBatch();
        audio = new AudioManager();
        theme = new UiTheme();
        ui = new GameUi(theme);

        session = new GameSession(highScore);
        player = new PlayerCar(models);
        traffic = new TrafficManager(models);
        city = new CityWorld(models);

        ui.setListener(new GameUi.Listener() {
            @Override
            public void onStart() {
                if (state == GameState.MENU) {
                    startRun();
                }
            }

            @Override
            public void onResume() {
                if (state == GameState.PAUSED) {
                    resumeRun();
                }
            }

            @Override
            public void onRestart() {
                startRun();
            }

            @Override
            public void onMenu() {
                if (state != GameState.MENU) {
                    enterMenu();
                }
            }

            @Override
            public void onQuit() {
                Gdx.app.exit();
            }
        });

        // Mouse clicks on Scene2D buttons are handled by the stage; keyboard input
        // is polled directly in update() so holding keys works reliably.
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                return ui.getStage().touchDown(screenX, screenY, pointer, button);
            }

            @Override
            public boolean touchUp(int screenX, int screenY, int pointer, int button) {
                return ui.getStage().touchUp(screenX, screenY, pointer, button);
            }

            @Override
            public boolean mouseMoved(int screenX, int screenY) {
                return ui.getStage().mouseMoved(screenX, screenY);
            }

            @Override
            public boolean scrolled(float amountX, float amountY) {
                return ui.getStage().scrolled(amountX, amountY);
            }
        });

        ui.setMuted(audio.isMuted());
        resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        enterMenu();
    }

    @Override
    public void resize(int width, int height) {
        if (width <= 0 || height <= 0) {
            return;
        }
        int bw = Math.max(1, Gdx.graphics.getBackBufferWidth());
        int bh = Math.max(1, Gdx.graphics.getBackBufferHeight());
        cameraRig.resize(bw, bh);
        ui.resize(width, height);
    }

    // ==================================================================
    // Screen flow
    // ==================================================================

    private void enterMenu() {
        state = GameState.MENU;
        stateTime = 0f;
        session.setHighScore(highScore);
        player.reset(GameConfig.PLAYER_START_X, 0f);
        traffic.reset(0f, true);
        city.reset(0f);
        cameraRig.reset();
        particles.clear();
        ui.setMenuBest(highScore);
        ui.showScreen(GameUi.Screen.MENU);
        audio.updateMusic(true, false);
    }

    private void startRun() {
        state = GameState.DRIVING;
        stateTime = 0f;
        player.reset(GameConfig.PLAYER_START_X, 0f);
        traffic.reset(0f, false);
        city.reset(0f);
        session.setHighScore(highScore);
        session.reset(0f);
        cameraRig.reset();
        particles.clear();
        scrapeSparkTimer = 0f;
        ui.setMenuBest(highScore);
        ui.showScreen(GameUi.Screen.HUD);
        ui.showToast("GREEN LIGHT - GO!", GameUi.ToastKind.INFO);
        audio.playClick();
        audio.updateMusic(false, false);
        updateHud();
    }

    private void pauseRun() {
        if (state != GameState.DRIVING) {
            return;
        }
        state = GameState.PAUSED;
        ui.setPausedScore(session.score());
        ui.setMuted(audio.isMuted());
        ui.showScreen(GameUi.Screen.PAUSED);
        audio.updateMusic(false, true);
        audio.playClick();
    }

    private void resumeRun() {
        if (state != GameState.PAUSED) {
            return;
        }
        state = GameState.DRIVING;
        ui.showScreen(GameUi.Screen.HUD);
        audio.updateMusic(false, false);
        audio.playClick();
    }

    private void triggerCrash() {
        state = GameState.GAME_OVER;
        gameOverTimer = 0f;
        gameOverOverlayShown = false;
        wreckSmokeTimer = 0f;
        player.physics.speed = 0f;
        player.physics.scrapingEdge = false;
        crashNewHigh = session.finish();
        if (crashNewHigh) {
            highScore = session.getHighScore();
            prefs.putInteger("highScore", highScore);
            prefs.flush();
        }
        particles.emitExplosion(player.physics.x, player.physics.z + 1.1f);
        cameraRig.addShake(1.05f);
        audio.playCrash();
        audio.updateEngine(0f, false, false, false);
    }

    private void showGameOverOverlay() {
        gameOverOverlayShown = true;
        String subtitle = crashNewHigh
            ? "WHAT A RUN - THAT IS THE NEW BENCHMARK"
            : "YOU HIT A TRAFFIC CAR";
        ui.showGameOver(crashNewHigh, session.score(), session.getHighScore(),
            session.getDistanceScore(), session.getSpeedScore(), session.getStyleBonus(),
            session.getDistance(), session.getTopSpeedKmh(), session.getElapsed(),
            session.getCloseOvertakes(), subtitle);
        ui.setMenuBest(highScore);
        audio.playClick();
    }

    // ==================================================================
    // Main loop
    // ==================================================================

    @Override
    public void render() {
        float dt = Math.min(Gdx.graphics.getDeltaTime(), 0.05f);
        stateTime += dt;
        handleGlobalKeys();
        handleStateKeys();
        update(dt);
        draw(dt);
        ui.act(dt);
        ui.draw();
    }

    private void handleGlobalKeys() {
        if (justPressed(Input.Keys.M)) {
            audio.toggleMute();
            ui.setMuted(audio.isMuted());
            if (!audio.isMuted()) {
                audio.playClick();
            }
        }
        if (justPressed(Input.Keys.F11)) {
            toggleFullscreen();
        }
    }

    private void handleStateKeys() {
        switch (state) {
            case MENU:
                // On the menu Escape also drops straight into the run.
                if (justPressed(Input.Keys.ENTER, Input.Keys.SPACE, Input.Keys.NUMPAD_ENTER, Input.Keys.ESCAPE)) {
                    startRun();
                }
                break;
            case DRIVING:
                if (justPressed(Input.Keys.ESCAPE, Input.Keys.P)) {
                    pauseRun();
                } else if (justPressed(Input.Keys.R)) {
                    startRun();
                }
                break;
            case PAUSED:
                if (justPressed(Input.Keys.ESCAPE, Input.Keys.P)) {
                    resumeRun();
                } else if (justPressed(Input.Keys.R)) {
                    startRun();
                }
                break;
            case GAME_OVER:
                if (gameOverOverlayShown
                    && justPressed(Input.Keys.ENTER, Input.Keys.SPACE, Input.Keys.R, Input.Keys.NUMPAD_ENTER)) {
                    startRun();
                } else if (gameOverOverlayShown && justPressed(Input.Keys.ESCAPE)) {
                    enterMenu();
                }
                break;
            default:
                break;
        }
    }

    private void update(float dt) {
        switch (state) {
            case MENU:
                updateMenu(dt);
                break;
            case DRIVING:
                updateDriving(dt);
                break;
            case PAUSED:
                audio.updateEngine(0f, false, true, false);
                audio.updateMusic(false, true);
                break;
            case GAME_OVER:
                updateGameOver(dt);
                break;
            default:
                break;
        }
    }

    private void updateMenu(float dt) {
        traffic.update(dt, player.physics.x, player.physics.z, 0f,
            GameConfig.PLAYER_HALF_WIDTH, true);
        city.update(player.physics.z + 6f);
        player.updateVisual(dt, 0f, false, false, false, 0f);
        cameraRig.update(dt, player.physics.x, player.physics.z, 0f, false, false);
        particles.update(dt);
        audio.updateEngine(0f, false, false, false);
        audio.updateMusic(true, false);
    }

    private void updateDriving(float dt) {
        PlayerPhysics physics = player.physics;
        boolean throttle = pressed(Input.Keys.W, Input.Keys.UP);
        boolean brake = pressed(Input.Keys.S, Input.Keys.DOWN);
        boolean handbrake = pressed(Input.Keys.SPACE);
        // The boulevard runs along +Z, which mirrors X on screen: +X is screen-left.
        // A / LEFT therefore feeds +1 steering (increasing yaw) and D / RIGHT feeds -1.
        float steer = 0f;
        if (pressed(Input.Keys.A, Input.Keys.LEFT)) {
            steer += 1f;
        }
        if (pressed(Input.Keys.D, Input.Keys.RIGHT)) {
            steer -= 1f;
        }

        boolean edgeImpact = physics.update(dt, throttle, brake, steer, handbrake);
        float speedNorm = physics.speedNorm();

        traffic.update(dt, physics.x, physics.z, physics.speed,
            GameConfig.PLAYER_HALF_WIDTH, false);

        // ---- Style passes ----
        for (TrafficManager.PassEvent pass : traffic.getPasses()) {
            GameSession.PassResult result = session.registerPass(pass.oncoming, pass.gap, physics.speed);
            if (result == GameSession.PassResult.CLOSE_OVERTAKE) {
                ui.showToast("CLOSE OVERTAKE  +" + GameConfig.CLOSE_OVERTAKE_POINTS, GameUi.ToastKind.SCORE);
                audio.playChime(false);
            } else if (result == GameSession.PassResult.ONCOMING_DODGE) {
                ui.showToast("ONCOMING DODGE  +" + GameConfig.ONCOMING_DODGE_POINTS, GameUi.ToastKind.ONCOMING);
                audio.playChime(true);
            }
        }

        // ---- Score & districts ----
        session.update(dt, physics.z, physics.speed, GameConfig.MAX_SPEED);
        int districtBonus = session.updateDistrict();
        if (districtBonus > 0) {
            traffic.setLevel(session.getDistrict());
            ui.showToast("DISTRICT " + session.getDistrict() + " - " + session.getDistrictName()
                + "  +" + districtBonus, GameUi.ToastKind.DISTRICT);
            audio.playChime(true);
        }

        // ---- Curb interaction feedback ----
        if (edgeImpact) {
            cameraRig.addShake(0.32f);
            particles.emitSmokePuff(physics.x, physics.z - 1.2f);
        }
        if (physics.scrapingEdge) {
            scrapeSparkTimer -= dt;
            if (scrapeSparkTimer <= 0f) {
                scrapeSparkTimer = 0.035f;
                float side = Math.signum(physics.x);
                particles.emitScrape(side * (GameConfig.MAX_PLAYER_X + 0.22f), physics.z - 1.25f,
                    -side, 0.4f);
            }
        } else {
            scrapeSparkTimer = 0f;
        }

        // ---- Collision check ----
        TrafficManager.Car hit = traffic.findCollision(physics.x, physics.z, physics.yaw,
            GameConfig.PLAYER_HALF_WIDTH, GameConfig.PLAYER_HALF_LENGTH);
        if (hit != null) {
            player.updateVisual(dt, 0f, false, false, false, speedNorm);
            triggerCrash();
            return;
        }

        player.updateVisual(dt, physics.steerVisual, throttle, brake, false, speedNorm);
        city.update(physics.z + 12f);
        particles.update(dt);
        float viewSpeedNorm = Math.min(1f, speedNorm * 1.12f);
        cameraRig.update(dt, physics.x, physics.z, viewSpeedNorm, true, false);
        audio.updateEngine(speedNorm, true, false, physics.scrapingEdge);
        audio.updateMusic(false, false);
        updateHud();
    }

    private void updateGameOver(float dt) {
        gameOverTimer += dt;
        PlayerPhysics physics = player.physics;
        player.updateVisual(dt, 0f, false, false, true, 0f);
        traffic.update(dt, physics.x, physics.z, 0f, GameConfig.PLAYER_HALF_WIDTH, true);
        city.update(physics.z + 12f);
        cameraRig.update(dt, physics.x, physics.z, 0f, false, true);
        particles.update(dt);

        // Smouldering wreck while the camera pulls back.
        if (gameOverTimer < 2.2f) {
            wreckSmokeTimer -= dt;
            if (wreckSmokeTimer <= 0f) {
                wreckSmokeTimer = 0.13f;
                particles.emitSmokePuff(physics.x + MathUtils.random(-0.55f, 0.55f),
                    physics.z + 1.15f + MathUtils.random(-0.4f, 0.4f));
            }
        }

        audio.updateEngine(0f, false, true, false);
        audio.updateMusic(false, false);

        if (!gameOverOverlayShown && gameOverTimer >= GAME_OVER_OVERLAY_DELAY) {
            showGameOverOverlay();
        }
    }

    private void updateHud() {
        float distance = session.getDistance();
        int district = session.getDistrict();
        String[] names = GameConfig.DISTRICT_NAMES;
        String districtName = names[(district - 1) % names.length];
        String nextName = names[district % names.length];
        float progress = (distance % GameConfig.DISTRICT_LENGTH) / GameConfig.DISTRICT_LENGTH;
        float speedFraction = Math.abs(player.physics.speed) / GameConfig.MAX_SPEED;
        ui.updateHud(player.physics.speedKmh(), session.score(), session.getHighScore(), distance,
            session.getElapsed(), district, districtName, nextName, progress, speedFraction);
    }

    // ==================================================================
    // Rendering
    // ==================================================================

    private void draw(float dt) {
        int bw = Math.max(1, Gdx.graphics.getBackBufferWidth());
        int bh = Math.max(1, Gdx.graphics.getBackBufferHeight());
        Gdx.gl.glViewport(0, 0, bw, bh);
        Gdx.gl.glDisable(GL20.GL_SCISSOR_TEST);

        boolean driving = state == GameState.DRIVING;
        float speedNorm = driving ? player.physics.speedNorm() : 0f;
        boolean showSpeed = driving || state == GameState.PAUSED;

        // 1. Sky backdrop.
        Gdx.gl.glClearColor(0.14f, 0.43f, 0.87f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        sky.render(bw, bh, dt, cameraRig.horizonFraction, showSpeed ? speedNorm : 0f,
            driving || state == GameState.PAUSED);
        Gdx.gl.glClear(GL20.GL_DEPTH_BUFFER_BIT);
        Gdx.gl.glEnable(GL20.GL_DEPTH_TEST);
        Gdx.gl.glDepthFunc(GL20.GL_LEQUAL);
        Gdx.gl.glDepthMask(true);
        Gdx.gl.glEnable(GL20.GL_CULL_FACE);
        Gdx.gl.glCullFace(GL20.GL_BACK);

        // 2. Solid world: city, traffic, player.
        traffic.collectInstances(trafficInstances);
        batch.begin(cameraRig.camera);
        batch.render(city.getInstances(), models.environment);
        batch.render(trafficInstances, models.environment);
        batch.render(player.instance, models.environment);
        batch.end();

        // 3. Soft blob shadows, drawn after the solids with depth writes off.
        int shadowCount = fillShadowRenderables();
        if (shadowCount > 0) {
            batch.begin(cameraRig.camera);
            for (int i = 0; i < shadowCount; i++) {
                batch.render(shadowRenderables[i]);
            }
            batch.end();
        }

        // 4. Particles (sparks, explosion, smoke).
        batch.begin(cameraRig.camera);
        particles.render(batch, models.environment);
        batch.end();

        Gdx.gl.glDisable(GL20.GL_DEPTH_TEST);
        Gdx.gl.glDisable(GL20.GL_CULL_FACE);
        Gdx.gl.glDisable(GL20.GL_BLEND);
        Gdx.gl.glDepthMask(true);
    }

    private int fillShadowRenderables() {
        int n = 0;
        Renderable playerShadow = shadowRenderables[n++];
        playerShadow.worldTransform.set(player.getShadowTransform());

        float liftFade = 1f;
        for (TrafficManager.Car car : traffic.getCars()) {
            if (!car.active || n >= shadowRenderables.length) {
                continue;
            }
            Renderable r = shadowRenderables[n++];
            r.worldTransform.setToTranslation(car.x, 0.035f, car.z)
                .scale(car.halfWidth * 2f + 1.0f, liftFade, car.halfLength * 2f + 1.1f);
        }
        return n;
    }

    // ==================================================================
    // Input helpers & lifecycle
    // ==================================================================

    private static boolean pressed(int... keys) {
        for (int key : keys) {
            if (Gdx.input.isKeyPressed(key)) {
                return true;
            }
        }
        return false;
    }

    private static boolean justPressed(int... keys) {
        for (int key : keys) {
            if (Gdx.input.isKeyJustPressed(key)) {
                return true;
            }
        }
        return false;
    }

    private void toggleFullscreen() {
        try {
            if (Gdx.graphics.isFullscreen()) {
                Gdx.graphics.setWindowedMode(GameConfig.VIRTUAL_WIDTH, GameConfig.VIRTUAL_HEIGHT);
            } else {
                Gdx.graphics.setFullscreenMode(Gdx.graphics.getDisplayMode());
            }
        } catch (Throwable t) {
            Gdx.app.log("Display", "Fullscreen toggle failed: " + t.getMessage());
        }
    }

    @Override
    public void pause() {
        if (state == GameState.DRIVING) {
            pauseRun();
        }
    }

    @Override
    public void dispose() {
        if (audio != null) {
            audio.dispose();
        }
        if (ui != null) {
            ui.dispose();
        }
        if (theme != null) {
            theme.dispose();
        }
        if (sky != null) {
            sky.dispose();
        }
        if (batch != null) {
            batch.dispose();
        }
        if (models != null) {
            models.dispose();
        }
    }
}
