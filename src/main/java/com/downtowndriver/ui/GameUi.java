package com.downtowndriver.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.downtowndriver.GameConfig;

import java.util.ArrayList;
import java.util.Locale;

/**
 * Scene2D front-end: main menu, in-game HUD, pause overlay, crash summary and
 * animated score toasts. All screens share one FitViewport stage at 1280x720.
 */
public final class GameUi implements Disposable {
    public enum Screen { MENU, HUD, PAUSED, GAME_OVER }

    public enum ToastKind { SCORE, ONCOMING, DISTRICT, INFO }

    public interface Listener {
        void onStart();

        void onResume();

        void onRestart();

        void onMenu();

        void onQuit();
    }

    private static final float VW = GameConfig.VIRTUAL_WIDTH;
    private static final float VH = GameConfig.VIRTUAL_HEIGHT;
    /** Backdrop tint for the pause and crash overlays (0x061120 at 64% opacity). */
    private static final Color DIM_COLOR = new Color(0.0235f, 0.0667f, 0.1255f, 0.64f);

    private final UiTheme theme;
    private final Stage stage;
    /** Full-window dimmer so letterboxed widescreen windows are shaded edge to edge. */
    private final SpriteBatch overlayBatch;
    private final Texture whitePixel;
    private boolean dimActive;
    private Listener listener;

    // ---- Overlay roots ----
    private final Table menuRoot;
    private final Table hudRoot;
    private final Table pauseRoot;
    private final Table gameOverRoot;
    private final Group toastLayer;

    // ---- Menu ----
    private Label menuBestValue;
    private Label menuSoundValue;

    // ---- HUD ----
    private Label hudScoreValue;
    private Label hudBestValue;
    private Label hudDistTimeValue;
    private Label hudDistrictValue;
    private Label hudNextValue;
    private Label hudSpeedValue;
    private Label hudSpeedUnit;
    private Label hudTopSpeed;
    /** Centre mission card and bottom hint pill: hidden behind the pause overlay for a clean layout. */
    private Table hudMissionCard;
    private Label hudHintPill;
    private Meter districtMeter;
    private Meter speedMeter;
    private int hudLastScore = -1;
    private int hudLastBest = -1;
    private int hudLastSpeed = -1;
    private int hudRunTopSpeed = 0;
    private int hudLastTopSpeed = -1;
    private int hudLastSeconds = -1;
    private int hudLastMetres = -1;
    private int hudLastDistrict = -1;
    private int hudLastRemaining = -1;

    // ---- Pause ----
    private Label pauseScoreValue;
    private Label pauseSoundValue;

    // ---- Game over ----
    private Label gameOverScoreValue;
    private Label gameOverBestValue;
    private Label gameOverNewBestBadge;
    private Label gameOverDistBreak;
    private Label gameOverSpeedBreak;
    private Label gameOverStyleBreak;
    private Label gameOverDistance;
    private Label gameOverTopSpeed;
    private Label gameOverTime;
    private Label gameOverCloseCalls;
    private Label gameOverSubtitle;

    // ---- Toasts ----
    private static final class Toast {
        Table actor;
        float y;
        float life;
        float maxLife;
        boolean dead;
    }

    private final ArrayList<Toast> toasts = new ArrayList<>();

