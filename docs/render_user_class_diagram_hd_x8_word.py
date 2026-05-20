from PIL import Image, ImageDraw, ImageFont
import math


OUT = r"D:\homework\docs\campus-trade-user-class-diagram-hd-x8-word.png"
W, H = 9000, 5200
DPI = 600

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


def wrap_text(draw, text, ft, max_width):
    if text_size(draw, text, ft)[0] <= max_width:
        return [text]
    if " : " in text:
        left, right = text.split(" : ", 1)
        parts = [left + " :", right]
        if all(text_size(draw, part, ft)[0] <= max_width for part in parts):
            return parts
    if " / " in text:
        parts = text.split(" / ")
        lines = []
        current = parts[0]
        for part in parts[1:]:
            candidate = current + " / " + part
            if text_size(draw, candidate, ft)[0] <= max_width:
                current = candidate
            else:
                lines.append(current + " /")
                current = part
        lines.append(current)
        return lines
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


def fit_font(draw, text, max_size, max_width, bold=False, min_size=92):
    size = max_size
    while size >= min_size:
        ft = font(size, bold)
        if text_size(draw, text, ft)[0] <= max_width:
            return ft
        size -= 4
    return font(min_size, bold)


def center_text(draw, box, text, ft, fill=BLACK):
    x1, y1, x2, y2 = box
    tw, th = text_size(draw, text, ft)
    draw.text((x1 + (x2 - x1 - tw) / 2, y1 + (y2 - y1 - th) / 2 - 4), text, font=ft, fill=fill)


def arrow_head(draw, tip, angle):
    size = 58
    x, y = tip
    p1 = (x - size * math.cos(angle - math.pi / 6), y - size * math.sin(angle - math.pi / 6))
    p2 = (x - size * math.cos(angle + math.pi / 6), y - size * math.sin(angle + math.pi / 6))
    draw.polygon([tip, p1, p2], fill=BLUE)


def arrow_polyline(draw, points, width=9):
    draw.line(points, fill=BLUE, width=width, joint="curve")
    x1, y1 = points[-2]
    x2, y2 = points[-1]
    arrow_head(draw, points[-1], math.atan2(y2 - y1, x2 - x1))


def label(draw, text, x, y):
    ft = font(100, True)
    draw.text((x, y), text, font=ft, fill=BLUE)


def class_box(draw, x, y, w, h, name, members):
    head_h = 220
    pad = 95
    member_ft = font(126, False)
    name_ft = fit_font(draw, name, 172, w - pad * 2, bold=True, min_size=94)

    draw.rectangle((x, y, x + w, y + h), outline=BLUE, width=9, fill=WHITE)
    draw.rectangle((x, y, x + w, y + head_h), outline=BLUE, width=9, fill=HEADER)
    center_text(draw, (x, y, x + w, y + head_h), name, name_ft)

    ty = y + head_h + 78
    for item in members:
        for line in wrap_text(draw, item, member_ft, w - pad * 2):
            draw.text((x + pad, ty), line, font=member_ft, fill=BLACK)
            ty += 152


def main():
    img = Image.new("RGB", (W, H), WHITE)
    draw = ImageDraw.Draw(img)

    boxes = {
        "auth": (150, 170, 2400, 1280),
        "service": (3300, 170, 2500, 1280),
        "jwt": (6500, 170, 2300, 1280),
        "user": (1250, 2480, 2500, 920),
        "resolver": (5300, 3550, 2600, 1120),
    }

    def top(k):
        x, y, w, _ = boxes[k]
        return x + w / 2, y

    def bottom(k):
        x, y, w, h = boxes[k]
        return x + w / 2, y + h

    def left(k):
        x, y, _, h = boxes[k]
        return x, y + h / 2

    def right(k):
        x, y, w, h = boxes[k]
        return x + w, y + h / 2

    # Orthogonal connectors.
    auth_r = right("auth")
    service_l = left("service")
    arrow_polyline(draw, [auth_r, (2920, auth_r[1]), (2920, service_l[1]), service_l])
    label(draw, "call", 2740, auth_r[1] - 120)

    service_r = right("service")
    jwt_l = left("jwt")
    arrow_polyline(draw, [service_r, (6150, service_r[1]), (6150, jwt_l[1]), jwt_l])
    label(draw, "token", 5920, service_r[1] - 120)

    user_top = top("user")
    arrow_polyline(draw, [bottom("service"), (4550, 1850), (2500, 1850), user_top])

    resolver_top = top("resolver")
    auth_bottom = bottom("auth")
    arrow_polyline(draw, [auth_bottom, (auth_bottom[0], 2160), (6500, 2160), (6500, resolver_top[1]), resolver_top])
    label(draw, "resolve", 6620, 2360)

    class_box(
        draw,
        *boxes["auth"],
        "AuthController",
        [
            "- userService : UserService",
            "- currentUserResolver : CurrentUserResolver",
            "+ register()",
            "+ login()",
            "+ submitVerification()",
        ],
    )
    class_box(
        draw,
        *boxes["service"],
        "UserServiceImpl",
        [
            "- passwordEncoder : PasswordEncoder",
            "- jwtUtils : JwtUtils",
            "+ register()",
            "+ login()",
            "+ submitStudentVerification()",
        ],
    )
    class_box(
        draw,
        *boxes["jwt"],
        "JwtUtils",
        [
            "- secret / expiration",
            "+ generateToken()",
            "+ validateToken()",
            "+ getUsernameFromToken()",
        ],
    )
    class_box(
        draw,
        *boxes["user"],
        "User",
        [
            "id / username / password",
            "studentId / school / verified",
            "creditScore / role / status",
        ],
    )
    class_box(
        draw,
        *boxes["resolver"],
        "CurrentUserResolver",
        [
            "- userService : UserService",
            "+ requireUser()",
            "+ resolveUser()",
            "+ resolveUserId()",
        ],
    )

    img.save(OUT, quality=100, dpi=(DPI, DPI))


if __name__ == "__main__":
    main()
