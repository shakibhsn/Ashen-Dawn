# Known issues

| # | Issue | Decision | Revisit |
|---|---|---|---|
| 1 | Frame-time spikes: about 4% of frames take two refresh intervals (~33ms) at a 60 FPS average on Intel Iris Xe. The flat Phase 1 screen did the same, so level drawing is not the cause. Cause unknown. | Record only; no rendering changes now | Future performance pass. Data in phase-2/PHASE_2_COMPLETION_REPORT.md |
| 2 | Buildings repeat every 1280px | Fix with the second street section | When image generation is available |
| 3 | Characters (~134px) are taller than street doors (~85px) | Do not resize yet; evaluate in play | Director's call |
| 4 | Male shoot frames have a cut-off rear foot | Repair a copy | Phase 4 |
| 5 | A missing character file reports only the first one | Accepted for now | Later |
