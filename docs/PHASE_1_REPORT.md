# ASHEN DAWN — Phase 1 Project Foundation

## Completed work

- Confirmed the Maven Wrapper is present and uses Maven 3.9.9.
- Kept Java 25 compilation and the existing JavaFX 25.0.5 dependency configuration.
- Added a modular Phase 1 startup path with a fixed 1280×720 JavaFX Canvas.
- Added the dark background, ground placeholder, a stationary preview from the existing female idle strip, elapsed-time game loop, keyboard state tracking, and cached classpath image loading.
- Added a small configuration test.
- Preserved both existing player asset directories and all existing character and gameplay source files.

## Files created or modified

- `pom.xml` — adds JUnit 5 and Surefire, and configures `com.ashendawn.Main` for `javafx:run`.
- `src/main/java/com/ashendawn/Main.java` — JavaFX application entry point.
- `src/main/java/com/ashendawn/Game.java` — creates the window and Canvas, and separates update and render methods.
- `src/main/java/com/ashendawn/GameConfig.java` — title and logical window dimensions.
- `src/main/java/com/ashendawn/GameLoop.java` — `AnimationTimer` loop with a capped elapsed-time step.
- `src/main/java/com/ashendawn/InputManager.java` — tracks pressed and released keys.
- `src/main/java/com/ashendawn/AssetManager.java` — caches images and returns an empty result for missing or unreadable resources.
- The game uses the existing `DeadZone_Female_Production_Assets/Idle/player_idle_strip.png` as a one-frame stationary preview; no asset was changed.
- `src/main/java/com/ashendawn/Launcher.java` — directs IDE launches to the Phase 1 entry point.
- `src/test/java/com/ashendawn/GameConfigTest.java` — checks the configured window dimensions.

Existing `AshenDawnApp`, player, and animation classes remain in the project. The Maven JavaFX entry point and IDE `Launcher` use the new foundation. The two preserved character resource sets are `DeadZone_Player_Production_Assets` and `DeadZone_Female_Production_Assets`.

## Architecture overview

- `Main` starts JavaFX and hands the stage to `Game`.
- `Game` initializes the fixed-size canvas and input, loads a cached idle strip for a stationary preview, then owns separate `update` and `render` methods.
- `GameLoop` calls `update` and then `render` each frame, using seconds since the previous frame and limiting large time steps.
- `InputManager` records key presses and releases and exposes held-key state for future player code.
- `AssetManager` caches classpath images so repeated requests do not reload them.
- `GameConfig` keeps the initial window settings in one place.

## Actual test results

- `.\mvnw.cmd -version` — passed; Maven 3.9.9 ran with Java 25.0.4.1 (Temurin).
- `.\mvnw.cmd clean test` — passed; 1 test, 0 failures, 0 errors.
- `.\mvnw.cmd javafx:run` — Maven build succeeded. The desktop inventory showed a window titled `ASHEN DAWN`. UI automation failed when attaching to the window, so the canvas appearance and a real key press/release were not independently verified. Input handling is implemented in code, but it should be checked manually on the user's desktop.

## Known issues and unresolved checks

- Visual rendering and keyboard response could not be confirmed through the available UI automation because it reported that the foreground window had no process ID.
- The window uses a fixed 1280×720 logical and actual canvas size; it is not resizable.
- The build emits Java 25 restricted native access and JavaFX native loading warnings. They did not prevent the test build or JavaFX Maven goal from completing successfully.

## Run commands

From the project folder in PowerShell:

```powershell
.\mvnw.cmd -version
.\mvnw.cmd clean test
.\mvnw.cmd javafx:run
```

## How to use the foundation

- **Game loop:** `GameLoop` receives JavaFX frame timestamps, computes elapsed seconds, calls `Game.update(deltaSeconds)`, and then calls `Game.render()`.
- **Rendering:** `Game.render()` paints the background and ground and draws one frame from the existing idle strip at the center of the ground. The stage has a fixed size, so the canvas does not need scaling.
- **Keyboard input:** `InputManager` attaches press and release handlers to the scene. `isDown(KeyCode)` can be queried by later systems; the current screen shows the latest event as a visible input check.
- **Assets:** call `AssetManager.getImage("/path/from/resources.png")` during setup. It returns `Optional<Image>` and caches both found and missing resources.

## Recommended Phase 2 task

Plan a player implementation that uses `InputManager` and the existing character assets, then move and animate a character inside the current world bounds. Begin only after the Phase 1 foundation has been manually checked on the target desktop.
