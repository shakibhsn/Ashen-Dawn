"""DEAD ZONE - weapon-arm sprites at the exact requested sizes (pistol 28x10, SMG 36x10, shotgun 48x10, rifle 56x10).

One arm (shoulder -> sleeve -> fist) cut from your Shoot drawing is used for all four weapons; the guns come from
your sheet's weapon-arm row and are placed in the fist with the same grip offset your sheet uses.
Built at 2x (body-frame resolution) and downscaled to the exact 1x game size.

usage: python3 build_weapon_arms_v2.py <sheet.png> <labels.npy> <components.json> <out_dir>
"""
import sys, os, json
import numpy as np, cv2
from PIL import Image, ImageDraw

_a = sys.argv[1:5]
HERE = os.path.dirname(os.path.abspath(__file__))
sys.argv = [os.path.join(HERE, "build_set2.py")] + _a[:3] + ["/tmp/_unused"]
__file__ = os.path.join(HERE, "build_set2.py")
exec(open(__file__).read().split("report = {}")[0])            # comp, prep, scale, keep_main, remove_gun, is_skin ...
OUT = _a[3]

TARGETS = {"pistol": (28, 10), "smg": (36, 10), "shotgun": (48, 10), "rifle": (56, 10)}   # 1x game size
GUN_SRC = {"smg": 54, "shotgun": 60, "rifle": "67L"}
MAG_KEEP = {"smg": 0.62, "rifle": 0.6}                    # fraction of gun height kept (magazine shortened)                                       # sheet weapon-arm drawings
ARM_POLY = [(39, 51), (72, 50), (80, 33), (118, 33), (118, 68), (72, 66), (39, 66)]       # in scaled Shoot-34 coords
OUTL = np.array([26, 18, 20], np.uint8)

def region(arr, poly):
    m = Image.new("L", (arr.shape[1], arr.shape[0]), 0); ImageDraw.Draw(m).polygon(poly, fill=255)
    inside = np.asarray(m) > 0
    out = arr.copy(); out[~inside] = 0
    # re-ink where the cut went through drawn pixels (shoulder end, under the chin)
    cut_px = (~inside) & (arr[..., 3] > 40)
    edge = inside & (out[..., 3] > 40) & (cv2.dilate(cut_px.astype(np.uint8), np.ones((3, 3), np.uint8)) > 0)
    out[edge, :3] = OUTL; out[edge, 3] = 255
    return out

# --- the arm, with its own pistol and without it (same coordinates)
full = np.asarray(prep(34)).copy()
a = comp(34); a, _ = remove_gun(a, GUN_POLYS[34], False, HARD_POLYS[34]); a = keep_main(a)
s_ = scale(a); nogun = np.zeros_like(full); ng = np.asarray(s_.crop(s_.getbbox()))
nogun[:ng.shape[0], :ng.shape[1]] = ng
arm_pistol = region(full, ARM_POLY)
arm_bare = region(nogun, ARM_POLY)
hand = is_skin(arm_bare) & (arm_bare[..., 3] > 0)
_n, _lab, _st, _ = cv2.connectedComponentsWithStats(hand.astype(np.uint8), 8)   # the fist = biggest skin blob
hand = _lab == 1 + int(np.argmax(_st[1:, cv2.CC_STAT_AREA]))
hy, hx = np.where(hand); HAND_BOX = (hx.min(), hy.min(), hx.max(), hy.max())

def sheet_arm(k):
    if isinstance(k, str):
        a = comp(67); cols = (a[:, :, 3] > 40).sum(0); mid = len(cols) // 2
        lo = mid - 25 + int(np.argmin(cols[mid - 25: mid + 25])); a = a[:, :lo].copy()
    else:
        a = comp(k)
    s = scale(a); return np.asarray(s.crop(s.getbbox())).copy()

