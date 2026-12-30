"""DEAD ZONE - Player IDLE (4 frames) from the approved master pose.

Every frame is the master pose (sheet Idle frame 1). Only the upper body moves: a smooth vertical
displacement field that is 0 at the knees and rises to a full 'breath' offset at the chest and head.
Legs and feet are pixel-identical in every frame, so they cannot slide.

usage: python3 build_idle.py <sheet.png> <labels.npy> <components.json> <out_dir>
"""
import sys, os, json
import numpy as np, cv2
from PIL import Image, ImageDraw

sys.argv = [sys.argv[0]] + sys.argv[1:4] + ["/tmp/_unused"] + sys.argv[4:]
src = open(os.path.join(os.path.dirname(__file__), "build_optB.py")).read().split("os.makedirs(OUT, exist_ok=True)")[0]
exec(src)                                   # comp(), keep_main(), S, BASE_Y, checker() from the main pipeline
OUT = sys.argv[5]

SS = 4                                      # supersample factor for smooth sub-pixel motion
W, H = 96, 144
BREATH = [0.0, 0.6, 1.2, 0.45]               # downward settle of chest/head in frame px (exhale -> inhale cycle)
SHOULDER = [0.0, 0.25, 0.5, 0.15]           # extra lift on the shoulders/arms band (reads as breathing in)
Y_FIXED, Y_FULL = 112, 62                   # below Y_FIXED nothing moves; above Y_FULL the full offset applies
DUR = [260, 200, 260, 200]                  # ms per frame (slight hold at the extremes)

# ---- master pose rendered once at SS x, placed exactly like idle frame 0 of the package
a = keep_main(comp(15))
im = Image.fromarray(a, "RGBA").convert("RGBa")
big = im.resize((round(im.width * S * SS), round(im.height * S * SS)), Image.LANCZOS)
bb = big.getbbox(); big = big.crop(bb)
al = np.asarray(big.convert("RGBA"))[..., 3].astype(float)
cx = (al.sum(0) * np.arange(al.shape[1])).sum() / al.sum()
ys = np.where((al > 24).any(1))[0]
ox, oy = round(W * SS / 2 - cx), (BASE_Y * SS + SS - 1) - ys.max()   # lowest pixel fills 1x row y=142
canvas = Image.new("RGBa", (W * SS, H * SS), (0, 0, 0, 0)); canvas.paste(big, (ox, oy))
P = np.asarray(canvas).astype(np.float32)   # premultiplied RGBA at SS x

def smooth(t): t = np.clip(t, 0, 1); return t * t * (3 - 2 * t)

def frame(breath, shoulder):
    y = np.arange(H * SS, dtype=np.float32) / SS
    w = smooth((Y_FIXED - y) / (Y_FIXED - Y_FULL))                       # 0 at knees -> 1 at chest
    band = np.exp(-((y - 66) / 9.0) ** 2)                                 # shoulder band
    dy = breath * w - shoulder * band                                     # +down, -up (frame px)
    map_y = (np.arange(H * SS, dtype=np.float32) - dy * SS)[:, None].repeat(W * SS, 1)
    map_x = np.arange(W * SS, dtype=np.float32)[None, :].repeat(H * SS, 0)
    out = cv2.remap(P, map_x, map_y, cv2.INTER_CUBIC, borderMode=cv2.BORDER_CONSTANT, borderValue=0)
    out = np.clip(out, 0, 255).astype(np.uint8)
    img = Image.fromarray(out, "RGBa").resize((W, H), Image.LANCZOS).convert("RGBA")
    arr = np.asarray(img).copy(); arr[arr[..., 3] < 8] = 0
    return arr

frames = [frame(b, s) for b, s in zip(BREATH, SHOULDER)]
# lock the legs: copy the exact rows below the fixed line from frame 0 into every frame
lock = int(np.ceil(Y_FIXED))
for f in frames[1:]: f[lock:] = frames[0][lock:]

os.makedirs(os.path.join(OUT, "frames"), exist_ok=True)
for i, f in enumerate(frames): Image.fromarray(f, "RGBA").save(os.path.join(OUT, "frames", f"idle_{i:02d}.png"))
strip = np.concatenate(frames, axis=1)
Image.fromarray(strip, "RGBA").save(os.path.join(OUT, "player_idle_strip.png"))

atlas = {
    "image": "player_idle_strip.png", "animation": "idle", "loop": True,
    "frame_count": 4, "frame_width": W, "frame_height": H, "strip_size": [W * 4, H],
    "facing": "right", "baseline_y": BASE_Y, "anchor": {"x": W // 2, "y": BASE_Y},
    "display_scale": 0.5, "display_size": [W // 2, H // 2],
    "hitbox_display": {"width": 30, "height": 66, "note": "unchanged; bottom-centre of hitbox = anchor"},
    "frames": [{"index": i, "name": f"idle_{i:02d}", "x": i * W, "y": 0, "width": W, "height": H,
                "duration_ms": DUR[i], "chest_offset_px": BREATH[i]} for i in range(4)],
    "notes": "Built from the approved master pose. Upper body breathes (max 1.2 px at 96x144 = 0.6 px in game); "
             "rows y>=112 (legs, feet) are pixel-identical in all frames.",
}
json.dump(atlas, open(os.path.join(OUT, "player_idle_atlas.json"), "w"), indent=2)

# previews: 4x frames with baseline + difference view, and a looping GIF
Z = 4
pv = Image.new("RGBA", (W * Z * 4 + 3 * 16, H * Z + 4), (30, 30, 38, 255))
for i, f in enumerate(frames):
    c = checker(W, H); c.alpha_composite(Image.fromarray(f, "RGBA"))
    pv.alpha_composite(c.resize((W * Z, H * Z), Image.NEAREST), (i * (W * Z + 16), 0))
d = ImageDraw.Draw(pv); d.line([0, BASE_Y * Z + 2, pv.width, BASE_Y * Z + 2], fill=(214, 62, 72, 255), width=2)
pv.convert("RGB").save(os.path.join(OUT, "player_idle_preview.png"))
g = []
for f in frames:
    c = checker(W, H); c.alpha_composite(Image.fromarray(f, "RGBA"))
    g.append(c.resize((W * 3, H * 3), Image.NEAREST).convert("P", palette=Image.ADAPTIVE))
g[0].save(os.path.join(OUT, "player_idle_preview.gif"), save_all=True, append_images=g[1:], duration=DUR, loop=0)
print("built")
