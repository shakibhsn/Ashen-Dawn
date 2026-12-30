"""DEAD ZONE - Walk, Run, Jump, Shoot, Reload, Melee, Hurt, Death (96x144 each) from the approved art.

Shares the scale, baseline and cut-out code of build_optB.py.
usage: python3 build_set2.py <sheet.png> <labels.npy> <components.json> <out_dir>
"""
import sys, os, json
import numpy as np, cv2
from PIL import Image, ImageDraw

_args = sys.argv[1:5]
sys.argv = [sys.argv[0]] + _args[:3] + ["/tmp/_unused"]
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), "build_optB.py")).read().split("os.makedirs(OUT, exist_ok=True)")[0])
OUT = _args[3]
W, H = 96, 144
SS = 4

# ----------------------------------------------------------------- helpers
def prep(k):
    a = comp(k)
    if k == 36: a, _ = split_slash(a)
    a = keep_main(a, 0.2 if isinstance(k, str) else 0.04)
    return despeckle(scale(a)).crop(despeckle(scale(a)).getbbox())

def put(im, ax, dx=0):
    """Paste a cropped sprite so that its anchor x lands on 48+dx and its lowest solid pixel on y=142."""
    al = np.asarray(im)[..., 3] > 24
    ys = np.where(al.any(1))[0]
    ox, oy = round(W / 2 + dx - ax), BASE_Y - ys.max()
    P_ = 200
    big = Image.new("RGBA", (W + 2 * P_, H + 2 * P_), (0, 0, 0, 0)); big.alpha_composite(im, (ox + P_, oy + P_))
    c = big.crop((P_, P_, P_ + W, P_ + H))
    arr = np.asarray(c).copy()
    for sl in (np.s_[:, 0], np.s_[:, -1], np.s_[0, :]):            # soft anti-alias fringe touching the cell edge
        e = arr[sl]
        if e[..., 3].max() <= 48: e[...] = 0; arr[sl] = e
    al_ = arr[..., 3] > 0
    for _ in range(3):                                               # nudge off an edge if the other side has room
        if al_[:, -1].any() and not al_[:, :2].any(): arr = np.roll(arr, -1, 1); al_ = arr[..., 3] > 0
        elif al_[:, 0].any() and not al_[:, -2:].any(): arr = np.roll(arr, 1, 1); al_ = arr[..., 3] > 0
    c = Image.fromarray(arr, "RGBA")
    lost = (np.asarray(im)[..., 3] > 24).sum() - (np.asarray(c)[..., 3] > 24).sum()
    return c, lost

def centroid_x(im):
    w = np.asarray(im)[..., 3].astype(float); return (w.sum(0) * np.arange(w.shape[1])).sum() / w.sum()

def feet_x(im, rows=10):
    al = np.asarray(im)[..., 3] > 24; ys = np.where(al.any(1))[0]
    xs = np.where(al[ys.max() - rows:ys.max() + 1].any(0))[0]; return (xs.min() + xs.max()) / 2

def bbox_x(im):
    xs = np.where((np.asarray(im)[..., 3] > 24).any(0))[0]; return (xs.min() + xs.max()) / 2

def fit(im, anchor="centroid", dx=0):
    """Place with the requested anchor; if it would clip, fall back to centring the bounding box."""
    ax = {"centroid": centroid_x, "feet": feet_x, "bbox": bbox_x}[anchor](im)
    c, lost = put(im, ax, dx)
    if lost > 0:
        c, lost = put(im, bbox_x(im), 0)
    return c, lost