def extract_gun(k):
    a = sheet_arm(k)
    r, g, b = [a[..., i].astype(int) for i in range(3)]
    skin = is_skin(a); maroon = (r > g + 35) & (r > b + 15) & ~skin
    xx = np.arange(a.shape[1])[None, :].repeat(a.shape[0], 0)
    sy, sx = np.where(skin); sbox = (sx.min(), sy.min(), sx.max(), sy.max())
    gun = (a[..., 3] > 0) & ~skin & ~maroon & (xx > sbox[0] - 2)
    core = cv2.erode(gun.astype(np.uint8), np.ones((3, 3), np.uint8))           # drop thin hand/sleeve outlines
    n, lab, st, _ = cv2.connectedComponentsWithStats(core, 8)
    core = lab == 1 + int(np.argmax(st[1:, cv2.CC_STAT_AREA]))
    gm = (cv2.dilate(core.astype(np.uint8), np.ones((5, 5), np.uint8)) > 0) & gun
    out = np.zeros_like(a); out[gm] = a[gm]
    ys, xs = np.where(gm)
    return out[ys.min():ys.max() + 1, xs.min():xs.max() + 1], (xs.min() - sbox[0], ys.min() - sbox[1])

def compose(name):
    if name == "pistol":
        return arm_pistol
    gun, (gdx, gdy) = extract_gun(GUN_SRC[name])
    H0, W0 = arm_bare.shape[:2]
    gx, gy = HAND_BOX[0] + gdx, HAND_BOX[1] + gdy
    padR = max(0, gx + gun.shape[1] - W0) + 2; padT = max(0, -gy) + 2; padB = max(0, gy + gun.shape[0] - H0) + 2
    canvas = Image.new("RGBA", (W0 + padR, H0 + padT + padB), (0, 0, 0, 0))
    canvas.alpha_composite(Image.fromarray(gun, "RGBA"), (gx, gy + padT))           # gun behind ...
    canvas.alpha_composite(Image.fromarray(arm_bare, "RGBA"), (0, padT))            # ... fist wraps the grip
    return np.asarray(canvas)

def crop_content(arr):
    ys, xs = np.where(arr[..., 3] > 0); return arr[ys.min():ys.max() + 1, xs.min():xs.max() + 1], (xs.min(), ys.min())

# --- one arm scale for all four, set by the pistol fitting exactly 28x10 (shoulder to muzzle)
pist, _ = crop_content(arm_pistol)
K = min(2 * TARGETS["pistol"][0] / pist.shape[1], 2 * TARGETS["pistol"][1] / pist.shape[0])
print("arm scale vs body:", round(K, 3))

def rs(arr, k):
    im = Image.fromarray(arr, "RGBA").convert("RGBa")
    im = im.resize((max(1, round(arr.shape[1] * k)), max(1, round(arr.shape[0] * k))), Image.LANCZOS).convert("RGBA")
    a = np.asarray(im).copy(); a[a[..., 3] < 10] = 0; return a

bare_c, bare_off = crop_content(arm_bare)
ARM2 = rs(bare_c, K)
hb = ((HAND_BOX[0] - bare_off[0]) * K, (HAND_BOX[1] - bare_off[1]) * K, (HAND_BOX[2] - bare_off[0]) * K, (HAND_BOX[3] - bare_off[1]) * K)

def build2x(name, W2, H2):
    canvas = Image.new("RGBA", (W2, H2), (0, 0, 0, 0))
    if name == "pistol":
        p2 = rs(pist, K); canvas.alpha_composite(Image.fromarray(p2, "RGBA"), (0, H2 - p2.shape[0])); return np.asarray(canvas), 1.0
    gun, _ = extract_gun(GUN_SRC[name])
    keep = MAG_KEEP.get(name)
    if keep:                                                          # shorten a tall magazine so the gun can be long
        cut_y = int(round(gun.shape[0] * keep)); gun = gun[:cut_y].copy()
        al = gun[..., 3] > 40; last = np.where(al.any(1))[0].max()
        gun[last, al[last]] = np.r_[OUTL, 255]
    arm_y = H2 - ARM2.shape[0]
    gx0 = int(round(hb[0] + 0.35 * (hb[2] - hb[0])))                  # gun's rear sits inside the fist
    g = min((W2 - gx0) / gun.shape[1], H2 / gun.shape[0])
    g2 = rs(gun, g)
    gy = max(0, int(round(arm_y + hb[1] - 0.55 * g2.shape[0])))       # barrel above the knuckles, grip in the fist
    gy = min(gy, H2 - g2.shape[0])
    canvas.alpha_composite(Image.fromarray(g2, "RGBA"), (gx0, gy))
    canvas.alpha_composite(Image.fromarray(ARM2, "RGBA"), (0, arm_y))
    return np.asarray(canvas), g

