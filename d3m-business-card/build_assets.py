#!/usr/bin/env python3
"""Generate grain texture and contact QR for the D3M card."""

from pathlib import Path

import segno
from PIL import Image

ROOT = Path(__file__).resolve().parent
ASSETS = ROOT / "assets"
ASSETS.mkdir(exist_ok=True)

# Subtle paper grain
grain = Image.new("L", (180, 180))
pixels = grain.load()
seed = 17
for y in range(180):
    for x in range(180):
        seed = (1103515245 * seed + 12345) & 0x7FFFFFFF
        pixels[x, y] = 118 + (seed % 28)
grain.convert("RGB").save(ASSETS / "grain.png")

site = "https://d3m.io/"
qr = segno.make(site, error="m")
qr.save(ASSETS / "qr-contact.png", scale=14, border=2, dark="#121816", light="#ffffff")
print("qr version", qr.version)
print("wrote", ASSETS / "qr-contact.png")
