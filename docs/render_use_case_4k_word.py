# -*- coding: utf-8 -*-
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont
import math


W, H = 3840, 2160
OUT = Path(r"D:\homework\docs\campus-trade-use-case-4k-word.png")

FONT_REG = r"C:\Windows\Fonts\msyh.ttc"
FONT_BOLD = r"C:\Windows\Fonts\msyhbd.ttc"


def font(size, bold=False):
    return ImageFont.truetype(FONT_BOLD if bold else FONT_REG, size)


img = Image.new("RGB", (W, H), "white")
d = ImageDraw.Draw(img)

BLACK = (0, 0, 0)

F_USE = font(72)
F_USE_SMALL = font(64)
F_LABEL = font(76)
F_NOTE = font(72)


def text_bbox(text, ft):
    return d.textbbox((0, 0), text, font=ft)


def draw_center_text(cx, cy, text, ft, line_gap=8):
    lines = text.split("\n")
    boxes = [text_bbox(line, ft) for line in lines]
    heights = [b[3] - b[1] for b in boxes]
    total_h = sum(heights) + line_gap * (len(lines) - 1)
    y = cy - total_h / 2
    for line, b, h in zip(lines, boxes, heights):
        w = b[2] - b[0]
        d.text((cx - w / 2, y), line, font=ft, fill=BLACK)
        y += h + line_gap


def solid_line(p1, p2, width=7):
    d.line((p1[0], p1[1], p2[0], p2[1]), fill=BLACK, width=width)


def dashed_line(p1, p2, width=6, dash=34, gap=22):
    x1, y1 = p1
    x2, y2 = p2
    length = math.hypot(x2 - x1, y2 - y1)
    if length == 0:
        return
    ux, uy = (x2 - x1) / length, (y2 - y1) / length
    pos = 0
    while pos < length:
        end = min(pos + dash, length)
        d.line(
            (x1 + ux * pos, y1 + uy * pos, x1 + ux * end, y1 + uy * end),
            fill=BLACK,
            width=width,
        )
        pos += dash + gap


def dashed_ellipse(bbox, width=6, dash_deg=12, gap_deg=8):
    x1, y1, x2, y2 = bbox
    angle = 0
    while angle < 360:
        d.arc(bbox, start=angle, end=min(angle + dash_deg, 360), fill=BLACK, width=width)
        angle += dash_deg + gap_deg


def oval(cx, cy, w, h, text, dashed=False, ft=F_USE):
    bbox = (cx - w / 2, cy - h / 2, cx + w / 2, cy + h / 2)
    if dashed:
        dashed_ellipse(bbox, width=6)
    else:
        d.ellipse(bbox, outline=BLACK, width=6)
    draw_center_text(cx, cy, text, ft)
    return bbox


def actor(cx, cy, scale=1.0):
    # cy is the visual center of the full actor icon.
    head_r = int(62 * scale)
    head_cy = int(cy - 260 * scale)
    d.ellipse((cx - head_r, head_cy - head_r, cx + head_r, head_cy + head_r), fill=BLACK)

    body_w = int(120 * scale)
    body_h = int(360 * scale)
    body_x1 = cx - body_w // 2
    body_y1 = int(cy - 180 * scale)
    d.rounded_rectangle(
        (body_x1, body_y1, body_x1 + body_w, body_y1 + body_h),
        radius=int(55 * scale),
        fill=BLACK,
    )

    arm_w = int(56 * scale)
    arm_h = int(330 * scale)
    left_arm = (cx - int(138 * scale), int(cy - 130 * scale), cx - int(82 * scale), int(cy + 190 * scale))
    right_arm = (cx + int(82 * scale), int(cy - 130 * scale), cx + int(138 * scale), int(cy + 190 * scale))
    d.rounded_rectangle(left_arm, radius=int(28 * scale), fill=BLACK)
    d.rounded_rectangle(right_arm, radius=int(28 * scale), fill=BLACK)

    leg_w = int(58 * scale)
    leg_h = int(360 * scale)
    d.rectangle((cx - int(72 * scale), int(cy + 120 * scale), cx - int(18 * scale), int(cy + 120 * scale) + leg_h), fill=BLACK)
    d.rectangle((cx + int(18 * scale), int(cy + 120 * scale), cx + int(72 * scale), int(cy + 120 * scale) + leg_h), fill=BLACK)


# Actor icons and labels.
actor(315, 950, 1.05)
draw_center_text(315, 1728, "普通用户", F_LABEL)
actor(3505, 890, 1.05)
draw_center_text(3505, 1498, "平台管理员", F_LABEL)

# Main user use cases.
user_cases = [
    ("注册/登录", 1030, 185, 455, 122, F_USE),
    ("完善个人资料", 1045, 430, 520, 126, F_USE),
    ("浏览商品", 1045, 670, 455, 122, F_USE),
    ("联系卖家/\n买家", 1045, 905, 455, 144, F_USE_SMALL),
    ("发布闲置/\n求购商品", 1045, 1155, 470, 150, F_USE_SMALL),
    ("投诉反馈", 1045, 1405, 455, 122, F_USE),
]

for text, cx, cy, w, h, ft in user_cases:
    oval(cx, cy, w, h, text, dashed=False, ft=ft)

# Solid user associations.
user_anchor = (450, 1060)
for _, cx, cy, w, _, _ in user_cases:
    solid_line(user_anchor, (cx - w / 2 + 8, cy), width=6)

# Extended / included dashed use cases.
ext_cases = [
    ("校园认证", 1675, 345, 470, 122),
    ("收藏商品", 1675, 600, 455, 122),
    ("生成订单", 1675, 845, 455, 122),
    ("AI推荐", 1800, 1088, 420, 122),
    ("查看结果", 1840, 1375, 455, 122),
]
for text, cx, cy, w, h in ext_cases:
    oval(cx, cy, w, h, text, dashed=True, ft=F_USE)

# Dashed relations from user-side core use cases.
dashed_line((1300, 430), (1440, 345), width=5)
dashed_line((1268, 670), (1448, 600), width=5)
dashed_line((1268, 905), (1448, 845), width=5)
dashed_line((1280, 1155), (1592, 1088), width=5)
dashed_line((1272, 1405), (1612, 1375), width=5)

# Admin use cases.
admin_cases = [
    ("审核认证", 2665, 285, 420, 122),
    ("AI审核", 2690, 805, 390, 122),
    ("人工审核", 2690, 1080, 430, 122),
    ("人工二次审\n核", 2920, 1360, 390, 150),
]
for text, cx, cy, w, h in admin_cases:
    oval(cx, cy, w, h, text, dashed=False, ft=F_USE_SMALL if "\n" in text else F_USE)

# Admin associations.
solid_line((3400, 1020), (2875, 285), width=6)
solid_line((3400, 1020), (2885, 805), width=6)
solid_line((3400, 1020), (2910, 1080), width=6)
solid_line((3400, 1020), (3115, 1360), width=6)

# Cross-module dashed relations and note.
dashed_line((1910, 345), (2455, 285), width=5)
dashed_line((1998, 1088), (2500, 805), width=5)
dashed_line((1998, 1088), (2500, 1080), width=5)
dashed_line((2070, 1375), (2715, 1360), width=5)
draw_center_text(2430, 1375, "AI审核\n有异议", F_NOTE)

img.save(OUT, quality=100)
print(OUT)
print(W, H)
