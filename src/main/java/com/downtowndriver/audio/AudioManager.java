package com.downtowndriver.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.utils.Disposable;

/**
 * Sound effects, engine loop and adaptive music. Every audio call is guarded so
 * the game still runs silently on machines without an audio device.
 */
public final class AudioManager implements Disposable {
    private static final float MENU_VOLUME = 0.46f;
    private static final float DRIVE_VOLUME = 0.36f;
    private static final float DUCK_VOLUME = 0.12f;

    private Sound click;
    private Sound chime;
    private Sound crash;
    private Sound engine;
    private Sound scrape;
    private Music menuMusic;
    private Music driveMusic;
    private Music activeMusic;

    private boolean available;
    private boolean muted;
    private long engineId = -1L;
    private long scrapeId = -1L;
    private boolean musicStarted;

    public AudioManager() {
        try {
            click = loadSound("audio/click.wav");
            chime = loadSound("audio/chime.wav");
            crash = loadSound("audio/crash.wav");
            engine = loadSound("audio/engine_loop.wav");
            scrape = loadSound("audio/scrape_loop.wav");
            menuMusic = loadMusic("audio/music_menu");
            driveMusic = loadMusic("audio/music_drive");
            available = click != null || engine != null || menuMusic != null;
        } catch (Throwable t) {
            available = false;
            Gdx.app.log("Audio", "Audio disabled: " + t.getMessage());
        }
        if (!available) {
            Gdx.app.log("Audio", "Running without audio output");
        }
    }

    private static Sound loadSound(String path) {
        try {
            return Gdx.audio.newSound(Gdx.files.internal(path));
        } catch (Throwable t) {
            Gdx.app.log("Audio", "Could not load sound " + path + ": " + t.getMessage());
            return null;
        }
    }

    private static Music loadMusic(String basePath) {
        for (String ext : new String[]{".ogg", ".wav"}) {
            try {
                Music music = Gdx.audio.newMusic(Gdx.files.internal(basePath + ext));
                music.setLooping(true);
                return music;
            } catch (Throwable ignored) {
                // try the next format / fall through to silence
            }
        }
        return null;
    }

    public boolean isAvailable() {
        return available;
    }

    public boolean isMuted() {
        return muted;
    }

    public void toggleMute() {
        muted = !muted;
        if (muted) {
            stopEngineLoops();
        }
        if (activeMusic != null) {
            try {
                activeMusic.setVolume(muted ? 0f : lastMusicBaseVolume);
            } catch (Throwable ignored) {
            }
        }
    }

    private float lastMusicBaseVolume = MENU_VOLUME;

    /** Select and cross-fade the music track for the current screen. */
    public void updateMusic(boolean menu, boolean paused) {
        if (!available) {
            return;
        }
        Music target = menu ? menuMusic : driveMusic;
        float baseVolume = menu ? MENU_VOLUME : DRIVE_VOLUME;
        lastMusicBaseVolume = baseVolume;
        try {
            if (activeMusic != target) {
                if (activeMusic != null) {
                    activeMusic.stop();
                }
                activeMusic = target;
                if (activeMusic != null) {
                    activeMusic.setVolume(muted ? 0f : (paused ? DUCK_VOLUME : baseVolume));
                    activeMusic.play();
                    musicStarted = true;
                }
            } else if (activeMusic != null) {
                if (!musicStarted) {
                    activeMusic.play();
                    musicStarted = true;
                }
                activeMusic.setVolume(muted ? 0f : (paused ? DUCK_VOLUME : baseVolume));
            }
        } catch (Throwable t) {
            available = false;
        }
    }

    public void playClick() {
        if (!available || muted || click == null) {
            return;
        }
        try {
            click.play(0.55f);
        } catch (Throwable ignored) {
        }
    }

    public void playChime(boolean oncoming) {
        if (!available || muted || chime == null) {
            return;
        }
        try {
            long id = chime.play(oncoming ? 0.65f : 0.5f);
            chime.setPitch(id, oncoming ? 1.22f : 1.0f);
        } catch (Throwable ignored) {
        }
    }

    public void playCrash() {
        if (!available || muted || crash == null) {
            return;
        }
        try {
            crash.play(0.85f);
        } catch (Throwable ignored) {
        }
    }

    /** Update continuous engine / tyre loops and duck the music while paused. */
    public void updateEngine(float speedNorm, boolean driving, boolean paused, boolean scraping) {
        if (!available) {
            return;
        }
        try {
            boolean engineOn = driving && !paused && !muted && engine != null;
            if (engineOn) {
                if (engineId == -1L) {
                    engineId = engine.loop(0.15f);
                }
                engine.setPitch(engineId, 0.62f + 0.98f * speedNorm);
                engine.setVolume(engineId, 0.12f + 0.26f * speedNorm);
            } else {
                stopEngineLoop();
            }

            boolean scrapeOn = driving && !paused && !muted && scraping && scrape != null;
            if (scrapeOn) {
                if (scrapeId == -1L) {
                    scrapeId = scrape.loop(0.24f);
                }
                scrape.setPitch(scrapeId, 0.9f + speedNorm * 0.35f);
                scrape.setVolume(scrapeId, 0.24f);
            } else {
                stopScrapeLoop();
            }
        } catch (Throwable t) {
            stopEngineLoops();
        }
    }

    private void stopEngineLoop() {
        if (engineId != -1L && engine != null) {
            try {
                engine.stop(engineId);
            } catch (Throwable ignored) {
            }
        }
        engineId = -1L;
    }

    private void stopScrapeLoop() {
        if (scrapeId != -1L && scrape != null) {
            try {
                scrape.stop(scrapeId);
            } catch (Throwable ignored) {
            }
        }
        scrapeId = -1L;
    }

    private void stopEngineLoops() {
        stopEngineLoop();
        stopScrapeLoop();
    }

    @Override
    public void dispose() {
        stopEngineLoops();
        disposeQuietly(click);
        disposeQuietly(chime);
        disposeQuietly(crash);
        disposeQuietly(engine);
        disposeQuietly(scrape);
        disposeQuietly(menuMusic);
        disposeQuietly(driveMusic);
        click = null;
        chime = null;
        crash = null;
        engine = null;
        scrape = null;
        menuMusic = null;
        driveMusic = null;
        activeMusic = null;
    }

    private static void disposeQuietly(Disposable d) {
        if (d != null) {
            try {
                d.dispose();
            } catch (Throwable ignored) {
            }
        }
    }
}
