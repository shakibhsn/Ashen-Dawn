# ASHEN DAWN – Phase 2 Report: Player Character System

## 1. Files Created and Modified

### Created
- `src/main/java/com/ashendawn/assets/AssetManager.java` — Classpath resource loader and `Image` cache so sprite strips are only loaded once.
- `src/main/java/com/ashendawn/player/PlayerCharacter.java` — Enum representing the two selectable characters (`FEMALE`, `MALE`).
- `src/main/java/com/ashendawn/player/PlayerConfiguration.java` — Holds character-specific atlas base paths, display names, sprite scale, and movement/physics constants.
- `src/main/java/com/ashendawn/player/PlayerMovement.java` — Delta-time horizontal acceleration/deceleration, jumping, gravity, ground collision, facing direction, and world boundary clamping.
- `src/main/java/com/ashendawn/player/PlayerAnimationController.java` — Loads animations from JSON atlases, manages state transitions (`IDLE`, `RUN`, `JUMP`, `SHOOT`, `CROUCH`, `HURT`, `DEATH`), syncs run playback speed to velocity, and supports character switching.

### Modified
- `src/main/java/com/ashendawn/animation/SpriteAtlasLoader.java` — Updated to load JSON text and cache sprite-strip `Image` instances via `AssetManager`.
- `src/main/java/com/ashendawn/input/InputHandler.java` — Added edge-triggered character selection inputs (`1` / `Numpad 1` for Female, `2` / `Numpad 2` for Male, `C` to toggle).
- `src/main/java/com/ashendawn/player/Player.java` — Refactored to coordinate `PlayerConfiguration`, `PlayerMovement`, and `PlayerAnimationController`, plus `selectCharacter` / `toggleCharacter`.
- `src/main/java/com/ashendawn/AshenDawnApp.java` — Preserved 1280×720 `Canvas` and `AnimationTimer` loop; initialized `Player` with `PlayerCharacter.FEMALE` and updated the HUD hint to display active character and state.

---

## 2. Characters and Available Animations

All sprites are 32-bit RGBA (`Format32bppArgb`) horizontal strips facing right by default, with feet anchored at `y = 142`.

### Female Survivor (`DeadZone_Female_Production_Assets`)
| Animation | Frames | Frame Size | Looping | Timing (ms) |
|---|---|---|---|---|
| `IDLE` | 6 | 96×144 | Yes | 180 |
| `RUN` | 8 | 144×144 | Yes | 80 |
| `JUMP` | 6 | 144×144 | No | 90, 100, 120, 120, 100, 90 |
| `SHOOT` | 6 | 144×144 | No | 60 |
| `CROUCH` | 6 | 144×144 | No | 90 |
| `HURT` | 4 | 144×144 | No | 90 |
| `DEATH` | 6 | 192×144 | No | 110, 110, 120, 150, 220, 600 |

### Male Survivor (`DeadZone_Player_Production_Assets`)
| Animation | Frames | Frame Size | Looping | Timing (ms) |
|---|---|---|---|---|
| `IDLE` | 4 | 96×144 | Yes | 260, 200, 260, 200 |
| `RUN` | 6 | 96×144 | Yes | 80 |
| `JUMP` | 3 | 96×144 | No | 120, 160, 120 |
| `SHOOT` | 2 | 96×144 | No | 70, 90 |
| `HURT` | 2 | 96×144 | No | 90, 140 |
| `DEATH` | 6 | 96×144 | No | 110, 110, 120, 150, 220, 600 |

*(Note: `DeadZone_Player_Production_Assets` also contains `Walk`, `Melee`, `Reload`, and modular weapon-arm overlays, which are preserved untouched for later combat phases.)*

---

## 3. Implemented Movement and Physics
- **Delta-time movement:** `PlayerMovement.update(...)` uses `deltaSeconds` (clamped to `0.05s` in `AshenDawnApp`).
- **Horizontal movement:** Smooth ground acceleration (`2100.0 px/s²`), ground deceleration (`2500.0 px/s²`), air acceleration (`1400.0 px/s²`), and max speed (`290.0 px/s`).
- **Jumping & Gravity:** `JUMP_VELOCITY = -520.0 px/s`, `GRAVITY = 1350.0 px/s²`, with ground collision at `GROUND_Y = 580.0`.
- **World boundaries:** Clamped horizontally between `48.0` and `1232.0` (`WINDOW_WIDTH - 48.0`).
- **State transitions:** Automatically transitions between `IDLE`, `RUN` (speed-synced `0.55x`–`1.15x`), and `JUMP`, resetting animation frame timers on state change.
- **Facing direction:** Flips sprite horizontally around the feet anchor when moving left (`A` / `Left`) vs right (`D` / `Right`).

---

## 4. Tests Performed and Results
- **`.\mvnw.cmd compile`**: **Passed** (`BUILD SUCCESS`, 158 resources copied, 18 source files compiled with `javac` release 25).
- **`.\mvnw.cmd javafx:run`**: **Passed** (`BUILD SUCCESS`, JavaFX 25.0.5 window opened and ran without exceptions).
- **Programmatic verification (`VerifyPhase2.java` with `-ea`)**: **Passed** (`ALL_PHASE_2_CHECKS_PASSED`):
  - Verified both Female (`IDLE`, `RUN`, `JUMP`, `SHOOT`, `CROUCH`, `HURT`, `DEATH`) and Male (`IDLE`, `RUN`, `JUMP`, `SHOOT`, `HURT`, `DEATH`) assets load from classpath JSON atlases without errors.
  - Verified right/left movement, facing direction flip, jump arc + gravity + ground collision, left boundary clamping, and `IDLE` ↔ `RUN` ↔ `JUMP` state transitions.

---

## 5. Known Issues
- **Female Run Sprite Art:** All 8 frames in `DeadZone_Female_Production_Assets/Run/player_run_strip.png` have a nearly identical leg pose in the source PNGs, which makes the Female run look like a single-leg slide compared to the Male 6-frame run cycle (`DeadZone_Player_Production_Assets/Run/player_run_strip.png`). Left unmodified per the rule not to alter original assets.

---

## 6. Remaining Work (Future Phases)
- Camera scrolling and multi-platform world layout (Phase 3+).
- Zombie entities and AI.
- Weapons, shooting, melee, crouch, hurt, and death gameplay triggers.

---

## 7. Exact Commands to Run the Game
From `E:\job field\Ashen Dawn`:
```powershell
.\mvnw.cmd compile
.\mvnw.cmd javafx:run
```

### Controls
- `A` / `Left Arrow` — Move Left
- `D` / `Right Arrow` — Move Right
- `Space` — Jump
- `1` — Select Female Survivor
- `2` — Select Male Survivor
- `C` — Toggle Character
