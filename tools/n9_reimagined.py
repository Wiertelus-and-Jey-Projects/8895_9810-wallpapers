#!/usr/bin/env python3
"""Precompute Note 9 Reimagined colour, 16-bit field/mask textures and thumbnails.

Writes per colour (black, blue, brown, purple, silver):
  packs/n9/n9_re_<c>_col.webp   (RGB vivid colour, lossy WebP q90)
  packs/n9/n9_re_<c>_fld.webp   (R=field hi, G=field lo, B=mask, lossless WebP)
  app/src/main/assets/thumb/n9_re_lock_<c>.webp (480x480 thumbnail)

Also renders ~/.cache/wpwork/prev/n9re_check.jpg using the exact shader maths.
"""
import pathlib
import numpy as np
from PIL import Image, ImageFilter

ROOT = pathlib.Path(__file__).resolve().parent.parent
PACK_DIR = ROOT / "packs" / "n9"
THUMB_DIR = ROOT / "app" / "src" / "main" / "assets" / "thumb"
CHECK_OUT = pathlib.Path.home() / ".cache" / "wpwork" / "prev" / "n9re_check.jpg"
COLORS = ("black", "blue", "brown", "purple", "silver")
WIDTH = 1100


def compute_data(src_path: pathlib.Path):
    im = Image.open(src_path).convert("RGB")
    h = WIDTH * im.height // im.width
    im = im.resize((WIDTH, h), Image.LANCZOS)

    # Vivid colour field (same as approved prototype).
    col = np.asarray(im.filter(ImageFilter.GaussianBlur(5))).astype(np.float32) / 255.0
    m = col.max(axis=2, keepdims=True)
    vivid = np.clip(col / np.maximum(m, 0.25), 0.0, 1.0)
    col_u8 = (vivid * 255.0 + 0.5).astype(np.uint8)

    # Dark-area mask.
    blur9 = np.asarray(im.filter(ImageFilter.GaussianBlur(9))).astype(np.float32).max(axis=2) / 255.0
    mask = np.clip((blur9 - 0.10) / 0.25, 0.0, 1.0)
    mask_u8 = (mask * 255.0 + 0.5).astype(np.uint8)

    # Smoothed colour field normalized to [0, 1] for 16-bit packing.
    b = np.asarray(im.filter(ImageFilter.GaussianBlur(4))).astype(np.float32) / 255.0
    f = b @ np.array([0.55, 0.25, -0.45], dtype=np.float32) + 0.35 * b.max(axis=2)
    f_min, f_max = float(f.min()), float(f.max())
    f_norm = np.clip((f - f_min) / max(f_max - f_min, 1e-6), 0.0, 1.0)

    f16 = np.round(f_norm * 65535.0).astype(np.uint16)
    r = (f16 >> 8).astype(np.uint8)
    g = (f16 & 0xFF).astype(np.uint8)
    fld_u8 = np.stack([r, g, mask_u8], axis=2)
    return col_u8, fld_u8


def decode_field(fld_rgb: np.ndarray) -> np.ndarray:
    rg = fld_rgb[:, :, :2].astype(np.float32) / 255.0
    return (rg[:, :, 0] * 255.0 * 256.0 + rg[:, :, 1] * 255.0) / 65535.0


