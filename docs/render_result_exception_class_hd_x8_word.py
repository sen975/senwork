from PIL import Image, ImageDraw, ImageFont
import math


OUT = r"D:\homework\docs\campus-trade-result-exception-class-hd-x8-word.png"
W, H = 8600, 5600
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
    if " / " in text:
        parts = text.split(" / ")
        return [parts[0] + " /"] + parts[1:]
    if " : " in text:
        left, right = text.split(" : ", 1)
        candidates = [left + " :", right]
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


def class_box(draw, x, y, w, h, name, members, methods=None):
    methods = methods or []
    head_h = 210
    pad = 100
    member_ft = font(128, False)
    name_ft = fit_font(draw, name, 176, w - pad * 2, bold=True, min_size=98)

    draw.rectangle((x, y, x + w, y + h), outline=BLUE, width=9, fill=WHITE)
    draw.rectangle((x, y, x + w, y + head_h), outline=BLUE, width=9, fill=HEADER)
    center_text(draw, (x, y, x + w, y + head_h), name, name_ft)

    if methods:
        section_y = y + head_h + max(360, 175 * max(1, len(members)))
        section_y = min(section_y, y + h - 360)
        draw.line((x, section_y, x + w, section_y), fill=BLUE, width=9)
    else:
        section_y = None

    ty = y + head_h + 72
    for member in members:
        for line in wrap_text(draw, member, member_ft, w - pad * 2):
            draw.text((x + pad, ty), line, font=member_ft, fill=BLACK)
            ty += 155

    if methods:
        ty = section_y + 72
        for method in methods:
            for line in wrap_text(draw, method, member_ft, w - pad * 2):
                draw.text((x + pad, ty), line, font=member_ft, fill=BLACK)
                ty += 155


def main():
    img = Image.new("RGB", (W, H), WHITE)
    draw = ImageDraw.Draw(img)

    boxes = {
        "result": (360, 170, 2500, 1050),
        "error": (5480, 170, 2600, 1050),
        "controller": (360, 2040, 1300, 940),
        "business": (2100, 2040, 2400, 940),
        "handler": (5160, 2040, 2900, 1050),
        "validation": (2300, 4260, 2800, 980),
        "generic": (5860, 4260, 2500, 980),
    }

    def top(k):
        x, y, w, _ = boxes[k]
        return x + w / 2, y

    def bottom(k):
        x, y, w, h = boxes[k]
        return x + w / 2, y + h

    # Connector layer.
    arrow_polyline(draw, [bottom("result"), (1610, 1510), (1010, 1510), top("controller")])
    arrow_polyline(draw, [bottom("result"), (1610, 1510), (3300, 1510), top("business")])
    arrow_polyline(draw, [bottom("error"), (6780, 1510), (6610, 1510), top("handler")])
    arrow_polyline(draw, [bottom("handler"), (6610, 3500), (3700, 3500), top("validation")])
    arrow_polyline(draw, [bottom("handler"), (6610, 3630), (7110, 3630), top("generic")])
    arrow_polyline(draw, [bottom("controller"), (1010, 3550), (3700, 3550), top("validation")])
    arrow_polyline(draw, [bottom("business"), (3300, 3690), (7110, 3690), top("generic")])

    class_box(
        draw,
        *boxes["result"],
        "Result<T>",
        ["- code : Integer", "- message : String", "- data : T"],
    )
    class_box(
        draw,
        *boxes["error"],
        "ErrorCode",
        [
            "+ SUCCESS(200, ...)",
            "+ PARAM_ERROR(400, ...)",
            "+ INTERNAL_ERROR(500, ...)",
        ],
    )
    class_box(
        draw,
        *boxes["controller"],
        "Controller",
        ["return", "Result<T>"],
    )
    class_box(
        draw,
        *boxes["business"],
        "BusinessException",
        ["- code : Integer"],
        ["+ BusinessException(ErrorCode)"],
    )
    class_box(
        draw,
        *boxes["handler"],
        "GlobalExceptionHandler",
        [
            "+ handleBusinessException(...) : Result",
            "+ handleValidationException(...) : Result",
            "+ handleException(...) : Result",
        ],
    )
    class_box(
        draw,
        *boxes["validation"],
        "Validation Exception",
        ["MethodArgumentNotValidException", "BindException"],
    )
    class_box(
        draw,
        *boxes["generic"],
        "Generic Exception",
        ["Runtime exception / system error", "falls back to 500 response"],
    )

    img.save(OUT, quality=100, dpi=(DPI, DPI))


if __name__ == "__main__":
    main()
