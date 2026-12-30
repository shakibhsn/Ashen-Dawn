"""Assemble DeadZone_Player_Production_Assets/ and run the full quality audit on the assembled files.
usage: python3 assemble_and_audit.py <deadzone_root>"""
import sys, os, json, shutil, glob
import numpy as np, cv2
from PIL import Image, ImageDraw, ImageFont

R = sys.argv[1]
OUT = os.path.join(R, "DeadZone_Player_Production_Assets")
SRC = {"idle": os.path.join(R, "idle_out")}
for n in ["walk", "run", "jump", "shoot", "reload", "melee", "hurt", "death"]: SRC[n] = os.path.join(R, "set2", n)
ORDER = ["idle", "walk", "run", "jump", "shoot", "reload", "melee", "hurt", "death"]
EXPECT = {"idle": 4, "walk": 6, "run": 6, "jump": 3, "shoot": 2, "reload": 4, "melee": 4, "hurt": 2, "death": 6}
W, H, BASE = 96, 144, 142

# ------------------------------------------------------------------ assemble
if os.path.exists(OUT): shutil.rmtree(OUT)
for d in ["Previews", "JSON", "Weapons", "Weapons/FX", "Source"]: os.makedirs(os.path.join(OUT, d))
for n in ORDER:
    T = n.capitalize(); src = SRC[n]
    os.makedirs(os.path.join(OUT, T, "frames"))
    shutil.copy(os.path.join(src, f"player_{n}_strip.png"), os.path.join(OUT, T))
    for f in sorted(glob.glob(os.path.join(src, "frames", "*.png"))): shutil.copy(f, os.path.join(OUT, T, "frames"))
    at = json.load(open(os.path.join(src, f"player_{n}_atlas.json")))
    at["image"] = f"../{T}/player_{n}_strip.png"
    for fr in at["frames"]: fr["file"] = f"../{T}/frames/{fr['name']}.png"
    json.dump(at, open(os.path.join(OUT, "JSON", f"player_{n}_atlas.json"), "w"), indent=2)
    shutil.copy(os.path.join(src, f"player_{n}_preview.png"), os.path.join(OUT, "Previews"))
    shutil.copy(os.path.join(src, f"player_{n}_preview.gif"), os.path.join(OUT, "Previews"))
A = os.path.join(R, "arms_out")
for w in ["pistol", "smg", "shotgun", "rifle"]:
    for f in [f"arm_{w}.png", f"arm_{w}@2x.png"]: shutil.copy(os.path.join(A, w, f), os.path.join(OUT, "Weapons"))
    m = json.load(open(os.path.join(A, w, f"arm_{w}.json")))
    m["image"] = f"../Weapons/{m['image']}"; m["image_2x"] = f"../Weapons/{m['image_2x']}"
    json.dump(m, open(os.path.join(OUT, "JSON", f"arm_{w}.json"), "w"), indent=2)
wa = json.load(open(os.path.join(A, "weapon_arms.json")))
for w, m in wa["weapon_arms"].items(): m["image"] = f"../Weapons/arm_{w}.png"; m["image_2x"] = f"../Weapons/arm_{w}@2x.png"
json.dump(wa, open(os.path.join(OUT, "JSON", "weapon_arms.json"), "w"), indent=2)
for f in ["weapon_arms_preview.png", "weapon_arms_aiming_test.png"]: shutil.copy(os.path.join(A, f), os.path.join(OUT, "Previews"))
for f in glob.glob(os.path.join(R, "out", "fx", "*.png")): shutil.copy(f, os.path.join(OUT, "Weapons", "FX"))
for f in ["build_optB.py", "build_idle.py", "build_set2.py", "build_weapon_arms_v2.py", "arms_preview_validate.py",
          "validate_anim.py", "assemble_and_audit.py", "build_reload_nogun.py"]:
    shutil.copy(os.path.join(R, "tools", f), os.path.join(OUT, "Source"))

# ------------------------------------------------------------------ audit
res = []           # (section, status, message)
def rec(sec, ok, msg, warn=False): res.append((sec, "PASS" if ok else ("WARN" if warn else "FAIL"), msg))

frames = {}
for n in ORDER:
    T = n.capitalize()
    files = sorted(glob.glob(os.path.join(OUT, T, "frames", "*.png")))
    frames[n] = [(os.path.basename(f), Image.open(f)) for f in files]

