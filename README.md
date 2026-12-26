# Downtown Driver — Rush Hour Run

A bright, low-poly 3D arcade traffic racer for the desktop, written in Java with
[LibGDX](https://libgdx.com/) and built with Gradle.

Weave a wedge-shaped hero car through four lanes of live traffic on a sunlit
downtown boulevard. Dodge oncoming cars, squeeze past slower traffic for close-pass
bonuses, chase your own top speed across rotating districts, and get straight back
on the road with an instant restart.

![Downtown Driver main menu](docs/screenshots/menu.png)

## Screenshots

| Rush hour traffic | Close pass at speed |
| --- | --- |
| ![Gameplay with HUD](docs/screenshots/gameplay.png) | ![Squeezing past a white car](docs/screenshots/close-pass.png) |

| Pause overlay | Crash summary |
| --- | --- |
| ![Pause screen](docs/screenshots/pause.png) | ![Game over screen](docs/screenshots/gameover.png) |

All screenshots are captured from the running game at 1280x720.

## Features

- **Procedural low-poly 3D city** — streaming city blocks with colourful towers,
  shop fronts, awnings, billboards, streetlights, benches, planters, deciduous and
  pine trees, all generated in code (no external 3D models).
- **Four-lane boulevard** — two oncoming lanes and two forward lanes, dashed lane
  markings, a double-yellow centre line, painted arrows, kerbs and sidewalks.
- **Distinct cars** — a striped red hero car and nine differently coloured traffic
  styles (sedans, compacts, taxi, van, SUV), each with wheels, windows, headlights
  and taillights.
- **Arcade handling** — quick acceleration to ~194 km/h, speed-sensitive steering,
  coasting, braking and reverse, a tight handbrake, and kerb scrapes that throw
  sparks and shed speed.
- **Living traffic** — traffic streams in both directions, speeds up slightly in
  later districts, and collisions end the run in a puff of smoke and close calls.
- **Chase camera** — smooth third-person follow camera with subtle speed-based
  FOV and follow-distance feedback, plus menu fly-by framing, crash shake and a
  pulled-back wreck view.
- **Scoring and districts** — points for distance, speed and style, with eight
  districts every 1,000 m (Downtown, Riverside, Midtown, Uptown, Harbor, Skyline,
  Sunset Strip and Old Quarter).
- **Persistent high score** — your best run is saved between sessions and shown on
  the menu, HUD and crash screen.
- **Full game flow** — main menu, live HUD, pause overlay, crash sequence with
  stats, instant restart and return to menu.
- **HUD and toasts** — speed, run top speed, score, best score, distance, timer,
  district progress and pop-up notifications for close overtakes, oncoming dodges
  and new districts.
- **Procedural audio** — synthesized engine loop, tyre scrape, crash, chimes,
  click and two music loops. The game still runs normally when no audio device is
  available.
- **Self-contained JAR** — a single executable fat JAR with dependencies, desktop
  natives, fonts, audio and assets bundled.

## Controls

| Action | Keys |
| --- | --- |
| Accelerate | `W` or `Up` |
| Brake / Reverse | `S` or `Down` |
| Steer left / right | `A` / `D` or `Left` / `Right` |
| Handbrake | `Space` |
| Instant restart (driving or paused) | `R` |
| Pause / Resume | `Esc` or `P` |
| Start run / Restart from crash screen | `Enter` or `Space` (`R` also restarts after a crash) |
| Back to main menu from crash screen | `Esc` |
| Mute / unmute sound | `M` |
| Toggle fullscreen | `F11` |

On the main menu, `Enter`, `Space` and `Esc` all start a run immediately.

## Running

Requires **Java 17 or newer** on the PATH.

```bash
java -jar dist/downtown-driver.jar
```

The pre-built JAR is tracked in `dist/downtown-driver.jar`. On Linux, a desktop
session with OpenGL 2.0+ and an X11/XWayland display is required.

To rebuild and run from source (the Gradle wrapper downloads Gradle and the
LibGDX dependencies on first use):

```bash
./gradlew run
```

On Windows use `gradlew.bat run`.

## Building from source

```bash
./gradlew clean build
```

`build` compiles the sources, runs the unit tests, assembles the fat JAR and
copies it to `dist/downtown-driver.jar`. If `JAVA_HOME` is not already configured,
point it at a JDK 17+ installation before running Gradle:

```bash
export JAVA_HOME=/path/to/jdk-17
export PATH="$JAVA_HOME/bin:$PATH"
```

To run only the tests:

```bash
./gradlew test
```

The 17 unit tests cover collision geometry (oriented car boxes, lateral gaps,
opposite-direction traffic), run scoring and high-score handling, and player
physics (acceleration, braking/reverse, coasting, speed-sensitive steering,
handbrake and kerb impacts).

## How to play

- **Distance**: 1 point for every metre driven forward.
- **Speed**: up to 20 bonus points per second, proportional to current speed.
- **Close overtake**: +100 for passing same-direction traffic within a tight
  lateral gap while moving fast (`CLOSE OVERTAKE` toast).
- **Oncoming dodge**: +250 for a close pass of an oncoming car
  (`ONCOMING DODGE` toast).
- **New district**: +500 for every 1,000 m completed, with a named district
  toast and slightly faster traffic.

Hitting a traffic car ends the run. The crash overlay shows the final score,
breakdown (distance, speed and style bonus), distance travelled, top speed, time,
close calls and the best score.

## Project structure

```
assets/                     Fonts and generated audio bundled into the JAR
  audio/                    WAV/OGG sound effects and music loops
  fonts/                    Rajdhani and Russo One TTFs with their OFL licences
dist/downtown-driver.jar    Standalone executable fat JAR
docs/screenshots/           Gameplay screenshots used in this README
src/main/java/com/downtowndriver/
  DesktopLauncher.java      LWJGL3 desktop entry point
  DowntownDriverGame.java   Game loop, state machine, input and orchestration
  GameConfig.java           Central tuning values (lanes, physics, scoring, ...)
  gameplay/                 Physics, collision, session scoring and game states
  gfx/                      Procedural meshes, materials, sky, camera and particles
  world/                    Player car, streaming city chunks and traffic manager
  ui/                       Scene2D menu, HUD, pause and crash screens
  audio/                    Audio playback and music/engine mixing
src/test/java/              JUnit 5 tests for gameplay logic
tools/generate_audio.py     Procedural audio generator (Python 3 standard library)
gradle/, gradlew, gradlew.bat
build.gradle, settings.gradle, gradle.properties
```

### Rendering and assets

Everything on screen is built procedurally at start-up: cars, buildings, trees,
streetlights, road markings and blob shadows are generated as LibGDX `Model`s
and drawn in three passes (solids, soft shadows, particles) after a 2D sky
gradient. Fonts are rendered at runtime with `gdx-freetype`.

The audio files in `assets/audio/` are committed, so regenerating them is
optional. To recreate them (requires Python 3 and `ffmpeg` for the OGG music
loops; WAV fallbacks are produced if `ffmpeg` is missing):

```bash
python3 tools/generate_audio.py
```

## Continuous integration and releases

`.github/workflows/release.yml` builds the project with JDK 17 on every push and
tag, runs the tests and uploads `dist/downtown-driver.jar` as a workflow
artifact. Pushing a tag that starts with `v` (for example `v1.0.0`) additionally
publishes a GitHub Release with the fat JAR attached.

## Licensing

- Game code and assets created for this project: MIT License (see `LICENSE`).
- **Rajdhani** and **Russo One** fonts: SIL Open Font License 1.1, see
  `assets/fonts/Rajdhani-OFL.txt` and `assets/fonts/RussoOne-OFL.txt`.
- **LibGDX** and its desktop backend/natives, bundled inside the JAR: Apache
  License 2.0.
- The game is an original arcade racer inspired by the traffic-dodging genre; it
  is not affiliated with or endorsed by any other game or brand.

![Warning: Downtown Driver was produced with DeepSeek AI. Review the source, run the tests, and verify gameplay before relying on the build. Credit goes to Harshit and Sumith.](docs/deepseek-warning.png)
