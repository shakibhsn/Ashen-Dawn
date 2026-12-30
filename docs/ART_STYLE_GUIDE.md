# ASHEN DAWN Art Style Guide

## Primary Reference

The existing player artwork is the visual authority for the game. Use the existing red-jacket player character art and the two approved production character sets without recreating or redesigning them.

## Character Proportion

The male production body frames use a 96x144 source frame. The documented game size is 48x72 at 0.5x scale. The bottom-center anchor is (48, 142) in source pixels.

The integration code currently uses the female asset set at 1.0x scale. Maintain atlas anchor and frame metadata rather than guessing offsets.

Rules:

- Keep every frame in a horizontal strip with the documented frame size.
- Keep facing-right as the source orientation.
- Keep a transparent RGBA background.
- Preserve the lowest-foot baseline unless a separate pose deliberately changes it.
- Do not change character scale independently between animations.

## Existing Identity

The red-jacket male reference contains a strong dark-hair, maroon-jacket, white-striped-shirt, and skin palette. The exact audited production values and proportions are recorded in `ASSET_INVENTORY.md` and the existing audit report.

Future art must:

- Match the existing character outline weight.
- Match shading depth and contrast.
- Match the pixel treatment and silhouette.
- Keep environmental lighting compatible with character lighting.
- Avoid smooth-vector, painted, or 3D rendering styles that visibly differ from the established sprites.

## Outline and Shading

- Preserve clear silhouette readability.
- Use consistent anti-aliasing where it appears in the reference.
- Keep major forms separated through value and outline.
- Avoid introducing colors with high saturation unless they match an approved asset palette.
- Use highlights and shadow in a consistent directional arrangement.

## Animation Standards

- Use sequential frame names and left-to-right strip order.
- Store frame dimensions and durations in JSON atlas metadata.
- Keep idle and other loop states explicitly marked.
- Keep one-shots explicitly marked as non-looping.
- Store anchor and baseline metadata for every animation family.
- Match playback speed to the documented duration values.

The male set documents 37 body frames across nine animation categories. The female set contains separate integrated production atlases for idle, run, jump, shoot, crouch, hurt, and death.

## Asset Generation Rules

- Never recreate or recolor existing player characters.
- Use the existing assets before producing alternatives.
- Future zombies and weapons must complement the same silhouette and shading style.
- Future environment art must support the character's contrast and proportions.
- New assets should include RGBA transparency unless explicitly designed otherwise.
- Review every set with frame-count, dimension, transparency, baseline, and order checks.

## Known Asset Limitations

The male player audit records these limitations:

- Shoot frames have no embedded gun and use separate weapon arms.
- Reload and melee frames have minor feet shifts.
- A few faint reload pixels remain after pistol removal.
- Run and death source sets had near-duplicates or pose-width issues handled during production.
- Melee_01 has a small number of documented detached pixels.

These limitations must be considered before changing or modifying the source artwork.
