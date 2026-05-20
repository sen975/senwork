from PIL import Image, ImageDraw, ImageFont
import math


OUT = r"D:\homework\docs\campus-trade-auth-class-diagram-4k-word.png"
W, H = 3840, 2550

BLUE = (74, 133, 210)
HEADER = (238, 244, 251)
BLACK = (0, 0, 0)
WHITE = (255, 255, 255)

FONT_REG = r"C:\Windows\Fonts\arial.ttf"
FONT_BOLD = r"C:\Windows\Fonts\arialbd.ttf"


def font(size, bold=False):
    try:
        return ImageFont.truetype(FONT_BOLD if bold else FONT_REG, size)
    except OSError:
        return ImageFont.load_default()


def text_bbox(draw, text, ft):
    box = draw.textbbox((0, 0), text, font=ft)
    return box[2] - box[0], box[3] - box[1]


def fit_font(draw, text, max_size, max_width, bold=False, min_size=30):
    size = max_size
    while size >= min_size:
        ft = font(size, bold)
        if text_bbox(draw, text, ft)[0] <= max_width:
            return ft
        size -= 2
    return font(min_size, bold)


def draw_center(draw, box, text, ft, fill=BLACK):
    x1, y1, x2, y2 = box
    lines = text.split("\n")
    sizes = [text_bbox(draw, line, ft) for line in lines]
    total_h = sum(h for _, h in sizes) + 8 * (len(lines) - 1)
    y = y1 + (y2 - y1 - total_h) / 2
    for line, (tw, th) in zip(lines, sizes):
        draw.text((x1 + (x2 - x1 - tw) / 2, y), line, font=ft, fill=fill)
        y += th + 8


def draw_polyline(draw, points, fill=BLUE, width=5, dashed=False):
    if dashed:
        for p1, p2 in zip(points, points[1:]):
            draw_dashed(draw, p1, p2, fill=fill, width=width)
    else:
        draw.line(points, fill=fill, width=width, joint="curve")


def draw_dashed(draw, p1, p2, fill=BLUE, width=5, dash=34, gap=24):
    x1, y1 = p1
    x2, y2 = p2
    length = math.hypot(x2 - x1, y2 - y1)
    if length == 0:
        return
    dx, dy = (x2 - x1) / length, (y2 - y1) / length
    cur = 0
    while cur < length:
        end = min(cur + dash, length)
        draw.line(
            (x1 + dx * cur, y1 + dy * cur, x1 + dx * end, y1 + dy * end),
            fill=fill,
            width=width,
        )
        cur += dash + gap


def arrow_head(draw, tip, angle, fill=BLUE):
    size = 26
    x, y = tip
    p1 = (x - size * math.cos(angle - math.pi / 6), y - size * math.sin(angle - math.pi / 6))
    p2 = (x - size * math.cos(angle + math.pi / 6), y - size * math.sin(angle + math.pi / 6))
    draw.polygon([tip, p1, p2], fill=fill)


def open_triangle(draw, tip, direction="up", fill=WHITE, outline=BLUE):
    x, y = tip
    s = 34
    if direction == "up":
        pts = [(x, y), (x - s, y + 58), (x + s, y + 58)]
    elif direction == "left":
        pts = [(x, y), (x + 58, y - s), (x + 58, y + s)]
    elif direction == "right":
        pts = [(x, y), (x - 58, y - s), (x - 58, y + s)]
    else:
        pts = [(x, y), (x - s, y - 58), (x + s, y - 58)]
    draw.polygon(pts, fill=fill, outline=outline)
    draw.line([pts[0], pts[1], pts[2], pts[0]], fill=outline, width=5)


def class_box(draw, x, y, w, h, name, attributes, methods, stereotype=None):
    head_h = 126 if stereotype else 100
    draw.rectangle((x, y, x + w, y + h), outline=BLUE, width=5, fill=WHITE)
    draw.rectangle((x, y, x + w, y + head_h), outline=BLUE, width=5, fill=HEADER)

    if stereotype:
        draw_center(draw, (x, y + 8, x + w, y + 48), stereotype, font(30, True), fill=BLUE)
        name_ft = fit_font(draw, name, 54, w - 60, bold=True, min_size=42)
        draw_center(draw, (x, y + 50, x + w, y + head_h - 6), name, name_ft)
    else:
        name_ft = fit_font(draw, name, 58, w - 70, bold=True, min_size=42)
        draw_center(draw, (x, y, x + w, y + head_h), name, name_ft)

    attr_h = max(105, 58 + 58 * max(1, len(attributes)))
    attr_y2 = min(y + h - 125, y + head_h + attr_h)
    draw.line((x, attr_y2, x + w, attr_y2), fill=BLUE, width=5)

    tx = x + 42
    attr_y = y + head_h + 30
    for line in attributes:
        ft = fit_font(draw, line, 42, w - 84, bold=False, min_size=32)
        draw.text((tx, attr_y), line, font=ft, fill=BLACK)
        attr_y += 58

    method_y = attr_y2 + 32
    for line in methods:
        ft = fit_font(draw, line, 42, w - 84, bold=False, min_size=32)
        draw.text((tx, method_y), line, font=ft, fill=BLACK)
        method_y += 58


