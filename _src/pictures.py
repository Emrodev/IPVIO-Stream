"""Turns the renders of _src/render into the small web files. Usage: python3 pictures.py <folder with the renders>"""
import sys, os
from PIL import Image
r = sys.argv[1] + "/"; o = os.path.dirname(os.path.abspath(__file__)) + "/static/img/"
def save(src, dst, w, q):
    if not os.path.exists(r + src): return print("missing", src)
    i = Image.open(r + src); i = i.resize((w, round(w * i.height / i.width)), Image.LANCZOS) if w != i.width else i; i.save(o + dst, quality=q, method=6)
for n in ("dunes", "ridge", "orbit", "harbor", "forest", "tide"): save(n + "_l.png", f"art/{n}.webp", 1280, 76); save(n + "_l.png", f"art/{n}-s.webp", 400, 74)
save("room_l.png", "room.webp", 2200, 78); save("room_l.png", "room-m.webp", 1400, 72); save("remote_l.png", "remote.webp", 640, 86); save("phone_l.png", "phone.webp", 1400, 80)
os.makedirs(o + "turn", exist_ok=True)
for i in range(32): save(f"turn/{i:02d}.png", f"turn/{i:02d}.webp", 640, 74)
for l in ("en", "de"):
    for v in ("guide", "list"): save(f"view-{v}-{l}.png", f"view-{v}-{l}.webp", 1200, 78)
if os.path.exists(r + "share.png"): Image.open(r + "share.png").convert("RGB").save(o + "share.jpg", quality=84, optimize=True)
