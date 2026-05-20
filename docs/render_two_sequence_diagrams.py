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


def draw_center_text(draw, x, y, text, ft):
    b = draw.textbbox((0, 0), text, font=ft)
    draw.text((x - (b[2] - b[0]) / 2, y - (b[3] - b[1]) / 2), text, font=ft, fill="black")


def draw_multi_center(draw, x, y, lines, ft, gap=6):
    bbs = [draw.textbbox((0, 0), line, font=ft) for line in lines]
    heights = [b[3] - b[1] for b in bbs]
    total = sum(heights) + gap * (len(lines) - 1)
    cy = y - total / 2
    for line, b, h in zip(lines, bbs, heights):
        draw.text((x - (b[2] - b[0]) / 2, cy), line, font=ft, fill="black")
        cy += h + gap


def arrow(draw, p1, p2, width=8):
    x1, y1 = p1
    x2, y2 = p2
    draw.line((x1, y1, x2, y2), fill="black", width=width)
    angle = math.atan2(y2 - y1, x2 - x1)
    size = 14 * SCALE / 4
    left = (x2 - size * math.cos(angle - math.pi / 6), y2 - size * math.sin(angle - math.pi / 6))
    right = (x2 - size * math.cos(angle + math.pi / 6), y2 - size * math.sin(angle + math.pi / 6))
    draw.polygon([p2, left, right], fill="black")


def note(draw, x, y, w, h, text):
    draw.rectangle((sx(x), sx(y), sx(x + w), sx(y + h)), outline="black", width=sx(1.5), fill="white")
    ty = sx(y + 12)
    for line in text.split("\n"):
        draw.text((sx(x + 18), ty), line, font=font(26, True), fill="black")
        b = draw.textbbox((sx(x + 18), ty), line, font=font(26, True))
        ty += (b[3] - b[1]) + sx(2)


def render_result_exception():
    img = Image.new("RGB", (PW, PH), "white")
    draw = ImageDraw.Draw(img)
    parts = [
        ("Front End", 145, 55, 80, 180, 64),
        ("Controller", 450, 340, 80, 220, 64),
        ("Service", 795, 700, 80, 190, 64),
        ("GlobalExceptionHandler\n/ BusinessException", 1210, 1030, 80, 360, 64),
        ("Result<T>", 1580, 1490, 80, 180, 64),
    ]
    for label, cx, x, y, w, h in parts:
        draw.rectangle((sx(x), sx(y), sx(x + w), sx(y + h)), outline="black", width=sx(2.2), fill="white")
        draw_multi_center(draw, sx(cx), sx(y + h / 2), label.split("\n"), font(28, True), gap=sx(4))
        draw.line((sx(cx), sx(y + h), sx(cx), sx(1180)), fill=(90, 90, 90), width=sx(1))
    for x, y, h in [(440, 180, 780), (785, 245, 430), (1200, 725, 205), (1570, 355, 120), (1570, 850, 80)]:
        draw.rectangle((sx(x), sx(y), sx(x + 20), sx(y + h)), outline="black", width=sx(2), fill="white")
    arrow(draw, (sx(145), sx(210)), (sx(440), sx(210)), sx(2.1)); note(draw, 205, 176, 330, 52, "1. 前端发起接口请求")
    arrow(draw, (sx(460), sx(280)), (sx(785), sx(280)), sx(2.1)); note(draw, 525, 246, 315, 52, "2. 控制器调用业务服务")
    draw.rectangle((sx(60), sx(330), sx(1690), sx(1110)), outline="black", width=sx(2)); draw.rectangle((sx(78), sx(342), sx(160), sx(380)), outline="black", width=sx(1.5), fill="white"); draw.text((sx(98), sx(347)), "Alt", font=font(24, True), fill="black"); draw.text((sx(180), sx(347)), "处理成功", font=font(24, True), fill="black")
    arrow(draw, (sx(805), sx(390)), (sx(1570), sx(390)), sx(2.1)); note(draw, 980, 356, 345, 52, "3. 构建 Result.success() 返回结果")
    arrow(draw, (sx(1570), sx(460)), (sx(460), sx(460)), sx(2.1)); note(draw, 910, 426, 330, 52, "4. 返回统一结果 Result<T>")
    arrow(draw, (sx(440), sx(530)), (sx(145), sx(530)), sx(2.1)); note(draw, 180, 496, 350, 52, "5. 返回统一成功响应")
    draw.line((sx(64), sx(600), sx(1690), sx(600)), fill=(90, 90, 90), width=sx(1)); draw.text((sx(180), sx(607)), "发生异常", font=font(24, True), fill="black")
    arrow(draw, (sx(805), sx(680)), (sx(1200), sx(680)), sx(2.1)); note(draw, 915, 646, 330, 52, "6. 抛出业务异常或参数异常")
    draw.line((sx(1220), sx(750), sx(1360), sx(750)), fill="black", width=sx(2.1)); draw.line((sx(1360), sx(750), sx(1360), sx(805)), fill="black", width=sx(2.1)); arrow(draw, (sx(1360), sx(805)), (sx(1220), sx(805)), sx(2.1)); note(draw, 1370, 752, 210, 50, "7. 匹配对应异常处理器")
    arrow(draw, (sx(1220), sx(875)), (sx(1570), sx(875)), sx(2.1)); note(draw, 1260, 841, 310, 52, "8. 构建 Result.error() 返回结果")
    arrow(draw, (sx(1570), sx(930)), (sx(145), sx(930)), sx(2.1)); note(draw, 650, 896, 455, 52, "9. 返回统一错误响应结果")
    note(draw, 190, 986, 470, 52, "10. 前端按统一格式解析响应")
    img.save(r"d:\homework\docs\campus-trade-result-exception-sequence-a4-xl.png")


