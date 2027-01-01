#!/usr/bin/env python3
"""Thumbnail of a bubbles loop: thumb.py <frames dir> <name>, e.g. ~/FW/bubbles/ice_1 ice.

Puts frame 300 together as BubbleScene does (front + back * (1 - alpha), in linear light)
and writes the middle square as app/src/main/assets/thumb/s20_re_live_<name>.webp.
"""
import pathlib
import sys

import numpy as np
from PIL import Image

W, H = 1440, 3200
frames, name = pathlib.Path(sys.argv[1]).expanduser(), sys.argv[2]
im = np.asarray(Image.open(frames / "00300.png").convert("RGB")).astype(np.float32) / 255


def up(x):
    return np.asarray(Image.fromarray((x * 255).astype(np.uint8)).resize((W, H), Image.BILINEAR)).astype(np.float32) / 255


front, alpha, back = im[:, :W], im[:H // 2, W:, 1], im[H // 2:, W:]
a = up(np.stack([alpha] * 3, -1))
out = np.clip(front ** 2.2 + up(back) ** 2.2 * (1 - a), 0, 1) ** (1 / 2.2)
top = H // 2 - W // 2
thumb = Image.fromarray((out * 255).astype(np.uint8)).crop((0, top, W, top + W)).resize((480, 480), Image.LANCZOS)
root = pathlib.Path(__file__).resolve().parent.parent.parent
thumb.save(root / f"app/src/main/assets/thumb/s20_re_live_{name}.webp", quality=88, method=6)
