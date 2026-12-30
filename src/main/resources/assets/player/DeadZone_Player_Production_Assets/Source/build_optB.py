"""DEAD ZONE - Player animation production from the user's own sheet (Option B).

Every frame is cut from the user's sheet at ONE shared scale, so the character never changes size,
then placed in a fixed cell with the lowest foot pixel on the shared baseline (y=142) and the body
centred on the anchor x. Guns drawn into the body are removed; the weapon arms are exported separately.

usage: python3 build_optB.py <sheet.png> <labels.npy> <components.json> <out_dir>
"""
import sys, json, os
import numpy as np
import cv2
from PIL import Image, ImageDraw

SHEET, LABELS, COMPS, OUT = sys.argv[1:5]
A = np.asarray(Image.open(SHEET).convert("RGBA")).copy()
LAB = np.load(LABELS)
C = {int(k): v for k, v in json.load(open(COMPS)).items()}

S = 133 / 155            # one global scale: your 155px-tall idle -> 133 units (66.5 px in game)
BASE_Y = 142
OUTLINE = (26, 18, 20)
CELL = (96, 144)
WIDE = (144, 144)        # death only: the lying poses are longer than 96 at this scale

ANIMS = [  # name, sheet component ids in order, cell, notes
    ("idle",   [15, 16, 10, 4], CELL, ""),
    ("walk",   [17, 11, 7, 5, 8, 9], CELL, ""),
    ("run",    [20, 19, 18, 12, 13, 6], CELL, "sheet drew 7 run poses; the 7th (near-duplicate of the 6th) is dropped"),
    ("jump",   [37, 25, 28], CELL, "takeoff, airborne, landing; feet on the baseline, game physics supplies the height"),
    ("shoot",  [34, 35], CELL, "pistol and muzzle flash removed from the body sprite"),
    ("reload", [29, 30, 27, 26], CELL, "pistol KEPT: the gun sits over the jacket/jeans and is the subject of the reload; removing it left a smear"),
    ("melee",  [31, 32, 33, 36], CELL, "knife kept (no separate melee asset); slash arc moved to fx_melee_slash.png"),
    ("hurt",   [42, 41], CELL, ""),
    ("death",  [47, 48, 51, 52, "58L", "58R"], WIDE, "144x144 cells: lying poses are wider than 96; same baseline, anchor x=72"),
]

# --- hand-drawn gun masks (component-local source pixels). Only non-skin pixels inside are removed.
HARD_POLYS = {
    34: [[(113, 36), (137, 36), (137, 60), (113, 60)]],
    35: [[(113, 20), (164, 20), (164, 90), (113, 90)], [(106, 44), (118, 44), (118, 59), (106, 59)]],
}
GUN_POLYS = {
    34: [[(98, 38), (137, 38), (137, 58), (114, 58), (115, 71), (103, 71), (102, 58), (98, 57)]],
    35: [[(87, 44), (118, 44), (118, 59), (107, 59), (107, 73), (96, 73), (95, 59), (87, 58)],
         [(113, 25), (164, 25), (164, 85), (113, 85)]],                          # muzzle flash
    29: [[(51, 74), (70, 72), (89, 75), (94, 79), (93, 85), (80, 89), (75, 99), (65, 99), (61, 88), (51, 86)]],
    30: [[(43, 76), (71, 75), (78, 81), (78, 89), (70, 93), (63, 97), (53, 97), (49, 88), (43, 86)]],
    27: [[(48, 75), (59, 75), (69, 86), (77, 96), (76, 106), (66, 103), (57, 95), (50, 88), (46, 83)]],
    26: [[(47, 72), (57, 70), (71, 78), (78, 85), (78, 96), (67, 95), (57, 91), (49, 87)]],
}

