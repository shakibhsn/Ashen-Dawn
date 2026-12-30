# Phase 3 completion report: player system

Branch `phase-3` (from `phase-2`). Local only; nothing pushed. Date: 2026-12-30.

## Result

Health, damage, knockback, invulnerability, death, Game Over and return to character selection are working for both survivors. Crouch logic is built and tested but **switched off for both**, waiting for unarmed art.

87 tests run, 0 failures, 0 errors, 0 skipped (42 earlier, 45 new).

## What was built

| Item | Behaviour |
|---|---|
| Health | 100, shown as plain text `HP 100 / 100` |
| Hurt | 0.3 s without control, existing Hurt animation, knockback of about 12 px away from the source |
| Invulnerability | 1.0 s from the hit; further damage is ignored |
| Blink | Starts after the hurt reaction and runs to the end of invulnerability |
| Death | Existing Death animation, no movement or jump, no blink |
| Game Over | 1 s after the death animation ends; Enter returns to selection with nothing preselected |
| Mid-air hit or death | The fall finishes first, then the reaction plays |
| Level ends | A dead body is kept 96 px from either end, so it is never cut off |
| Crouch | Hold S or Down: no movement or jump, hitbox 132 to 104 px, stands up by playing backwards. **Off** |
| F4 | 25 damage, only in debug mode |

Two choices go slightly beyond the plan:

- **Blink delay.** A blink from the moment of the hit hid the 0.3 s Hurt animation for about two thirds of its length. The captured frames showed this, so the blink now starts afterwards.
- **F3 diagnostic.** It pauses while a hit or death is in progress. Without this it froze the hurt and invulnerability timers.

## Debug damage (F4)

Off by default. A normal launch ignores F4; this was checked in the built game (`screenshots/release_after_f4.jpg`, HP stays 100 after four presses).

To switch it on for testing, in PowerShell:

```
$env:ASHENDAWN_DEBUG='true'; .\mvnw javafx:run
```

The HUD then shows `DEBUG: F4 damage`. The variable lasts until that terminal is closed. There is no packaged release build yet, so "release configuration" currently means a launch without this setting.

## Architecture

| Class | Role |
|---|---|
| `PlayerRules` | All gameplay values, one object shared by both survivors |
| `PlayerHealth` | Hit points and invulnerability |
| `PlayerStateMachine` | One state by priority: in air, death, hurt, crouch, run, idle |
| `PlayerIntent` | Move, jump, crouch; the player no longer reads the keyboard |
| `Hitbox` | Rectangle for future collisions |
| `Player` | Combines the above; `takeDamage(amount, sourceX)` |
| `DebugSettings` | The debug switch |

For later phases: a zombie calls `takeDamage` and tests against `hitbox()`. Weapons can add fields to `PlayerIntent` and states to the state machine. Nothing for weapons or zombies was built.

## Tests

| Planned case | Test |
|---|---|
| 1 New game 100 HP, idle | `newGameStartsAtFullHealthAndIdle` |
| 2 25 damage, hurt, pushed away | `damageHurtsAndKnocksAwayFromTheSource` |
| 3, 4 Second hit ignored, then applies | `secondHitIsIgnoredForOneSecond` |
| 5 Input lock then control returns | `inputIsIgnoredForPointThreeSecondsThenReturns` |
| 6, 7 Over-damage, nothing after death | `damageNeverGoesBelowZeroAndNothingFollowsDeath` |
| 8 Game Over after animation and hold | `gameOverAppearsOneSecondAfterTheDeathAnimation` |
| 9 Enter, choose again, full health | `enterReturnsToSelectionAndEitherCharacterStartsFresh` |
| 10 Mid-air hit | `hitInTheAirReactsAfterLanding` |
| 11 Death at either end | `dyingAtEitherEndOfTheLevelKeepsTheBodyInside` |
| 12 Crouch | `crouchStopsMovementAndShrinksTheHitbox` |
| 13 Release stands up | `releasingCrouchStandsUpByPlayingBackwards` |
| 14 Crouch in air | `crouchInTheAirWaitsForLanding` |
| 15 Focus lost | `losingFocusLetsGoOfCrouch` |
| 16 No crouch art | `missingCrouchArtIsIgnoredWithoutError` |
| 17 Identical rules and hitboxes | `bothCharactersShareEveryRuleAndHitbox` |
| 18 State priority | `statePriority` |
| 19 F4 off without debug | `f4DamagesOnlyInDebugMode` |

