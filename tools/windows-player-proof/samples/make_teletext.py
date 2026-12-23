#!/usr/bin/env python3
"""Writes a transport stream with nothing but teletext subtitles on page 888, as German channels send them. ffmpeg can copy
teletext but cannot make it. Usage: make_teletext.py <out.ts> <seconds>"""
import struct
import sys

HAMMING = (0x15, 0x02, 0x49, 0x5E, 0x64, 0x73, 0x38, 0x2F, 0xD0, 0xC7, 0x8C, 0x9B, 0xA1, 0xB6, 0xFD, 0xEA)
PMT_PID, TEXT_PID = 0x100, 0x101
counters = {}


def odd_parity(text):
    return bytes(c | (0 if bin(c).count("1") % 2 else 0x80) for c in text)


def unit(row, data):
    """One teletext row of magazine 8 as a DVB data unit. The bits of each byte are sent in reverse."""
    line = bytes((HAMMING[(row & 1) << 3], HAMMING[row >> 1])) + data
    assert len(line) == 42
    return bytes((0x03, 0x2C, 0xE0 | (7 + row % 16), 0xE4)) + bytes(int(f"{b:08b}"[::-1], 2) for b in line)


def header(page, subcode, control):
    numbers = (page & 15, page >> 4, subcode & 15, subcode >> 4 & 7 | control[0], subcode >> 8 & 15, subcode >> 12 & 3 | control[1], control[2], control[3])
    return unit(0, bytes(HAMMING[n] for n in numbers) + odd_parity(b" " * 32))


def pes(seconds, text):
    row = b"\x0d\x0b\x0b" + text.encode("ascii") + b"\x0a\x0a"  # double height, box on, text, box off
    units = header(0x88, 0, (8, 8, 3, 1)) + unit(22, odd_parity(row.center(40)))  # erase, subtitle, no header + update, serial
    units += header(0xFF, 0x3F7F, (0, 0, 0, 1))  # the next header ends the page
    time = int(seconds * 90000)
    stamp = bytes((0x21 | time >> 29 & 14, time >> 22 & 255, 1 | time >> 14 & 254, time >> 7 & 255, 1 | time << 1 & 254))
    body = bytes((0x84, 0x80, 0x24)) + stamp + b"\xff" * 31 + b"\x10" + units
    return b"\0\0\1\xbd" + struct.pack(">H", len(body)) + body


def packet(pid, payload):
    """All payloads here fit into one packet."""
    count = counters[pid] = (counters.get(pid, -1) + 1) % 16
    assert len(payload) <= 184
    return struct.pack(">BHB", 0x47, 0x4000 | pid, 0x10 | count) + payload.ljust(184, b"\xff")


def clock(seconds):
    """A packet with only the programme clock. Without it ffmpeg ignores the time stamps of teletext."""
    base = int(seconds * 90000)
    field = bytes((183, 0x10)) + struct.pack(">IBB", base >> 1, (base & 1) << 7 | 0x7E, 0)
    return struct.pack(">BHB", 0x47, TEXT_PID, 0x20 | counters.get(TEXT_PID, 0)) + field.ljust(184, b"\xff")


def table(kind, number, body):
    data = struct.pack(">BHHBBB", kind, 0xB000 | len(body) + 9, number, 0xC1, 0, 0) + body
    crc = 0xFFFFFFFF
    for byte in data:
        crc ^= byte << 24
        for _ in range(8):
            crc = (crc << 1 ^ (0x04C11DB7 if crc >> 31 else 0)) & 0xFFFFFFFF
    return b"\0" + data + struct.pack(">I", crc)


if __name__ == "__main__":
    descriptor = b"\x56\x05eng" + bytes((2 << 3, 0x88))  # subtitle page 888
    streams = struct.pack(">HHBHH", 0xE000 | TEXT_PID, 0xF000, 0x06, 0xE000 | TEXT_PID, 0xF000 | len(descriptor)) + descriptor
    with open(sys.argv[1], "wb") as out:
        for half in range(int(sys.argv[2]) * 2):
            out.write(packet(0, table(0, 1, struct.pack(">HH", 1, 0xE000 | PMT_PID))))
            out.write(packet(PMT_PID, table(2, 1, streams)))
            out.write(clock(half / 2))
            out.write(packet(TEXT_PID, pes(half / 2 + 0.1, f"TELETEXT SUBTITLE {half // 4 % 2 + 1}")))
