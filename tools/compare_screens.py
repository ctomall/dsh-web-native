"""Compare a 390x844@3x web reference screenshot with an Android capture.

Usage: python compare_screens.py <ref.png> <act.png> <out-prefix>

Writes <out-prefix>-side.png (reference left, Android right) and
<out-prefix>-diff.png (per-pixel difference heatmap), and prints a short
quantitative summary (bubble/composer fill blocks, accent bbox, diff score).
"""
import sys
from PIL import Image
import numpy as np


def runs(values, min_len=2):
    out, start, prev = [], None, None
    for v in values:
        if start is None:
            start = prev = v
        elif v == prev + 1:
            prev = v
        else:
            if prev - start + 1 >= min_len:
                out.append((int(start), int(prev)))
            start = prev = v
    if start is not None and prev - start + 1 >= min_len:
        out.append((int(start), int(prev)))
    return out


def analyze(name, img):
    a = np.array(img.convert('RGB')).astype(int)
    print('==', name, '==')
    m = (np.abs(a - np.array([44, 44, 46])).max(axis=2) <= 3)
    rowcount = m.sum(axis=1)
    for s, e in runs(np.where(rowcount > 20)[0], 3):
        cols = np.where(m[s:e + 1].sum(axis=0) > (e - s) * 0.3)[0]
        if len(cols):
            print('  fill block y', s, e, 'x', int(cols.min()), int(cols.max()), 'h', e - s + 1)
    m = (np.abs(a - np.array([122, 170, 255])).max(axis=2) <= 20)
    ys, xs = np.where(m)
    if len(ys):
        print('  accent bbox', int(xs.min()), int(ys.min()), int(xs.max()), int(ys.max()), 'count', len(ys))


def main():
    ref_path, act_path, out_prefix = sys.argv[1], sys.argv[2], sys.argv[3]
    ref = Image.open(ref_path).convert('RGB')
    act = Image.open(act_path).convert('RGB')
    print('sizes', ref.size, act.size)
    if ref.size != act.size:
        print('WARNING: sizes differ; resizing capture for side-by-side')
    analyze('ref', ref)
    analyze('act', act)

    r2 = ref.resize((390, 844), Image.Resampling.LANCZOS)
    a2 = act.resize((390, 844), Image.Resampling.LANCZOS)
    side = Image.new('RGB', (790, 844), (30, 30, 30))
    side.paste(r2, (0, 0))
    side.paste(a2, (400, 0))
    side.save(out_prefix + '-side.png')

    aa = np.array(act).astype(int)
    ra = np.array(ref).astype(int)
    if aa.shape == ra.shape:
        d = np.abs(ra - aa).mean(axis=2)
        print('mean abs diff', round(float(d.mean()), 2), 'pct>24', round(float((d > 24).mean() * 100), 1))
        heat = np.zeros_like(np.array(ref))
        heat[..., 0] = np.clip(d * 3, 0, 255).astype(np.uint8)
        Image.fromarray(heat).resize((390, 844)).save(out_prefix + '-diff.png')
        rowd = d.mean(axis=1).reshape(-1, 3).mean(axis=1)
        worst = np.argsort(rowd)[-20:]
        print('worst css rows:', sorted((int(i), round(float(rowd[i]), 1)) for i in worst))


if __name__ == '__main__':
    main()