def comp(k):
    """RGBA crop of one sheet component (other components masked out)."""
    if isinstance(k, str):                          # 58L / 58R: two lying poses joined in the sheet
        a = comp(58); cols = (a[:, :, 3] > 40).sum(0)
        mid = len(cols) // 2; lo = mid + int(np.argmin(cols[mid:mid + 60]))
        if k.endswith("R"): return a[:, lo:].copy()
        L = a[:, :lo].copy(); L[38:, -7:] = 0          # sliver of the next body that sits left of the cut
        return L
    x0, y0, x1, y1 = C[k]
    a = A[y0:y1, x0:x1].copy(); a[LAB[y0:y1, x0:x1] != k] = 0
    return a

def is_skin(a):
    r, g, b = a[..., 0].astype(int), a[..., 1].astype(int), a[..., 2].astype(int)
    return (r > 150) & (r - b > 45) & (g > 70)

def remove_gun(a, polys, inpaint, hard=None):
    h, w = a.shape[:2]
    pm = Image.new("L", (w, h), 0); d = ImageDraw.Draw(pm)
    for p in polys: d.polygon(p, fill=255)
    region = np.asarray(pm) > 0
    kill = region & ~is_skin(a) & (a[..., 3] > 0)
    if hard:
        hm = Image.new("L", (w, h), 0); hd = ImageDraw.Draw(hm)
        for p in hard: hd.polygon(p, fill=255)
        kill |= (np.asarray(hm) > 0) & (a[..., 3] > 0)
    removed = kill.copy()
    a = a.copy()
    if inpaint:
        # pixels behind the gun that sit inside the body silhouette get repainted from the surroundings
        body = a[..., 3] > 40
        filled = cv2.morphologyEx(body.astype(np.uint8), cv2.MORPH_CLOSE, np.ones((9, 9), np.uint8)) > 0
        hole = kill & filled & ~open_edge(body, kill)
        rgb = np.ascontiguousarray(a[..., :3])
        mask = (kill & ~hole) | hole
        paint = cv2.inpaint(rgb, hole.astype(np.uint8) * 255, 4, cv2.INPAINT_TELEA)
        a[hole, :3] = paint[hole]; a[hole, 3] = 255
        kill = kill & ~hole
    a[kill] = 0
    # re-ink the outline where the gun used to touch the sprite
    alive = a[..., 3] > 40
    nb = cv2.dilate(kill.astype(np.uint8), np.ones((3, 3), np.uint8)) > 0
    edge = alive & nb
    a[edge, :3] = OUTLINE
    return a, removed

def open_edge(body, kill):
    """Gun pixels that touch the outside (empty) area: these are cut away, not repainted."""
    outside = ~(cv2.morphologyEx(body.astype(np.uint8), cv2.MORPH_CLOSE, np.ones((9, 9), np.uint8)) > 0)
    reach = cv2.dilate(outside.astype(np.uint8), np.ones((3, 3), np.uint8)) > 0
    lab_n, lab = cv2.connectedComponents(kill.astype(np.uint8))
    out = np.zeros_like(kill)
    for i in range(1, lab_n):
        m = lab == i
        if (m & reach).sum() > 0.35 * m.sum(): out |= m
    return out

def split_slash(a):
    """Melee frame 4: the blue slash arc becomes its own effect sprite."""
    r, g, b = a[..., 0].astype(int), a[..., 1].astype(int), a[..., 2].astype(int)
    h, w = a.shape[:2]; xx = np.arange(w)[None, :].repeat(h, 0)
    arc = (a[..., 3] > 0) & (xx > w * 0.55) & (((b > r + 25) & (b > 120)) | ((r > 200) & (g > 200) & (b > 200)))
    arc = cv2.dilate(arc.astype(np.uint8), np.ones((3, 3), np.uint8)).astype(bool) & (xx > w * 0.6) & (a[..., 3] > 0)
    lab_n, lab = cv2.connectedComponents(arc.astype(np.uint8))
    fx = np.zeros_like(a)
    keep = np.zeros_like(arc)
    for i in range(1, lab_n):
        m = lab == i
        if m.sum() > 60: keep |= m
    # take faint glow pixels around the arc too
    keep = cv2.dilate(keep.astype(np.uint8), np.ones((3, 3), np.uint8)).astype(bool) & (xx > w * 0.62) & (b > r)
    fx[keep] = a[keep]; a = a.copy(); a[keep] = 0
    return a, fx