Additional: `movementAndJumpDoNothingAfterDeath`, `enterDoesNotSkipTheDeathAnimation`, `debugIsOffUnlessAskedFor`, `repeatedDebugDamageIsBlockedByInvulnerability`, `theRunDiagnosticDoesNotFreezeTheHitTimers`, `zeroOrNegativeDamageDoesNothing`, `deathInTheAirFallsFirstThenPlays`, `bothHurtAnimationsFillTheSameReactionTime`, `blinksOnlyWhileInvulnerableAndAlive`, `theHurtReactionIsNeverHiddenByTheBlink`, `crouchingAgainHalfWayUpGoesBackDown`, `hitWhileCrouchingStandsTheHitboxUp`, `crouchIsDisabledForBothCharacters`, `armedCrouchArtIsNeverTheGameplayCrouch`, `crouchCanOnlyBeEnabledWithUnarmedArtForBoth`, `hitboxesOverlapOnlyWhenTheyTouchInside`.

The crouch tests switch crouch on against the female **rifle** strip, inside the test only, because no other crouch art exists. The game never loads it. The crouch look is therefore untested.

Totals by class: CharacterSelection 2, GameConfig 1, GameSession 12, InputManager 3, LevelBoundary 2, PlayerDamageSession 15, Camera 6, LevelAssets 7, Parallax 6, PlayerAnimationController 1, PlayerConfiguration 2, PlayerDamage 30.

## Checks in the built game

- A harness started the real `Main` class and sent it key and mouse events: full health, hit, death, Game Over, Enter, choosing the other survivor, and death at the right end of the level. Run once starting with each survivor.
- `mvnw javafx:run` opened on the selection screen, closed normally and exited 0.
- Nobody has played it by hand in this phase. Please do, to judge the feel of the knockback and timings.
- Frame timing was not re-measured.

## Screenshots and animation previews

- `screenshots/`: per survivor, numbered 1 to 8, plus `<survivor>_after_restart` and `release_after_f4`.
- `previews/`: `male_hurt.gif`, `male_death.gif`, `female_hurt.gif`, `female_death.gif`, each with a timed contact sheet. Recorded from the running game. The blink is visible in the hurt previews.
- There are no crouch screenshots, since crouch is off.

## Crouch art

`crouch_prompts.md` holds the two generation prompts. Nothing was generated or integrated.

## Known issues (unchanged from earlier phases)

See `docs/KNOWN_ISSUES.md`: frame spikes, repeated buildings, character height against doors, the male shoot frame's cut rear foot.

The HUD frame counter counts from 0, so a 6-frame animation reads `5/5` on its last frame.

## Files

Created:

- `src/main/java/com/ashendawn/DebugSettings.java`
- `src/main/java/com/ashendawn/player/`: `Hitbox`, `PlayerHealth`, `PlayerIntent`, `PlayerRules`, `PlayerStateMachine` (`.java`)
- `src/test/java/com/ashendawn/PlayerDamageSessionTest.java`
- `src/test/java/com/ashendawn/player/PlayerDamageTest.java`
- `docs/phase-3/PHASE_3_COMPLETION_REPORT.md`, `crouch_prompts.md`, `screenshots/`, `previews/`

Modified:

- `src/main/java/com/ashendawn/`: `CharacterSelectScreen`, `CharacterSelection`, `Game`, `GameSession` (`.java`)
- `src/main/java/com/ashendawn/animation/SpriteAnimation.java`
- `src/main/java/com/ashendawn/player/`: `Player`, `PlayerAnimationController`, `PlayerConfiguration`, `PlayerMovement` (`.java`)

No assets or existing tests were changed. No files were deleted.

## Waiting on you

1. Review of this phase.
2. Review of the two crouch prompts before any art is generated.

Weapon and zombie work has not been started.
