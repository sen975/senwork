from pathlib import Path


OUT_DIR = Path(__file__).resolve().parent

STYLE = """  <defs>
    <style>
      .bg { fill: #fff; }
      .entity, .attr { fill: #fff; stroke: #000; stroke-width: 3; }
      .line { stroke: #000; stroke-width: 2.8; fill: none; }
      .title { font-family: "Microsoft YaHei", "SimHei", sans-serif; font-size: 34px; font-weight: 700; fill: #000; text-anchor: middle; }
      .entity-text { font-family: "Microsoft YaHei", "SimHei", sans-serif; font-size: 30px; font-weight: 700; fill: #000; text-anchor: middle; }
      .attr-text { font-family: "Microsoft YaHei", "SimHei", sans-serif; font-size: 26px; font-weight: 700; fill: #000; text-anchor: middle; }
    </style>
  </defs>"""


DIAGRAMS = [
    (
        "user",
        "用户实体图",
        "用户",
        ["用户ID", "用户名", "密码", "昵称", "手机号", "邮箱", "学号", "学校", "认证状态", "信用分", "角色", "状态"],
    ),
    (
        "product",
        "商品实体图",
        "商品",
        ["商品ID", "发布用户ID", "标题", "描述", "价格", "原价", "分类", "新旧程度", "图片", "交易地点", "商品状态", "审核状态"],
    ),
    (
        "purchase-request",
        "求购实体图",
        "求购",
        ["求购ID", "发布用户ID", "标题", "描述", "预算下限", "预算上限", "分类", "参考图片", "交易地点", "浏览次数", "求购状态", "创建时间"],
    ),
    (
        "order",
        "订单实体图",
        "订单",
        ["订单ID", "订单编号", "买家ID", "卖家ID", "商品ID", "求购ID", "成交价格", "交易地点", "交易时间", "订单状态", "支付状态", "退款状态"],
    ),
    (
        "chat-room",
        "聊天室实体图",
        "聊天室",
        ["聊天室ID", "商品ID", "求购ID", "用户1ID", "用户2ID", "最后消息", "最后消息时间", "创建时间"],
    ),
    (
        "message",
        "消息实体图",
        "消息",
        ["消息ID", "聊天室ID", "发送者ID", "消息内容", "消息类型", "已读状态", "发送时间", "删除标记"],
    ),
    (
        "review",
        "评价实体图",
        "评价",
        ["评价ID", "订单ID", "评价人ID", "被评价人ID", "评分", "评价内容", "标签", "创建时间"],
    ),
    (
        "report",
        "举报实体图",
        "举报",
        ["举报ID", "举报人ID", "被举报用户ID", "被举报商品ID", "关联订单ID", "举报原因", "详细描述", "处理状态", "处理人ID", "处理结果"],
    ),
]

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

ENTITY = (435, 300, 260, 100)


def svg_text(text: str, cls: str, x: int, y: int) -> str:
    if len(text) <= 5:
        return f'  <text class="{cls}" x="{x}" y="{y + 9}">{text}</text>'

    if "发布用户ID" in text:
        lines = ["发布", "用户ID"]
    elif "最后消息时间" in text:
        lines = ["最后消息", "时间"]
    elif "被举报商品ID" in text:
        lines = ["被举报", "商品ID"]
    elif "被举报用户ID" in text:
        lines = ["被举报", "用户ID"]
    elif "被评价人ID" in text:
        lines = ["被评价", "人ID"]
    elif "参考图片" in text:
        lines = ["参考", "图片"]
    elif "交易地点" in text:
        lines = ["交易", "地点"]
    elif "商品状态" in text:
        lines = ["商品", "状态"]
    elif "审核状态" in text:
        lines = ["审核", "状态"]
    elif "求购状态" in text:
        lines = ["求购", "状态"]
    elif "订单状态" in text:
        lines = ["订单", "状态"]
    elif "支付状态" in text:
        lines = ["支付", "状态"]
    elif "退款状态" in text:
        lines = ["退款", "状态"]
    elif "处理状态" in text:
        lines = ["处理", "状态"]
    elif "处理结果" in text:
        lines = ["处理", "结果"]
    else:
        midpoint = len(text) // 2
        lines = [text[:midpoint], text[midpoint:]]
    return "\n".join(
        f'  <text class="{cls}" x="{x}" y="{y - 4 + idx * 30}">{line}</text>'
        for idx, line in enumerate(lines)
    )


def make_svg(slug: str, title: str, entity: str, attrs: list[str]) -> str:
    ex, ey, ew, eh = ENTITY
    cx = ex + ew // 2
    cy = ey + eh // 2
    parts = [
        '<svg xmlns="http://www.w3.org/2000/svg" width="1100" height="760" viewBox="0 0 1100 760" shape-rendering="geometricPrecision" text-rendering="geometricPrecision">',
        STYLE,
        '  <rect class="bg" x="0" y="0" width="1100" height="760" />',
        f'  <text class="title" x="550" y="45">{title}</text>',
    ]

    for _text, (x, y) in zip(attrs, POSITIONS):
        parts.append(f'  <line class="line" x1="{cx}" y1="{cy}" x2="{x}" y2="{y}" />')

    for text, (x, y) in zip(attrs, POSITIONS):
        rx = 95 if len(text) <= 4 else 118
        if "被举报" in text or "最后消息" in text or "发布用户" in text:
            rx = 125
        ry = 42
        parts.append(f'  <ellipse class="attr" cx="{x}" cy="{y}" rx="{rx}" ry="{ry}" />')
        parts.append(svg_text(text, "attr-text", x, y))

    parts.append(f'  <rect class="entity" x="{ex}" y="{ey}" width="{ew}" height="{eh}" />')
    parts.append(svg_text(entity, "entity-text", cx, cy))

    parts.append("</svg>")
    return "\n".join(parts) + "\n"


def main() -> None:
    for slug, title, entity, attrs in DIAGRAMS:
        path = OUT_DIR / f"campus-trade-er-entity-{slug}.svg"
        path.write_text(make_svg(slug, title, entity, attrs), encoding="utf-8")


if __name__ == "__main__":
    main()