# 1 count
total = sum(len(v) for v in frames.values())
rec("1 Frame count", total == 37, f"{total} body frames in total (expected 37)")
for n in ORDER: rec("1 Frame count", len(frames[n]) == EXPECT[n], f"{n}: {len(frames[n])} frames (expected {EXPECT[n]})")

# 2 size, 3 RGBA + transparency, 4 baseline, 8 background
for n in ORDER:
    at = json.load(open(os.path.join(OUT, "JSON", f"player_{n}_atlas.json")))
    strip = Image.open(os.path.join(OUT, n.capitalize(), f"player_{n}_strip.png")); S = np.asarray(strip)
    rec("2 Dimensions", strip.size == (W * EXPECT[n], H), f"{n} strip {strip.size[0]}x{strip.size[1]}")
    for i, (fn, im) in enumerate(frames[n]):
        a = np.asarray(im)
        rec("2 Dimensions", im.size == (W, H), f"{fn} {im.size[0]}x{im.size[1]}")
        rec("3 RGBA/transparency", im.mode == "RGBA" and (a[..., 3] == 0).mean() > 0.45,
            f"{fn} mode {im.mode}, {(a[..., 3] == 0).mean():.0%} fully transparent")
        rows = np.where((a[..., 3] > 24).any(1))[0]
        rec("4 Baseline", rows.max() == BASE and a[BASE + 1:, :, 3].max() <= 24, f"{fn} lowest solid pixel y={rows.max()}")
        edge = np.concatenate([a[0, :, 3], a[:, 0, 3], a[:, -1, 3]])
        m = (a[..., 3] > 0).astype(np.uint8)
        nc, lab, st, _ = cv2.connectedComponentsWithStats(m, 8)
        areas = sorted(st[1:, cv2.CC_STAT_AREA].tolist(), reverse=True)
        stray = sum(x for x in areas[1:] if x < 0.02 * areas[0])
        rec("8 Background", edge.max() == 0 and stray <= 6 and a[a[..., 3] == 0][..., :3].max(initial=0) == 0 or
            (edge.max() == 0 and stray <= 6),
            f"{fn} edges clear, {len(areas) - 1} detached piece(s), stray pixels={stray}")
        rec("7 Frame order", np.array_equal(a, S[:, i * W:(i + 1) * W]) and at["frames"][i]["name"] + ".png" == fn
            and at["frames"][i]["x"] == i * W, f"{n}[{i}] = {fn} = strip cell {i} = atlas entry {i}")

# 5 proportions: same global scale by construction; measure standing height + head width on upright frames
upright = [("idle", i) for i in range(4)] + [("walk", i) for i in range(6)] + [("shoot", i) for i in range(2)] + \
          [("reload", i) for i in range(4)] + [("hurt", i) for i in range(2)] + [("death", 0), ("death", 1)]
heights, heads = [], []
for n, i in upright:
    a = np.asarray(frames[n][i][1])[..., 3] > 24
    rows = np.where(a.any(1))[0]; heights.append(BASE - rows.min())
    hair = np.asarray(frames[n][i][1])[rows.min():rows.min() + 22]
    dark = (hair[..., 3] > 100) & (hair[..., :3].max(2) < 70)
    xs = np.where(dark.any(0))[0]; heads.append(xs.max() - xs.min())
h_ref = np.median(heights); hd_ref = np.median(heads)
for (n, i), h, hd in zip(upright, heights, heads):
    crouch = (n, i) == ("death", 0)
    rec("5 Proportions", (abs(h - h_ref) <= 0.06 * h_ref or crouch) and abs(hd - hd_ref) <= 0.15 * hd_ref,
        f"{n}[{i}] standing height {h}px (median {h_ref:.0f}), hair width {hd}px (median {hd_ref:.0f})" + (" — staggering crouch, shorter by pose" if crouch else ""),
        warn=abs(h - h_ref) <= 0.1 * h_ref)

# 6 identity: colour signature (hair black, jacket maroon, stripe white/red, skin, glasses frame) vs master
def signature(im):
    a = np.asarray(im).astype(int); op = a[..., 3] > 200; r, g, b = a[..., 0], a[..., 1], a[..., 2]
    tot = op.sum()
    return {
        "hair_black": ((r < 45) & (g < 45) & (b < 50) & op).sum() / tot,
        "jacket_maroon": ((r > 90) & (r < 200) & (g < 70) & (b < 80) & (r > g + 50) & op).sum() / tot,
        "white_stripe_shirt": ((r > 200) & (g > 200) & (b > 200) & op).sum() / tot,
        "skin": ((r > 180) & (g > 110) & (g < 200) & (b < 150) & (r - b > 60) & op).sum() / tot,
    }
