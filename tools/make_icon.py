#!/usr/bin/env python3
"""ساخت نماد اختصاصی APK بدون دارایی خارجی (PNG خالص با stdlib)."""
import math
import os
import struct
import zlib


def png(path, size):
    w = h = size
    rows = []
    cx = cy = (size - 1) / 2.0
    for y in range(h):
        row = bytearray()
        ny = (y - cy) / (size / 2.0)
        for x in range(w):
            nx = (x - cx) / (size / 2.0)
            r = math.hypot(nx, ny)
            # پسزمینهٔ بنفش تیره با گرادیان قطبی
            base = (10 + 18 * (1 - min(1, r)), 12 + 22 * (1 - min(1, r)), 34 + 48 * (1 - min(1, r)))
            # دو پرتو منحنی درخشان شبیه شکاف نور
            glow = 0.0
            for off in (-0.28, 0.28):
                curve = off * (1.0 - ny * ny)
                dist = abs(nx - curve)
                glow += math.exp(-(dist * dist) / 0.0045) * max(0.0, 1.0 - abs(ny) * 0.55)
            # کریستال مرکزی
            diamond = abs(nx) * 1.35 + abs(ny) * 1.05
            crystal = max(0.0, 1.0 - diamond / 0.36)
            glow = min(1.0, glow)
            cr = min(255, int(base[0] + glow * 60 + crystal * 230))
            cg = min(255, int(base[1] + glow * 210 + crystal * 225))
            cb = min(255, int(base[2] + glow * 190 + crystal * 150))
            row.extend((cr, cg, cb, 255))
        rows.append(bytes(row))

    raw = b''.join(b'\x00' + row for row in rows)

    def chunk(kind, data):
        c = struct.pack('>I', len(data)) + kind + data
        return c + struct.pack('>I', zlib.crc32(kind + data) & 0xffffffff)

    out = b'\x89PNG\r\n\x1a\n'
    out += chunk(b'IHDR', struct.pack('>IIBBBBB', w, h, 8, 6, 0, 0, 0))
    out += chunk(b'IDAT', zlib.compress(raw, 9))
    out += chunk(b'IEND', b'')
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'wb') as f:
        f.write(out)
    print("icon:", path, os.path.getsize(path), "bytes")


if __name__ == '__main__':
    here = os.path.dirname(os.path.abspath(__file__))
    png(os.path.join(here, '..', 'app', 'res', 'mipmap-xxhdpi', 'ic_launcher.png'), 192)
    png(os.path.join(here, '..', 'app', 'res', 'mipmap-mdpi', 'ic_launcher.png'), 48)
