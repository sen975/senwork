from PIL import Image, ImageDraw, ImageFont
import math


OUT = r"D:\homework\docs\campus-trade-ai-class-diagram-hd-x8-word.png"
W, H = 9000, 6200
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


def class_box(draw, x, y, w, h, name, members, stereotype=None):
    head_h = 260 if stereotype else 220
    pad = 95
    member_ft = font(126, False)
    name_ft = fit_font(draw, name, 172, w - pad * 2, bold=True, min_size=92)
    stereo_ft = font(82, True)

    draw.rectangle((x, y, x + w, y + h), outline=BLUE, width=9, fill=WHITE)
    draw.rectangle((x, y, x + w, y + head_h), outline=BLUE, width=9, fill=HEADER)

    if stereotype:
        center_text(draw, (x, y + 16, x + w, y + 100), stereotype, stereo_ft, fill=BLUE)
        center_text(draw, (x, y + 96, x + w, y + head_h), name, name_ft)
    else:
        center_text(draw, (x, y, x + w, y + head_h), name, name_ft)

    ty = y + head_h + 78
    for item in members:
        for line in wrap_text(draw, item, member_ft, w - pad * 2):
            draw.text((x + pad, ty), line, font=member_ft, fill=BLACK)
            ty += 154


def main():
    img = Image.new("RGB", (W, H), WHITE)
    draw = ImageDraw.Draw(img)

    boxes = {
        "props": (250, 170, 2100, 1000),
        "product": (3450, 170, 2300, 1020),
        "ai": (6600, 170, 2200, 1000),
        "controller": (800, 2450, 3300, 1020),
        "impl": (4880, 2450, 3300, 1020),
        "chat": (250, 5080, 2100, 900),
        "pricing": (3450, 5080, 2300, 900),
        "response": (6600, 5080, 2200, 900),
    }

    def top(k):
        x, y, w, _ = boxes[k]
        return x + w / 2, y

    def bottom(k):
        x, y, w, h = boxes[k]
        return x + w / 2, y + h

    # Orthogonal connector layer.
    arrow_polyline(draw, [bottom("props"), (1300, 1660), (2450, 1660), (2450, 2450)])
    arrow_polyline(draw, [bottom("product"), (4600, 1660), (2450, 1660), (2450, 2450)])
    arrow_polyline(draw, [bottom("ai"), (7700, 1660), (6530, 1660), (6530, 2450)])
    arrow_polyline(draw, [bottom("controller"), (2450, 4250), (1300, 4250), top("chat")])
    arrow_polyline(draw, [bottom("impl"), (6530, 4250), (4600, 4250), top("pricing")])
    arrow_polyline(draw, [bottom("impl"), (6530, 4250), (7700, 4250), top("response")])

    class_box(
        draw,
        *boxes["props"],
        "AiProperties",
        ["- enabled : boolean", "- apiUrl / model", "- timeoutMs / maxTokens"],
    )
    class_box(
        draw,
        *boxes["product"],
        "ProductService",
        ["+ listAiReferenceProducts(...)", "+ getProductPage(...)"],
        stereotype="<<interface>>",
    )
    class_box(
        draw,
        *boxes["ai"],
        "AiAssistantService",
        ["+ recommendProducts(...)", "+ buildPricingSuggestion(...)"],
        stereotype="<<interface>>",
    )
    class_box(
        draw,
        *boxes["controller"],
        "AiCustomerServiceController",
        ["- aiAssistantService : AiAssistantService", "- productService : ProductService"],
    )
    class_box(
        draw,
        *boxes["impl"],
        "AiAssistantServiceImpl",
        ["- aiProperties : AiProperties", "- aiRestTemplate / objectMapper"],
    )
    class_box(
        draw,
        *boxes["chat"],
        "AiChatRequestDTO",
        ["message / category / limit", "for recommendation input"],
    )
    class_box(
        draw,
        *boxes["pricing"],
        "AiPricingDTO",
        ["title / description / category", "for pricing input"],
    )
    class_box(
        draw,
        *boxes["response"],
        "AiSuggestionResponse",
        ["success / title / summary", "suggestion / reason"],
    )

    img.save(OUT, quality=100, dpi=(DPI, DPI))


if __name__ == "__main__":
    main()
