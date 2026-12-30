# Run Animation Synchronization Fix

## Root cause

Both run atlases have an ordered run cycle with alternating leg poses and a stable bottom-center foot baseline. The male strip has 6 frames at 96×144 pixels; the female strip has 8 frames at 144×144 pixels. Both atlases specify 80 ms per frame, with anchors at y=142 (x=48 male, x=72 female). Their authored cycle lengths therefore differ: 480 ms male and 640 ms female.

The animation controller scaled playback by horizontal speed divided by maximum speed, but imposed a minimum multiplier of 0.55. When either character accelerated from rest or decelerated toward a stop, the run poses continued at at least 55% of full cadence while movement could be far below that. This was the foot-sliding cause. The animation update loop already carries elapsed time across frames and loops through all elapsed frames; state transitions reset once when entering or leaving RUN, and direction changes do not reset the cycle.

## Changes

- `src/main/java/com/ashendawn/player/PlayerAnimationController.java` — removed the 0.55 minimum run multiplier. The run animation now uses `min(abs(horizontal velocity) / max speed, 1.0)`. Playback is zero at rest, proportional throughout acceleration and deceleration, and capped at the authored cadence at maximum speed. Movement physics, ground handling, state selection, and atlas timing were not changed.
- `src/test/java/com/ashendawn/player/PlayerAnimationControllerTest.java` — added coverage for rest, threshold speed, half speed, normal maximum speed, reverse direction, and the upper cap.

No character PNGs or atlas JSON files were changed.

## Timing before and after

The authored frame durations remain 80 ms for both assets. At maximum movement speed (290 px/s), the speed multiplier remains 1.0, so the male cycle remains 480 ms and the female cycle remains 640 ms.

| Character | Frames and frame size | Before: cycle at full speed | After: cycle at full speed | At 145 px/s before → after |
| --- | --- | ---: | ---: | ---: |
| Male | 6 × 96×144 | 480 ms | 480 ms | 873 ms → 960 ms |
| Female | 8 × 144×144 | 640 ms | 640 ms | 1,164 ms → 1,280 ms |

At speeds below half of maximum, the old 0.55 floor made both cycles run faster than movement speed justified. After the change, playback scales linearly with actual velocity for each character while preserving each atlas's distinct frame count and cycle length.

## Character and transition review

- **Male:** `run_00` through `run_05` are ordered left to right in a 576×144 strip. Visual inspection shows alternating stride poses; a couple adjacent poses are similar but the cycle is coherent.
- **Female:** `run_00` through `run_07` are ordered left to right in an 1152×144 strip. Visual inspection shows alternating stride poses and a smooth wrap from the last frame to the first.
- Both atlases use a consistent baseline y=142. `SpriteAnimation.draw` aligns every frame to that same anchor, keeping the feet baseline stable.
- Acceleration and deceleration now scale the run cadence using actual velocity. Direction reversal mirrors the sprite without resetting its frame. Jumping still selects the existing jump animation and idle still selects the existing idle animation.

## Verification

- `.\mvnw.cmd clean test` — passed: 2 tests, 0 failures, 0 errors. This includes the run-speed mapping test.
- `.\mvnw.cmd javafx:run` — Maven JavaFX goal completed with `BUILD SUCCESS`.
- The desktop automation could not attach to the running JavaFX window (`foreground window did not report a process id`), and the window then disappeared from the enumerated windows. Therefore live manual play checks for both characters, acceleration/deceleration, direction changes, jumping, and idle were not completed. These behaviors are supported by the unchanged movement/state code and the new speed-mapping test, but should still be visually checked on the user's desktop.

## Remaining visual limitations

The source frames contain some similar adjacent poses, especially in the male sequence. This is present in the original artwork and was preserved. The timing fix cannot add detail between authored frames. If a remaining cadence or pose issue is visible at full speed on the target machine, the atlas-specific 80 ms timing and artwork would need another visual pass; no evidence from an attached live play session was available here to justify changing either value.
