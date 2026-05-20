from pathlib import Path
from PIL import Image, ImageDraw, ImageFont


OUT_DIR = Path(__file__).resolve().parent

W, H = 1100, 760
SCALE = 4
PW, PH = W * SCALE, H * SCALE
FONT_REG = r"C:\Windows\Fonts\msyh.ttc"
FONT_BOLD = r"C:\Windows\Fonts\msyhbd.ttc"

ENTITY = (435, 300, 260, 100)
POSITIONS = [
    (150, 160),
    (350, 80),
    (610, 80),
    (850, 150),
    (910, 330),
    (780, 500),
    (540, 560),
    (290, 520),
    (110, 385),
    (110, 270),
    (250, 700),
    (700, 700),
]

DIAGRAMS = [
    ("user", "用户", ["用户ID", "用户名", "密码", "昵称", "手机号", "邮箱", "学号", "学校", "认证状态", "信用分", "角色", "状态"]),
    ("product", "商品", ["商品ID", "发布用户ID", "标题", "描述", "价格", "原价", "分类", "新旧程度", "图片", "交易地点", "商品状态", "审核状态"]),
    ("purchase-request", "求购", ["求购ID", "发布用户ID", "标题", "描述", "预算下限", "预算上限", "分类", "参考图片", "交易地点", "浏览次数", "求购状态", "创建时间"]),
    ("order", "订单", ["订单ID", "订单编号", "买家ID", "卖家ID", "商品ID", "求购ID", "成交价格", "交易地点", "交易时间", "订单状态", "支付状态", "退款状态"]),
    ("chat-room", "聊天室", ["聊天室ID", "商品ID", "求购ID", "用户1ID", "用户2ID", "最后消息", "最后消息时间", "创建时间"]),
    ("message", "消息", ["消息ID", "聊天室ID", "发送者ID", "消息内容", "消息类型", "已读状态", "发送时间", "删除标记"]),
    ("review", "评价", ["评价ID", "订单ID", "评价人ID", "被评价人ID", "评分", "评价内容", "标签", "创建时间"]),
    ("report", "举报", ["举报ID", "举报人ID", "被举报用户ID", "被举报商品ID", "关联订单ID", "举报原因", "详细描述", "处理状态", "处理人ID", "处理结果"]),
]


def f(size: int, bold=False):
    return ImageFont.truetype(FONT_BOLD if bold else FONT_REG, size * SCALE)


def sx(v: int) -> int:
    return v * SCALE


def wrap_attr(text: str, pk: bool = False):
    if pk:
        return [text]
    special = {
        "发布用户ID": ["发布", "用户ID"],
        "最后消息时间": ["最后消息", "时间"],
        "被举报商品ID": ["被举报", "商品ID"],
        "被举报用户ID": ["被举报", "用户ID"],
        "被评价人ID": ["被评价", "人ID"],
        "参考图片": ["参考", "图片"],
        "交易地点": ["交易", "地点"],
        "商品状态": ["商品", "状态"],
        "审核状态": ["审核", "状态"],
        "求购状态": ["求购", "状态"],
        "订单状态": ["订单", "状态"],
        "支付状态": ["支付", "状态"],
        "退款状态": ["退款", "状态"],
        "处理状态": ["处理", "状态"],
        "处理结果": ["处理", "结果"],
    }
    if text in special:
        return special[text]
    if len(text) <= 5:
        return [text]
    mid = len(text) // 2
    return [text[:mid], text[mid:]]


def text_bbox(draw, lines, font_obj, gap=8):
    widths = []
    heights = []
    for line in lines:
        b = draw.textbbox((0, 0), line, font=font_obj)
        widths.append(b[2] - b[0])
        heights.append(b[3] - b[1])
    return max(widths, default=0), sum(heights) + gap * max(0, len(lines) - 1)