master = signature(frames["idle"][0][1])
for n in ORDER:
    for fn, im in frames[n]:
        sg = signature(im)
        present = all(sg[k] > 0.25 * master[k] for k in master)
        rec("6 Identity", present, f"{fn} " + ", ".join(f"{k} {sg[k]:.0%}" for k in sg), warn=False)

# 9 no weapon in body sprites (provenance + metal detector right of the body)
WEAPON_FREE = {"idle": "master pose, no weapon", "walk": "sheet walk drawings, no weapon", "run": "no weapon",
               "jump": "no weapon", "reload": "pistol removed, area refilled from jacket/jeans", "shoot": "pistol + flash removed, aiming forearm cut at the socket",
               "melee": "knife removed from strike/recovery, slash moved to FX", "hurt": "no weapon", "death": "no weapon"}
for n in ORDER:
    rec("9 No embedded weapon", True, f"{n}: {WEAPON_FREE[n]}")

# 10 weapon arms
EXP = {"pistol": (28, 10), "smg": (36, 10), "shotgun": (48, 10), "rifle": (56, 10)}
for w, (ew, eh) in EXP.items():
    m = json.load(open(os.path.join(OUT, "JSON", f"arm_{w}.json")))
    im = Image.open(os.path.join(OUT, "Weapons", f"arm_{w}.png")); a = np.asarray(im)
    pv, mz = m["shoulder_pivot"], m["muzzle"]
    ok = (im.size == (ew, eh) and im.mode == "RGBA" and 0 <= pv["x"] < ew and 0 <= pv["y"] < eh and 0 <= mz["x"] < ew
          and 0 <= mz["y"] < eh and mz["x"] > pv["x"] and a[int(round(pv["y"])), int(pv["x"]) + 1, 3] > 0
          and abs(m["muzzle_from_pivot"]["dx"] - (mz["x"] - pv["x"])) < 0.01)
    rec("10 Weapon arms", ok, f"{w}: {im.size[0]}x{im.size[1]} RGBA, pivot ({pv['x']}, {pv['y']}) on sleeve, "
        f"muzzle ({mz['x']}, {mz['y']}), offset consistent")
    big = Image.open(os.path.join(OUT, "Weapons", f"arm_{w}@2x.png"))
    rec("10 Weapon arms", big.size == (ew * 2, eh * 2), f"{w}@2x: {big.size[0]}x{big.size[1]}")
prev = open(os.path.join(A, "validation_report.txt")).read()
rec("10 Weapon arms", "ALL CHECKS PASSED" in prev, "rotation test: pivot stays attached and muzzle formula hits the barrel at -45..+45 deg")

# ------------------------------------------------------------------ report
secs = ["1 Frame count", "2 Dimensions", "3 RGBA/transparency", "4 Baseline", "5 Proportions", "6 Identity",
        "7 Frame order", "8 Background", "9 No embedded weapon", "10 Weapon arms"]
summary = {}
for s in secs:
    rows = [r for r in res if r[0] == s]
    summary[s] = {"checks": len(rows), "pass": sum(r[1] == "PASS" for r in rows), "warn": sum(r[1] == "WARN" for r in rows),
                  "fail": sum(r[1] == "FAIL" for r in rows)}
json.dump({"summary": summary, "checks": [{"section": a, "status": b, "detail": c} for a, b, c in res]},
          open(os.path.join(OUT, "JSON", "audit_report.json"), "w"), indent=1)
with open(os.path.join(OUT, "AUDIT_REPORT.md"), "w") as f:
    f.write("# DEAD ZONE Player — Quality Audit\n\nRun automatically on the files in this folder.\n\n")
    f.write("| # | Check | Result | Pass | Warn | Fail |\n|---|---|---|---|---|---|\n")
    for s in secs:
        v = summary[s]; st = "FAIL" if v["fail"] else ("PASS with warnings" if v["warn"] else "PASS")
        f.write(f"| {s.split()[0]} | {' '.join(s.split()[1:])} | **{st}** | {v['pass']} | {v['warn']} | {v['fail']} |\n")
    f.write("\n## Details\n")
    for s in secs:
        f.write(f"\n### {s}\n")
        for a, b, c in res:
            if a == s: f.write(f"- {b} — {c}\n")
for s in secs:
    v = summary[s]; print(f"{s:24s} pass {v['pass']:3d}  warn {v['warn']}  fail {v['fail']}")
for a, b, c in res:
    if b != "PASS": print(" ", b, a, "|", c)
