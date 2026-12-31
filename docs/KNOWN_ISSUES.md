# Known issues

| # | Issue | Decision | Revisit |
|---|---|---|---|
| 1 | Frame-time spikes: about 4% of frames take two refresh intervals (~33ms) at a 60 FPS average on Intel Iris Xe. The flat Phase 1 screen did the same, so level drawing is not the cause. Cause unknown. | Record only; no rendering changes now | Future performance pass. Data in phase-2/PHASE_2_COMPLETION_REPORT.md |
| 2 | Buildings repeat every 1280px | Fix with the second street section | When image generation is available |
| 3 | Characters (~134px) are taller than street doors (~85px) | Do not resize yet; evaluate in play | Director's call |
| 4 | Male shoot frames had a cut-off rear foot | Fixed: missing pixels restored from the approved sheet (tools/RepairShootFrames.java) | Done |
| 5 | A missing character file reports only the first one | Accepted for now | Later |
| 6 | Male reload frames have a hole in the jacket where the pistol was removed | Not used; reloading holds the aim pose with a HUD bar | Re-cut from the male sheet if approved |
| 7 | The male had only the pistol in a normal game | Fixed: Level 1 places the SMG, shotgun and rifle pickups | Done |
