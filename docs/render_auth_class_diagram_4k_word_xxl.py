from PIL import Image, ImageDraw, ImageFont
import math


OUT = r"D:\homework\docs\campus-trade-auth-class-diagram-4k-word-xxl.png"
W, H = 3840, 4200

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


def text_size(draw, text, ft):
    box = draw.textbbox((0, 0), text, font=ft)
    return box[2] - box[0], box[3] - box[1]


def wrap_line(draw, text, ft, max_width):
    if text_size(draw, text, ft)[0] <= max_width:
        return [text]
    if " : " in text:
        left, right = text.split(" : ", 1)
        candidates = [left + " :", right]
        if all(text_size(draw, part, ft)[0] <= max_width for part in candidates):
            return candidates
        left_words = left.split()
        if len(left_words) > 1:
            candidates = [" ".join(left_words[:-1]), left_words[-1] + " :", right]
            if all(text_size(draw, part, ft)[0] <= max_width for part in candidates):
                return candidates
    words = text.split()
    lines = []
    current = ""
    for word in words:
        candidate = word if not current else current + " " + word
        if text_size(draw, candidate, ft)[0] <= max_width:
            current = candidate
        else:
            if current:
                lines.append(current)
            current = word
    if current:
        lines.append(current)
    return lines


def fit_font(draw, text_lines, max_size, max_width, bold=False, min_size=56):
    size = max_size
    while size >= min_size:
        ft = font(size, bold)
        if all(text_size(draw, line, ft)[0] <= max_width for line in text_lines):
            return ft
        size -= 2
    return font(min_size, bold)


def center_text(draw, box, text, ft, fill=BLACK, gap=12):
    x1, y1, x2, y2 = box
    lines = text.split("\n")
    sizes = [text_size(draw, line, ft) for line in lines]
    total_h = sum(h for _, h in sizes) + gap * (len(lines) - 1)
    y = y1 + (y2 - y1 - total_h) / 2
    for line, (tw, th) in zip(lines, sizes):
        draw.text((x1 + (x2 - x1 - tw) / 2, y), line, font=ft, fill=fill)
        y += th + gap


def draw_polyline(draw, points, fill=BLUE, width=8, dashed=False):
    if dashed:
        for p1, p2 in zip(points, points[1:]):
            draw_dashed(draw, p1, p2, fill=fill, width=width)
    else:
        draw.line(points, fill=fill, width=width, joint="curve")


def draw_dashed(draw, p1, p2, fill=BLUE, width=8, dash=46, gap=34):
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
    size = 42
    x, y = tip
    p1 = (x - size * math.cos(angle - math.pi / 6), y - size * math.sin(angle - math.pi / 6))
    p2 = (x - size * math.cos(angle + math.pi / 6), y - size * math.sin(angle + math.pi / 6))
    draw.polygon([tip, p1, p2], fill=fill)


def open_triangle(draw, tip, direction="up", fill=WHITE, outline=BLUE):
    x, y = tip
    s = 56
    if direction == "up":
        pts = [(x, y), (x - s, y + 95), (x + s, y + 95)]
    elif direction == "left":
        pts = [(x, y), (x + 95, y - s), (x + 95, y + s)]
    elif direction == "right":
        pts = [(x, y), (x - 95, y - s), (x - 95, y + s)]
    else:
        pts = [(x, y), (x - s, y - 95), (x + s, y - 95)]
    draw.polygon(pts, fill=fill, outline=outline)
    draw.line([pts[0], pts[1], pts[2], pts[0]], fill=outline, width=8)


def class_box(draw, x, y, w, h, name, attributes, methods, stereotype=None):
    head_h = 200 if stereotype else 160
    padding = 46
    max_text_w = w - padding * 2
    member_ft = font(78, False)
    name_ft = fit_font(draw, name.split("\n"), 100, max_text_w, bold=True, min_size=72)
    line_h = 88

    draw.rectangle((x, y, x + w, y + h), outline=BLUE, width=8, fill=WHITE)
    draw.rectangle((x, y, x + w, y + head_h), outline=BLUE, width=8, fill=HEADER)

    if stereotype:
        stereo_ft = font(44, True)
        center_text(draw, (x, y + 16, x + w, y + 76), stereotype, stereo_ft, fill=BLUE)
        center_text(draw, (x, y + 76, x + w, y + head_h - 8), name, name_ft)
    else:
        center_text(draw, (x, y, x + w, y + head_h), name, name_ft)

    attr_lines = []
    for item in attributes:
        attr_lines.extend(wrap_line(draw, item, member_ft, max_text_w))
    method_lines = []
    for item in methods:
        method_lines.extend(wrap_line(draw, item, member_ft, max_text_w))

    attr_y = y + head_h + 44
    if attr_lines:
        for line in attr_lines:
            draw.text((x + padding, attr_y), line, font=member_ft, fill=BLACK)
            attr_y += line_h
        sep_y = attr_y + 28
    else:
        sep_y = y + head_h + 150
    sep_y = min(sep_y, y + h - 250)
    draw.line((x, sep_y, x + w, sep_y), fill=BLUE, width=8)

    method_y = sep_y + 48
    for line in method_lines:
        draw.text((x + padding, method_y), line, font=member_ft, fill=BLACK)
        method_y += line_h


def main():
    img = Image.new("RGB", (W, H), WHITE)
    draw = ImageDraw.Draw(img)

    boxes = {
        "jwt": (70, 95, 900, 820),
        "config": (1010, 70, 1660, 900),
        "service": (2760, 95, 1060, 650),
        "auth": (70, 1120, 1120, 920),
        "filter": (1220, 1120, 1440, 860),
        "uds": (2760, 1120, 1060, 730),
        "resolver": (420, 2720, 1320, 900),
        "udsi": (2050, 2720, 1680, 900),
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

    # Connector layer. Keep every connector orthogonal: only horizontal and vertical segments.
    config_bottom = mid_bottom("config")
    filter_top = mid_top("filter")
    draw_polyline(draw, [config_bottom, (config_bottom[0], 1040), (filter_top[0], 1040), filter_top])
    arrow_head(draw, filter_top, math.pi / 2)

    draw_polyline(draw, [(1230, 1480), (760, 1480), (760, 915)])
    arrow_head(draw, (760, 915), -math.pi / 2)

    filter_right = mid_right("filter")
    uds_left = mid_left("uds")
    draw_polyline(draw, [filter_right, (2720, filter_right[1]), (2720, uds_left[1]), uds_left])
    arrow_head(draw, uds_left, 0)

    draw_polyline(draw, [(520, 1120), (520, 1000), (3290, 1000), (3290, 745)])
    arrow_head(draw, (3290, 745), -math.pi / 2)

    resolver_top = mid_top("resolver")
    draw_polyline(draw, [(580, 2040), (580, 2260), (resolver_top[0], 2260), resolver_top])
    arrow_head(draw, mid_top("resolver"), math.pi / 2)

    draw_polyline(draw, [mid_right("resolver"), mid_left("udsi")])
    arrow_head(draw, mid_left("udsi"), math.pi)

    draw_polyline(draw, [(2850, 2720), (2850, 2260), (3260, 2260), (3260, 1850)], dashed=True)
    open_triangle(draw, (3260, 1850), direction="up")

    service_right = mid_right("service")
    draw_polyline(draw, [(2880, 3620), (3830, 3620), (3830, service_right[1]), service_right])
    arrow_head(draw, service_right, math.pi)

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
