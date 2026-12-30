# Roadmap Phase 1 - Foundation and character selection

Branch `phase-1`. Nothing pushed. (The older docs/PHASE_1_REPORT.md is from an earlier numbering and is unchanged.)

## Done
- Character selection screen: both survivors side by side, nothing preselected, Start disabled until one is chosen.
- One `Player` is created from the choice. No key or click changes it during play.
- Switching with 1, 2, numpad 1/2 and C removed.
- Keys are released when the window loses focus.
- A jump needs a fresh press of Space.
- Both survivors take movement and jump values from one shared place.
- Three unused duplicate classes removed.

## Automated tests
`mvnw clean test`: 21 tests, 0 failures, 0 errors, 0 skipped (was 2).
Covers: input (key repeat, expiry, focus release), selection, keyboard and mouse flow into gameplay,
no switching during play, run and stop, single jump while Space is held, identical gameplay values.

## Checks on the built game
- `mvnw javafx:run` opens on the selection screen and closes normally.
- A harness loaded the built classes and sent JavaFX events in-process, once per character:

| Check | Male | Female |
|---|---|---|
| Enter / Start with no choice | stays on selection | stays on selection |
| Sprites on screen in gameplay | 1 | 1 |
| After 1, 2, numpad, C and card clicks | unchanged (screenshot review) | unchanged (screenshot review) |
| Holding D about 0.6s | moved 203px | moved 202px |
| Space held 2.4s | 1 take-off | 1 take-off |
| Another window takes focus while D is held | character stops | character stops |

Screenshots 01-05 come from that harness. Physical keyboard and mouse were not used.

## Deleted files
- AshenDawnApp.java: a second application that nothing launched.
- input/InputHandler.java: used only by AshenDawnApp and one unused Player method.
- com/ashendawn/AssetManager.java: nothing imported it. It skipped a missing image instead of throwing;
  that behaviour is worth adding to assets/AssetManager in a later phase.

Restore any of them with `git restore --source=phase-0-complete -- <path>`.

## Known limits
- Gameplay background is still flat (Phase 2).
- A missing image still stops the game at startup.
- No way back to the selection screen until menus exist.
- Older documents still describe switching characters.