def cut(frame, poly, keep_skin, outline=True):
    """Remove pixels inside poly (frame coords). keep_skin: spare skin pixels (hands). Re-ink the cut edge."""
    a = np.asarray(frame).copy()
    m = Image.new("L", (W, H), 0); ImageDraw.Draw(m).polygon(poly, fill=255); region = np.asarray(m) > 0
    kill = region & (a[..., 3] > 0)
    if keep_skin: kill &= ~is_skin(a)
    a[kill] = 0
    if outline:
        edge = (a[..., 3] > 40) & (cv2.dilate(kill.astype(np.uint8), np.ones((3, 3), np.uint8)) > 0)
        a[edge, :3] = OUTLINE
    a = np.asarray(keep_main(a, 0.02)).copy()
    return Image.fromarray(a, "RGBA")

def warp_upper(frame, dx_px, dy_px, y_fixed=112, y_full=70):
    """Move the upper body by (dx,dy) frame px with a smooth falloff to zero at y_fixed (legs locked)."""
    P = np.asarray(frame.convert("RGBa").resize((W * SS, H * SS), Image.LANCZOS)).astype(np.float32)
    y = np.arange(H * SS, dtype=np.float32) / SS
    t = np.clip((y_fixed - y) / (y_fixed - y_full), 0, 1); w = t * t * (3 - 2 * t)
    map_x = np.arange(W * SS, dtype=np.float32)[None, :] - (dx_px * w * SS)[:, None]
    map_y = (np.arange(H * SS, dtype=np.float32) - dy_px * w * SS)[:, None].repeat(W * SS, 1)
    map_x = np.ascontiguousarray(map_x.astype(np.float32)); map_y = np.ascontiguousarray(map_y.astype(np.float32))
    out = cv2.remap(P, map_x, map_y, cv2.INTER_CUBIC, borderMode=cv2.BORDER_CONSTANT, borderValue=0)
    img = Image.fromarray(np.clip(out, 0, 255).astype(np.uint8), "RGBa").resize((W, H), Image.LANCZOS).convert("RGBA")
    arr = np.asarray(img).copy(); arr[arr[..., 3] < 8] = 0
    arr[y_fixed:] = np.asarray(frame)[y_fixed:]                     # legs/feet pixel-identical to the source frame
    return Image.fromarray(arr, "RGBA")

def rotate_about(im, deg, pivot):
    """Rotate a cropped sprite (SS supersampled) by deg (negative = clockwise) about pivot; returns cropped."""
    big = im.convert("RGBa").resize((im.width * SS, im.height * SS), Image.LANCZOS)
    pad = max(big.size)
    canvas = Image.new("RGBa", (big.width + 2 * pad, big.height + 2 * pad), (0, 0, 0, 0)); canvas.paste(big, (pad, pad))
    c = (pivot[0] * SS + pad, pivot[1] * SS + pad)
    r = canvas.rotate(deg, resample=Image.BICUBIC, center=c)
    r = r.crop(r.getbbox()); r = r.resize((max(1, round(r.width / SS)), max(1, round(r.height / SS))), Image.LANCZOS).convert("RGBA")
    arr = np.asarray(r).copy(); arr[arr[..., 3] < 8] = 0
    return Image.fromarray(arr, "RGBA").crop(Image.fromarray(arr, "RGBA").getbbox())

