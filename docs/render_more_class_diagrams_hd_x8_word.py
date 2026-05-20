from PIL import Image, ImageDraw, ImageFont
import math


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


def fit_font(draw, text, max_size, max_width, bold=False, min_size=88):
    size = max_size
    while size >= min_size:
        ft = font(size, bold)
        if text_size(draw, text, ft)[0] <= max_width:
            return ft
        size -= 4
    return font(min_size, bold)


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


def class_box(draw, x, y, w, h, name, members, split=False):
    head_h = 220
    pad = 95
    member_ft = font(124, False)
    name_ft = fit_font(draw, name, 172, w - pad * 2, bold=True, min_size=86)

    draw.rectangle((x, y, x + w, y + h), outline=BLUE, width=9, fill=WHITE)
    draw.rectangle((x, y, x + w, y + head_h), outline=BLUE, width=9, fill=HEADER)
    center_text(draw, (x, y, x + w, y + head_h), name, name_ft)

    ty = y + head_h + 76
    for item in members:
        for line in wrap_text(draw, item, member_ft, w - pad * 2):
            draw.text((x + pad, ty), line, font=member_ft, fill=BLACK)
            ty += 148


def split_service_box(draw, x, y, w, h, columns):
    head_h = 220
    col_w = w / len(columns)
    draw.rectangle((x, y, x + w, y + h), outline=BLUE, width=9, fill=WHITE)
    draw.rectangle((x, y, x + w, y + head_h), outline=BLUE, width=9, fill=HEADER)
    for i, (name, members) in enumerate(columns):
        cx1 = x + i * col_w
        cx2 = x + (i + 1) * col_w
        if i:
            draw.line((cx1, y, cx1, y + h), fill=BLUE, width=9)
        center_text(draw, (cx1, y, cx2, y + head_h), name, fit_font(draw, name, 150, col_w - 160, True, 72))
        ty = y + head_h + 92
        ft = font(118, False)
        for item in members:
            for line in wrap_text(draw, item, ft, col_w - 160):
                draw.text((cx1 + 80, ty), line, font=ft, fill=BLACK)
                ty += 145


def make_request():
    W, H = 7600, 4200
    img = Image.new("RGB", (W, H), WHITE)
    draw = ImageDraw.Draw(img)
    boxes = {
        "controller": (300, 180, 2700, 1120),
        "service": (2100, 1750, 2800, 1180),
        "entity": (5000, 3150, 2200, 880),
    }
    arrow_polyline(draw, [(1650, 1300), (1650, 1550), (3500, 1550), (3500, 1750)])
    label(draw, "call", 2860, 1430)
    arrow_polyline(draw, [(4900, 2340), (5300, 2340), (5300, 3150)])
    label(draw, "entity", 5360, 2600)
    class_box(draw, *boxes["controller"], "PurchaseRequestController", [
        "- purchaseRequestService", "- currentUserResolver", "+ publishRequest()",
        "+ getRequestPage()", "+ getRequestDetail()",
    ])
    class_box(draw, *boxes["service"], "PurchaseRequestServiceImpl", [
        "- userService : UserService", "+ publishRequest()", "+ updateRequest()",
        "+ getRequestPage()", "+ incrementViewCount()",
    ])
    class_box(draw, *boxes["entity"], "PurchaseRequest", [
        "title / description", "budgetMin / budgetMax", "category / tradeLocation / status",
    ])
    img.save(r"D:\homework\docs\campus-trade-request-class-diagram-hd-x8-word.png", quality=100, dpi=(DPI, DPI))


def make_chat_order():
    W, H = 9200, 5600
    img = Image.new("RGB", (W, H), WHITE)
    draw = ImageDraw.Draw(img)
    boxes = {
        "chat_controller": (250, 170, 2500, 1180),
        "ws_controller": (3650, 170, 2600, 1180),
        "chat_service": (1650, 2200, 2900, 1180),
        "room": (5600, 2200, 2500, 980),
        "order": (5900, 4100, 2800, 1180),
    }
    arrow_polyline(draw, [(1500, 1350), (1500, 1650), (3100, 1650), (3100, 2200)])
    label(draw, "chat", 2450, 1535)
    arrow_polyline(draw, [(4950, 1350), (4950, 1650), (3100, 1650), (3100, 2200)])
    label(draw, "message", 3900, 1535)
    arrow_polyline(draw, [(4550, 2790), (5050, 2790), (5050, 2690), (5600, 2690)])
    label(draw, "room", 5080, 2550)
    arrow_polyline(draw, [(2750, 760), (5000, 760), (5000, 4600), (5900, 4600)])
    label(draw, "order", 5090, 2980)
    class_box(draw, *boxes["chat_controller"], "ChatController", [
        "- chatService / orderService", "- currentUserResolver", "+ getOrCreateRoom()",
        "+ getMessages()", "+ createOrder()",
    ])
    class_box(draw, *boxes["ws_controller"], "WebSocketController", [
        "- chatService / userService", "- simpMessagingTemplate", "+ sendMessage()", "+ handleTyping()",
    ])
    class_box(draw, *boxes["chat_service"], "ChatServiceImpl", [
        "- messageMapper / userService", "- simpMessagingTemplate", "+ getOrCreateRoom()",
        "+ getMessages()", "+ sendMessage()",
    ])
    class_box(draw, *boxes["room"], "ChatRoom", [
        "productId / requestId", "user1Id / user2Id", "lastMessage / lastMessageTime",
    ])
    class_box(draw, *boxes["order"], "OrderServiceImpl", [
        "- productService / requestService", "- userService / reviewService",
        "+ createOrder()", "+ payOrder()", "+ submitReview()",
    ])
    img.save(r"D:\homework\docs\campus-trade-chat-order-class-diagram-hd-x8-word.png", quality=100, dpi=(DPI, DPI))


