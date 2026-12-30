# Unarmed crouch strips: generation prompts

Two separate prompts, one per survivor. **Nothing has been generated or integrated.** Each result comes back for review and approval before it enters the game.

## How to use

1. Attach the reference images listed with each prompt. The generator must see the approved art; the text alone will not reproduce the character.
2. Generate one survivor at a time.
3. A generator will not produce exact 144 px cells. Ask for the strip at 6x (5184 x 864, six 864 x 864 cells). It is cut, keyed and scaled down afterwards.
4. Keep the untouched output. Processing works on a copy.

## Acceptance checklist (both characters)

- Same face, hair, clothes, colours, proportions and outline weight as the references. No redesign.
- No weapon, no tool, nothing held.
- Facing right in all six frames.
- Feet stay on the same ground line and do not slide.
- Frame 1 matches the idle stance. Frame 6 is the lowest pose.
- Lowest pose: top of the hair is about 100 to 108 px above the feet in the final 144 px cell (standing is about 132 px). The crouch hitbox is 104 px.
- The frames read well played backwards, because that is how the character stands up.
- Both characters reach a similar crouch height, so neither looks harder to hit.

---

## Prompt 1: Male survivor

**Attach:** `DeadZone_Player_Production_Assets/Idle/player_idle_strip.png` and `Idle/frames/idle_00.png`. `Hurt/` and `Death/` strips are useful as extra views of the same character.

> Create a 2D game sprite animation strip of the exact character in the attached reference images. This is an existing approved character. Reproduce him, do not redesign him.
>
> CHARACTER, keep all of it: young man with thick, curly black hair that is large on top; rectangular dark-framed glasses; dark moustache; warm tan skin; open maroon (deep red) zip jacket with a darker collar, one broad white stripe with red edging around the upper sleeve and chest, sleeves pushed up at the forearms; plain white T-shirt; loose dark charcoal cargo trousers with side pockets; red, white and black low-top sneakers. Bare hands. Large head and short, sturdy body, with the same head-to-body proportion as the reference.
>
> STYLE: identical to the reference. Thick dark outline around the whole figure, flat cel shading with a few hard-edged shadow tones, same colour palette, same level of detail. Not pixel art, not painterly, not 3D, not photorealistic.
>
> ANIMATION: unarmed crouch, side view facing RIGHT, 6 frames from standing to a low crouch:
> 1. Standing, the same stance as the idle reference.
> 2. Knees start to bend, head lowers slightly.
> 3. Hips move back and down, torso leans a little forward.
> 4. Halfway crouch.
> 5. Almost fully down.
> 6. Lowest pose: a balanced, alert crouch on the balls of both feet, knees bent deeply, rear knee near the ground but not resting on it, torso leaning forward, head up and eyes looking ahead, arms relaxed and close to the knees. Empty hands.
>
> LAYOUT: one horizontal row of 6 equal square cells, total 5184 x 864 px. One complete figure per cell, centred horizontally, never touching or crossing a cell edge. The soles of the feet sit on the same baseline in every cell, 12 px above the bottom of the cell. The feet stay planted. The character keeps the same size in every cell; he gets lower only because he bends, never because he is drawn smaller.
>
> BACKGROUND: completely flat solid magenta #FF00FF. No ground, no drop shadow, no scenery, no text, no frame numbers, no cell borders.
>
> DO NOT add any weapon, holster, backpack, hat or other item that is not in the reference.

---

## Prompt 2: Female survivor

**Attach:** `DeadZone_Female_Production_Assets/Idle/player_idle_strip.png` and `Idle/frames/idle_00.png`. `Hurt/` and `Death/` strips are useful as extra views of the same character.

**Do not attach** `Crouch/player_crouch_strip.png`. It shows her with a rifle, and the generator is likely to copy the weapon.

> Create a 2D game sprite animation strip of the exact character in the attached reference images. This is an existing approved character. Reproduce her, do not redesign her.
>
> CHARACTER, keep all of it: young woman with very long, wavy, dark brown-black hair falling to the lower back, partly tied back with a small cream-white hair clip; warm tan skin; cream off-white long tunic jacket reaching mid-thigh, open in a slit below the belt, sleeves rolled to the elbows; thin dark belt at the waist; black backpack straps over the shoulders; black fingerless gloves; loose dark brown-black trousers gathered at the ankles; cream and beige sneakers. Same head-to-body proportion as the reference.
>
> STYLE: identical to the reference. Thick dark outline around the whole figure, flat cel shading with a few hard-edged shadow tones, same muted palette and light weathering on the clothes, same level of detail. Not pixel art, not painterly, not 3D, not photorealistic.
>
> ANIMATION: unarmed crouch, side view facing RIGHT, 6 frames from standing to a low crouch:
> 1. Standing, the same stance as the idle reference.
> 2. Knees start to bend, head lowers slightly.
> 3. Hips move back and down, torso leans a little forward.
> 4. Halfway crouch.
> 5. Almost fully down.
> 6. Lowest pose: a balanced, alert crouch on the balls of both feet, knees bent deeply, rear knee near the ground but not resting on it, torso leaning forward, head up and eyes looking ahead, arms relaxed and close to the knees. Empty hands.
>
> The long hair and the bottom of the jacket settle naturally as she lowers, without covering her face or changing length.
>
> LAYOUT: one horizontal row of 6 equal square cells, total 5184 x 864 px. One complete figure per cell, centred horizontally, never touching or crossing a cell edge. The soles of the feet sit on the same baseline in every cell, 12 px above the bottom of the cell. The feet stay planted. The character keeps the same size in every cell; she gets lower only because she bends, never because she is drawn smaller.
>
> BACKGROUND: completely flat solid magenta #FF00FF. No ground, no drop shadow, no scenery, no text, no frame numbers, no cell borders.
>
> DO NOT add any weapon. No rifle, gun, knife, stick or anything held. Both hands are empty.

---

## After approval (for reference)

| Item | Value |
|---|---|
| Strip | 6 frames of 144 x 144, transparent, anchor (72, 142) |
| Timing | 90 ms per frame, no loop |
| Atlas | `JSON/player_crouch_unarmed_atlas.json` in each character's folder |
| Switch | `crouchEnabled` in `PlayerRules.SURVIVOR` |

Turn the switch on only when both strips are in. A test fails if crouch is enabled while either character lacks the unarmed atlas. The existing armed female crouch files stay where they are and are not used.
