"""Previews + validation for the weapon-arm sprites.
usage: python3 arms_preview_validate.py <arms_dir> <shoot_frame_png>"""
import sys, os, json, math
import numpy as np
from PIL import Image, ImageDraw, ImageFont

D, SHOOT = sys.argv[1], sys.argv[2]
F = "/usr/share/fonts/truetype/dejavu/"
fB = ImageFont.truetype(F + "DejaVuSans-Bold.ttf", 20); fR = ImageFont.truetype(F + "DejaVuSans.ttf", 14)
names = ["pistol", "smg", "shotgun", "rifle"]
EXPECT = {"pistol": (28, 10), "smg": (36, 10), "shotgun": (48, 10), "rifle": (56, 10)}
SHOULDER_DISPLAY = (22, 29)      # front shoulder in the 48x72 Shoot frame
ok = True
lines = []
def check(c, m):
    global ok; ok &= bool(c); lines.append(("PASS " if c else "FAIL ") + m)

def checker(w, h, sz):
    c = Image.new("RGBA", (w, h), (58, 58, 68, 255)); d = ImageDraw.Draw(c)
    for y in range(0, h, sz):
        for x in range(0, w, sz):
            if (x // sz + y // sz) % 2: d.rectangle([x, y, x + sz - 1, y + sz - 1], fill=(46, 46, 54, 255))
    return c

metas = {}
for n in names:
    m = json.load(open(os.path.join(D, n, f"arm_{n}.json"))); metas[n] = m
    for key, scale in (("image", 1), ("image_2x", 2)):
        im = Image.open(os.path.join(D, n, m[key])); a = np.asarray(im)
        w, h = EXPECT[n][0] * scale, EXPECT[n][1] * scale
        check(im.size == (w, h), f"{m[key]}: size {im.size} == {(w, h)}")
        check(im.mode == "RGBA", f"{m[key]}: RGBA")
        check((a[..., 3] == 0).mean() > 0.2 and a[0, -1, 3] == 0 and a[-1, -1, 3] == 0, f"{m[key]}: transparent background ({(a[..., 3] == 0).mean():.0%} clear)")
        pv = m["shoulder_pivot" if scale == 1 else "shoulder_pivot_2x"]; mz = m["muzzle" if scale == 1 else "muzzle_2x"]
        check(0 <= pv["x"] < w and 0 <= pv["y"] < h, f"{m[key]}: shoulder pivot ({pv['x']}, {pv['y']}) inside image")
        check(0 <= mz["x"] < w and 0 <= mz["y"] < h, f"{m[key]}: muzzle ({mz['x']}, {mz['y']}) inside image")
        check(a[int(round(pv["y"])), min(int(pv["x"]) + 1, w - 1), 3] > 0, f"{m[key]}: pivot sits on the sleeve")
        check(a[int(round(mz["y"])), int(mz["x"]), 3] > 0 or a[int(round(mz["y"])), max(0, int(mz["x"]) - 1), 3] > 0, f"{m[key]}: muzzle sits on the barrel tip")
        check(mz["x"] > pv["x"], f"{m[key]}: muzzle is right of the pivot (points right)")

# rotation check: rotate around the pivot and confirm the formula in the JSON predicts the barrel tip
for n in names:
    m = metas[n]; im = Image.open(os.path.join(D, n, m["image_2x"]))
    px, py = m["shoulder_pivot_2x"]["x"], m["shoulder_pivot_2x"]["y"]
    dx, dy = m["muzzle_2x"]["x"] - px, m["muzzle_2x"]["y"] - py
    worst = 0
    for deg in (-45, -20, 20, 45):
        pad = 120; c = Image.new("RGBA", (im.width + 2 * pad, im.height + 2 * pad)); c.alpha_composite(im, (pad, pad))
        r = c.rotate(-deg, resample=Image.BICUBIC, center=(px + pad, py + pad))     # +deg = clockwise on screen (y down)
        a = math.radians(deg)
        ex, ey = px + pad + dx * math.cos(a) - dy * math.sin(a), py + pad + dx * math.sin(a) + dy * math.cos(a)
        al = np.asarray(r)[..., 3] > 60; ys, xs = np.where(al)
        dist = np.sqrt((xs - ex) ** 2 + (ys - ey) ** 2).min()
        worst = max(worst, dist)
        pivot_stays = np.asarray(r)[int(py + pad), int(px + pad) + 1, 3] > 0
        check(pivot_stays, f"{n}: pivot stays attached at {deg:+d} deg")
    check(worst <= 2.5, f"{n}: JSON muzzle formula lands on the barrel at all test angles (max error {worst:.1f} px @2x)")

open(os.path.join(D, "validation_report.txt"), "w").write("\n".join(lines) + "\n" + ("ALL CHECKS PASSED" if ok else "SOME CHECKS FAILED") + "\n")
print("\n".join(l for l in lines if l.startswith("FAIL")) or "no failures"); print("ALL CHECKS PASSED" if ok else "SOME CHECKS FAILED")

# ---- preview 1: each arm at 12x (1x sprite) with pivot (cyan) and muzzle (red)
Z = 12
rows = []
for n in names:
    m = metas[n]; im = Image.open(os.path.join(D, n, m["image"]))
    c = checker(im.width * Z, im.height * Z, 12); c.alpha_composite(im.resize((im.width * Z, im.height * Z), Image.NEAREST))
    d = ImageDraw.Draw(c)
    for key, col in (("shoulder_pivot", (70, 220, 255)), ("muzzle", (255, 70, 70))):
        x, y = m[key]["x"] * Z + Z / 2 * (key == "muzzle"), m[key]["y"] * Z + Z / 2
        d.ellipse([x - 7, y - 7, x + 7, y + 7], outline=col, width=3)
    rows.append((n, m, c))
W = max(r[2].width for r in rows) + 260; H = sum(r[2].height + 40 for r in rows) + 80
S = Image.new("RGB", (W, H), (22, 22, 28)); d = ImageDraw.Draw(S)
d.text((20, 18), "WEAPON ARMS — exact game size, shown 12×", font=fB, fill=(236, 234, 240))
d.text((20, 46), "cyan = shoulder pivot (rotate here) · red = muzzle", font=fR, fill=(150, 150, 165))
y = 80
for n, m, c in rows:
    d.text((20, y + 8), f"{n.upper()}  {m['size'][0]}×{m['size'][1]}", font=fB, fill=(236, 234, 240))
    d.text((20, y + 36), f"pivot ({m['shoulder_pivot']['x']}, {m['shoulder_pivot']['y']})", font=fR, fill=(150, 150, 165))
    d.text((20, y + 56), f"muzzle ({m['muzzle']['x']}, {m['muzzle']['y']})", font=fR, fill=(150, 150, 165))
    S.paste(c.convert("RGB"), (240, y)); y += c.height + 40
S.save(os.path.join(D, "weapon_arms_preview.png"))

# ---- preview 2: aiming test on the Shoot body at game size (48x72), arms rotated around the pivot
body = Image.open(SHOOT).resize((48, 72), Image.LANCZOS)
angles = [-45, -20, 0, 20, 45]
Z2 = 5
cellw, cellh = 80, 72
S2 = Image.new("RGB", (60 + len(angles) * (cellw * Z2 + 10), 70 + len(names) * (cellh * Z2 + 10)), (22, 22, 28))
d2 = ImageDraw.Draw(S2)
d2.text((20, 14), "AIMING TEST — arms rotated around the shoulder pivot on the Shoot body (game size, 5×)", font=fB, fill=(236, 234, 240))
for j, deg in enumerate(angles):
    d2.text((60 + j * (cellw * Z2 + 10) + 10, 44), f"{deg:+d}°", font=fR, fill=(150, 150, 165))
for i, n in enumerate(names):
    m = metas[n]; arm = Image.open(os.path.join(D, n, m["image_2x"]))
    px, py = m["shoulder_pivot_2x"]["x"], m["shoulder_pivot_2x"]["y"]
    for j, deg in enumerate(angles):
        SS = 2
        cell = checker(cellw * SS, cellh * SS, 8)
        cell.alpha_composite(body.resize((48 * SS, 72 * SS), Image.NEAREST), (4 * SS, 0))
        pad = 160; c = Image.new("RGBA", (arm.width + 2 * pad, arm.height + 2 * pad)); c.alpha_composite(arm, (pad, pad))
        r = c.rotate(-deg, resample=Image.BICUBIC, center=(px + pad, py + pad))
        sx, sy = (SHOULDER_DISPLAY[0] + 4) * SS, SHOULDER_DISPLAY[1] * SS
        cell.alpha_composite(r, (int(sx - px - pad), int(sy - py - pad))) if sx - px - pad >= 0 else None
        if sx - px - pad < 0:
            big = Image.new("RGBA", (cell.width + 2 * pad, cell.height + 2 * pad)); big.alpha_composite(cell, (pad, pad))
            big.alpha_composite(r, (int(sx - px), int(sy - py))); cell = big.crop((pad, pad, pad + cell.width, pad + cell.height))
        a = math.radians(deg); mdx, mdy = m["muzzle_2x"]["x"] - px, m["muzzle_2x"]["y"] - py
        mx, my = sx + mdx * math.cos(a) - mdy * math.sin(a), sy + mdx * math.sin(a) + mdy * math.cos(a)
        dc = ImageDraw.Draw(cell); dc.ellipse([mx - 3, my - 3, mx + 3, my + 3], outline=(255, 70, 70), width=2)
        dc.ellipse([sx - 3, sy - 3, sx + 3, sy + 3], outline=(70, 220, 255), width=2)
        S2.paste(cell.resize((cellw * Z2, cellh * Z2), Image.NEAREST).convert("RGB"), (60 + j * (cellw * Z2 + 10), 70 + i * (cellh * Z2 + 10)))
    d2.text((8, 70 + i * (cellh * Z2 + 10) + 10), n[:3].upper(), font=fR, fill=(236, 234, 240))
S2.save(os.path.join(D, "weapon_arms_aiming_test.png"))