def shoulder_and_muzzle(arr):
    """Pivot = middle of the sleeve at the shoulder end; muzzle = tip of the barrel (rightmost gun pixels)."""
    al = arr[..., 3] > 60; ys, xs = np.where(al)
    left = xs.min(); col = np.where(al[:, left:left + 3].any(1))[0]
    pivot = (float(left), float((col.min() + col.max()) / 2))
    right = xs.max(); rc = np.where(al[:, right - 1:right + 1].any(1))[0]
    return pivot, (float(right), float((rc.min() + rc.max()) / 2))

os.makedirs(OUT, exist_ok=True)
meta_all = {}
for name, (tw, th) in TARGETS.items():
    W2, H2 = tw * 2, th * 2
    arr2, gscale = build2x(name, W2, H2)
    arr2 = arr2.copy(); arr2[arr2[..., 3] < 10] = 0; big = Image.fromarray(arr2, "RGBA"); kx = gscale; k_h = K
    small = big.convert("RGBa").resize((tw, th), Image.LANCZOS).convert("RGBA")
    arr1 = np.asarray(small).copy(); arr1[arr1[..., 3] < 10] = 0; small = Image.fromarray(arr1, "RGBA")
    piv2, muz2 = shoulder_and_muzzle(arr2)
    d = os.path.join(OUT, name); os.makedirs(d, exist_ok=True)
    small.save(os.path.join(d, f"arm_{name}.png"))
    big.save(os.path.join(d, f"arm_{name}@2x.png"))
    meta = {
        "weapon": name, "facing": "right",
        "image": f"arm_{name}.png", "size": [tw, th],
        "image_2x": f"arm_{name}@2x.png", "size_2x": [W2, H2],
        "shoulder_pivot": {"x": round(piv2[0] / 2, 2), "y": round(piv2[1] / 2, 2)},
        "muzzle": {"x": round(muz2[0] / 2, 2), "y": round(muz2[1] / 2, 2)},
        "shoulder_pivot_2x": {"x": piv2[0], "y": piv2[1]},
        "muzzle_2x": {"x": muz2[0], "y": muz2[1]},
        "muzzle_from_pivot": {"dx": round((muz2[0] - piv2[0]) / 2, 2), "dy": round((muz2[1] - piv2[1]) / 2, 2)},
        "rotation": {"pivot": "shoulder_pivot", "suggested_range_deg": [-60, 60],
                     "note": "rotate the image around shoulder_pivot; the muzzle follows: "
                             "mx = px + dx*cos(a) - dy*sin(a), my = py + dx*sin(a) + dy*cos(a)"},
        "arm_scale_vs_body": round(k_h, 3),
        "gun_scale_vs_body": round(kx, 3),
        "source": "arm: your Shoot drawing; gun: " + ("same drawing" if name == "pistol" else f"your sheet weapon-arm component {GUN_SRC[name]}"),
    }
    json.dump(meta, open(os.path.join(d, f"arm_{name}.json"), "w"), indent=2)
    meta_all[name] = meta

json.dump({"weapon_arms": meta_all,
           "body_attachment": {"note": "put shoulder_pivot on the player's front shoulder. In the 48x72 Shoot frames that is "
                                        "about (22, 29); hide the body's own aiming arm stub under it."}},
          open(os.path.join(OUT, "weapon_arms.json"), "w"), indent=2)
print(json.dumps({n: [m["size"], m["shoulder_pivot"], m["muzzle"], m["gun_scale_vs_body"]] for n, m in meta_all.items()}))
