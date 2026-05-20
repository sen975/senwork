# -*- coding: utf-8 -*-
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont


OUT = Path(r"D:\homework\docs\campus-trade-functional-framework-simple-4k-xxl-text.png")

BASE_W, BASE_H = 1200, 920
SCALE = 3.2
FONT_SCALE = 3.45
W, H = int(BASE_W * SCALE), int(BASE_H * SCALE)

FONT_REG = r"C:\Windows\Fonts\msyh.ttc"
FONT_BOLD = r"C:\Windows\Fonts\msyhbd.ttc"


def font(size, bold=False):
    return ImageFont.truetype(FONT_BOLD if bold else FONT_REG, int(round(size * FONT_SCALE)))


img = Image.new("RGB", (W, H), "white")
d = ImageDraw.Draw(img)

BLACK = (0, 0, 0)
TITLE = font(30, True)
SUBTITLE = font(20, True)
MODULE = font(24, True)
NOTE = font(22, True)


def s(v):
    return int(round(v * SCALE))


def text_size(text, ft):
    b = d.textbbox((0, 0), text, font=ft)
    return b[2] - b[0], b[3] - b[1]


def center_text(cx, cy, text, ft):
    w, h = text_size(text, ft)
    d.text((s(cx) - w / 2, s(cy) - h / 2), text, fill=BLACK, font=ft)


def rect(x, y, w, h, radius=6, width=7):
    d.rounded_rectangle(
        (s(x), s(y), s(x + w), s(y + h)),
        radius=s(radius),
        outline=BLACK,
        width=width,
        fill="white",
    )


def line(x1, y1, x2, y2, width=7):
    d.line((s(x1), s(y1), s(x2), s(y2)), fill=BLACK, width=width)


def module_box(x, y, text):
    rect(x, y, 210, 110, radius=5, width=7)
    center_text(x + 105, y + 58, text, MODULE)


rect(360, 30, 480, 90, radius=6, width=7)
center_text(600, 65, "校园二手交易平台", TITLE)
center_text(600, 98, "功能导向分析框架（精简版）", SUBTITLE)

line(600, 120, 600, 170, width=7)

rect(70, 170, 1060, 580, radius=6, width=7)
center_text(600, 206, "核心功能模块", TITLE)

module_box(120, 270, "用户管理模块")
module_box(370, 270, "商品展示模块")
module_box(620, 270, "采购需求模块")
module_box(870, 270, "在线交流模块")
module_box(120, 470, "订单管理模块")
module_box(370, 470, "客户服务模块")
module_box(620, 470, "后台运维模块")
module_box(870, 470, "智能辅助模块")

rect(230, 650, 740, 60, radius=5, width=7)
center_text(600, 681, "各模块相互联系，共同支撑系统整体运行", NOTE)

img.save(OUT, quality=100)
print(OUT)
print(W, H)