def main():
    img = Image.new("RGB", (W, H), WHITE)
    draw = ImageDraw.Draw(img)

    boxes = {
        "jwt": (90, 105, 790, 475),
        "config": (1080, 60, 1660, 550),
        "service": (3060, 105, 690, 430),
        "auth": (90, 820, 1030, 610),
        "filter": (1080, 780, 1660, 570),
        "uds": (2800, 820, 940, 445),
        "resolver": (720, 1780, 1180, 520),
        "udsi": (2440, 1720, 1300, 590),
    }

    def mid_top(key):
        x, y, w, _ = boxes[key]
        return x + w / 2, y

    def mid_bottom(key):
        x, y, w, h = boxes[key]
        return x + w / 2, y + h

    def mid_left(key):
        x, y, _, h = boxes[key]
        return x, y + h / 2

    def mid_right(key):
        x, y, w, h = boxes[key]
        return x + w, y + h / 2

    # Connectors are drawn first so class boxes remain visually on top.
    draw_polyline(draw, [mid_bottom("config"), (1910, 780)])
    arrow_head(draw, (1910, 780), math.pi / 2)

    draw_polyline(draw, [(1080, 1035), (760, 1035), (760, 580), mid_bottom("jwt")])
    arrow_head(draw, mid_bottom("jwt"), -math.pi / 2)

    draw_polyline(draw, [mid_right("filter"), mid_left("uds")])
    arrow_head(draw, mid_left("uds"), math.pi)

    draw_polyline(draw, [(530, 820), (530, 680), (3400, 680), (3400, 535), mid_bottom("service")])
    arrow_head(draw, mid_bottom("service"), -math.pi / 2)

    draw_polyline(draw, [(610, 1430), (610, 1600), (1260, 1600), mid_top("resolver")])
    arrow_head(draw, mid_top("resolver"), math.pi / 2)

    draw_polyline(draw, [mid_right("resolver"), mid_left("udsi")])
    arrow_head(draw, mid_left("udsi"), math.pi)

    draw_polyline(draw, [(3090, 1720), (3090, 1470), (3270, 1470), (3270, 1265)], dashed=True)
    open_triangle(draw, (3270, 1265), direction="up")

    draw_polyline(draw, [(3090, 2300), (3765, 2300), (3765, 370), mid_right("service")])
    arrow_head(draw, mid_right("service"), 0)

    class_box(
        draw,
        *boxes["jwt"],
        "JwtUtils",
        ["- secret : String", "- expiration : Long"],
        ["+ generateToken(...) : String", "+ validateToken(...) : boolean"],
    )
    class_box(
        draw,
        *boxes["config"],
        "SecurityConfig",
        [
            "+ passwordEncoder() : PasswordEncoder",
            "+ authenticationManager(...) : AuthenticationManager",
        ],
        [
            "+ filterChain(...) : SecurityFilterChain",
            "+ corsConfigurationSource() : CorsConfigurationSource",
        ],
    )
    class_box(
        draw,
        *boxes["service"],
        "UserService",
        [],
        ["+ register(...) : User", "+ login(...) : User"],
        stereotype="<<interface>>",
    )
    class_box(
        draw,
        *boxes["auth"],
        "AuthController",
        ["- userService : UserService", "- currentUserResolver : CurrentUserResolver"],
        ["+ register(...) : Result<User>", "+ login(...) : Result<User>"],
    )
    class_box(
        draw,
        *boxes["filter"],
        "JwtAuthenticationFilter",
        ["- jwtUtils : JwtUtils", "- userDetailsService : UserDetailsServiceImpl"],
        ["+ doFilterInternal(...) : void"],
    )
    class_box(
        draw,
        *boxes["uds"],
        "UserDetailsService",
        [],
        ["+ loadUserByUsername(...) : UserDetails"],
        stereotype="<<interface>>",
    )
    class_box(
        draw,
        *boxes["resolver"],
        "CurrentUserResolver",
        ["- userService : UserService"],
        ["+ requireUser(...) : User", "+ resolveUser(...) : User"],
    )
    class_box(
        draw,
        *boxes["udsi"],
        "UserDetailsServiceImpl",
        ["- userService : UserService"],
        ["+ loadUserByUsername(...) : UserDetails"],
    )

    img.save(OUT, quality=100)


if __name__ == "__main__":
    main()
