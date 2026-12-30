# ASHEN DAWN – Run Animation Root Cause Report

## 1. Root Cause Category
**A. Original Run frames do not contain sufficient alternating leg poses (for BOTH characters).**

Frames are loaded and played in the exact order defined by the JSON atlases (`0, 1, 2, ...`), frame alignment (`anchor.x`, `anchor.y = 142`) is consistent, and sprite strips are pixel-identical to the individual PNG frames. **No code-only fix (timing, speed, or alignment) can create missing alternating leg poses.**

---

## 2. Evidence from Asset Inspection

### Contact Sheets Generated (Temporary)
- Female Run contact sheet: `C:\Users\shakib hsn\.gemini\antigravity\brain\894353aa-df92-4375-983f-b26975731f6e\scratch\female_run_contact_sheet.png`
- Male Run contact sheet: `C:\Users\shakib hsn\.gemini\antigravity\brain\894353aa-df92-4375-983f-b26975731f6e\scratch\male_run_contact_sheet.png`

### Frame-by-Frame Observations

#### Female Survivor (`DeadZone_Female_Production_Assets/Run/`)
- **Frames:** `run_00.png` through `run_07.png` (8 frames, `144×144`, `duration_ms = 80`).
- **Strip vs Individual Frames:** `0` pixel differences (`sampleDiffsVsStrip=0`) across all 8 frames against `player_run_strip.png`.
- **Leg Pose Analysis:**
  - **Alternating legs?** **No.** In all 8 frames (`#0`–`#7`), the front leg remains extended forward and the back leg remains raised behind.
  - **Passing pose?** **No.** The legs never cross underneath the torso.
  - **Contact / Flight variation?** Only ~2–4 px vertical bobbing and slight hair/arm shifts; the leg silhouette never swaps sides.

#### Male Survivor (`DeadZone_Player_Production_Assets/Run/`)
- **Frames:** `run_00.png` through `run_05.png` (6 frames, `96×144`, `duration_ms = 80`).
- **Strip vs Individual Frames:** `0` pixel differences (`sampleDiffsVsStrip=0`) across all 6 frames against `player_run_strip.png`.
- **Leg Pose Analysis:**
  - **Alternating legs?** **No.** In all 6 frames (`#0`–`#5`), the front leg remains bent forward and the back leg remains trailing behind.
  - **Passing pose?** **No.** The legs never cross or swap.
  - **Contact / Flight variation?** Frames `#0`–`#3` shift foot angle slightly on/near the ground and `#4`–`#5` lift the body into a flight pose, but because the left and right legs never alternate, the loop looks like a single-leg hop/slide.

---

## 3. Isolated Animation & Code Verification

- Added `getCurrentFrameIndex()`, `getCurrentFrameCount()`, and a stationary Run diagnostic toggle (`F3`) in `Game.java` so Run playback can be inspected at a fixed X position with live frame index display.
- Verified exact playback order in `VerifyRunOrder.java` (80ms steps):
  - **Female Survivor:** `0,1,2,3,4,5,6,7,0,1`
  - **Male Survivor:** `0,1,2,3,4,5,0,1`
- `.\mvnw.cmd compile` passed (`18` source files, `BUILD SUCCESS`).

---

## 4. Recommendation / Next Step
New or updated Run sprite frames with a true alternating 2-leg run cycle (contact → down → passing → push-off/flight for **both** left-lead and right-lead strides) are required for both characters.

Original assets were **not** modified. Awaiting your approval before generating or replacing any Run artwork.