def draw_centered_lines(draw, x, y, lines, font_obj, fill, gap=8):
    _, total_h = text_bbox(draw, lines, font_obj, gap)
    cy = y - total_h / 2
    last_line_metrics = None
    last_line_y = None
    for line in lines:
        b = draw.textbbox((0, 0), line, font=font_obj)
        w = b[2] - b[0]
        h = b[3] - b[1]
        draw.text((x - w / 2, cy), line, font=font_obj, fill=fill)
        last_line_metrics = (w, h)
        last_line_y = cy
        cy += h + gap
    return last_line_y, last_line_metrics


def ellipse_rx(text, pk=False):
    if pk:
        return 118
    if "被举报" in text or "最后消息" in text or "发布用户" in text:
        return 125
    return 95 if len(text) <= 4 else 118


def line_to_rect_edge(cx, cy, tx, ty, rect):
    ex, ey, ew, eh = rect
    left, right = ex, ex + ew
    top, bottom = ey, ey + eh
    dx = tx - cx
    dy = ty - cy
    if dx == 0 and dy == 0:
        return cx, cy
    candidates = []
    if dx != 0:
        t = (left - cx) / dx
        y = cy + t * dy
        if t > 0 and top <= y <= bottom:
            candidates.append((t, left, y))
        t = (right - cx) / dx
        y = cy + t * dy
        if t > 0 and top <= y <= bottom:
            candidates.append((t, right, y))
    if dy != 0:
        t = (top - cy) / dy
        x = cx + t * dx
        if t > 0 and left <= x <= right:
            candidates.append((t, x, top))
        t = (bottom - cy) / dy
        x = cx + t * dx
        if t > 0 and left <= x <= right:
            candidates.append((t, x, bottom))
    if not candidates:
        return cx, cy
    _, x, y = min(candidates, key=lambda item: item[0])
    return x, y


def line_to_ellipse_edge(cx, cy, tx, ty, rx, ry):
    dx = tx - cx
    dy = ty - cy
    if dx == 0 and dy == 0:
        return cx, cy
    scale = 1.0 / ((dx * dx) / (rx * rx) + (dy * dy) / (ry * ry)) ** 0.5
    return cx + dx * scale, cy + dy * scale


def render_png(slug: str, entity: str, attrs: list[str]):
    img = Image.new("RGB", (PW, PH), "white")
    draw = ImageDraw.Draw(img)
    black = (0, 0, 0)
    ex, ey, ew, eh = ENTITY
    ex, ey, ew, eh = sx(ex), sx(ey), sx(ew), sx(eh)
    cx, cy = ex + ew // 2, ey + eh // 2

    # lines first
    for idx, (text, (x, y)) in enumerate(zip(attrs, POSITIONS)):
        pk = idx == 0
        x, y = sx(x), sx(y)
        rx, ry = sx(ellipse_rx(text, pk)), sx(42 if not pk else 48)
        start = line_to_rect_edge(cx, cy, x, y, (ex, ey, ew, eh))
        end = line_to_ellipse_edge(x, y, cx, cy, rx, ry)
        draw.line((*start, *end), fill=black, width=sx(2))

    # attributes
    for idx, (text, (x, y)) in enumerate(zip(attrs, POSITIONS)):
        pk = idx == 0
        x, y = sx(x), sx(y)
        rx, ry = sx(ellipse_rx(text, pk)), sx(42 if not pk else 48)
        draw.ellipse((x - rx, y - ry, x + rx, y + ry), outline=black, width=sx(3 if not pk else 4))
        lines = wrap_attr(text, pk)
        last_y, metrics = draw_centered_lines(draw, x, y, lines, f(26, True), black, gap=sx(2))
        if pk and metrics:
            w, h = metrics
            underline_y = last_y + h + sx(8)
            draw.line((x - w / 2 - sx(8), underline_y, x + w / 2 + sx(8), underline_y), fill=black, width=sx(4))

    # entity mask and entity on top
    mask_pad = sx(10)
    draw.rectangle((ex - mask_pad, ey - mask_pad, ex + ew + mask_pad, ey + eh + mask_pad), fill="white")
    draw.rectangle((ex, ey, ex + ew, ey + eh), outline=black, width=sx(3), fill="white")
    draw_centered_lines(draw, cx, cy, [entity], f(30, True), black, gap=sx(2))

    img.save(OUT_DIR / f"campus-trade-er-entity-pk-{slug}.png")


