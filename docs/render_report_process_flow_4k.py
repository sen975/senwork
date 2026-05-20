# -*- coding: utf-8 -*-
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont
import math


W, H = 2160, 3840
OUT = Path(r"D:\homework\docs\campus-trade-report-process-flow-4k.png")

FONT_REG = r"C:\Windows\Fonts\msyh.ttc"
FONT_BOLD = r"C:\Windows\Fonts\msyhbd.ttc"


def font(size, bold=False):
    return ImageFont.truetype(FONT_BOLD if bold else FONT_REG, size)


img = Image.new("RGB", (W, H), "white")
d = ImageDraw.Draw(img)

BLACK = (0, 0, 0)
LINE_W = 8
F_TEXT = font(82, False)
F_LABEL = font(72, False)


def text_size(text, ft):
    b = d.textbbox((0, 0), text, font=ft)
    return b[2] - b[0], b[3] - b[1]


def center_text(cx, cy, text, ft=F_TEXT, gap=10):
    lines = text.split("\n")
    sizes = [text_size(line, ft) for line in lines]
    total_h = sum(h for _, h in sizes) + gap * (len(lines) - 1)
    y = cy - total_h / 2
    for line, (w, h) in zip(lines, sizes):
        d.text((cx - w / 2, y), line, fill=BLACK, font=ft)
        y += h + gap


def arrow(start, end, width=LINE_W):
    x1, y1 = start
    x2, y2 = end
    d.line((x1, y1, x2, y2), fill=BLACK, width=width)
    ang = math.atan2(y2 - y1, x2 - x1)
    size = 34
    left = (x2 - size * math.cos(ang - math.pi / 6), y2 - size * math.sin(ang - math.pi / 6))
    right = (x2 - size * math.cos(ang + math.pi / 6), y2 - size * math.sin(ang + math.pi / 6))
    d.polygon([end, left, right], fill=BLACK)


def rounded(cx, cy, w, h, text):
    box = (cx - w / 2, cy - h / 2, cx + w / 2, cy + h / 2)
    d.rounded_rectangle(box, radius=h / 2, fill="white", outline=BLACK, width=LINE_W)
    center_text(cx, cy, text)
    return box


def rect(cx, cy, w, h, text):
    box = (cx - w / 2, cy - h / 2, cx + w / 2, cy + h / 2)
    d.rectangle(box, fill="white", outline=BLACK, width=LINE_W)
    center_text(cx, cy, text)
    return box


def diamond(cx, cy, w, h, text):
    pts = [
        (cx, cy - h / 2),
        (cx + w / 2, cy),
        (cx, cy + h / 2),
        (cx - w / 2, cy),
    ]
    d.polygon(pts, fill="white", outline=BLACK)
    d.line(pts + [pts[0]], fill=BLACK, width=LINE_W)
    center_text(cx, cy, text, font(68, False))
    return pts


# Main column.
x_left = 680
start = rounded(x_left, 270, 610, 190, "用户发起投诉")
ai = rect(x_left, 590, 690, 230, "系统 AI 核对")
result = rect(x_left, 930, 690, 230, "返回处理结果")
judge = diamond(x_left, 1320, 720, 310, "用户认可结果")
end = rounded(x_left, 1730, 620, 200, "投诉结束")

# Right branch.
x_right = 1520
appeal = rect(x_right, 1320, 650, 230, "发起二次申诉")
admin = rect(x_right, 1690, 650, 230, "管理员处理")
final = rounded(x_right, 2110, 650, 220, "反馈最终\n处理结果")

# Vertical arrows.
arrow((x_left, 365), (x_left, 475))
arrow((x_left, 705), (x_left, 815))
arrow((x_left, 1045), (x_left, 1165))
arrow((x_left, 1475), (x_left, 1630))

# Branch arrows.
arrow((x_left + 360, 1320), (x_right - 325, 1320))
arrow((x_right, 1435), (x_right, 1575))
arrow((x_right, 1805), (x_right, 1995))

# Labels.
d.text((x_left - 42, 1510), "是", fill=BLACK, font=F_LABEL)
d.text((1080, 1242), "否", fill=BLACK, font=F_LABEL)

# Trim-like balanced margins are kept for Word insertion.
img.save(OUT, quality=100)
print(OUT)
print(W, H)