def write(name, frames, durations, notes, extra_frame_meta=None, loop=True, extra=None):
    d = os.path.join(OUT, name); os.makedirs(os.path.join(d, "frames"), exist_ok=True)
    for i, f in enumerate(frames): f.save(os.path.join(d, "frames", f"{name}_{i:02d}.png"))
    strip = Image.new("RGBA", (W * len(frames), H), (0, 0, 0, 0))
    for i, f in enumerate(frames): strip.paste(f, (i * W, 0))
    strip.save(os.path.join(d, f"player_{name}_strip.png"))
    fm = []
    for i in range(len(frames)):
        e = {"index": i, "name": f"{name}_{i:02d}", "x": i * W, "y": 0, "width": W, "height": H, "duration_ms": durations[i]}
        if extra_frame_meta: e.update(extra_frame_meta[i])
        fm.append(e)
    atlas = {"image": f"player_{name}_strip.png", "animation": name, "loop": loop, "frame_count": len(frames),
             "frame_width": W, "frame_height": H, "strip_size": [W * len(frames), H], "facing": "right",
             "baseline_y": BASE_Y, "anchor": {"x": W // 2, "y": BASE_Y}, "display_scale": 0.5, "display_size": [W // 2, H // 2],
             "hitbox_display": {"width": 30, "height": 66, "note": "unchanged; bottom-centre of hitbox = anchor"},
             "frames": fm, "notes": notes}
    if extra: atlas.update(extra)
    json.dump(atlas, open(os.path.join(d, f"player_{name}_atlas.json"), "w"), indent=2)
    Z = 3
    pv = Image.new("RGBA", (W * Z * len(frames) + 12 * (len(frames) - 1), H * Z + 4), (30, 30, 38, 255))
    for i, f in enumerate(frames):
        c = checker(W, H); c.alpha_composite(f); pv.alpha_composite(c.resize((W * Z, H * Z), Image.NEAREST), (i * (W * Z + 12), 0))
    dr = ImageDraw.Draw(pv); dr.line([0, BASE_Y * Z + 2, pv.width, BASE_Y * Z + 2], fill=(214, 62, 72, 255), width=2)
    if extra_frame_meta and "weapon_socket" in extra_frame_meta[0]:
        for i, m in enumerate(extra_frame_meta):
            x, y = m["weapon_socket"]["x"] * Z + i * (W * Z + 12), m["weapon_socket"]["y"] * Z
            dr.ellipse([x - 5, y - 5, x + 5, y + 5], outline=(70, 220, 255, 255), width=2)
    pv.convert("RGB").save(os.path.join(d, f"player_{name}_preview.png"))
    g = []
    for f in frames:
        c = checker(W, H); c.alpha_composite(f); g.append(c.resize((W * 3, H * 3), Image.NEAREST).convert("P", palette=Image.ADAPTIVE))
    g[0].save(os.path.join(d, f"player_{name}_preview.gif"), save_all=True, append_images=g[1:], duration=durations, loop=0)
    return [lost for lost in []]

report = {}
def build(name, ids, anchor, durations, notes, dxs=None, loop=True):
    out, lost = [], []
    for i, k in enumerate(ids):
        f, l = fit(prep(k), anchor, (dxs or [0] * len(ids))[i]); out.append(f); lost.append(int(l))
    report[name] = {"source_components": [str(k) for k in ids], "clipped_pixels": lost}
    return out

# ----------------------------------------------------------------- 1 WALK
walk = build("walk", [17, 11, 7, 5, 8, 9], "centroid", [110] * 6, "")
write("walk", walk, [110] * 6, "Six-frame walk cycle from the approved art; lowest foot pixel on y=142 in every frame (ground contact).")

# ----------------------------------------------------------------- 2 RUN
run = build("run", [20, 19, 18, 12, 13, 6], "centroid", [80] * 6, "")
write("run", run, [80] * 6, "Six-frame run cycle with forward lean; your sheet's 7th run drawing (near-duplicate of the 6th) is not used.")

# ----------------------------------------------------------------- 3 JUMP  (rising, peak, falling)
jump = build("jump", [37, 25, 28], "centroid", [120, 160, 120], "")
write("jump", jump, [120, 160, 120],
      "Rising (knees tucked, push-off), peak (airborne), falling (leg reaching down). Feet sit on y=142 in every frame; "
      "the game's jump physics supplies the height, so the sprite never double-moves.", loop=False,
      extra_frame_meta=[{"phase": "rising"}, {"phase": "peak"}, {"phase": "falling"}])

# ----------------------------------------------------------------- 4 SHOOT (no gun, no aiming forearm; 2-frame recoil)
base, _ = fit(prep(34), "feet")
# remove the aiming forearm + hand from the cuff outward; the separate weapon arm attaches at the socket
shoot0 = cut(base, [(64, 57), (70, 54.5), (76, 48), (96, 48), (96, 76), (64, 76)], keep_skin=False)
sx = round(W / 2 - feet_x(shoot0))
shoot0 = Image.fromarray(np.roll(np.asarray(shoot0), sx, axis=1), "RGBA")
SOCKET = (64 + sx, 63)
shoot0 = warp_upper(shoot0, 0, 0)                                   # same resampling path as the recoil frame
shoot1 = warp_upper(shoot0, -1.6, -0.4)                              # recoil: upper body kicks back and up, legs locked
socks = [{"weapon_socket": {"x": SOCKET[0], "y": SOCKET[1]}},
         {"weapon_socket": {"x": round(SOCKET[0] - 1.6, 1), "y": round(SOCKET[1] - 0.4, 1)}}]
write("shoot", [shoot0, shoot1], [70, 90],
      "Body has no gun and no aiming forearm: draw the weapon-arm sprite with its shoulder_pivot on weapon_socket. "
      "Frame 0 = aim, frame 1 = recoil (upper body 1.6 px back, 0.4 px up; legs pixel-identical).",
      extra_frame_meta=socks, loop=False)

# ----------------------------------------------------------------- 5 RELOAD (feet-anchored so the stance does not drift)
reload_ = build("reload", [29, 30, 27, 26], "feet", [150, 150, 150, 150], "")
write("reload", reload_, [150] * 4,
      "Four-frame reload from the approved art, frames aligned on the feet. The pistol stays in hand here: it is the object "
      "being reloaded and sits over the jacket and jeans (removing it left a smear). Hide the weapon-arm sprite while this plays.",
      loop=False)

# ----------------------------------------------------------------- 6 MELEE (anticipation, strike, follow-through, recovery)
m = build("melee", [32, 33, 36, 31], "feet", [120, 70, 90, 140], "")
m[1] = cut(m[1], [(64, 84), (70, 81.5), (97, 99), (97, 108), (89, 108), (62, 90)], keep_skin=True)
m[3] = cut(m[3], [(64, 74), (76, 72.5), (96, 73), (96, 91), (70, 91), (64, 89)], keep_skin=True)
write("melee", m, [120, 70, 90, 140],
      "Anticipation (fist cocked), strike (downward swipe), follow-through (arm thrown through), recovery (settle). "
      "Empty-handed to match the no-weapon rule; draw fx/fx_melee_slash.png on the strike/follow-through frames.",
      loop=False, extra_frame_meta=[{"phase": "anticipation"}, {"phase": "strike", "hit_active": True},
                                    {"phase": "follow_through", "hit_active": True}, {"phase": "recovery"}])

# ----------------------------------------------------------------- 7 HURT (short backward movement)
hurt = build("hurt", [42, 41], "feet", [90, 140], "", dxs=[0, -3])
write("hurt", hurt, [90, 140],
      "Impact flinch, then knocked back: frame 1 is drawn 3 px further back (left) inside the cell. "
      "If you also move the entity, use root_motion_x and keep the sprite offset in mind.", loop=False,
      extra_frame_meta=[{"root_motion_x": 0}, {"root_motion_x": -3}])

# ----------------------------------------------------------------- 8 DEATH (must fit 96x144)
ids = [47, 48, 49, 51, 52, "58R"]
dfr, lost = [], []
for i, k in enumerate(ids):
    f, l = fit(prep(k), "bbox" if i >= 4 else "feet"); dfr.append(f); lost.append(int(l))
report["death"] = {"source_components": [str(k) for k in ids], "clipped_pixels": lost}
write("death", dfr, [110, 110, 120, 150, 220, 600],
      "Stagger, buckle, buckle further, bend, drop to knees, final face-down ground pose (hold the last frame). "
      "All 96x144 on y=142. Your sheet's first lying pose is wider than 96 at the shared scale, so it is not used.",
      loop=False)

json.dump(report, open(os.path.join(OUT, "_report.json"), "w"), indent=1)
print(json.dumps(report))
