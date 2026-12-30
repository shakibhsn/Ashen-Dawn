"""Validate an animation folder: sizes, RGBA, transparency, baseline, feet lock, strip == frames, atlas."""
import sys, os, json
import numpy as np
from PIL import Image

D, NAME = sys.argv[1], sys.argv[2]
W, H, N, BASE = int(sys.argv[3]), int(sys.argv[4]), int(sys.argv[5]), 142
FEET_ROW = int(sys.argv[6]) if len(sys.argv) > 6 else None
ok = True
def check(cond, msg):
    global ok; ok &= bool(cond); print(("PASS " if cond else "FAIL ") + msg)

strip = Image.open(os.path.join(D, f"player_{NAME}_strip.png"))
check(strip.mode == "RGBA", f"strip mode RGBA ({strip.mode})")
check(strip.size == (W * N, H), f"strip size {strip.size} == {(W * N, H)}")
atlas = json.load(open(os.path.join(D, f"player_{NAME}_atlas.json")))
check(atlas["frame_count"] == N and len(atlas["frames"]) == N, f"atlas lists {N} frames")
check([f["index"] for f in atlas["frames"]] == list(range(N)), "atlas frame order 0..N-1")
check(all(f["x"] == i * W and f["y"] == 0 and f["width"] == W and f["height"] == H
          for i, f in enumerate(atlas["frames"])), "atlas rects match strip layout")
S = np.asarray(strip)
frames = []
for i in range(N):
    p = os.path.join(D, "frames", f"{NAME}_{i:02d}.png"); im = Image.open(p); a = np.asarray(im)
    frames.append(a)
    check(im.mode == "RGBA" and im.size == (W, H), f"frame {i}: {im.size} {im.mode}")
    check(np.array_equal(a, S[:, i * W:(i + 1) * W]), f"frame {i}: identical to strip cell")
    al = a[..., 3]
    border = np.concatenate([al[0], al[:, 0], al[:, -1]])
    check(border.max() == 0, f"frame {i}: top/left/right edges fully transparent")
    check((al == 0).mean() > 0.5, f"frame {i}: background transparent ({(al == 0).mean():.0%} of pixels alpha=0)")
    rows = np.where((al > 24).any(1))[0]
    check(rows.max() == BASE, f"frame {i}: lowest solid pixel on baseline y={rows.max()}")
    check(al[BASE + 1:].max() <= 24, f"frame {i}: nothing solid below baseline")
    cols = np.where((al > 24).any(0))[0]
    print(f"     frame {i}: content x {cols.min()}-{cols.max()}  y {rows.min()}-{rows.max()}  centre x {(cols.min() + cols.max()) / 2}")
if FEET_ROW is not None:
    for i in range(1, N):
        check(np.array_equal(frames[i][FEET_ROW:], frames[0][FEET_ROW:]), f"frame {i}: legs/feet rows y>={FEET_ROW} pixel-identical to frame 0 (no sliding)")
    diffs = [int((np.abs(frames[i].astype(int) - frames[0].astype(int)).sum(2) > 0).sum()) for i in range(N)]
    print(f"     changed pixels vs frame 0: {diffs}")
print("ALL CHECKS PASSED" if ok else "SOME CHECKS FAILED")
