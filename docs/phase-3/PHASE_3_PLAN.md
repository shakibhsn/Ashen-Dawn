# Phase 3 plan - player system

Status: **proposal, not approved. No code has been changed.**

## 1. What the artwork allows

![Male animations](male_animations.png)

![Female animations](female_animations.png)

| Feature | Male | Female | Possible now? |
|---|---|---|---|
| Health and damage logic | - | - | Yes, no art needed |
| Hurt reaction | 2 frames | 4 frames | Yes |
| Death | 6 frames | 6 frames (192px wide) | Yes |
| Game-over state | - | - | Yes, text only |
| Crouch | **none** | 6 frames, **rifle in every one** | Logic yes; art no |
| Walk (not used by any control) | 6 frames | none | Not in this phase |
| Shoot, reload, melee | present (shoot needs arm layer) | shoot has rifle; no reload or melee | Phase 4 |

### Art needed for Phase 3
Only crouch art. Nothing else in this phase needs new images.

| Asset | Requirement |
|---|---|
| Male crouch | 6 frames, stand to low kneel, no weapon, original design and proportions |
| Female crouch, unarmed | Same, to replace the armed version in play (the original file stays) |

Format: horizontal strip, 144x144 frames, anchor (72,142), feet on row 142, facing right, transparent,
90ms per frame, with a JSON atlas like the existing female one. Standing up plays the frames backwards.

**Until that art exists** crouch is built and tested but switched off for both characters, so neither has
an ability the other lacks and no substitute art appears.

## 2. Behaviour (identical for both)

| Item | Proposal |
|---|---|
| Health | 100 |
| After a hit | 0.3s without control, small knockback away from the source, 1.0s invulnerable (sprite blinks) |
| Crouch | Hold S or Down on the ground. No movement or jumping while crouched |
| Hitbox | Standing 60x132, crouched 60x104 |
| Death | Input ignored, animation plays once (1.31s), last frame held 1s, then Game Over |
| Hit or death in the air | Finish falling first, then play on the ground |
| Game Over | Dimmed scene and text; Enter returns to character selection with nothing preselected |

Animation frame counts differ (male hurt 0.23s, female 0.36s), so gameplay timing comes from the shared
configuration and each animation is fitted to it.

**Damage source:** there are no zombies until Phase 5. A test key (F4, 25 damage) works only when the game
is started with a debug setting. It is off in normal play.

**Health display:** "HP 100 / 100" in the existing text panel. A designed HUD stays in Phase 6.

## 3. Architecture

| Class | Change | Role |
|---|---|---|
| PlayerHealth | new | Hit points, invulnerability timer, death. Pure logic |
| PlayerStateMachine | new | Picks one state by priority: DEATH, HURT, JUMP, CROUCH, RUN, IDLE |
| PlayerIntent | new | Move, jump, crouch for one frame, so logic does not read the keyboard |
| Hitbox | new | Rectangle for the current posture, for Phase 5 collisions |
| Player | modify | Owns movement, health and state; takeDamage(amount, sourceX) |
| PlayerAnimationController | modify | Only shows the chosen state; fits duration; plays crouch backwards |
| PlayerConfiguration | modify | Shared health, timing and hitbox values |
| GameSession | modify | PLAYING and GAME_OVER states; restart |
| Game | modify | HP text, blink, Game Over screen |

Atlases are still loaded per character. A character without a crouch atlas simply has no crouch.

## 4. Test cases

| # | Case | Expected |
|---|---|---|
| 1 | New game | 100 HP, IDLE, for both characters |
| 2 | 25 damage | 75 HP, HURT, pushed away from the source |
| 3 | Second hit within 1.0s | Ignored |
| 4 | Hit after 1.0s | Applies |
| 5 | Input during the 0.3s lock | Ignored, then control returns |
| 6 | Damage above remaining health | HP 0, never negative, DEATH |
| 7 | Damage or input after death | No change |
| 8 | Death animation ends plus 1s | GAME_OVER exactly once |
| 9 | Enter on Game Over | Selection screen, nothing chosen, full health next game |
| 10 | Hit in mid-air | Lands, then reacts; never stuck above ground |
| 11 | Death at either level end | Whole sprite visible, player inside the level |
| 12 | Crouch held | CROUCH, no movement, no jump, smaller hitbox |
| 13 | Crouch released | Stands up; feet stay on y=580 |
| 14 | Crouch pressed in the air | Nothing until landed |
| 15 | Focus lost while crouching | Stands up |
| 16 | No crouch art | Crouch input ignored, no error |
| 17 | Both characters | Identical health, timing and hitboxes |
| 18 | State priority | Each pair resolves as listed in section 3 |
| 19 | Debug setting off | F4 does nothing |
| - | All 42 existing tests | Still pass |

Test 9 replaces the current rule that there is no way back to selection; switching during play stays impossible.

## 5. Screenshots

Current scene, the starting point:

![Current gameplay](../phase-2/female_middle.png)

To be captured at the end of the phase, for each character: full health, hurt, mid-blink, final death frame,
Game Over screen, death at the right level end, and crouch (once its art exists).

## 6. Order of work
1. Health and state logic with tests. 2. Hurt and death animations. 3. Game Over and restart.
4. Crouch logic (dormant). 5. Screenshots and report. 6. Crouch art when supplied.

Branch `phase-3` from `phase-2`, local commits under the Director's name only.
