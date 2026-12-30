# DEAD ZONE — Player Production Assets

The final player sprite set for DEAD ZONE (JavaFX 2D side-scroller), built from your approved character sheet.
**Not integrated into the game yet.** Nothing in your game project was changed.

Quality audit: **all 10 checks pass**. See `AUDIT_REPORT.md` (readable) and `JSON/audit_report.json` (machine-readable).

## Folder layout
```
DeadZone_Player_Production_Assets/
├── Idle/     player_idle_strip.png    (384x144)  + frames/idle_00..03.png
├── Walk/     player_walk_strip.png    (576x144)  + frames/walk_00..05.png
├── Run/      player_run_strip.png     (576x144)  + frames/run_00..05.png
├── Jump/     player_jump_strip.png    (288x144)  + frames/jump_00..02.png
├── Shoot/    player_shoot_strip.png   (192x144)  + frames/shoot_00..01.png
├── Reload/   player_reload_strip.png  (384x144)  + frames/reload_00..03.png
├── Melee/    player_melee_strip.png   (384x144)  + frames/melee_00..03.png
├── Hurt/     player_hurt_strip.png    (192x144)  + frames/hurt_00..01.png
├── Death/    player_death_strip.png   (576x144)  + frames/death_00..05.png
├── Weapons/  arm_<weapon>.png (exact game size) + arm_<weapon>@2x.png, FX/ (muzzle flash, melee slash)
├── Previews/ per-animation PNG + GIF, all_37_frames_contact_sheet.png, weapon-arm preview and aiming test
├── JSON/     one atlas per animation, one file per weapon arm, weapon_arms.json, audit_report.json
├── Source/   the scripts that rebuild everything from your sheet
├── AUDIT_REPORT.md
└── README.md
```

## Body sprites — 37 frames
- Every frame is **96×144 RGBA** with a transparent background, facing right, with strips laid out left to right.
- **Baseline:** the lowest foot pixel is at **y = 142** in every frame. **Anchor:** (48, 142), the bottom centre.
- **Game size:** draw at 0.5× (48×72). Put the anchor on the bottom centre of the unchanged **30×66 hitbox**.
- **One shared scale:** every frame is cut from your sheet at the same scale, so the character never changes size.

| Animation | Frames | ms per frame | Loop | Notes |
|---|---|---|---|---|
| Idle | 4 | 260/200/260/200 | yes | Master pose with subtle breathing; legs and feet are pixel-identical in all frames |
| Walk | 6 | 110 | yes | Alternating legs and arms, with a foot on the ground in every frame |
| Run | 6 | 80 | yes | Forward lean, faster stride |
| Jump | 3 | 120/160/120 | no | Rising, peak, falling. Feet stay on the baseline; game physics supplies the height |
| Shoot | 2 | 70/90 | no | Aim, then recoil. No gun and no aiming forearm: attach the weapon arm. `weapon_socket` per frame is in the atlas |
| Reload | 4 | 150 | no | Hands working at the hip. Pistol removed; the jacket and jeans behind it were refilled |
| Melee | 4 | 120/70/90/140 | no | Wind-up, strike, follow-through, recovery. Empty-handed; `hit_active` marks the strike frames. Optional `Weapons/FX/fx_melee_slash.png` |
| Hurt | 2 | 90/140 | no | Flinch, then knocked 3 px back (`root_motion_x` in the atlas) |
| Death | 6 | 110 … 600 | no | Stagger, buckle, buckle further, bend, kneel, face-down. Hold the last frame |

Each atlas (`JSON/player_<name>_atlas.json`) lists, for every frame: `x, y, width, height`, its order, the file path, the duration, the anchor and the baseline.

## Weapon arms
| Weapon | File (game size) | 2× file | Shoulder pivot | Muzzle |
|---|---|---|---|---|
| Pistol  | arm_pistol.png 28×10  | 56×20  | (0, 7.25) | (24.0, 1.5) |
| SMG     | arm_smg.png 36×10     | 72×20  | (0, 7.25) | (34.0, 4.0) |
| Shotgun | arm_shotgun.png 48×10 | 96×20  | (0, 7.25) | (37.5, 3.25) |
| Rifle   | arm_rifle.png 56×10   | 112×20 | (0, 7.25) | (41.5, 3.75) |

- **Pivot:** rotate each arm around `shoulder_pivot` and place that point on the player's front shoulder, about (22, 29) in the 48×72 Shoot frame.
- **Muzzle at any angle `a`:** `mx = px + dx·cos(a) − dy·sin(a)`, `my = py + dx·sin(a) + dy·cos(a)`, where `dx, dy` come from `muzzle_from_pivot`.
- **Tested:** −45° to +45°, the arm stays attached and the formula lands on the barrel tip.
- **Arm scale:** the arm is drawn at about 62% of the body's scale so a gun and fist fit in 10 px of height. The 2× files suit the 96×144 body frames.
- **Gun length:** the guns keep your sheet's proportions, so the longer guns don't fill their full width. The JSON gives the true muzzle position.

## Known limitations
- **Shoot frames:** the body keeps its own horizontal upper-arm sleeve, which shows behind the weapon arm at steep aim angles. It can be removed and the torso patched later.
- **Run and Death:** your sheet has 7 drawings each; one near-duplicate was dropped from each. The first lying-down Death pose is wider than 96 px at the shared scale, so Death goes straight from kneeling to face-down, with longer holds near the end.
- **Reload and Melee:** these are your separate drawings, so the feet shift 1–5 px between frames. Idle and Shoot have locked feet.
- **Reload frames 3–4:** a few faint pixels remain where the pistol was removed.

## Rebuilding
Run the scripts in `Source/` (Python 3, Pillow, NumPy, OpenCV), using your sheet as input:
`build_optB.py` → `build_idle.py` → `build_set2.py` → `build_reload_nogun.py` → `build_weapon_arms_v2.py` → `arms_preview_validate.py` → `assemble_and_audit.py`.
