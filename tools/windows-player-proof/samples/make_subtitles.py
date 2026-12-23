#!/usr/bin/env python3
"""Writes a PGS file (Blu-ray subtitles, .sup) with a text as a picture. ffmpeg cannot turn text into picture subtitles, but it
can turn PGS into DVB subtitles. Usage: make_subtitles.py <out.sup> <seconds>"""
import struct
import sys

FONT = {  # 5 x 7 points, one number per row
    "D": (30, 17, 17, 17, 17, 17, 30), "V": (17, 17, 17, 17, 17, 10, 4), "B": (30, 17, 17, 30, 17, 17, 30),
    "S": (15, 16, 16, 14, 1, 1, 30), "U": (17, 17, 17, 17, 17, 17, 14), "T": (31, 4, 4, 4, 4, 4, 4),
    "I": (14, 4, 4, 4, 4, 4, 14), "L": (16, 16, 16, 16, 16, 16, 31), "E": (31, 16, 16, 30, 16, 16, 31),
    "1": (4, 12, 4, 4, 4, 4, 14), "2": (14, 17, 1, 2, 4, 8, 31), " ": (0,) * 7,
}
SCALE = 6
WIDTH, HEIGHT = 1280, 720


def picture(text):
    """Rows of colour numbers: 1 = magenta letters, 2 = black box."""
    rows = []
    for y in range(-1, 8):
        row = []
        for letter in " " + text + " ":
            bits = FONT[letter][y] if 0 <= y < 7 else 0
            row += [1 if bits >> (4 - x) & 1 else 2 for x in range(5)] + [2]
        rows += [[c for c in row for _ in range(SCALE)]] * SCALE
    return rows


def run_length(rows):
    out = bytearray()
    for row in rows:
        x = 0
        while x < len(row):
            n = 1
            while x + n < len(row) and row[x + n] == row[x] and n < 16383:
                n += 1
            out += bytes((0, 0x80 | n, row[x])) if n < 64 else bytes((0, 0xC0 | n >> 8, n & 255, row[x]))
            x += n
        out += b"\0\0"
    return bytes(out)


def segment(seconds, kind, data):
    return b"PG" + struct.pack(">IIBH", int(seconds * 90000), 0, kind, len(data)) + data


def show(start, end, number, text):
    rows = picture(text)
    w, h = len(rows[0]), len(rows)
    x, y = (WIDTH - w) // 2, HEIGHT - h - 60
    data = run_length(rows)
    window = struct.pack(">BBHHHH", 1, 0, x, y, w, h)
    screen = struct.pack(">HHBHBBBB", WIDTH, HEIGHT, 0x10, number, 0x80, 0, 0, 1) + struct.pack(">HBBHH", 0, 0, 0, x, y)
    colours = bytes((0, 0, 1, 107, 203, 221, 255, 2, 16, 128, 128, 255))  # number, Y, Cr, Cb, alpha
    size = len(data) + 4
    image = struct.pack(">HBB", 0, 0, 0xC0) + size.to_bytes(3, "big") + struct.pack(">HH", w, h) + data
    clear = struct.pack(">HHBHBBBB", WIDTH, HEIGHT, 0x10, number + 1, 0, 0, 0, 0)
    return b"".join((
        segment(start, 0x16, screen), segment(start, 0x17, window), segment(start, 0x14, colours),
        segment(start, 0x15, image), segment(start, 0x80, b""),
        segment(end, 0x16, clear), segment(end, 0x17, window), segment(end, 0x80, b""),
    ))


if __name__ == "__main__":
    with open(sys.argv[1], "wb") as out:
        for i, start in enumerate(range(0, int(sys.argv[2]), 2)):
            out.write(show(start + 0.1, start + 1.95, i * 2, f"DVB SUBTITLE {i % 2 + 1}"))