def render_ai():
    img = Image.new("RGB", (PW, PH), "white")
    draw = ImageDraw.Draw(img)
    parts = [
        ("Front End", 125, 35, 80, 180, 64),
        ("AiCustomerServiceController\n/ CurrentUserResolver", 475, 285, 80, 380, 64),
        ("ProductService", 875, 755, 80, 240, 64),
        ("AiAssistantService\n/ AiAssistantServiceImpl", 1230, 1085, 80, 290, 64),
        ("AiProperties\n/ AI API", 1595, 1480, 80, 230, 64),
    ]
    for label, cx, x, y, w, h in parts:
        draw.rectangle((sx(x), sx(y), sx(x + w), sx(y + h)), outline="black", width=sx(2.4), fill="white")
        draw_multi_center(draw, sx(cx), sx(y + h / 2), label.split("\n"), font(26, True), gap=sx(4))
        draw.line((sx(cx), sx(y + h), sx(cx), sx(1180)), fill=(90, 90, 90), width=sx(1))
    for x, y, h in [(465, 185, 840), (865, 350, 350), (1220, 510, 360), (1585, 600, 160)]:
        draw.rectangle((sx(x), sx(y), sx(x + 20), sx(y + h)), outline="black", width=sx(2), fill="white")
    arrow(draw, (sx(125), sx(220)), (sx(465), sx(220)), sx(2.1)); note(draw, 185, 188, 430, 52, "1. 用户提交 AI 推荐或定价请求")
    draw.line((sx(485), sx(295), sx(585), sx(295)), fill="black", width=sx(2.1)); draw.line((sx(585), sx(295), sx(585), sx(350)), fill="black", width=sx(2.1)); arrow(draw, (sx(585), sx(350)), (sx(485), sx(350)), sx(2.1)); note(draw, 595, 298, 335, 50, "2. 解析当前用户身份信息")
    draw.rectangle((sx(55), sx(360), sx(1695), sx(1100)), outline="black", width=sx(2)); draw.rectangle((sx(72), sx(372), sx(154), sx(410)), outline="black", width=sx(1.5), fill="white"); draw.text((sx(92), sx(377)), "Alt", font=font(24, True), fill="black"); draw.text((sx(175), sx(377)), "商品推荐流程", font=font(24, True), fill="black")
    arrow(draw, (sx(485), sx(430)), (sx(865), sx(430)), sx(2.1)); note(draw, 555, 398, 380, 52, "3. 从 ProductService 检索候选商品")
    arrow(draw, (sx(885), sx(500)), (sx(1220), sx(500)), sx(2.1)); note(draw, 930, 468, 400, 52, "4. 传入请求与候选商品调用推荐逻辑")
    arrow(draw, (sx(1240), sx(620)), (sx(1585), sx(620)), sx(2.1)); note(draw, 1290, 588, 370, 52, "5. 读取 AI 配置并调用模型接口")
    arrow(draw, (sx(1585), sx(700)), (sx(1240), sx(700)), sx(2.1)); note(draw, 1315, 668, 310, 52, "6. 返回推荐结果文本")
    arrow(draw, (sx(1220), sx(780)), (sx(485), sx(780)), sx(2.1)); note(draw, 760, 748, 330, 52, "7. 封装 Result<AiChatResponseDTO>")
    arrow(draw, (sx(465), sx(845)), (sx(125), sx(845)), sx(2.1)); note(draw, 180, 813, 330, 52, "8. 前端展示推荐商品结果")
    draw.line((sx(60), sx(900), sx(1695), sx(900)), fill=(90, 90, 90), width=sx(1)); draw.text((sx(175), sx(907)), "商品定价流程", font=font(24, True), fill="black")
    arrow(draw, (sx(485), sx(965)), (sx(865), sx(965)), sx(2.1)); note(draw, 550, 933, 390, 52, "9. 再次查询站内参考商品")
    arrow(draw, (sx(885), sx(1030)), (sx(1220), sx(1030)), sx(2.1)); note(draw, 940, 998, 405, 52, "10. 调用 buildPricingSuggestion(...) 方法")
    arrow(draw, (sx(1220), sx(1085)), (sx(485), sx(1085)), sx(2.1)); note(draw, 730, 1053, 390, 52, "11. 返回 Result<AiSuggestionResponse>")
    img.save(r"d:\homework\docs\campus-trade-ai-sequence-a4-xl.png")


if __name__ == "__main__":
    render_result_exception()
    render_ai()
