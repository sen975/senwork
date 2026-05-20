# -*- coding: utf-8 -*-
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont
import math


W, H = 3840, 2600
OUT = Path(r"D:\homework\docs\campus-trade-websocket-auth-sequence-4k-xl-text.png")
FONT_REG = r"C:\Windows\Fonts\msyh.ttc"
FONT_BOLD = r"C:\Windows\Fonts\msyhbd.ttc"


img = Image.new("RGB", (W, H), "white")
d = ImageDraw.Draw(img)


def font(size, bold=False):
    return ImageFont.truetype(FONT_BOLD if bold else FONT_REG, size)


F_HEAD = font(50, True)
F_STEP = font(66, True)
F_ALT = font(58, True)
BLACK = (0, 0, 0)
DASH = (80, 80, 80)


def text_size(text, ft):
    b = d.textbbox((0, 0), text, font=ft)
    return b[2] - b[0], b[3] - b[1]


def draw_center_lines(cx, cy, lines, ft, gap=10):
    sizes = [text_size(line, ft) for line in lines]
    total_h = sum(h for _, h in sizes) + gap * (len(lines) - 1)
    y = cy - total_h / 2
    for line, (w, h) in zip(lines, sizes):
        d.text((cx - w / 2, y), line, font=ft, fill=BLACK)
        y += h + gap


def rect(x, y, w, h, width=5, fill="white"):
    d.rectangle((x, y, x + w, y + h), outline=BLACK, width=width, fill=fill)


def dashed_line(x1, y1, x2, y2, dash=18, gap=16, width=4):
    if x1 == x2:
        y = y1
        while y < y2:
            d.line((x1, y, x2, min(y + dash, y2)), fill=DASH, width=width)
            y += dash + gap
    else:
        x = x1
        while x < x2:
            d.line((x, y1, min(x + dash, x2), y2), fill=DASH, width=width)
            x += dash + gap


def arrow(p1, p2, width=6):
    x1, y1 = p1
    x2, y2 = p2
    d.line((x1, y1, x2, y2), fill=BLACK, width=width)
    ang = math.atan2(y2 - y1, x2 - x1)
    size = 24
    left = (x2 - size * math.cos(ang - math.pi / 6), y2 - size * math.sin(ang - math.pi / 6))
    right = (x2 - size * math.cos(ang + math.pi / 6), y2 - size * math.sin(ang + math.pi / 6))
    d.polygon([p2, left, right], fill=BLACK)


def wrap_text(text, ft, max_w):
    tokens = []
    buf = ""
    for ch in text:
        if ch.isascii() and (ch.isalnum() or ch in "/._<>:-"):
            buf += ch
        else:
            if buf:
                tokens.append(buf)
                buf = ""
            tokens.append(ch)
    if buf:
        tokens.append(buf)

    lines, cur = [], ""
    for token in tokens:
        test = cur + token
        if cur and text_size(test, ft)[0] > max_w:
            lines.append(cur.rstrip())
            cur = token.lstrip()
        else:
            cur = test
    if cur:
        lines.append(cur.rstrip())
    return lines


def note(x, y, w, text, ft=F_STEP, pad_x=32, pad_y=22):
    lines = wrap_text(text, ft, w - pad_x * 2)
    line_heights = [text_size(line, ft)[1] for line in lines]
    h = pad_y * 2 + sum(line_heights) + 10 * (len(lines) - 1)
    rect(x, y, w, h, width=4, fill="white")
    ty = y + pad_y
    for line, lh in zip(lines, line_heights):
        d.text((x + pad_x, ty), line, font=ft, fill=BLACK)
        ty += lh + 10
    return h


def self_call(x, y, w=220, h=110):
    d.line((x, y, x + w, y), fill=BLACK, width=6)
    d.line((x + w, y, x + w, y + h), fill=BLACK, width=6)
    arrow((x + w, y + h), (x, y + h), width=6)


parts = [
    ("前端用户", 230, 40, 70, 380, 105),
    ("WebSocketConfig\n/ STOMP Endpoint", 900, 560, 70, 680, 115),
    ("WebSocketAuthChannelInterceptor\n/ Inbound Channel", 1900, 1360, 70, 1080, 115),
    ("JwtUtils\n/ UserService", 2920, 2630, 70, 580, 115),
    ("WebSocket\nController", 3560, 3320, 70, 480, 115),
]

for label, cx, x, y, w, h in parts:
    rect(x, y, w, h, width=5, fill="white")
    draw_center_lines(cx, y + h / 2, label.split("\n"), F_HEAD, gap=8)
    dashed_line(cx, y + h, cx, H - 115, width=4)


rect(880, 250, 36, 1665, width=5, fill="white")
rect(1882, 420, 36, 1340, width=5, fill="white")
rect(2902, 780, 36, 430, width=5, fill="white")
rect(3542, 1810, 36, 250, width=5, fill="white")

arrow((230, 320), (880, 320))
note(320, 260, 1500, "1. 客户端连接 /ws，并发送 STOMP CONNECT")

arrow((916, 510), (1882, 510))
note(1020, 450, 1380, "2. 入站通道进入 WebSocket 鉴权拦截器")

self_call(1918, 690)
note(2220, 650, 1520, "3. 提取 CONNECT 帧中的 Authorization 头")

arrow((1918, 850), (2902, 850))
note(2060, 790, 1480, "4. 调用 JwtUtils 校验 JWT 并解析用户名")

rect(70, 1000, 3700, 1380, width=5, fill=None)
rect(92, 1024, 170, 72, width=4, fill="white")
d.text((128, 1030), "Alt", font=F_ALT, fill=BLACK)
d.text((305, 1030), "令牌有效", font=F_ALT, fill=BLACK)

arrow((1918, 1130), (2902, 1130))
note(2070, 1070, 1180, "5. 查询用户信息并恢复 Principal 身份")

self_call(1918, 1325)
note(2220, 1285, 1360, "6. 将用户名写入会话属性并绑定当前会话")

arrow((230, 1550), (880, 1550))
note(320, 1490, 1500, "7. 客户端继续发送 SUBSCRIBE 或 SEND 帧")

arrow((916, 1715), (1882, 1715))
note(1160, 1655, 1010, "8. 拦截器复用已认证的用户身份")

arrow((1918, 1885), (3542, 1885))
note(2150, 1825, 1440, "9. 消息进入 WebSocketController，并转发到 topic / user 队列")

arrow((3542, 2075), (230, 2075))
note(1120, 2015, 1680, "10. 客户端收到订阅消息、广播消息或私有确认消息")

for x in range(75, 3770, 28):
    d.line((x, 2245, min(x + 16, 3770), 2245), fill=DASH, width=4)
d.text((305, 2270), "令牌缺失或无效", font=F_ALT, fill=BLACK)

arrow((1882, 2425), (230, 2425))
note(520, 2360, 1820, "11. 拦截器抛出未授权异常，CONNECT 失败并断开连接")


img.save(OUT, quality=100)
print(OUT)
print(W, H)
