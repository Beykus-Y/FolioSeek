"""Draw the original FolioSeek pixel icon without third-party art or packages."""
import struct
import zlib
from pathlib import Path

GRID = 32
SCALE = 4
pixels = [[(0, 0, 0, 0) for _ in range(GRID)] for _ in range(GRID)]

def fill(x0, y0, x1, y1, rgb):
    for y in range(y0, y1):
        for x in range(x0, x1):
            pixels[y][x] = (*rgb, 255)

fill(2, 4, 30, 28, (32, 29, 55))
fill(4, 2, 28, 30, (32, 29, 55))
fill(4, 4, 28, 28, (44, 37, 74))
fill(6, 8, 24, 25, (107, 60, 106))
fill(6, 7, 24, 23, (154, 87, 136))
fill(7, 6, 15, 21, (242, 217, 171))
fill(15, 7, 23, 22, (224, 187, 142))
fill(14, 8, 16, 23, (184, 136, 108))
fill(8, 9, 13, 10, (168, 115, 93))
fill(8, 12, 12, 13, (168, 115, 93))
fill(8, 15, 13, 16, (168, 115, 93))
# A mint glass ring and a diagonally stepped handle.
for y in range(10, 23):
    for x in range(13, 26):
        radius2 = (x - 19)**2 + (y - 16)**2
        if 19 <= radius2 <= 41:
            fill(x, y, x + 1, y + 1, (122, 232, 193))
for i in range(6):
    fill(23 + i, 19 + i, 25 + i, 21 + i, (72, 179, 166))
fill(17, 12, 20, 13, (209, 250, 225))

def chunk(name, data):
    return struct.pack('>I', len(data)) + name + data + struct.pack('>I', zlib.crc32(name + data))

rows = [b'\0' + bytes(c for pixel in row for _ in range(SCALE) for c in pixel)
        for row in pixels for _ in range(SCALE)]
side = GRID * SCALE
png = (b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', struct.pack('>IIBBBBB', side, side, 8, 6, 0, 0, 0))
       + chunk(b'IDAT', zlib.compress(b''.join(rows), 9)) + chunk(b'IEND', b''))
Path('src/main/resources/assets/folioseek/icon.png').write_bytes(png)