def make_admin():
    W, H = 9000, 4200
    img = Image.new("RGB", (W, H), WHITE)
    draw = ImageDraw.Draw(img)
    top = {
        "user": (180, 150, 2500, 1220),
        "product": (3250, 150, 2500, 1220),
        "report": (6320, 150, 2500, 1220),
    }
    service = (1500, 2500, 6100, 1200)
    for key, x_mid, label_text in [("user", 2500, "user service"), ("product", 4550, "product service"), ("report", 6600, "report service")]:
        x, y, w, h = top[key]
        arrow_polyline(draw, [(x + w / 2, y + h), (x + w / 2, 1850), (x_mid, 1850), (x_mid, service[1])])
        label(draw, label_text, x_mid - 360, 1720)
    class_box(draw, *top["user"], "AdminUserController", [
        "- userService : UserService", "+ getUsers()", "+ updateUserStatus()", "+ updateVerification()",
    ])
    class_box(draw, *top["product"], "AdminProductController", [
        "- productService : ProductService", "+ getProducts()", "+ approveProduct()", "+ rejectProduct()",
    ])
    class_box(draw, *top["report"], "AdminReportController", [
        "- reportService : ReportService", "+ getReports()", "+ aiReviewReport()", "+ handleReport()",
    ])
    split_service_box(draw, *service, [
        ("UserServiceImpl", ["+ getAdminUsers()", "+ adminUpdateStatus()", "+ adminUpdateVerification()"]),
        ("ProductServiceImpl", ["+ getAdminProductPage()", "+ approveProduct()", "+ rejectProduct()"]),
        ("ReportServiceImpl", ["+ getAdminReports()", "+ aiReviewReport()", "+ handleReport()"]),
    ])
    img.save(r"D:\homework\docs\campus-trade-admin-class-diagram-hd-x8-word.png", quality=100, dpi=(DPI, DPI))


def make_ai_customer():
    W, H = 9200, 5600
    img = Image.new("RGB", (W, H), WHITE)
    draw = ImageDraw.Draw(img)
    boxes = {
        "controller": (200, 160, 2600, 1180),
        "product": (3300, 160, 2500, 1180),
        "props": (6500, 160, 2300, 1000),
        "impl": (4950, 2200, 2900, 1180),
        "chat": (1200, 4300, 2500, 900),
        "pricing": (3700, 4300, 2500, 900),
        "response": (6500, 4300, 2500, 900),
    }
    arrow_polyline(draw, [(2800, 750), (3300, 750)])
    label(draw, "reference", 2850, 610)
    arrow_polyline(draw, [(4550, 1340), (4550, 1800), (4950, 1800), (4950, 2790)])
    label(draw, "call AI", 4590, 1540)
    arrow_polyline(draw, [(6400, 2200), (6400, 1600), (7650, 1600), (7650, 1160)])
    label(draw, "config", 7070, 1470)
    arrow_polyline(draw, [(1500, 1340), (1500, 3400), (2450, 3400), (2450, 4300)])
    label(draw, "chat input", 1690, 3290)
    arrow_polyline(draw, [(1500, 1340), (1500, 3400), (4950, 3400), (4950, 4300)])
    label(draw, "pricing input", 3300, 3290)
    arrow_polyline(draw, [(6400, 3380), (6400, 3800), (7750, 3800), (7750, 4300)])
    label(draw, "response", 7060, 3660)
    class_box(draw, *boxes["controller"], "AiCustomerServiceController", [
        "- aiAssistantService", "- productService", "+ recommendProducts()", "+ buildPricingSuggestion()",
    ])
    class_box(draw, *boxes["product"], "ProductService", [
        "+ listAiReferenceProducts()", "+ getProductPage()", "+ getProductDetail()",
    ])
    class_box(draw, *boxes["props"], "AiProperties", [
        "enabled / apiUrl / model", "timeoutMs / maxTokens / logDir",
    ])
    class_box(draw, *boxes["impl"], "AiAssistantServiceImpl", [
        "- aiProperties / aiRestTemplate", "+ recommendProducts()", "+ buildPricingSuggestion()", "+ reviewProduct()",
    ])
    class_box(draw, *boxes["chat"], "AiChatRequestDTO", [
        "message / category / conditionLevel", "limit / scene input",
    ])
    class_box(draw, *boxes["pricing"], "AiPricingDTO", [
        "title / description / category", "conditionLevel / originalPrice",
    ])
    class_box(draw, *boxes["response"], "AiSuggestionResponse", [
        "success / title / summary", "suggestion / reason / rawContent",
    ])
    img.save(r"D:\homework\docs\campus-trade-ai-customer-class-diagram-hd-x8-word.png", quality=100, dpi=(DPI, DPI))


def main():
    make_request()
    make_chat_order()
    make_admin()
    make_ai_customer()


if __name__ == "__main__":
    main()