def scale(a):
    im = Image.fromarray(a, "RGBA").convert("RGBa")
    im = im.resize((max(1, round(im.width * S)), max(1, round(im.height * S))), Image.LANCZOS).convert("RGBA")
    arr = np.asarray(im).copy(); arr[arr[..., 3] < 8] = 0
    return Image.fromarray(arr, "RGBA")

def place(im, cell, anchor_mode="centroid"):
    im = im.crop(im.getbbox())
    al = np.asarray(im)[..., 3] > 24
    ys, xs = np.where(al)
    bottom = ys.max()
    if anchor_mode == "bbox":
        cx = (xs.min() + xs.max()) / 2
    else:
        w = np.asarray(im)[..., 3].astype(float); cx = (w.sum(0) * np.arange(w.shape[1])).sum() / w.sum()
    ax = cell[0] / 2
    ox, oy = round(ax - cx), BASE_Y - bottom
    canvas = Image.new("RGBA", cell, (0, 0, 0, 0)); canvas.alpha_composite(im, (ox, oy)) if ox >= 0 and oy >= 0 else None
    if ox < 0 or oy < 0:                      # paste with clipping guard (reported below)
        canvas = Image.new("RGBA", cell, (0, 0, 0, 0)); canvas.paste(im, (ox, oy), im)
    bb = canvas.getbbox()
    clipped = ox < 0 or oy < 0 or ox + im.width > cell[0] or bb is None or \
        (np.asarray(im)[..., 3] > 24).sum() != (np.asarray(canvas)[..., 3] > 24).sum()
    return canvas, (ox, oy), clipped

def keep_main(a, frac=0.04):
    m = (a[..., 3] > 40).astype(np.uint8)
    n, lab, st, _ = cv2.connectedComponentsWithStats(m, connectivity=8)
    if n <= 2: return a
    big = st[1:, cv2.CC_STAT_AREA].max()
    keep = np.zeros(m.shape, bool)
    for i in range(1, n):
        if st[i, cv2.CC_STAT_AREA] >= frac * big: keep |= lab == i
    keep = cv2.dilate(keep.astype(np.uint8), np.ones((3, 3), np.uint8)) > 0   # keep soft edge pixels
    a = a.copy(); a[~keep] = 0
    return a

def despeckle(im, min_px=12):
    a = np.asarray(im).copy(); m = (a[..., 3] > 0).astype(np.uint8)
    n, lab, st, _ = cv2.connectedComponentsWithStats(m, connectivity=8)
    big = int(np.argmax(st[1:, cv2.CC_STAT_AREA])) + 1
    for i in range(1, n):
        if i != big and st[i, cv2.CC_STAT_AREA] < min_px: a[lab == i] = 0
    return Image.fromarray(a, "RGBA")

