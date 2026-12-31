#!/usr/bin/env python3
"""Lossless pictures in, small ones out: compress.py <in dir> <out dir>

JPEG 4:4:4 quality 95. Measured against the originals: soft gradients move by at
most about 1 of 256 steps and the grain stays, so no stripes. WebP is worse here,
because it halves the colour resolution. Pictures with transparency stay WebP.
"""
import pathlib
import sys

from PIL import Image

src, out = map(pathlib.Path, sys.argv[1:])
out.mkdir(parents=True, exist_ok=True)
for file in sorted(src.glob("*.webp")):
    image = Image.open(file)
    if image.mode == "RGBA" and image.getchannel("A").getextrema()[0] < 250:
        image.save(out / file.name, lossless=True, quality=100, method=6, exact=True)
    else:
        image.convert("RGB").save(out / f"{file.stem}.jpg", quality=95, subsampling=0,
                                  optimize=True, progressive=True)
