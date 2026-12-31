# Unarmed crouch strips: generation prompts

Two separate prompts, one per survivor. **Prompts approved. No artwork has been generated or integrated yet.** Copy-and-paste versions are in `ashen-dawn-assets/characters/crouch/<male|female>/prompt.txt`. Each result comes back for review before it enters the game.

## How to use

1. Attach the reference images listed with each prompt. The generator must see the approved art; the text alone will not reproduce the character.
2. Generate one survivor at a time.
3. A generator will not produce exact 144 px cells, so each prompt asks for the strip at exactly 6x (5184 x 864). Scaling by 1/6 then gives the final cells, with the anchor at (72, 142). If the output has another size or misses the guide positions, each frame is aligned so its soles sit on y = 142, without redrawing anything.
4. Keep the untouched output. Processing works on a copy.

## Acceptance checklist (both characters)

- Same face, hair, clothes, colours, proportions and outline weight as the references. No redesign.
- No weapon, no tool, nothing held.
- Facing right in all six frames.
- Anchor (72, 142): soles on y = 142 in all six frames of the final 144 x 144 cells.
- Feet stay planted: the same horizontal position in all six frames, no sliding.
- Frame 1 matches the idle stance and is about 132 px tall. Frame 6 is the lowest pose, stable and balanced.
- Lowest pose: 100 to 108 px from soles to top of hair, aiming for 104 px (the crouch hitbox). The two characters differ by no more than about 4 px.
- Body proportions and size are the same in every frame.
- Height falls in every frame, with no jumps. The strip also reads smoothly played backwards, which is how the character stands up.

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
> CONSISTENCY, required in all 6 frames:
> - Same head size, limb lengths, torso length, body width and outline weight. He gets lower only by bending the knees, hips and back, never by being scaled down or squashed.
> - Both feet stay planted in the positions they have in frame 1. No step, no lift, no horizontal sliding, no change of camera or viewpoint.
> - Even, smooth progression: each frame is a small step lower than the one before, and no frame rises again.
> - Frame 6 is a stable, balanced pose that can be held still for a long time, with the weight over the feet.
> - The sequence is also played backwards (6 to 1) to stand up, so it must read naturally in both directions. No motion lines, dust or one-way secondary motion.
>
> SIZE, measured from the soles to the top of the hair, given as final game size and as canvas size (6x):
> - Frame 1: about 132 px (792 px on canvas).
> - Frame 2: about 127 px (762).
> - Frame 3: about 120 px (720).
> - Frame 4: about 113 px (678).
> - Frame 5: about 107 px (642).
> - Frame 6: about 104 px (624), and always within 100 to 108 px (600 to 648).
>
> LAYOUT: canvas exactly 5184 x 864 px, one horizontal row of 6 cells of 864 x 864 px. One complete figure per cell, never touching or crossing a cell edge. In every cell the anchor point is at x = 432, y = 852, measured from the cell top left corner (this is (72, 142) in the final 144 x 144 cell). The soles rest on the line y = 852 in all 6 frames. His body is centred over x = 432.
>
> BACKGROUND: completely flat solid magenta #FF00FF. No ground, no drop shadow, no scenery, no text, no frame numbers, no cell borders.
>
> DO NOT add any weapon, holster, backpack, hat or other item that is not in the reference.

---

## Prompt 2: Female survivor

**Attach:** `ashen-dawn-assets/characters/crouch/female/reference/` (`face_closeup.png`, `idle_row.png`) and `DeadZone_Female_Production_Assets/Idle/frames/idle_00.png`. The full `character_sheet.png` shows the rifle, so attach it only if the face or outfit comes out wrong.

**Do not attach** `Crouch/player_crouch_strip.png`. It shows her with a rifle, and the generator is likely to copy the weapon.

> Create a 2D game sprite animation strip of the exact character in the attached reference images. This is an existing approved character. Reproduce her, do not redesign her.
>
> CHARACTER, keep all of it, exactly as on her character sheet: young woman with very long, wavy, black-brown hair falling to the waist, partly tied back with a cream flower hair clip, loose strands framing the face; large dark brown eyes, defined dark eyebrows, a small earring; warm tan skin; cream kurta-style long tunic with a stand-up collar, a short button placket and gold-brown floral embroidery down the front and along the hem, reaching the knees, with side slits; a loose cream panel with the same embroidery flowing behind her from the shoulders; sleeves rolled to the elbows; black belt with a buckle at the waist; black backpack straps over the shoulders; black fingerless gloves; loose black cargo trousers with a side pocket, gathered at the ankles; cream-white laced sneakers. Same head-to-body proportion as the small sprites on the sheet.
>
> The reference sheet shows her holding a rifle in several poses. Ignore the weapon completely; copy only her face, hair, body and clothing.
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
> The long hair and the bottom of the jacket settle gradually as she lowers, without covering her face, changing length or dropping below the sole line.
>
> CONSISTENCY, required in all 6 frames:
> - Same head size, limb lengths, torso length, body width and outline weight. She gets lower only by bending the knees, hips and back, never by being scaled down or squashed.
> - Both feet stay planted in the positions they have in frame 1. No step, no lift, no horizontal sliding, no change of camera or viewpoint.
> - Even, smooth progression: each frame is a small step lower than the one before, and no frame rises again.
> - Frame 6 is a stable, balanced pose that can be held still for a long time, with the weight over the feet.
> - The sequence is also played backwards (6 to 1) to stand up, so it must read naturally in both directions. No motion lines, dust or one-way secondary motion.
>
> SIZE, measured from the soles to the top of the hair, given as final game size and as canvas size (6x):
> - Frame 1: about 132 px (792 px on canvas).
> - Frame 2: about 127 px (762).
> - Frame 3: about 120 px (720).
> - Frame 4: about 113 px (678).
> - Frame 5: about 107 px (642).
> - Frame 6: about 104 px (624), and always within 100 to 108 px (600 to 648).
>
> LAYOUT: canvas exactly 5184 x 864 px, one horizontal row of 6 cells of 864 x 864 px. One complete figure per cell, never touching or crossing a cell edge. In every cell the anchor point is at x = 432, y = 852, measured from the cell top left corner (this is (72, 142) in the final 144 x 144 cell). The soles rest on the line y = 852 in all 6 frames. Her body is centred over x = 432.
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