def render_shader(col_u8: np.ndarray, fld_u8: np.ndarray,
                  phase=0.0, wave=0.0, reveal=1.0, home=0.0, aod=0.0,
                  tex_per_px=1.0, dp=2.0) -> np.ndarray:
    """Exact numpy mirror of res/raw/n9re_frag.glsl."""
    vivid = col_u8.astype(np.float32) / 255.0
    f = decode_field(fld_u8)
    mask = fld_u8[:, :, 2].astype(np.float32) / 255.0

    h, w = f.shape
    f_pad = np.pad(f, 1, mode="edge")
    fx = (f_pad[1:-1, 2:] - f_pad[1:-1, :-2]) * 0.5
    fy = (f_pad[2:, 1:-1] - f_pad[:-2, 1:-1]) * 0.5
    g = np.hypot(fx, fy) + 0.0001

    n = 5.0 * (1.0 - aod) + 3.0 * aod
    p = f * n + phase
    d_tex = np.abs(p - np.floor(p + 0.5)) / (g * n)
    d_px = d_tex / max(tex_per_px, 0.001)

    scale = max(dp * 0.55, 0.9)
    core_w = (1.15 * (1.0 - aod) + 0.85 * aod) * scale
    glow_w = (5.2 * (1.0 - aod) + 2.8 * aod) * scale
    glow_amt = 0.28 * (1.0 - aod) + 0.14 * aod
    line = np.exp(-(d_px / core_w) ** 2) + glow_amt * np.exp(-d_px / glow_w)

    fade = np.clip(g * n * 18.0, 0.0, 1.0)
    yy, xx = np.mgrid[0:h, 0:w]
    u = (xx + 0.5) / w
    v = (yy + 0.5) / h
    wave_v = 0.82 + 0.18 * np.sin(wave + f * 12.56637 + (u + v) * 3.14159)

    if reveal >= 0.999:
        rev = 1.0
    else:
        t = np.clip(((reveal + 0.06) - f) / 0.12, 0.0, 1.0)
        rev = t * t * (3.0 - 2.0 * t)

    home_fade = 1.0 * (1.0 - home) + 0.25 * home
    aod_gain = 1.0 * (1.0 - aod) + 0.72 * aod

    out = vivid * (line * mask * fade * wave_v * rev * home_fade * aod_gain)[..., None]
    out = np.clip(out, 0.0, 1.0) ** 0.9
    return (out * 255.0 + 0.5).astype(np.uint8)


def main():
    THUMB_DIR.mkdir(parents=True, exist_ok=True)
    CHECK_OUT.parent.mkdir(parents=True, exist_ok=True)
    total = 0
    panels = []

    for c in COLORS:
        src = PACK_DIR / f"n9_lock_{c}.jpg"
        col_u8, fld_u8 = compute_data(src)

        col_path = PACK_DIR / f"n9_re_{c}_col.webp"
        fld_path = PACK_DIR / f"n9_re_{c}_fld.webp"
        Image.fromarray(col_u8).save(col_path, format="WEBP", quality=90, method=6)
        Image.fromarray(fld_u8).save(fld_path, format="WEBP", lossless=True, quality=100, method=6)

        # Verify lossless round-trip for the 16-bit field + mask.
        check_fld = np.asarray(Image.open(fld_path).convert("RGB"))
        max_err = int(np.abs(check_fld.astype(np.int16) - fld_u8.astype(np.int16)).max())
        assert max_err == 0, f"{c}: lossless field round-trip error {max_err}"

        cs = col_path.stat().st_size
        fs = fld_path.stat().st_size
        total += cs + fs
        print(f"{c:6s}  col={cs/1024:6.1f} KB  fld={fs/1024:6.1f} KB  sum={(cs+fs)/1024:6.1f} KB")

        # Reload finished files to verify thumbs and check preview.
        col_rt = np.asarray(Image.open(col_path).convert("RGB"))
        fld_rt = np.asarray(Image.open(fld_path).convert("RGB"))
        lock_img = render_shader(col_rt, fld_rt, home=0.0, aod=0.0, tex_per_px=1.0, dp=1.8)

        # Center-crop square thumbnail at 480x480.
        im = Image.fromarray(lock_img)
        side = min(im.size)
        x0 = (im.width - side) // 2
        y0 = (im.height - side) // 2
        thumb = im.crop((x0, y0, x0 + side, y0 + side)).resize((480, 480), Image.LANCZOS)
        thumb.save(THUMB_DIR / f"n9_re_lock_{c}.webp", format="WEBP", quality=88, method=6)

        if c in ("blue", "silver"):
            home_img = render_shader(col_rt, fld_rt, home=1.0, aod=0.0, tex_per_px=1.0, dp=1.8)
            aod_img = render_shader(col_rt, fld_rt, home=0.0, aod=1.0, tex_per_px=1.0, dp=1.8)
            for arr in (lock_img, home_img, aod_img):
                h = arr.shape[0]
                cw = int(h * 9 / 19.5)
                cx = (arr.shape[1] - cw) // 2
                panels.append(Image.fromarray(arr[:, cx:cx + cw]))

    print(f"TOTAL   {total/1e6:.2f} MB")
    gap = 6
    cw_all = sum(p.width + gap for p in panels) - gap
    sheet = Image.new("RGB", (cw_all, panels[0].height), (60, 60, 60))
    x = 0
    for p in panels:
        sheet.paste(p, (x, 0))
        x += p.width + gap
    sheet.save(CHECK_OUT, quality=92)
    print(f"check   {CHECK_OUT} {sheet.size}")


if __name__ == "__main__":
    main()