def escape(s: str) -> str:
    return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")


def make_svg(slug: str, entity: str, attrs: list[str]) -> str:
    ex, ey, ew, eh = ENTITY
    cx = ex + ew // 2
    cy = ey + eh // 2
    parts = [
        '<svg xmlns="http://www.w3.org/2000/svg" width="1100" height="760" viewBox="0 0 1100 760" shape-rendering="geometricPrecision" text-rendering="geometricPrecision">',
        '  <defs>',
        '    <style>',
        '      .bg { fill: #fff; }',
        '      .mask { fill: #fff; stroke: none; }',
        '      .entity, .attr { fill: #fff; stroke: #000; stroke-width: 3; }',
        '      .pk-attr { fill: #fff; stroke: #000; stroke-width: 4; }',
        '      .line { stroke: #000; stroke-width: 2.4; fill: none; }',
        '      .entity-text { font-family: "Microsoft YaHei", "SimHei", sans-serif; font-size: 30px; font-weight: 700; fill: #000; text-anchor: middle; }',
        '      .attr-text { font-family: "Microsoft YaHei", "SimHei", sans-serif; font-size: 26px; font-weight: 700; fill: #000; text-anchor: middle; }',
        '    </style>',
        '  </defs>',
        '  <rect class="bg" x="0" y="0" width="1100" height="760" />',
    ]
    for idx, (text, (x, y)) in enumerate(zip(attrs, POSITIONS)):
        pk = idx == 0
        rx = ellipse_rx(text, pk)
        ry = 48 if pk else 42
        start_x, start_y = line_to_rect_edge(cx, cy, x, y, ENTITY)
        end_x, end_y = line_to_ellipse_edge(x, y, cx, cy, rx, ry)
        parts.append(f'  <line class="line" x1="{start_x:.2f}" y1="{start_y:.2f}" x2="{end_x:.2f}" y2="{end_y:.2f}" />')
        cls = "pk-attr" if pk else "attr"
        parts.append(f'  <ellipse class="{cls}" cx="{x}" cy="{y}" rx="{rx}" ry="{ry}" />')
        lines = wrap_attr(text, pk)
        if pk:
            parts.append(f'  <text class="attr-text" x="{x}" y="{y+9}">{escape(lines[0])}</text>')
            underline_half = max(32, len(lines[0]) * 12)
            parts.append(f'  <line class="line" x1="{x-underline_half}" y1="{y+24}" x2="{x+underline_half}" y2="{y+24}" />')
        elif len(lines) == 1:
            parts.append(f'  <text class="attr-text" x="{x}" y="{y+9}">{escape(lines[0])}</text>')
        else:
            for li, line in enumerate(lines):
                parts.append(f'  <text class="attr-text" x="{x}" y="{y-4+li*30}">{escape(line)}</text>')
    parts.append(f'  <rect class="mask" x="{ENTITY[0]-3}" y="{ENTITY[1]-3}" width="{ENTITY[2]+6}" height="{ENTITY[3]+6}" />')
    parts.append(f'  <rect class="entity" x="{ENTITY[0]}" y="{ENTITY[1]}" width="{ENTITY[2]}" height="{ENTITY[3]}" />')
    parts.append(f'  <text class="entity-text" x="{cx}" y="{cy+9}">{escape(entity)}</text>')
    parts.append("</svg>")
    return "\n".join(parts) + "\n"


def main():
    for slug, entity, attrs in DIAGRAMS:
        (OUT_DIR / f"campus-trade-er-entity-pk-{slug}.svg").write_text(make_svg(slug, entity, attrs), encoding="utf-8")
        render_png(slug, entity, attrs)


if __name__ == "__main__":
    main()
