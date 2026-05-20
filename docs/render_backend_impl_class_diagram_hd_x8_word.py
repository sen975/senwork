from PIL import Image, ImageDraw, ImageFont
import math


OUT = r"D:\homework\docs\campus-trade-backend-impl-class-diagram-hd-x8-word.png"

# High-resolution export for Word insertion. This is intentionally not fixed
# to 4K width; the image has enough pixels for clean downscaling in Word.
W, H = 9600, 7200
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

    if "ops:" in text:
        prefix, body = text.split("ops:", 1)
        pieces = [p.strip() for p in body.split(",")]
        lines = []
        current = "ops:"
        for piece in pieces:
            candidate = current + (" " if current != "ops:" else " ") + piece + ("," if piece != pieces[-1] else "")
            if text_size(draw, candidate, ft)[0] <= max_width:
                current = candidate
            else:
                lines.append(current.rstrip(","))
                current = "     " + piece + ("," if piece != pieces[-1] else "")
        if current.strip():
            lines.append(current.rstrip(","))
        return lines

    if "deps:" in text:
        prefix, body = text.split("deps:", 1)
        pieces = [p.strip() for p in body.split(",")]
        lines = []
        current = "deps:"
        for piece in pieces:
            candidate = current + " " + piece + ("," if piece != pieces[-1] else "")
            if text_size(draw, candidate, ft)[0] <= max_width:
                current = candidate
            else:
                lines.append(current.rstrip(","))
                current = "      " + piece + ("," if piece != pieces[-1] else "")
        if current.strip():
            lines.append(current.rstrip(","))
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


def fit_font(draw, text, max_size, max_width, bold=False, min_size=110):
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


def line(draw, points, width=10):
    draw.line(points, fill=BLUE, width=width, joint="curve")


def arrow_head(draw, tip, angle):
    size = 62
    x, y = tip
    left = (x - size * math.cos(angle - math.pi / 6), y - size * math.sin(angle - math.pi / 6))
    right = (x - size * math.cos(angle + math.pi / 6), y - size * math.sin(angle + math.pi / 6))
    draw.polygon([tip, left, right], fill=BLUE)


def arrow_polyline(draw, points):
    line(draw, points)
    x1, y1 = points[-2]
    x2, y2 = points[-1]
    angle = math.atan2(y2 - y1, x2 - x1)
    arrow_head(draw, points[-1], angle)


def class_box(draw, x, y, w, h, name, deps, ops):
    head_h = 220
    section_y = y + head_h + 390
    name_ft = fit_font(draw, name, 230, w - 130, bold=True, min_size=116)
    member_ft = font(160, False)
    line_gap = 190

    draw.rectangle((x, y, x + w, y + h), outline=BLUE, width=10, fill=WHITE)
    draw.rectangle((x, y, x + w, y + head_h), outline=BLUE, width=10, fill=HEADER)
    center_text(draw, (x, y, x + w, y + head_h), name, name_ft)

    draw.line((x, section_y, x + w, section_y), fill=BLUE, width=10)

    tx = x + 110
    ty = y + head_h + 70
    for item in wrap_text(draw, deps, member_ft, w - 220):
        draw.text((tx, ty), item, font=member_ft, fill=BLACK)
        ty += line_gap

    ty = section_y + 70
    for item in wrap_text(draw, ops, member_ft, w - 220):
        draw.text((tx, ty), item, font=member_ft, fill=BLACK)
        ty += line_gap


