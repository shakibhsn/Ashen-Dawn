# Level 1 - technical notes

## Layers, back to front (viewport 1280x720, ground line y=580)

| Order | File | Scroll factor |
|---|---|---|
| 1 | background/bg_sky_dawn.png | 0.05 |
| 2 | background/bg_skyline_far.png | 0.25 |
| 3 | midground/midground_city_v2.png | 1.0 |
| 4 | ground/ground_road_layer_v2.png or a ground_road_var_* | 1.0 |
| 5 | props and characters | 1.0 |
| 6 | foreground/foreground_debris.png | 1.25 |
| 7 | effects | free drift |

Layers 3 and 4 must share a scroll factor: their sidewalk joints meet between y=525 and y=540.
The four road files have identical left and right edges, so they can follow each other in any order.
ground_tile_*_1280x195.png are the same art cropped at y=525.

## Changes made (all as new files)
- midground_city_v2.png: x=1152..1279 below y=360 replaced by the mirrored left-edge wall, so the wrap join is continuous.
  The wall is visibly symmetrical. The flat fence that stood there is gone from this version.
- ground_road_layer_v2.png: top edge faded in over y=528..540, removing the ragged dark line.
- ground_road_var_cracked / overgrown / stones: cracks, grass tufts and pebbles cloned from the original road.
- fx_small_fire_anim_strip.png: 8 frames, each 180x220, about 90 ms per frame, loops. Warped from fx_small_fire.png.
- obj_*_v2.png (8 props): grain, grime and slight desaturation on the flat props. Outlines unchanged.

## Prop display scales used in the preview
cars 0.6, barricade 0.55, road debris 0.55, broken wall 0.6, barrels / crates / hydrant / trash bin 0.5,
cone and garbage pile 0.45. Sized against the female player at 1.0x (about 130px tall).

## Checks
- Fence openings are transparent. An earlier audit called the fence "filled in"; that was wrong. The pale colour is the sky layer.
- Preview: preview/level01_scroll.html (open in a browser) and preview/level01_strip_3840x720.png.
- Inventory: ASSET_INVENTORY.md.

## Needs image generation
- A second midground section. Until then the same buildings repeat every 1280px.
- Painted replacements for the flat props. The _v2 processing softens the difference but does not remove it.
- Optional: a second foreground piece, and a painted fire to replace the flat one.

## Known minor issues
- Skyline building edges have a faint pink tint. Left as is.
- The concept image shows a different building layout from the production layers.

## Rebuild (from ashen-dawn-assets/)
    java tools/FixMidground.java levels/level-01-abandoned-city
    java tools/BuildLevel01.java levels/level-01-abandoned-city
    java tools/RenderStrip.java  levels/level-01-abandoned-city
    java tools/Inventory.java    levels/level-01-abandoned-city ../src/main/resources/assets/backgrounds/abandoned-city

## Opening the preview
- preview/level01_scroll_standalone.html has the images embedded and works however it is opened.
  Rebuild it after changing an asset: `node tools/BuildStandalone.js`
- preview/level01_scroll.html loads the PNGs by relative path. It needs to be opened as a file, or served
  from the project root. A server started lower down cannot reach the player strips under src/.
