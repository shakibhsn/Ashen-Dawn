# Level 1 - Abandoned City: asset approval report (Phase 0)

Approved originals: `src/main/resources/assets/backgrounds/abandoned-city/` (27 files, unchanged).
Candidates: `ashen-dawn-assets/levels/level-01-abandoned-city/` (18 files). The same folders also hold
byte-identical copies of the originals; `documentation/ASSET_INVENTORY.md` marks which is which.

Review images in this folder: `before_after.png`, `characters_in_level.png`, and six 1280x720 shots.

## Candidates

| Group | Files | Verified | Recommendation |
|---|---|---|---|
| A | midground/midground_city_v2.png | Only x 1152-1279, y 360-544 differs from the original | Approve. Trade-off: the new wall is visibly symmetrical and replaces the plain fence |
| B | ground/ground_road_layer_v2.png | Only rows 525-539 differ | Approve |
| C | ground/ground_road_var_cracked, _overgrown, _stones | Left and right edges match B to within 1/255 | Approve |
| D | ground/ground_tile_*_1280x195.png (4) | Identical to the crop of B and C | Approve |
| E | effects/fx_small_fire_anim_strip.png | 1440x220, 8 frames, nothing touches a frame edge | Approve as interim: still the flat style |
| F | objects/obj_*_v2.png (8) | Same size and transparency as originals | Approve as interim: small improvement only |

A and B go together: the road fade relies on the sidewalk in the midground.

## Characters in the 1280x720 scene at 1.0x
Drawn with the game's own Player code over the Level 1 candidate layers (idle, run, jump).

- Visible height: female idle 134-136px, run 136px; male idle 132-133px, run 126-128px.
- Feet: idle poses reach source row 142 (the anchor line) for both.
- The two look consistent. The male has a larger head and stronger colour.
- One character per shot.

## Still needs image generation
Second street section; painted props; female armless poses and arm layers. Optional: second
foreground, painted fire.

## Known limits
- Scale: characters are about 134px tall; street doors are about 85px.
- level01_scroll.html draws the male at 0.5x. The game draws him at 1.0x. Not changed in Phase 0.
- TECHNICAL_NOTES.md sized the props against a 130px female, which still holds.
