from PIL import Image, ImageDraw, ImageFont
import math


OUT = r"D:\homework\docs\jwt-auth-sequence-diagram-4k-word.png"
W, H = 3840, 2160

FONT_REG = r"C:\Windows\Fonts\msyh.ttc"
FONT_BOLD = r"C:\Windows\Fonts\msyhbd.ttc"


def font(size, bold=False):
    path = FONT_BOLD if bold else FONT_REG
    try:
        return ImageFont.truetype(path, size)
    except OSError:
        return ImageFont.load_default()


def text_size(draw, text, ft):
    box = draw.textbbox((0, 0), text, font=ft)
    return box[2] - box[0], box[3] - box[1]


def center_text(draw, box, text, ft, fill="black", gap=8):
    x1, y1, x2, y2 = box
    lines = text.split("\n")
    sizes = [text_size(draw, line, ft) for line in lines]
    total_h = sum(h for _, h in sizes) + gap * (len(lines) - 1)
    y = y1 + (y2 - y1 - total_h) / 2
    for line, (tw, th) in zip(lines, sizes):
        draw.text((x1 + (x2 - x1 - tw) / 2, y), line, font=ft, fill=fill)
        y += th + gap


def dashed_line(draw, p1, p2, fill=(75, 75, 75), width=3, dash=22, gap=18):
    x1, y1 = p1
    x2, y2 = p2
    length = math.hypot(x2 - x1, y2 - y1)
    if length == 0:
        return
    dx = (x2 - x1) / length
    dy = (y2 - y1) / length
    cur = 0
    while cur < length:
        end = min(cur + dash, length)
        draw.line(
            (
                x1 + dx * cur,
                y1 + dy * cur,
                x1 + dx * end,
                y1 + dy * end,
            ),
            fill=fill,
            width=width,
        )
        cur += dash + gap


def arrow(draw, p1, p2, fill="black", width=4):
    x1, y1 = p1
    x2, y2 = p2
    draw.line((x1, y1, x2, y2), fill=fill, width=width)
    angle = math.atan2(y2 - y1, x2 - x1)
    size = 24
    left = (
        x2 - size * math.cos(angle - math.pi / 6),
        y2 - size * math.sin(angle - math.pi / 6),
    )
    right = (
        x2 - size * math.cos(angle + math.pi / 6),
        y2 - size * math.sin(angle + math.pi / 6),
    )
    draw.polygon([(x2, y2), left, right], fill=fill)


def activation(draw, cx, y, h, w=34):
    draw.rectangle((cx - w / 2, y, cx + w / 2, y + h), outline="black", width=4, fill="white")


def note(draw, x, y, w, h, text, ft=None, bold=True):
    ft = ft or font(54, bold)
    draw.rectangle((x, y, x + w, y + h), outline="black", width=4, fill="white")
    center_text(draw, (x + 22, y + 4, x + w - 22, y + h - 4), text, ft, gap=8)


def self_call(draw, x, y, w=260, h=92):
    draw.line((x, y, x + w, y), fill="black", width=4)
    draw.line((x + w, y, x + w, y + h), fill="black", width=4)
    arrow(draw, (x + w, y + h), (x, y + h), width=4)


def main():
    img = Image.new("RGB", (W, H), "white")
    draw = ImageDraw.Draw(img)

    header_font = font(54, True)
    header_font_small = font(48, True)
    note_font = font(54, True)
    note_font_small = font(50, True)
    alt_font = font(48, True)

    # Participant lifelines.
    xs = {
        "user": 300,
        "chain": 1060,
        "jwt": 1960,
        "controller": 2920,
        "result": 3560,
    }
    lifeline_top, lifeline_bottom = 190, 2020

    headers = [
        ("用户", xs["user"], 360),
        ("SecurityConfig\n/ FilterChain", xs["chain"], 650),
        ("JwtAuthenticationFilter\n/ JwtUtils", xs["jwt"], 760),
        ("业务控制器\n/ CurrentUserResolver", xs["controller"], 720),
        ("响应结果", xs["result"], 410),
    ]

    for text, cx, width in headers:
        h = 120 if "\n" not in text else 142
        y = 36
        draw.rectangle((cx - width / 2, y, cx + width / 2, y + h), outline="black", width=5, fill="white")
        center_text(
            draw,
            (cx - width / 2 + 16, y + 6, cx + width / 2 - 16, y + h - 6),
            text,
            header_font_small if "\n" in text else header_font,
            gap=7,
        )
        dashed_line(draw, (cx, y + h), (cx, lifeline_bottom), width=3)

    # Activations.
    activation(draw, xs["chain"], 260, 1280)
    activation(draw, xs["jwt"], 430, 980)
    activation(draw, xs["controller"], 1035, 500)
    activation(draw, xs["result"], 1320, 220)

    # Main request flow.
    arrow(draw, (xs["user"], 270), (xs["chain"] - 17, 270), width=4)
    note(draw, 465, 218, 750, 104, "1. 用户发起请求并携带 JWT", note_font)

    arrow(draw, (xs["chain"] + 17, 430), (xs["jwt"] - 17, 430), width=4)
    note(draw, 1180, 356, 720, 148, "2. 请求进入\nJwtAuthenticationFilter", note_font)

    self_call(draw, xs["jwt"] + 17, 590, w=330, h=96)
    note(draw, 2275, 596, 1025, 104, "3. 提取 Authorization 中的 Bearer Token", note_font_small)

    self_call(draw, xs["jwt"] + 17, 750, w=330, h=96)
    note(draw, 2275, 756, 940, 104, "4. 调用 JwtUtils 校验并解析令牌", note_font_small)

    # Alternative block.
    alt_x, alt_y, alt_w, alt_h = 120, 930, 3580, 900
    draw.rectangle((alt_x, alt_y, alt_x + alt_w, alt_y + alt_h), outline="black", width=5)
    draw.rectangle((alt_x + 35, alt_y + 28, alt_x + 175, alt_y + 88), outline="black", width=4, fill="white")
    center_text(draw, (alt_x + 35, alt_y + 28, alt_x + 175, alt_y + 88), "Alt", alt_font)
    draw.text((alt_x + 210, alt_y + 38), "令牌有效", font=alt_font, fill="black")

    self_call(draw, xs["jwt"] + 17, 1075, w=330, h=96)
    note(draw, 2250, 1080, 1130, 104, "5. 加载 UserDetails 并写入 SecurityContext", note_font_small)

    arrow(draw, (xs["jwt"] + 17, 1245), (xs["controller"] - 17, 1245), width=4)
    note(draw, 2100, 1193, 930, 104, "6. 业务控制器获取当前用户信息", note_font_small)

    arrow(draw, (xs["controller"] + 17, 1395), (xs["result"] - 17, 1395), width=4)
    note(draw, 3035, 1343, 650, 104, "7. 返回统一结果", note_font)

    arrow(draw, (xs["result"] - 17, 1545), (xs["user"], 1545), width=4)
    note(draw, 1520, 1493, 850, 104, "8. 前端接收业务响应", note_font)

    # Failed-token branch.
    dashed_line(draw, (alt_x, 1665), (alt_x + alt_w, 1665), width=3, dash=26, gap=18)
    draw.text((alt_x + 210, 1692), "令牌缺失或无效", font=alt_font, fill="black")
    arrow(draw, (xs["chain"] - 17, 1810), (xs["user"], 1810), width=4)
    note(draw, 450, 1758, 880, 104, "9. 返回 401，表示未授权访问", note_font)

    img.save(OUT, quality=100)


if __name__ == "__main__":
    main()