    public GameUi(UiTheme theme) {
        this.theme = theme;
        stage = new Stage(new FitViewport(VW, VH), new SpriteBatch());
        overlayBatch = new SpriteBatch();
        Pixmap px = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        px.setColor(Color.WHITE);
        px.fill();
        whitePixel = new Texture(px);
        px.dispose();

        toastLayer = new Group();
        toastLayer.setBounds(0f, 0f, VW, VH);

        menuRoot = buildMenu();
        hudRoot = buildHud();
        pauseRoot = buildPause();
        gameOverRoot = buildGameOver();

        stage.addActor(hudRoot);
        stage.addActor(menuRoot);
        stage.addActor(toastLayer);
        stage.addActor(pauseRoot);
        stage.addActor(gameOverRoot);

        showScreen(Screen.MENU);
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public Stage getStage() {
        return stage;
    }

    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    public void act(float dt) {
        stage.act(dt);
        updateToasts(dt);
    }

    public void draw() {
        // The 3D pass stretches the GL viewport across the whole backbuffer, so
        // re-apply the stage's FitViewport letterbox before drawing the UI.
        if (dimActive) {
            int bw = Math.max(1, Gdx.graphics.getBackBufferWidth());
            int bh = Math.max(1, Gdx.graphics.getBackBufferHeight());
            Gdx.gl.glViewport(0, 0, bw, bh);
            Gdx.gl.glDisable(GL20.GL_DEPTH_TEST);
            Gdx.gl.glDisable(GL20.GL_BLEND);
            overlayBatch.getProjectionMatrix().setToOrtho2D(0f, 0f, bw, bh);
            overlayBatch.setColor(DIM_COLOR);
            overlayBatch.begin();
            overlayBatch.draw(whitePixel, 0f, 0f, bw, bh);
            overlayBatch.end();
        }
        stage.getViewport().apply();
        stage.draw();
    }

    // ==================================================================
    // Screen switching
    // ==================================================================

    public void showScreen(Screen screen) {
        menuRoot.setVisible(screen == Screen.MENU);
        hudRoot.setVisible(screen == Screen.HUD || screen == Screen.PAUSED);
        // While paused, keep only the score and speed cards; the pause panel sits
        // where the mission card and the control hint pill would otherwise be.
        hudMissionCard.setVisible(screen == Screen.HUD);
        hudHintPill.setVisible(screen == Screen.HUD);
        pauseRoot.setVisible(screen == Screen.PAUSED);
        gameOverRoot.setVisible(screen == Screen.GAME_OVER);
        dimActive = screen == Screen.PAUSED || screen == Screen.GAME_OVER;
        if (screen == Screen.MENU || screen == Screen.GAME_OVER || screen == Screen.PAUSED) {
            clearToasts();
        }
        if (screen == Screen.HUD) {
            hudLastScore = -1;
            hudLastBest = -1;
            hudLastSpeed = -1;
            hudLastSeconds = -1;
            hudLastMetres = -1;
            hudLastDistrict = -1;
            hudLastRemaining = -1;
            hudRunTopSpeed = 0;
            hudLastTopSpeed = -1;
        }
    }

    public void setMenuBest(int best) {
        menuBestValue.setText(formatNumber(best));
        hudBestValue.setText("BEST " + formatNumber(best));
    }

    public void setGameOverBest(int best) {
        gameOverBestValue.setText("BEST " + formatNumber(best));
    }

    public void setMuted(boolean muted) {
        String state = muted ? "OFF" : "ON";
        menuSoundValue.setText("M  SOUND: " + state);
        pauseSoundValue.setText("M  SOUND: " + state);
    }

    // ==================================================================
    // Menu
    // ==================================================================

    private Table buildMenu() {
        Table root = new Table();
        root.setFillParent(true);
        root.left().top().padLeft(44f).padTop(26f);

        Table panel = new Table();
        panel.setBackground(theme.panelMenu);
        panel.pad(17f, 28f, 15f, 28f);

        // Tag pill.
        Label tag = new Label("ARCADE TRAFFIC RACER", theme.label(theme.fontSmall, UiTheme.TEAL, theme.pill));
        tag.setAlignment(com.badlogic.gdx.utils.Align.center);
        panel.add(tag).pad(2f, 12f, 2f, 12f).left();
        panel.row();

        // Title row: "DOWNTOWN" + " DRIVER".
        Table titleRow = new Table();
        Label title = new Label("DOWNTOWN", theme.label(theme.fontTitle, UiTheme.WHITE));
        Label driver = new Label(" DRIVER", theme.label(theme.fontTitle, UiTheme.YELLOW));
        titleRow.add(title);
        titleRow.add(driver);
        panel.add(titleRow).left().padTop(6f);
        panel.row();

        Label subtitle = new Label("RUSH HOUR RUN", theme.label(theme.fontValue, UiTheme.TEAL));
        panel.add(subtitle).left().padTop(-4f);
        panel.row();

        Label pitch = new Label(
            "Weave through four lanes of live traffic. Chase close passes, dodge oncoming cars "
                + "and beat your best score.",
            theme.label(theme.fontBody, UiTheme.MUTED));
        pitch.setWrap(true);
        panel.add(pitch).width(560f).left().padTop(8f);
        panel.row();

        // Start button.
        TextButton start = new TextButton("START DRIVING", theme.withFont(theme.styleYellow));
        start.getLabel().setAlignment(com.badlogic.gdx.utils.Align.center);
        start.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (listener != null) {
                    listener.onStart();
                }
            }
        });
        panel.add(start).width(560f).height(58f).padTop(14f);
        panel.row();

        Label startHint = new Label("PRESS ENTER OR SPACE", theme.label(theme.fontSmall, UiTheme.MUTED));
        startHint.setAlignment(com.badlogic.gdx.utils.Align.center);
        panel.add(startHint).padTop(5f);
        panel.row();

        // Best score card.
        Table bestCard = new Table();
        bestCard.setBackground(theme.panelCard);
        bestCard.pad(7f, 16f, 8f, 16f);
        Label bestCaption = new Label("BEST SCORE", theme.label(theme.fontLabel, UiTheme.MUTED));
        menuBestValue = new Label("0", theme.label(theme.fontValue, UiTheme.YELLOW));
        bestCard.add(bestCaption).left().expandX();
        bestCard.add(menuBestValue).right();
        panel.add(bestCard).width(560f).padTop(12f);
        panel.row();

        // Controls grid.
        Table controls = new Table();
        Table leftCol = new Table();
        leftCol.add(keyHint("W", "Accelerate")).left().padBottom(6f).row();
        leftCol.add(keyHint("S", "Brake / Reverse")).left().padBottom(6f).row();
        leftCol.add(keyHint("A  D", "Steer left / right")).left().row();
        Table rightCol = new Table();
        rightCol.add(keyHint("SPACE", "Handbrake")).left().padBottom(6f).row();
        rightCol.add(keyHint("R", "Instant restart")).left().padBottom(6f).row();
        rightCol.add(keyHint("ESC", "Pause / menu")).left().row();
        controls.add(leftCol).left().expandX();
        controls.add(rightCol).left().expandX();
        panel.add(controls).width(560f).padTop(12f);
        panel.row();

        // Footer.
        Table footer = new Table();
        menuSoundValue = new Label("M  SOUND: ON", theme.label(theme.fontSmall, UiTheme.MUTED));
        Label fullHint = new Label("F11  FULLSCREEN", theme.label(theme.fontSmall, UiTheme.MUTED));
        Label version = new Label("v" + GameConfig.VERSION, theme.label(theme.fontSmall, UiTheme.MUTED));
        footer.add(menuSoundValue).left();
        footer.add(fullHint).expandX().right().padRight(16f);
        footer.add(version).right();
        panel.add(footer).width(560f).padTop(12f);

        root.add(panel).width(616f).top().left();
        return root;
    }

    private Table keyHint(String key, String description) {
        Table row = new Table();
        Label cap = new Label(key, theme.label(theme.fontSmall, UiTheme.CREAM, theme.keycap));
        cap.setAlignment(com.badlogic.gdx.utils.Align.center);
        row.add(cap).minWidth(48f).pad(2f, 9f, 3f, 9f).padRight(10f);
        row.add(new Label(description, theme.label(theme.fontSmall, UiTheme.CREAM))).left();
        return row;
    }

    // ==================================================================
    // HUD
    // ==================================================================

    private Table buildHud() {
        Table root = new Table();
        root.setFillParent(true);
        root.top();
        root.pad(18f, 22f, 16f, 22f);

        // ---- Top row: score card | district card | speed card ----
        Table topRow = new Table();

        // Score card.
        Table scoreCard = new Table();
        scoreCard.setBackground(theme.panelDark);
        scoreCard.pad(10f, 16f, 12f, 16f);
        Label scoreCaption = new Label("SCORE", theme.label(theme.fontLabel, UiTheme.MUTED));
        hudBestValue = new Label("BEST 0", theme.label(theme.fontLabel, UiTheme.YELLOW));
        scoreCard.add(scoreCaption).left().expandX();
        scoreCard.add(hudBestValue).right();
        scoreCard.row();
        hudScoreValue = new Label("0", theme.label(theme.fontNumber, UiTheme.WHITE));
        hudScoreValue.setAlignment(com.badlogic.gdx.utils.Align.left);
        scoreCard.add(hudScoreValue).colspan(2).left().padTop(-2f);
        scoreCard.row();
        hudDistTimeValue = new Label("0 M   -   00:00", theme.label(theme.fontSmall, UiTheme.SKY));
        scoreCard.add(hudDistTimeValue).colspan(2).left();

        // District / mission card.
        Table missionCard = new Table();
        hudMissionCard = missionCard;
        missionCard.setBackground(theme.panelDark);
        missionCard.pad(8f, 18f, 10f, 18f);
        hudDistrictValue = new Label("DISTRICT 1  -  DOWNTOWN", theme.label(theme.fontButton, UiTheme.WHITE));
        hudDistrictValue.setAlignment(com.badlogic.gdx.utils.Align.center);
        missionCard.add(hudDistrictValue).center();
        missionCard.row();
        districtMeter = new Meter(theme.barBack, theme.barFill);
        districtMeter.color.set(UiTheme.TEAL);
        missionCard.add(districtMeter).width(280f).height(10f).padTop(4f);
        missionCard.row();
        hudNextValue = new Label("NEXT: RIVERSIDE IN 1000 M", theme.label(theme.fontSmall, UiTheme.MUTED));
        hudNextValue.setAlignment(com.badlogic.gdx.utils.Align.center);
        missionCard.add(hudNextValue).center().padTop(4f);

        // Speed card.
        Table speedCard = new Table();
        speedCard.setBackground(theme.panelDark);
        speedCard.pad(8f, 16f, 10f, 16f);
        Table speedRow = new Table();
        hudSpeedValue = new Label("0", theme.label(theme.fontSpeed, UiTheme.WHITE));
        hudSpeedValue.setAlignment(com.badlogic.gdx.utils.Align.right);
        hudSpeedUnit = new Label("KM/H", theme.label(theme.fontLabel, UiTheme.TEAL));
        speedRow.add(hudSpeedValue).right().bottom().padRight(8f).minWidth(120f);
        speedRow.add(hudSpeedUnit).left().bottom().padBottom(12f);
        speedCard.add(speedRow).right();
        speedCard.row();
        speedMeter = new Meter(theme.barBack, theme.barFill);
        speedMeter.color.set(UiTheme.TEAL);
        speedCard.add(speedMeter).width(230f).height(10f).padTop(4f).right();
        speedCard.row();
        hudTopSpeed = new Label("TOP 0 KM/H", theme.label(theme.fontSmall, UiTheme.MUTED));
        hudTopSpeed.setAlignment(com.badlogic.gdx.utils.Align.right);
        speedCard.add(hudTopSpeed).right().padTop(3f);

        topRow.add(scoreCard).width(286f).left();
        topRow.add(missionCard).expandX().center().padLeft(14f).padRight(14f);
        topRow.add(speedCard).width(292f).right();
        root.add(topRow).growX();
        root.row();

        root.add().expandY();
        root.row();

        // ---- Bottom control hint pill ----
        Label hints = new Label(
            "W / S  DRIVE & BRAKE    -    A / D  STEER    -    SPACE  HANDBRAKE    -    R  RESTART    -    ESC  PAUSE",
            theme.label(theme.fontSmall, UiTheme.CREAM, theme.pill));
        hints.setAlignment(com.badlogic.gdx.utils.Align.center);
        hudHintPill = hints;
        root.add(hints).pad(7f, 18f, 8f, 18f).center();

        return root;
    }

    public void updateHud(float speedKmh, int score, int best, float distanceMetres, float timeSeconds,
                          int districtNumber, String districtName, String nextDistrictName,
                          float districtProgress, float speedFraction) {
        int speed = Math.round(Math.abs(speedKmh));
        if (speed != hudLastSpeed) {
            hudLastSpeed = speed;
            hudSpeedValue.setText(Integer.toString(speed));
            float f = Math.max(0f, Math.min(1f, speedFraction));
            speedMeter.setFraction(f);
            if (f < 0.45f) {
                speedMeter.color.set(UiTheme.TEAL);
            } else if (f < 0.78f) {
                speedMeter.color.set(UiTheme.YELLOW);
            } else {
                speedMeter.color.set(UiTheme.ORANGE);
            }
        }
        if (score != hudLastScore) {
            hudLastScore = score;
            hudScoreValue.setText(formatNumber(score));
        }
        if (best != hudLastBest) {
            hudLastBest = best;
            hudBestValue.setText("BEST " + formatNumber(best));
        }
        if (speed > hudRunTopSpeed) {
            hudRunTopSpeed = speed;
        }
        if (hudRunTopSpeed != hudLastTopSpeed) {
            hudLastTopSpeed = hudRunTopSpeed;
            hudTopSpeed.setText("TOP " + formatNumber(hudRunTopSpeed) + " KM/H");
        }
        int seconds = Math.max(0, (int) timeSeconds);
        int metres = Math.max(0, (int) distanceMetres);
        if (seconds != hudLastSeconds || metres != hudLastMetres) {
            hudLastSeconds = seconds;
            hudLastMetres = metres;
            hudDistTimeValue.setText(formatNumber(metres) + " M   -   "
                + String.format(Locale.US, "%02d:%02d", seconds / 60, seconds % 60));
        }
        if (districtNumber != hudLastDistrict) {
            hudLastDistrict = districtNumber;
            hudDistrictValue.setText("DISTRICT " + districtNumber + "  -  " + districtName);
        }
        float remaining = Math.max(0f, GameConfig.DISTRICT_LENGTH - districtProgress * GameConfig.DISTRICT_LENGTH);
        int remainingM = (int) Math.ceil(remaining / 5f) * 5;
        if (remainingM != hudLastRemaining) {
            hudLastRemaining = remainingM;
            hudNextValue.setText("NEXT: " + nextDistrictName + " IN " + formatNumber(remainingM) + " M");
        }
        districtMeter.setFraction(Math.max(0f, Math.min(1f, districtProgress)));
    }

    // ==================================================================
    // Pause overlay
    // ==================================================================

    private Table buildPause() {
        Table root = new Table();
        root.setFillParent(true);
        root.center();

        Table panel = new Table();
        panel.setBackground(theme.panelSolid);
        panel.pad(26f, 36f, 26f, 36f);

        Label title = new Label("PAUSED", theme.label(theme.fontHeading, UiTheme.YELLOW));
        panel.add(title).center();
        panel.row();
        Label sub = new Label("TAKE A BREATHER - THE ROAD WILL WAIT", theme.label(theme.fontSmall, UiTheme.MUTED));
        panel.add(sub).center().padTop(2f);
        panel.row();

        pauseScoreValue = new Label("SCORE 0", theme.label(theme.fontValue, UiTheme.WHITE));
        panel.add(pauseScoreValue).center().padTop(12f).padBottom(14f);
        panel.row();

        TextButton resume = new TextButton("RESUME", theme.withFont(theme.styleYellow));
        resume.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (listener != null) {
                    listener.onResume();
                }
            }
        });
        panel.add(resume).width(420f).height(58f).padBottom(10f);
        panel.row();

        TextButton restart = new TextButton("RESTART RUN", theme.withFont(theme.styleTeal));
        restart.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (listener != null) {
                    listener.onRestart();
                }
            }
        });
        panel.add(restart).width(420f).height(58f).padBottom(10f);
        panel.row();

        TextButton menu = new TextButton("MAIN MENU", theme.withFont(theme.styleGhost));
        menu.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (listener != null) {
                    listener.onMenu();
                }
            }
        });
        panel.add(menu).width(420f).height(54f);
        panel.row();

        Table controls = new Table();
        Table leftCol = new Table();
        leftCol.add(keyHint("W", "Accelerate")).left().padBottom(6f).row();
        leftCol.add(keyHint("S", "Brake / Reverse")).left().padBottom(6f).row();
        leftCol.add(keyHint("A  D", "Steer")).left().row();
        Table rightCol = new Table();
        rightCol.add(keyHint("SPACE", "Handbrake")).left().padBottom(6f).row();
        rightCol.add(keyHint("R", "Restart run")).left().padBottom(6f).row();
        rightCol.add(keyHint("ESC", "Resume")).left().row();
        controls.add(leftCol).left().expandX();
        controls.add(rightCol).left().expandX();
        panel.add(controls).padTop(18f);
        panel.row();

        pauseSoundValue = new Label("M  SOUND: ON", theme.label(theme.fontSmall, UiTheme.MUTED));
        panel.add(pauseSoundValue).center().padTop(14f);

        root.add(panel).width(540f);
        return root;
    }

    public void setPausedScore(int score) {
        pauseScoreValue.setText("SCORE " + formatNumber(score));
    }

    // ==================================================================
    // Game over overlay
    // ==================================================================

    private Table buildGameOver() {
        Table root = new Table();
        root.setFillParent(true);
        root.center();

        Table panel = new Table();
        panel.setBackground(theme.panelSolid);
        panel.pad(22f, 36f, 22f, 36f);

        // Header row.
        Table header = new Table();
        Label title = new Label("CRASHED!", theme.label(theme.fontHeading, UiTheme.RED));
        gameOverNewBestBadge = new Label("NEW BEST!", theme.label(theme.fontButton, UiTheme.INK, theme.badgeYellow));
        gameOverNewBestBadge.setAlignment(com.badlogic.gdx.utils.Align.center);
        header.add(title).left().expandX();
        header.add(gameOverNewBestBadge).right().pad(4f, 18f, 4f, 18f);
        panel.add(header).growX();
        panel.row();

        gameOverSubtitle = new Label("YOU HIT A TRAFFIC CAR", theme.label(theme.fontSmall, UiTheme.MUTED));
        panel.add(gameOverSubtitle).left().padTop(-4f);
        panel.row();

        // Final score block.
        Label finalCaption = new Label("FINAL SCORE", theme.label(theme.fontLabel, UiTheme.MUTED));
        panel.add(finalCaption).center().padTop(10f);
        panel.row();
        gameOverScoreValue = new Label("0", theme.label(theme.fontTitle, UiTheme.YELLOW));
        gameOverScoreValue.setAlignment(com.badlogic.gdx.utils.Align.center);
        panel.add(gameOverScoreValue).center().padTop(-6f);
        panel.row();
        gameOverBestValue = new Label("BEST 0", theme.label(theme.fontValue, UiTheme.WHITE));
        gameOverBestValue.setAlignment(com.badlogic.gdx.utils.Align.center);
        panel.add(gameOverBestValue).center().padTop(-4f);
        panel.row();

        // Score breakdown cards.
        Table breakdown = new Table();
        gameOverDistBreak = addStatCard(breakdown, "DISTANCE", 12f);
        gameOverSpeedBreak = addStatCard(breakdown, "SPEED", 12f);
        gameOverStyleBreak = addStatCard(breakdown, "STYLE BONUS", 0f);
        panel.add(breakdown).padTop(12f);
        panel.row();

        // Run stats.
        Table stats = new Table();
        stats.defaults().padLeft(10f).padRight(10f);
        gameOverDistance = addStat(stats, "DISTANCE", "0 M");
        stats.row();
        gameOverTopSpeed = addStat(stats, "TOP SPEED", "0 KM/H");
        stats.row();
        gameOverTime = addStat(stats, "TIME", "00:00");
        stats.row();
        gameOverCloseCalls = addStat(stats, "CLOSE CALLS", "0");
        panel.add(stats).padTop(14f);
        panel.row();

        // Buttons.
        Table buttons = new Table();
        TextButton restart = new TextButton("RESTART RUN", theme.withFont(theme.styleYellow));
        restart.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (listener != null) {
                    listener.onRestart();
                }
            }
        });
        TextButton menu = new TextButton("MAIN MENU", theme.withFont(theme.styleGhost));
        menu.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (listener != null) {
                    listener.onMenu();
                }
            }
        });
        buttons.add(restart).width(330f).height(60f).padRight(14f);
        buttons.add(menu).width(250f).height(60f);
        panel.add(buttons).padTop(16f);
        panel.row();

        Label hint = new Label("ENTER / SPACE / R  RESTART     -     ESC  MAIN MENU",
            theme.label(theme.fontSmall, UiTheme.MUTED));
        panel.add(hint).center().padTop(10f);

        root.add(panel).width(760f);
        return root;
    }

    /** Add a breakdown card to {@code parent} and return its value label. */
    private Label addStatCard(Table parent, String caption, float padRight) {
        Table card = new Table();
        card.setBackground(theme.panelCard);
        card.pad(8f, 12f, 10f, 12f);
        Label cap = new Label(caption, theme.label(theme.fontLabel, UiTheme.SKY));
        cap.setAlignment(com.badlogic.gdx.utils.Align.center);
        Label value = new Label("0", theme.label(theme.fontValue, UiTheme.WHITE));
        value.setAlignment(com.badlogic.gdx.utils.Align.center);
        card.add(cap).center();
        card.row();
        card.add(value).center();
        parent.add(card).width(212f).padRight(padRight);
        return value;
    }

    /** Add a caption/value row pair to the stats table and return the value label. */
    private Label addStat(Table stats, String caption, String initial) {
        Label cap = new Label(caption, theme.label(theme.fontLabel, UiTheme.MUTED));
        cap.setAlignment(com.badlogic.gdx.utils.Align.left);
        Label value = new Label(initial, theme.label(theme.fontValue, UiTheme.WHITE));
        value.setAlignment(com.badlogic.gdx.utils.Align.right);
        stats.add(cap).left().expandX();
        stats.add(value).right();
        return value;
    }

    public void showGameOver(boolean newHighScore, int score, int best, int distanceScore, int speedScore,
                             int styleBonus, float distanceMetres, float topSpeedKmh, float timeSeconds,
                             int closeCalls, String subtitle) {
        gameOverNewBestBadge.setVisible(newHighScore);
        gameOverScoreValue.setText(formatNumber(score));
        gameOverBestValue.setText("BEST " + formatNumber(best));
        gameOverDistBreak.setText(formatNumber(distanceScore));
        gameOverSpeedBreak.setText(formatNumber(speedScore));
        gameOverStyleBreak.setText(formatNumber(styleBonus));
        gameOverDistance.setText(formatNumber((int) distanceMetres) + " M");
        gameOverTopSpeed.setText(Math.round(topSpeedKmh) + " KM/H");
        gameOverTime.setText(formatTime(timeSeconds));
        gameOverCloseCalls.setText(Integer.toString(closeCalls));
        gameOverSubtitle.setText(subtitle);
        showScreen(Screen.GAME_OVER);
    }

    // ==================================================================
    // Toasts
    // ==================================================================

    public void showToast(String text, ToastKind kind) {
        Table toast = new Table();
        Drawable bg;
        Color fg;
        switch (kind) {
            case SCORE:
                bg = theme.toastYellow;
                fg = UiTheme.INK;
                break;
            case ONCOMING:
                bg = theme.toastTeal;
                fg = UiTheme.INK;
                break;
            case DISTRICT:
                bg = theme.toastOrange;
                fg = UiTheme.INK;
                break;
            case INFO:
            default:
                bg = theme.toastInfo;
                fg = UiTheme.WHITE;
                break;
        }
        toast.setBackground(bg);
        Label label = new Label(text, theme.label(theme.fontButton, fg));
        label.setAlignment(com.badlogic.gdx.utils.Align.center);
        toast.add(label).center();
        toast.pad(7f, 24f, 8f, 24f);
        toast.pack();

        Toast t = new Toast();
        t.actor = toast;
        t.maxLife = kind == ToastKind.INFO ? 2.1f : 1.65f;
        t.life = t.maxLife;
        t.y = 512f;
        toast.setPosition((VW - toast.getPrefWidth()) * 0.5f, t.y);
        toast.setColor(1f, 1f, 1f, 0f);
        toasts.add(0, t);
        toastLayer.addActor(toast);
        while (toasts.size() > 4) {
            Toast old = toasts.remove(toasts.size() - 1);
            toastLayer.removeActor(old.actor);
        }
    }

    public void clearToasts() {
        for (Toast t : toasts) {
            t.dead = true;
            toastLayer.removeActor(t.actor);
        }
        toasts.clear();
    }

    private void updateToasts(float dt) {
        if (toasts.isEmpty()) {
            return;
        }
        dt = Math.min(Math.max(dt, 0f), 0.05f);
        float k = 1f - (float) Math.exp(-11f * dt);
        for (int i = 0; i < toasts.size(); i++) {
            Toast t = toasts.get(i);
            t.life -= dt;
            float targetY = 516f - i * 50f;
            t.y += (targetY - t.y) * k;
            t.actor.setY(t.y);
            float fadeIn = Math.min(1f, (t.maxLife - t.life) / 0.14f);
            float fadeOut = Math.min(1f, t.life / 0.30f);
            float alpha = Math.max(0f, Math.min(fadeIn, fadeOut));
            t.actor.setColor(1f, 1f, 1f, alpha);
            if (t.life <= 0f) {
                t.dead = true;
            }
        }
        for (int i = toasts.size() - 1; i >= 0; i--) {
            Toast t = toasts.get(i);
            if (t.dead) {
                toastLayer.removeActor(t.actor);
                toasts.remove(i);
            }
        }
    }

    // ==================================================================
    // Helpers
    // ==================================================================

    public static String formatNumber(int value) {
        return String.format(Locale.US, "%,d", value);
    }

    public static String formatTime(float seconds) {
        int total = Math.max(0, (int) seconds);
        return String.format(Locale.US, "%02d:%02d", total / 60, total % 60);
    }

    /** Thin rounded progress bar drawn with the theme's nine-patch drawables. */
    private static final class Meter extends Actor {
        private final Drawable back;
        private final Drawable fill;
        final Color color = new Color(Color.WHITE);
        private float fraction;

        Meter(Drawable back, Drawable fill) {
            this.back = back;
            this.fill = fill;
        }

        void setFraction(float f) {
            fraction = Math.max(0f, Math.min(1f, f));
        }

        @Override
        public void draw(Batch batch, float parentAlpha) {
            Color c = getColor();
            float a = c.a * parentAlpha;
            batch.setColor(1f, 1f, 1f, a);
            back.draw(batch, getX(), getY(), getWidth(), getHeight());
            if (fraction > 0.002f) {
                float inset = 2f;
                float innerW = Math.max(0f, getWidth() - inset * 2f);
                float innerH = Math.max(1f, getHeight() - inset * 2f);
                float w = Math.max(innerH, innerW * fraction);
                w = Math.min(w, innerW);
                batch.setColor(color.r, color.g, color.b, a);
                fill.draw(batch, getX() + inset, getY() + inset, w, innerH);
            }
            batch.setColor(Color.WHITE);
        }
    }

    @Override
    public void dispose() {
        stage.dispose();
        overlayBatch.dispose();
        whitePixel.dispose();
    }
}
