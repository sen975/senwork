from PIL import Image, ImageDraw, ImageFont
import math


W, H = 1754, 1240
SCALE = 4
PW, PH = W * SCALE, H * SCALE

FONT_REG = r"C:\Windows\Fonts\msyh.ttc"
FONT_BOLD = r"C:\Windows\Fonts\msyhbd.ttc"


def sx(v):
    return int(v * SCALE)


def font(size, bold=False):
    return ImageFont.truetype(FONT_BOLD if bold else FONT_REG, sx(size))


def draw_center_text(draw, x, y, text, ft, fill):
    b = draw.textbbox((0, 0), text, font=ft)
    w = b[2] - b[0]
    h = b[3] - b[1]
    draw.text((x - w / 2, y - h / 2), text, font=ft, fill=fill)


def draw_multiline_center(draw, x, y, lines, ft, fill, gap=6):
    metrics = [draw.textbbox((0, 0), line, font=ft) for line in lines]
    total_h = sum((m[3] - m[1]) for m in metrics) + gap * (len(lines) - 1)
    cy = y - total_h / 2
    for line, m in zip(lines, metrics):
        w = m[2] - m[0]
        h = m[3] - m[1]
        draw.text((x - w / 2, cy), line, font=ft, fill=fill)
        cy += h + gap


def draw_arrow(draw, p1, p2, fill, width):
    x1, y1 = p1
    x2, y2 = p2
    draw.line((x1, y1, x2, y2), fill=fill, width=width)
    angle = math.atan2(y2 - y1, x2 - x1)
    size = sx(10)
    left = (x2 - size * math.cos(angle - math.pi / 6), y2 - size * math.sin(angle - math.pi / 6))
    right = (x2 - size * math.cos(angle + math.pi / 6), y2 - size * math.sin(angle + math.pi / 6))
    draw.polygon([(x2, y2), left, right], fill=fill)


def draw_message(draw, x1, y1, x2, y2, fill, width):
    draw_arrow(draw, (sx(x1), sx(y1)), (sx(x2), sx(y2)), fill, width)


def draw_self_message(draw, x, y, fill, width):
    x = sx(x)
    y = sx(y)
    x2 = x + sx(120)
    y2 = y + sx(55)
    draw.line((x, y, x2, y), fill=fill, width=width)
    draw.line((x2, y, x2, y2), fill=fill, width=width)
    draw_arrow(draw, (x2, y2), (x, y2), fill, width)


def draw_note(draw, x, y, w, h, text):
    x, y, w, h = sx(x), sx(y), sx(w), sx(h)
    draw.rectangle((x, y, x + w, y + h), outline="black", width=sx(1.5), fill="white")
    lines = text.split("\n")
    draw_y = y + sx(12)
    ft = font(26, True)
    for line in lines:
        draw.text((x + sx(18), draw_y), line, font=ft, fill="black")
        b = draw.textbbox((x + sx(18), draw_y), line, font=ft)
        draw_y += (b[3] - b[1]) + sx(2)


def main():
    img = Image.new("RGB", (PW, PH), "white")
    draw = ImageDraw.Draw(img)

    black = "black"
    gray = (90, 90, 90)

    draw_center_text(draw, sx(W / 2), sx(44), "JWT 统一认证时序图", font(38, True), black)

    participants = [
        ("用户", 130),
        ("SecurityConfig\n/ FilterChain", 480),
        ("JwtAuthenticationFilter\n/ JwtUtils", 890),
        ("业务控制器\n/ CurrentUserResolver", 1300),
        ("响应结果", 1605),
    ]

    head_specs = [
        (45, 80, 170, 60),
        (330, 80, 300, 64),
        (710, 80, 360, 64),
        (1150, 80, 300, 64),
        (1515, 80, 180, 64),
    ]

    for (label, cx), (x, y, w, h) in zip(participants, head_specs):
        draw.rectangle((sx(x), sx(y), sx(x + w), sx(y + h)), outline=black, width=sx(2.2), fill="white")
        draw_multiline_center(draw, sx(cx), sx(y + h / 2), label.split("\n"), font(27, True), black, gap=sx(4))
        draw.line((sx(cx), sx(y + h), sx(cx), sx(1170)), fill=gray, width=sx(1))

    # activations
    for x, y, h in [(470, 180, 800), (880, 250, 470), (1290, 620, 180), (1595, 860, 80)]:
        draw.rectangle((sx(x), sx(y), sx(x + 20), sx(y + h)), outline=black, width=sx(2), fill="white")

    draw_message(draw, 130, 220, 470, 220, black, sx(2.1))
    draw_note(draw, 205, 188, 360, 52, "1. 用户发起请求并携带 JWT")

    draw_message(draw, 490, 300, 880, 300, black, sx(2.1))
    draw_note(draw, 570, 268, 390, 52, "2. 请求进入 JwtAuthenticationFilter")

    draw_self_message(draw, 900, 380, black, sx(2.1))
    draw_note(draw, 1035, 385, 430, 52, "3. 提取 Authorization 中的 Bearer Token")

    draw_self_message(draw, 900, 470, black, sx(2.1))
    draw_note(draw, 1035, 475, 430, 52, "4. 调用 JwtUtils 校验并解析令牌")

    # alt block
    draw.rectangle((sx(60), sx(560), sx(1690), sx(1080)), outline=black, width=sx(2), fill=None)
    draw.rectangle((sx(78), sx(572), sx(160), sx(610)), outline=black, width=sx(1.5), fill="white")
    draw.text((sx(98), sx(582)), "Alt", font=font(24, True), fill=black)
    draw.text((sx(175), sx(582)), "令牌有效", font=font(24, True), fill=black)

    draw_self_message(draw, 900, 650, black, sx(2.1))
    draw_note(draw, 1035, 655, 420, 52, "5. 加载 UserDetails 并写入 SecurityContext")

    draw_message(draw, 900, 760, 1290, 760, black, sx(2.1))
    draw_note(draw, 980, 728, 360, 52, "6. 业务控制器获取当前用户信息")

    draw_message(draw, 1310, 860, 1595, 860, black, sx(2.1))
    draw_note(draw, 1360, 828, 270, 52, "7. 返回统一结果")

    draw_message(draw, 1595, 940, 130, 940, black, sx(2.1))
    draw_note(draw, 690, 908, 330, 52, "8. 前端接收业务响应")

    draw.line((sx(65), sx(1010), sx(1690), sx(1010)), fill=gray, width=sx(1))
    draw.text((sx(195), sx(1020)), "令牌缺失或无效", font=font(24, True), fill=black)

    draw_message(draw, 490, 1080, 130, 1080, black, sx(2.1))
    draw_note(draw, 200, 1048, 420, 52, "9. 返回 401，表示未授权访问")

    img.save(r"d:\homework\docs\jwt-auth-sequence-diagram.png")


if __name__ == "__main__":
    main()
