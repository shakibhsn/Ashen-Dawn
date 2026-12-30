import sys, os
sys.argv=['/home/claude/deadzone/tools/build_set2.py','/mnt/user-data/uploads/40f1f40d-image.png','/home/claude/deadzone/optB_work/labels.npy','/home/claude/deadzone/optB_work/components.json','/tmp/x']
__file__='/home/claude/deadzone/tools/build_set2.py'
exec(open(__file__).read().split("report = {}")[0])
def big_skin(a, min_px=25):
    s = is_skin(a) & (a[..., 3] > 100)
    n, lab, st, _ = cv2.connectedComponentsWithStats(s.astype(np.uint8), 8)
    keep = np.zeros_like(s)
    for i in range(1, n):
        if st[i, cv2.CC_STAT_AREA] >= min_px: keep |= lab == i
    return keep
def remove_fill(k):
    a = comp(k); h, w = a.shape[:2]
    pm = Image.new("L", (w, h), 0); ImageDraw.Draw(pm).polygon(GUN_POLYS[k][0], fill=255)
    region = cv2.dilate((np.asarray(pm) > 0).astype(np.uint8), np.ones((5, 5), np.uint8)) > 0
    hands = big_skin(a)
    gun = region & ~hands & (a[..., 3] > 0)
    body = cv2.morphologyEx(((a[..., 3] > 40) & ~gun).astype(np.uint8), cv2.MORPH_CLOSE, np.ones((7, 7), np.uint8)) > 0
    out = a.copy(); inner = gun & body; outer = gun & ~body
    out[outer] = 0
    fab = (a[..., 3] > 200) & ~gun & ~hands
    ys, xs = np.where(inner)
    for y, x in zip(ys, xs):
        src = None
        for d in range(1, 16):
            if y + d < h and fab[y + d, x]: src = a[y + d, x]; break
            if y - d >= 0 and fab[y - d, x]: src = a[y - d, x]; break
        out[y, x] = src if src is not None else (30, 30, 36, 255)
    edge = (out[..., 3] > 40) & (cv2.dilate(outer.astype(np.uint8), np.ones((3, 3), np.uint8)) > 0) & ~hands
    out[edge, :3] = OUTLINE
    return keep_main(out, 0.05)
os.makedirs('/tmp/reload_ng', exist_ok=True)
rows = []
for i, k in enumerate([29, 30, 27, 26]):
    a = remove_fill(k); im = despeckle(scale(a), 20); im = im.crop(im.getbbox())
    f, lost = fit(im, "feet"); f.save(f'/tmp/reload_ng/reload_{i:02d}.png'); print(k, 'lost', lost)
    bg = Image.new('RGBA', f.size, (90,90,100,255)); bg.alpha_composite(f); rows.append(bg.resize((288, 432), Image.NEAREST))
S = Image.new('RGB', (4*294, 432)); [S.paste(r.convert('RGB'), (i*294, 0)) for i, r in enumerate(rows)]; S.save('/tmp/reload_ng.png')
