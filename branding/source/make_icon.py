"""Draws the Thorough Ender Storage icon as 32x32 pixel art and writes it at several sizes.

Run from the repository root: python branding/source/make_icon.py
Writes branding/icon/icon_<size>.png, branding/icon/icon.svg and thoroughenderstorage_logo.png.
"""
import math
from pathlib import Path

from PIL import Image

N = 32
OUT = Path(__file__).resolve().parent.parent / "icon"

# Palette (ItMeCasey Studios dark-slate + cyan)
BG = (24, 22, 38)
BG_EDGE = (46, 42, 70)
BG_TOP = (58, 54, 88)

OBSIDIAN_HI = (48, 42, 74)
OBSIDIAN = (30, 26, 48)
OBSIDIAN_LO = (16, 14, 28)

CYAN_HI = (180, 246, 255)
CYAN = (46, 196, 214)
CYAN_LO = (27, 127, 149)

PURPLE = (168, 85, 247)
GOLD = (242, 179, 61)
MAGENTA = (232, 121, 249)

px = [[None] * N for _ in range(N)]


def put(x, y, c):
    if 0 <= x < N and 0 <= y < N:
        px[y][x] = c


def fill_rect(x0, y0, w, h, c):
    for yy in range(y0, y0 + h):
        for xx in range(x0, x0 + w):
            put(xx, yy, c)


# Background tile with stepped rounded corners.
R = 4
for y in range(N):
    for x in range(N):
        cx = min(max(x, R - 0.5), N - R - 0.5)
        cy = min(max(y, R - 0.5), N - R - 0.5)
        if math.hypot(x - cx, y - cy) <= R:
            px[y][x] = BG
for y in range(N):
    for x in range(N):
        if px[y][x] is None:
            continue
        edge = any(
            not (0 <= x + dx < N and 0 <= y + dy < N) or px[y + dy][x + dx] is None
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))
        )
        if edge:
            px[y][x] = BG_TOP if y < N // 2 else BG_EDGE

# Stylized Ender Chest silhouette (20x18 centered: x=6..25, y=7..24)
# Outer frame
fill_rect(6, 7, 20, 18, OBSIDIAN_LO)
# Lid top face
fill_rect(7, 8, 18, 5, OBSIDIAN_HI)
fill_rect(7, 8, 18, 1, CYAN_LO)
# Side trim bevels
for yy in range(8, 24):
    put(7, yy, CYAN_LO)
    put(24, yy, CYAN_LO)
# Bottom trim
fill_rect(7, 23, 18, 1, CYAN_LO)

# Lower chest body
fill_rect(8, 14, 16, 9, OBSIDIAN)
# Glowing ender core recessed window in body
fill_rect(11, 16, 10, 5, OBSIDIAN_LO)
fill_rect(12, 17, 8, 3, CYAN_LO)
fill_rect(13, 17, 6, 3, CYAN)
fill_rect(14, 18, 4, 1, CYAN_HI)

# Lid seam
fill_rect(7, 13, 18, 1, OBSIDIAN_LO)

# 3-color frequency latches across the lid seam (Cyan, Magenta, Gold)
fill_rect(9, 12, 3, 3, CYAN_HI)
fill_rect(9, 13, 3, 2, CYAN)

fill_rect(14, 12, 4, 3, MAGENTA)
fill_rect(15, 12, 2, 1, CYAN_HI)
fill_rect(14, 14, 4, 1, PURPLE)

fill_rect(20, 12, 3, 3, GOLD)
put(20, 12, (255, 226, 140))

# Top cyan corner highlights
put(7, 8, CYAN)
put(24, 8, CYAN)
put(8, 8, CYAN_HI)

# Enderman purple/magenta particles around the chest
ENDER_DARK = (126, 34, 206)
ENDER_MID = (168, 85, 247)
ENDER_LITE = (232, 121, 249)

# Small scattered specks & 2x2 / cross particles in the dark border around x=6..25, y=7..24
for (px_x, px_y, col) in [
    (3, 5, ENDER_MID), (4, 5, ENDER_LITE), (4, 6, ENDER_DARK),
    (27, 4, ENDER_LITE), (28, 5, ENDER_MID),
    (2, 13, ENDER_DARK), (3, 14, ENDER_LITE), (3, 15, ENDER_MID),
    (28, 12, ENDER_MID), (27, 13, ENDER_LITE), (28, 13, ENDER_DARK),
    (4, 21, ENDER_MID), (3, 22, ENDER_DARK),
    (27, 20, ENDER_LITE), (28, 21, ENDER_MID),
    (10, 4, ENDER_DARK), (11, 3, ENDER_MID),
    (21, 4, ENDER_MID), (22, 3, ENDER_LITE),
    (12, 27, ENDER_MID), (13, 28, ENDER_LITE),
    (22, 27, ENDER_DARK), (23, 27, ENDER_MID),
    (6, 27, ENDER_LITE),
]:
    put(px_x, px_y, col)

# Write base + scaled PNGs
img = Image.new("RGBA", (N, N), (0, 0, 0, 0))
for y in range(N):
    for x in range(N):
        if px[y][x] is not None:
            img.putpixel((x, y), px[y][x] + (255,))

OUT.mkdir(parents=True, exist_ok=True)
for size in (32, 64, 128, 256, 512, 1024):
    img.resize((size, size), Image.NEAREST).save(OUT / f"icon_{size}.png", optimize=True)
img.resize((512, 512), Image.NEAREST).save(OUT / "thoroughenderstorage_logo.png", optimize=True)

# SVG version
rects = []
for y in range(N):
    for x in range(N):
        c = px[y][x]
        if c is not None:
            rects.append(f'<rect x="{x}" y="{y}" width="1.02" height="1.02" fill="#{c[0]:02x}{c[1]:02x}{c[2]:02x}"/>')
(OUT / "icon.svg").write_text(
    f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {N} {N}" shape-rendering="crispEdges">'
    + "".join(rects) + "</svg>\n",
    encoding="utf-8",
)
print("wrote", OUT)