def checker(w, h, sz=8):
    c = Image.new("RGBA", (w, h), (58, 58, 68, 255)); d = ImageDraw.Draw(c)
    for y in range(0, h, sz):
        for x in range(0, w, sz):
            if (x // sz + y // sz) % 2: d.rectangle([x, y, x + sz - 1, y + sz - 1], fill=(46, 46, 54, 255))
    return c

os.makedirs(OUT, exist_ok=True)
report, fx_dir = [], os.path.join(OUT, "fx"); os.makedirs(fx_dir, exist_ok=True)
src_dir = os.path.join(OUT, "source_crops"); os.makedirs(src_dir, exist_ok=True)
for name, ids, cell, note in ANIMS:
    d_frames = os.path.join(OUT, name, "frames"); os.makedirs(d_frames, exist_ok=True)
    frames = []
    for i, k in enumerate(ids):
        a = comp(k)
        Image.fromarray(a, "RGBA").save(os.path.join(src_dir, f"{name}_{i:02d}_sheet{k}.png"))
        if isinstance(k, int) and k in GUN_POLYS and name == "shoot":
            a, removed = remove_gun(a, GUN_POLYS[k], inpaint=False, hard=HARD_POLYS.get(k))
            if k == 35:
                fl = comp(35); fm = np.zeros(fl.shape[:2], bool); fm[:, 113:] = True
                fx = np.zeros_like(fl); fx[fm] = fl[fm]
                bb = Image.fromarray(fx).getbbox(); scale(fx).crop(scale(fx).getbbox()).save(os.path.join(fx_dir, "fx_muzzle_flash.png"))
        if k == 36:
            a, fx = split_slash(a)
            sfx = scale(fx); sfx.crop(sfx.getbbox()).save(os.path.join(fx_dir, "fx_melee_slash.png"))
        a = keep_main(a, 0.2 if isinstance(k, str) else 0.04)
        im = despeckle(scale(a))
        frame, off, clipped = place(im, cell, "bbox" if name == "death" and i >= 4 else "centroid")
        if clipped:
            frame, off, clipped = place(im, cell, "bbox")
        frame.save(os.path.join(d_frames, f"{name}_{i:02d}.png"))
        frames.append(frame)
        report.append((name, i, k, frame.getbbox(), clipped))
    # strip + atlas + preview
    W, H = cell
    strip = Image.new("RGBA", (W * len(frames), H), (0, 0, 0, 0))
    for i, f in enumerate(frames): strip.alpha_composite(f, (i * W, 0))
    strip.save(os.path.join(OUT, name, f"player_{name}_strip.png"))
    atlas = {
        "image": f"player_{name}_strip.png", "animation": name, "frame_count": len(frames),
        "frame_width": W, "frame_height": H, "facing": "right",
        "baseline_y": BASE_Y, "anchor": {"x": W // 2, "y": BASE_Y},
        "display_scale": 0.5, "display_size": [W // 2, H // 2],
        "hitbox_display": {"width": 30, "height": 66, "note": "unchanged; align hitbox bottom-centre to the anchor"},
        "frames": [{"index": i, "name": f"{name}_{i:02d}", "x": i * W, "y": 0, "width": W, "height": H,
                    "source": f"sheet component {ids[i]}"} for i in range(len(frames))],
    }
    if note: atlas["notes"] = note
    json.dump(atlas, open(os.path.join(OUT, name, f"player_{name}_atlas.json"), "w"), indent=2)
    Z = 3
    pv = checker(W * len(frames) * Z + (len(frames) - 1) * 12, H * Z + 4, 12)
    for i, f in enumerate(frames):
        pv.alpha_composite(f.resize((W * Z, H * Z), Image.NEAREST), (i * (W * Z + 12), 0))
    d = ImageDraw.Draw(pv); d.line([0, BASE_Y * Z + 2, pv.width, BASE_Y * Z + 2], fill=(214, 62, 72, 255), width=2)
    pv.convert("RGB").save(os.path.join(OUT, name, f"player_{name}_preview.png"))
    g = [Image.alpha_composite(checker(W, H), f).convert("P", palette=Image.ADAPTIVE).resize((W * 2, H * 2), Image.NEAREST) for f in frames]
    g[0].save(os.path.join(OUT, name, f"player_{name}_preview.gif"), save_all=True, append_images=g[1:],
              duration=140 if name not in ("idle",) else 220, loop=0, disposal=2)

for r in report: print(*r)
json.dump([[str(x) for x in r] for r in report], open(os.path.join(OUT, "_build_report.json"), "w"), indent=1)
