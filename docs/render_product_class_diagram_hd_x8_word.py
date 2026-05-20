from PIL import Image, ImageDraw, ImageFont
import math


OUT = r"D:\homework\docs\campus-trade-product-class-diagram-hd-x8-word.png"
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
    draw.text((x, y), text, font=font(96, True), fill=BLUE)


def class_box(draw, x, y, w, h, name, members):
    head_h = 220
    pad = 95
    member_ft = font(124, False)
    name_ft = fit_font(draw, name, 172, w - pad * 2, bold=True, min_size=88)

    draw.rectangle((x, y, x + w, y + h), outline=BLUE, width=9, fill=WHITE)
    draw.rectangle((x, y, x + w, y + head_h), outline=BLUE, width=9, fill=HEADER)
    center_text(draw, (x, y, x + w, y + head_h), name, name_ft)

    ty = y + head_h + 76
    for item in members:
        for line in wrap_text(draw, item, member_ft, w - pad * 2):
            draw.text((x + pad, ty), line, font=member_ft, fill=BLACK)
            ty += 148


def main():
    img = Image.new("RGB", (W, H), WHITE)
    draw = ImageDraw.Draw(img)

    boxes = {
        "controller": (260, 160, 2500, 1280),
        "service": (1950, 2050, 2750, 1240),
        "admin": (5200, 160, 2850, 1280),
        "product": (6500, 2050, 2200, 1040),
        "ai": (5000, 3900, 2800, 1000),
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
    ctrl_bottom = bottom("controller")
    service_top = top("service")
    arrow_polyline(draw, [ctrl_bottom, (ctrl_bottom[0], 1700), (service_top[0], 1700), service_top])
    label(draw, "call", 2500, 1590)

    admin_left = left("admin")
    service_right = right("service")
    arrow_polyline(draw, [admin_left, (4820, admin_left[1]), (4820, service_right[1]), service_right])
    label(draw, "review", 4885, 1280)

    product_left = left("product")
    arrow_polyline(draw, [service_right, (5600, service_right[1]), (5600, product_left[1]), product_left])
    label(draw, "entity", 5650, service_right[1] - 110)

    ai_top = top("ai")
    arrow_polyline(draw, [service_right, (4820, service_right[1]), (4820, ai_top[1]), ai_top])
    label(draw, "AI audit", 4885, 3220)

    class_box(
        draw,
        *boxes["controller"],
        "ProductController",
        [
            "- productService : ProductService",
            "- currentUserResolver : CurrentUserResolver",
            "+ publishProduct()",
            "+ getProductPage()",
            "+ wantProduct()",
        ],
    )
    class_box(
        draw,
        *boxes["service"],
        "ProductServiceImpl",
        [
            "- userService / userWantMapper",
            "- aiAssistantService",
            "+ publishProduct()",
            "+ updateProduct()",
            "+ listAiReferenceProducts()",
        ],
    )
    class_box(
        draw,
        *boxes["admin"],
        "AdminProductController",
        [
            "- productService : ProductService",
            "+ getProducts()",
            "+ aiReviewProduct()",
            "+ approveProduct()",
            "+ rejectProduct()",
        ],
    )
    class_box(
        draw,
        *boxes["product"],
        "Product",
        [
            "title / description / price",
            "category / conditionLevel",
            "status / auditStatus / auditSource",
        ],
    )
    class_box(
        draw,
        *boxes["ai"],
        "AiAssistantServiceImpl",
        [
            "- aiProperties / aiRestTemplate",
            "+ reviewProduct()",
            "+ recommendProducts()",
            "+ buildPricingSuggestion()",
        ],
    )

    img.save(OUT, quality=100, dpi=(DPI, DPI))


if __name__ == "__main__":
    main()