def main():
    img = Image.new("RGB", (W, H), WHITE)
    draw = ImageDraw.Draw(img)

    box_w = 3100
    box_h = 1180
    xs = [100, 3250, 6400]
    ys = [170, 2700, 5200]

    boxes = {
        "UserServiceImpl": (xs[0], ys[0], box_w, box_h),
        "ProductServiceImpl": (xs[1], ys[0], box_w, box_h),
        "AiAssistantServiceImpl": (xs[2], ys[0], box_w, box_h),
        "PurchaseRequestServiceImpl": (xs[0], ys[1], box_w, box_h),
        "ChatServiceImpl": (xs[1], ys[1], box_w, box_h),
        "ReviewServiceImpl": (xs[2], ys[1], box_w, box_h),
        "ReportServiceImpl": (xs[0], ys[2], box_w, box_h),
        "OrderServiceImpl": (xs[1], ys[2], box_w, box_h),
        "UserService": (xs[2], ys[2], box_w, box_h),
    }

    def top(name):
        x, y, w, _ = boxes[name]
        return x + w / 2, y

    def bottom(name):
        x, y, w, h = boxes[name]
        return x + w / 2, y + h

    def left(name):
        x, y, _, h = boxes[name]
        return x, y + h / 2

    def right(name):
        x, y, w, h = boxes[name]
        return x + w, y + h / 2

    # Draw connectors first so enlarged class boxes cover any passing lines.
    top_route_1 = ys[0] + box_h + 320
    top_route_2 = ys[0] + box_h + 560
    mid_route = ys[1] + box_h + 360
    bottom_route = ys[2] + box_h + 420

    arrow_polyline(draw, [bottom("UserServiceImpl"), (1650, top_route_1), (4800, top_route_1), top("ProductServiceImpl")])
    arrow_polyline(draw, [bottom("ProductServiceImpl"), (4800, top_route_2), (1650, top_route_2), top("PurchaseRequestServiceImpl")])
    arrow_polyline(draw, [bottom("ProductServiceImpl"), (4800, top_route_2 + 360), top("OrderServiceImpl")])
    arrow_polyline(draw, [bottom("AiAssistantServiceImpl"), (7950, top_route_2), (4800, top_route_2), top("OrderServiceImpl")])
    arrow_polyline(draw, [bottom("PurchaseRequestServiceImpl"), (1650, mid_route), (4800, mid_route), top("OrderServiceImpl")])
    arrow_polyline(draw, [bottom("ChatServiceImpl"), top("OrderServiceImpl")])
    arrow_polyline(draw, [bottom("ReviewServiceImpl"), (7950, mid_route), (4800, mid_route), top("OrderServiceImpl")])
    arrow_polyline(draw, [bottom("OrderServiceImpl"), (4800, mid_route + 520), (7950, mid_route + 520), top("UserService")])
    arrow_polyline(draw, [bottom("ReportServiceImpl"), (1650, bottom_route), (4800, bottom_route), bottom("OrderServiceImpl")])

    class_box(
        draw,
        *boxes["UserServiceImpl"],
        "UserServiceImpl",
        "deps: PasswordEncoder, JwtUtils",
        "ops: register(), login()",
    )
    class_box(
        draw,
        *boxes["ProductServiceImpl"],
        "ProductServiceImpl",
        "deps: UserService, UserWantMapper",
        "ops: publishProduct(), getProductPage()",
    )
    class_box(
        draw,
        *boxes["AiAssistantServiceImpl"],
        "AiAssistantServiceImpl",
        "deps: AiProperties, RestTemplate",
        "ops: recommendProducts(), buildPricing()",
    )
    class_box(
        draw,
        *boxes["PurchaseRequestServiceImpl"],
        "PurchaseRequestServiceImpl",
        "deps: UserService",
        "ops: publishRequest(), getRequestPage()",
    )
    class_box(
        draw,
        *boxes["ChatServiceImpl"],
        "ChatServiceImpl",
        "deps: MessageMapper, UserService",
        "ops: getOrCreateRoom(), sendMessage()",
    )
    class_box(
        draw,
        *boxes["ReviewServiceImpl"],
        "ReviewServiceImpl",
        "deps: UserService",
        "ops: getByOrderId(), fillReviewDetails()",
    )
    class_box(
        draw,
        *boxes["ReportServiceImpl"],
        "ReportServiceImpl",
        "deps: OrderService, UserService, AI",
        "ops: createOrderReport(), handleReport()",
    )
    class_box(
        draw,
        *boxes["OrderServiceImpl"],
        "OrderServiceImpl",
        "deps: ProductService, RequestService",
        "ops: createOrder(), submitReview()",
    )
    class_box(
        draw,
        *boxes["UserService"],
        "UserService",
        "core interface of user query",
        "ops: login(), getUserByUsername()",
    )

    img.save(OUT, quality=100, dpi=(DPI, DPI))


if __name__ == "__main__":
    main()
