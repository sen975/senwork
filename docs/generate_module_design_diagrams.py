from pathlib import Path
import math
import sys
import copy
from PIL import Image, ImageDraw, ImageFont


BASE = Path(__file__).resolve().parent

W = 1754
H = 1240
SCALE = 4
PW = W * SCALE
PH = H * SCALE
FONT_REG = r"C:\Windows\Fonts\msyh.ttc"
FONT_BOLD = r"C:\Windows\Fonts\msyhbd.ttc"

SVG_HEADER = f'<svg xmlns="http://www.w3.org/2000/svg" width="{W}" height="{H}" viewBox="0 0 {W} {H}" shape-rendering="geometricPrecision" text-rendering="geometricPrecision">\n'
SVG_FOOTER = "</svg>\n"

COMMON_DEFS = """  <defs>
    <style>
      .bg { fill: #ffffff; }
      .head { fill: #ffffff; stroke: #000000; stroke-width: 2.2; }
      .life { stroke: #555555; stroke-width: 1.8; stroke-dasharray: 8 8; }
      .act { fill: #ffffff; stroke: #000000; stroke-width: 2; }
      .msg { stroke: #000000; stroke-width: 2.1; fill: none; }
      .note { fill: #ffffff; stroke: #000000; stroke-width: 1.5; }
      .alt { fill: none; stroke: #000000; stroke-width: 2; }
      .class-box { fill: #ffffff; stroke: #4f81bd; stroke-width: 2.2; }
      .class-head { fill: #eef4fb; stroke: #4f81bd; stroke-width: 2.2; }
      .line { stroke: #4f81bd; stroke-width: 2.1; fill: none; }
      .title {
        font-family: "Microsoft YaHei", "SimHei", "Times New Roman", serif;
        font-size: 38px;
        font-weight: 700;
        fill: #000000;
        text-anchor: middle;
      }
      .head-text {
        font-family: "Microsoft YaHei", "SimHei", "Times New Roman", serif;
        font-size: 27px;
        font-weight: 700;
        fill: #000000;
        text-anchor: middle;
      }
      .step-text {
        font-family: "Microsoft YaHei", "SimHei", "Times New Roman", serif;
        font-size: 26px;
        font-weight: 700;
        fill: #000000;
      }
      .alt-text {
        font-family: "Microsoft YaHei", "SimHei", "Times New Roman", serif;
        font-size: 26px;
        font-weight: 700;
        fill: #000000;
      }
      .class-name {
        font-family: "Microsoft YaHei", "SimHei", "Times New Roman", serif;
        font-size: 26px;
        font-weight: 700;
        fill: #000000;
        text-anchor: middle;
      }
      .member {
        font-family: "Microsoft YaHei", "SimHei", "Times New Roman", serif;
        font-size: 20px;
        font-weight: 600;
        fill: #000000;
      }
      .label {
        font-family: "Microsoft YaHei", "SimHei", "Times New Roman", serif;
        font-size: 18px;
        font-weight: 700;
        fill: #4f81bd;
      }
    </style>
    <marker id="arrow" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="8" markerHeight="8" orient="auto-start-reverse">
      <path d="M 0 0 L 10 5 L 0 10 z" fill="#000000"/>
    </marker>
    <marker id="bluearrow" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="8" markerHeight="8" orient="auto-start-reverse">
      <path d="M 0 0 L 10 5 L 0 10 z" fill="#4f81bd"/>
    </marker>
  </defs>
"""


def escape(s: str) -> str:
    return (s.replace("&", "&amp;")
              .replace("<", "&lt;")
              .replace(">", "&gt;"))


def multiline_text(cls: str, x: float, y: float, lines, line_h: int = 28, anchor="middle"):
    out = []
    for i, line in enumerate(lines):
        yy = y + i * line_h
        if anchor == "middle":
            out.append(f'  <text class="{cls}" x="{x}" y="{yy}">{escape(line)}</text>')
        else:
            out.append(f'  <text class="{cls}" x="{x}" y="{yy}" text-anchor="{anchor}">{escape(line)}</text>')
    return "\n".join(out) + ("\n" if out else "")


def font(size: int, bold: bool = False):
    return ImageFont.truetype(FONT_BOLD if bold else FONT_REG, size * SCALE)


def sx(v):
    return int(v * SCALE)


def draw_arrow(draw, p1, p2, fill, width):
    x1, y1 = p1
    x2, y2 = p2
    draw.line((x1, y1, x2, y2), fill=fill, width=width)
    angle = math.atan2(y2 - y1, x2 - x1)
    size = 10 * SCALE
    left = (x2 - size * math.cos(angle - math.pi / 6), y2 - size * math.sin(angle - math.pi / 6))
    right = (x2 - size * math.cos(angle + math.pi / 6), y2 - size * math.sin(angle + math.pi / 6))
    draw.polygon([(x2, y2), left, right], fill=fill)


def draw_polyline_arrow(draw, points, fill, width):
    if len(points) < 2:
        return
    for i in range(len(points) - 2):
        draw.line((*points[i], *points[i + 1]), fill=fill, width=width)
    draw_arrow(draw, points[-2], points[-1], fill, width)


def draw_center_text(draw, x, y, text, font_obj, fill):
    bbox = draw.textbbox((0, 0), text, font=font_obj)
    tw = bbox[2] - bbox[0]
    th = bbox[3] - bbox[1]
    draw.text((x - tw / 2, y - th / 2), text, font=font_obj, fill=fill)


def draw_multiline_center_text(draw, x, y, lines, font_obj, fill, line_gap=10):
    bboxes = [draw.textbbox((0, 0), line, font=font_obj) for line in lines]
    heights = [(b[3] - b[1]) for b in bboxes]
    total_h = sum(heights) + line_gap * (len(lines) - 1)
    cy = y - total_h / 2
    for line, bbox, h in zip(lines, bboxes, heights):
        tw = bbox[2] - bbox[0]
        draw.text((x - tw / 2, cy), line, font=font_obj, fill=fill)
        cy += h + line_gap


def draw_multiline_left_text(draw, x, y, lines, font_obj, fill, line_gap=10):
    cy = y
    for line in lines:
        draw.text((x, cy), line, font=font_obj, fill=fill)
        bbox = draw.textbbox((x, cy), line, font=font_obj)
        cy += (bbox[3] - bbox[1]) + line_gap


def draw_sequence(diagram):
    parts = [SVG_HEADER, COMMON_DEFS, f'  <rect class="bg" x="0" y="0" width="{W}" height="{H}"/>\n']
    parts.append(f'  <text class="title" x="{W/2:.0f}" y="44">{escape(diagram["title"])}</text>\n')

    participants = diagram["participants"]
    n = len(participants)
    xs = [int((i + 0.5) * W / n) for i in range(n)]
    head_y = 78
    head_w = 250 if n >= 5 else 300
    head_h = 64
    life_top = head_y + head_h
    life_bottom = H - 70

    for i, p in enumerate(participants):
        x = xs[i]
        rect_x = x - head_w // 2
        parts.append(f'  <rect class="head" x="{rect_x}" y="{head_y}" width="{head_w}" height="{head_h}"/>\n')
        label_lines = p.split("\n")
        parts.append(multiline_text("head-text", x, head_y + 28, label_lines))
        parts.append(f'  <line class="life" x1="{x}" y1="{life_top}" x2="{x}" y2="{life_bottom}"/>\n')

    for act in diagram.get("activations", []):
        idx, y, h = act
        x = xs[idx] - 10
        parts.append(f'  <rect class="act" x="{x}" y="{y}" width="20" height="{h}"/>\n')

    # alt blocks first
    for alt in diagram.get("alts", []):
        parts.append(f'  <rect class="alt" x="{alt["x"]}" y="{alt["y"]}" width="{alt["w"]}" height="{alt["h"]}"/>\n')
        parts.append(f'  <rect class="note" x="{alt["x"]+14}" y="{alt["y"]+12}" width="82" height="38"/>\n')
        parts.append(f'  <text class="alt-text" x="{alt["x"]+34}" y="{alt["y"]+38}">Alt</text>\n')
        parts.append(f'  <text class="alt-text" x="{alt["x"]+110}" y="{alt["y"]+38}">{escape(alt["label"])}</text>\n')

    for step in diagram["steps"]:
        y = step["y"]
        src = xs[step["from"]]
        dst = xs[step["to"]]
        if step.get("self"):
            x2 = src + 110
            y2 = y + 50
            parts.append(f'  <path class="msg" d="M{src} {y} H{x2} V{y2} H{src}" marker-end="url(#arrow)"/>\n')
            note_x = x2 + 15
            note_w = step.get("note_w", 360)
        else:
            parts.append(f'  <line class="msg" x1="{src}" y1="{y}" x2="{dst}" y2="{y}" marker-end="url(#arrow)"/>\n')
            mid = (src + dst) / 2
            note_w = step.get("note_w", max(280, min(560, int(abs(dst-src)*0.7))))
            note_x = max(20, min(W - note_w - 20, int(mid - note_w/2)))
        note_y = y - 32
        note_h = 52 if len(step["text"]) < 28 else 78
        parts.append(f'  <rect class="note" x="{note_x}" y="{note_y}" width="{note_w}" height="{note_h}"/>\n')
        lines = step["text"].split("\n")
        parts.append(multiline_text("step-text", note_x + 18, note_y + 35, lines, line_h=28, anchor="start"))

    parts.append(SVG_FOOTER)
    return "".join(parts)


def draw_class(diagram):
    diagram = prepare_class_layout(diagram)
    parts = [SVG_HEADER, COMMON_DEFS, f'  <rect class="bg" x="0" y="0" width="{W}" height="{H}"/>\n']
    parts.append(f'  <text class="title" x="{W/2:.0f}" y="44">{escape(diagram["title"])}</text>\n')

    # connectors under boxes
    if "relations" in diagram:
        for rel in diagram["relations"]:
            pts, label_pos = relation_polyline(diagram["boxes"][rel["from"]]["rect"], diagram["boxes"][rel["to"]]["rect"])
            pts_text = " ".join(f"{x},{y}" for x, y in pts)
            parts.append(f'  <polyline class="line" points="{pts_text}" marker-end="url(#bluearrow)"/>\n')
            parts.append(f'  <text class="label" x="{label_pos[0]}" y="{label_pos[1]}">{escape(rel["label"])}</text>\n')
    else:
        for conn in diagram.get("connectors", []):
            pts = " ".join(f"{x},{y}" for x, y in conn["points"])
            parts.append(f'  <polyline class="line" points="{pts}" marker-end="url(#bluearrow)"/>\n')
            if "label" in conn:
                lx, ly = conn["label_pos"]
                parts.append(f'  <text class="label" x="{lx}" y="{ly}">{escape(conn["label"])}</text>\n')

    for box in diagram["boxes"]:
        x, y, w, h = box["rect"]
        head_h = 48
        parts.append(f'  <rect class="class-box" x="{x}" y="{y}" width="{w}" height="{h}"/>\n')
        parts.append(f'  <rect class="class-head" x="{x}" y="{y}" width="{w}" height="{head_h}"/>\n')
        title_lines = box.get("_title_lines", box["title"].split("\n"))
        parts.append(multiline_text("class-name", x + w/2, y + 22, title_lines, line_h=24))
        sep_y = y + head_h + 2
        parts.append(f'  <line class="line" x1="{x}" y1="{sep_y}" x2="{x+w}" y2="{sep_y}"/>\n')
        for idx, line in enumerate(box.get("_member_lines", box["members"])):
            parts.append(f'  <text class="member" x="{x+16}" y="{y+84+idx*30}">{escape(line)}</text>\n')
    parts.append(SVG_FOOTER)
    return "".join(parts)


def render_sequence_png(diagram, output: Path):
    img = Image.new("RGB", (PW, PH), "white")
    draw = ImageDraw.Draw(img)
    black = (0, 0, 0)
    gray = (90, 90, 90)

    draw_center_text(draw, sx(W / 2), sx(44), diagram["title"], font(38, True), black)

    participants = diagram["participants"]
    n = len(participants)
    xs = [int((i + 0.5) * PW / n) for i in range(n)]
    head_y, head_w, head_h = sx(78), sx(250 if n >= 5 else 300), sx(64)
    life_top, life_bottom = head_y + head_h, sx(H - 70)

    for i, p in enumerate(participants):
        x = xs[i]
        rect = [x - head_w // 2, head_y, x + head_w // 2, head_y + head_h]
        draw.rectangle(rect, outline=black, width=sx(2.2), fill="white")
        draw_multiline_center_text(draw, x, head_y + head_h // 2, p.split("\n"), font(27, True), black, line_gap=sx(4))
        draw.line((x, life_top, x, life_bottom), fill=gray, width=sx(1))

    for idx, y, h in diagram.get("activations", []):
        x = xs[idx] - sx(10)
        draw.rectangle([x, sx(y), x + sx(20), sx(y + h)], outline=black, width=sx(2), fill="white")

    for alt in diagram.get("alts", []):
        draw.rectangle([sx(alt["x"]), sx(alt["y"]), sx(alt["x"] + alt["w"]), sx(alt["y"] + alt["h"])], outline=black, width=sx(2))
        draw.rectangle([sx(alt["x"] + 14), sx(alt["y"] + 12), sx(alt["x"] + 96), sx(alt["y"] + 50)], outline=black, width=sx(1.5), fill="white")
        draw.text((sx(alt["x"] + 30), sx(alt["y"] + 18)), "Alt", font=font(24, True), fill=black)
        draw.text((sx(alt["x"] + 110), sx(alt["y"] + 18)), alt["label"], font=font(24, True), fill=black)

    for step in diagram["steps"]:
        y = sx(step["y"])
        src = xs[step["from"]]
        dst = xs[step["to"]]
        if step.get("self"):
            # not used currently
            pass
        else:
            draw_arrow(draw, (src, y), (dst, y), black, sx(2.1))
            mid = (src + dst) / 2
            note_w = sx(step.get("note_w", max(280, min(560, int(abs(dst - src) / SCALE * 0.7)))))
            note_x = max(sx(20), min(PW - note_w - sx(20), int(mid - note_w / 2)))
        lines = step["text"].split("\n")
        note_h = sx(52 if len(step["text"]) < 28 else 78)
        note_y = y - sx(32)
        draw.rectangle([note_x, note_y, note_x + note_w, note_y + note_h], outline=black, width=sx(1.5), fill="white")
        draw_multiline_left_text(draw, note_x + sx(18), note_y + sx(12), lines, font(26, True), black, line_gap=sx(2))

    img.save(output)


def render_class_png(diagram, output: Path):
    diagram = prepare_class_layout(diagram)
    img = Image.new("RGB", (PW, PH), "white")
    draw = ImageDraw.Draw(img)
    blue = (79, 129, 189)
    black = (0, 0, 0)
    head_fill = (238, 244, 251)

    draw_center_text(draw, sx(W / 2), sx(44), diagram["title"], font(38, True), black)

    if "relations" in diagram:
        for rel in diagram["relations"]:
            pts, label_pos = relation_polyline(diagram["boxes"][rel["from"]]["rect"], diagram["boxes"][rel["to"]]["rect"])
            pts = [(sx(x), sx(y)) for x, y in pts]
            draw_polyline_arrow(draw, pts, blue, sx(2.1))
            lx, ly = label_pos
            draw.text((sx(lx), sx(ly)), rel["label"], font=font(18, True), fill=blue)
    else:
        for conn in diagram.get("connectors", []):
            pts = [(sx(x), sx(y)) for x, y in conn["points"]]
            draw_polyline_arrow(draw, pts, blue, sx(2.1))
            if "label" in conn:
                lx, ly = conn["label_pos"]
                draw.text((sx(lx), sx(ly)), conn["label"], font=font(18, True), fill=blue)

    for box in diagram["boxes"]:
        x, y, w, h = box["rect"]
        x, y, w, h = sx(x), sx(y), sx(w), sx(h)
        head_h = sx(48)
        draw.rectangle([x, y, x + w, y + h], outline=blue, width=sx(2.2), fill="white")
        draw.rectangle([x, y, x + w, y + head_h], outline=blue, width=sx(2.2), fill=head_fill)
        draw_multiline_center_text(draw, x + w // 2, y + head_h // 2, box.get("_title_lines", box["title"].split("\n")), font(26, True), black, line_gap=sx(2))
        sep_y = y + head_h + sx(2)
        draw.line((x, sep_y, x + w, sep_y), fill=blue, width=sx(2.1))
        yy = y + sx(84)
        for line in box.get("_member_lines", box["members"]):
            draw.text((x + sx(16), yy), line, font=font(20, False), fill=black)
            bbox = draw.textbbox((x + sx(16), yy), line, font=font(20, False))
            yy += (bbox[3] - bbox[1]) + sx(8)

    img.save(output)


def relation_polyline(src_rect, dst_rect):
    sx0, sy0, sw, sh = src_rect
    dx0, dy0, dw, dh = dst_rect
    scx, scy = sx0 + sw / 2, sy0 + sh / 2
    dcx, dcy = dx0 + dw / 2, dy0 + dh / 2

    if abs(dcx - scx) >= abs(dcy - scy):
        if dcx >= scx:
            start = (sx0 + sw, scy)
            end = (dx0, dcy)
        else:
            start = (sx0, scy)
            end = (dx0 + dw, dcy)
        midx = (start[0] + end[0]) / 2
        pts = [start, (midx, start[1]), (midx, end[1]), end]
        label_pos = (midx + 8, (start[1] + end[1]) / 2 - 8)
    else:
        if dcy >= scy:
            start = (scx, sy0 + sh)
            end = (dcx, dy0)
        else:
            start = (scx, sy0)
            end = (dcx, dy0 + dh)
        midy = (start[1] + end[1]) / 2
        pts = [start, (start[0], midy), (end[0], midy), end]
        label_pos = ((start[0] + end[0]) / 2 + 8, midy - 8)
    return pts, label_pos


def wrap_text_by_chars(text: str, max_chars: int):
    if "\n" in text:
        lines = []
        for part in text.split("\n"):
            lines.extend(wrap_text_by_chars(part, max_chars))
        return lines
    if len(text) <= max_chars:
        return [text]
    words = text.split(" ")
    if len(words) > 1:
        lines = []
        current = ""
        for word in words:
            candidate = word if not current else current + " " + word
            if len(candidate) <= max_chars:
                current = candidate
            else:
                if current:
                    lines.append(current)
                if len(word) <= max_chars:
                    current = word
                else:
                    while len(word) > max_chars:
                        lines.append(word[:max_chars])
                        word = word[max_chars:]
                    current = word
        if current:
            lines.append(current)
        return lines
    return [text[i:i + max_chars] for i in range(0, len(text), max_chars)]


def prepare_class_layout(diagram):
    d = copy.deepcopy(diagram)
    boxes = d["boxes"]
    row_gap = 140
    start_y = min(b["rect"][1] for b in boxes)
    rows = sorted({b["rect"][1] for b in boxes})
    y_map = {}
    y_cursor = start_y
    for row in rows:
        row_boxes = [b for b in boxes if b["rect"][1] == row]
        max_h = 0
        for b in row_boxes:
            x, _, w, h = b["rect"]
            title_chars = max(12, int(w / 12))
            member_chars = max(16, int((w - 32) / 10))
            b["_title_lines"] = wrap_text_by_chars(b["title"], title_chars)
            member_lines = []
            for line in b["members"]:
                member_lines.extend(wrap_text_by_chars(line, member_chars))
            b["_member_lines"] = member_lines
            need_h = 48 + 30 + max(1, len(member_lines)) * 30 + 18
            max_h = max(max_h, max(h, need_h))
        y_map[row] = (y_cursor, max_h)
        y_cursor += max_h + row_gap
    for b in boxes:
        x, y, w, _ = b["rect"]
        new_y, new_h = y_map[y]
        b["rect"] = (x, new_y, w, new_h)
    return d


SEQUENCE_CONFIGS = {
    "01-user-sequence": {
        "title": "用户注册登录与校园认证时序图",
        "participants": ["用户", "AuthController", "UserServiceImpl", "JwtUtils"],
        "activations": [(1, 180, 760), (2, 260, 420), (3, 380, 120)],
        "steps": [
            {"from": 0, "to": 1, "y": 220, "text": "1. 提交注册或登录请求"},
            {"from": 1, "to": 2, "y": 300, "text": "2. 调用用户服务进行认证处理"},
            {"from": 2, "to": 2, "y": 380, "self": True, "text": "3. 校验用户名、密码与账号状态", "note_w": 430},
            {"from": 2, "to": 3, "y": 490, "text": "4. 登录成功后生成 JWT 令牌"},
            {"from": 3, "to": 2, "y": 570, "text": "5. 返回令牌信息"},
            {"from": 2, "to": 1, "y": 660, "text": "6. 返回统一结果 Result<User>"},
            {"from": 1, "to": 0, "y": 740, "text": "7. 前端接收登录结果"},
            {"from": 0, "to": 1, "y": 850, "text": "8. 提交校园认证资料"},
            {"from": 1, "to": 2, "y": 930, "text": "9. 保存学号和学校信息"},
            {"from": 2, "to": 0, "y": 1010, "text": "10. 返回认证提交结果"},
        ],
    },
    "02-product-sequence": {
        "title": "商品发布与审核时序图",
        "participants": ["用户", "ProductController", "ProductServiceImpl", "AiAssistantServiceImpl", "AdminProductController"],
        "activations": [(1, 180, 320), (2, 250, 500), (3, 430, 140), (4, 760, 220)],
        "steps": [
            {"from": 0, "to": 1, "y": 210, "text": "1. 用户提交商品发布信息", "note_w": 360},
            {"from": 1, "to": 2, "y": 290, "text": "2. 创建商品并写入待审核状态", "note_w": 430},
            {"from": 2, "to": 3, "y": 430, "text": "3. 请求 AI 审核建议", "note_w": 320},
            {"from": 3, "to": 2, "y": 520, "text": "4. 返回审核建议与理由", "note_w": 320},
            {"from": 2, "to": 1, "y": 610, "text": "5. 返回商品发布结果", "note_w": 300},
            {"from": 1, "to": 0, "y": 690, "text": "6. 前台显示待审核商品", "note_w": 340},
            {"from": 0, "to": 4, "y": 820, "text": "7. 管理员查看并审核商品", "note_w": 360},
            {"from": 4, "to": 2, "y": 900, "text": "8. 更新通过或驳回状态", "note_w": 340},
            {"from": 2, "to": 0, "y": 990, "text": "9. 审核结果同步到前台", "note_w": 320},
        ],
    },
    "03-request-sequence": {
        "title": "求购发布与浏览时序图",
        "participants": ["用户", "PurchaseRequestController", "PurchaseRequestServiceImpl"],
        "activations": [(1, 180, 760), (2, 260, 620)],
        "steps": [
            {"from": 0, "to": 1, "y": 220, "text": "1. 用户提交求购信息", "note_w": 300},
            {"from": 1, "to": 2, "y": 300, "text": "2. 创建求购记录并设置 ACTIVE 状态", "note_w": 430},
            {"from": 2, "to": 1, "y": 390, "text": "3. 返回发布结果", "note_w": 260},
            {"from": 1, "to": 0, "y": 470, "text": "4. 前台显示发布成功", "note_w": 310},
            {"from": 0, "to": 1, "y": 650, "text": "5. 请求求购列表或详情数据", "note_w": 350},
            {"from": 1, "to": 2, "y": 730, "text": "6. 分页查询并累加浏览次数", "note_w": 390},
            {"from": 2, "to": 1, "y": 810, "text": "7. 返回分页结果", "note_w": 260},
            {"from": 1, "to": 0, "y": 890, "text": "8. 前台渲染列表与详情", "note_w": 310},
        ],
    },
    "04-chat-order-sequence": {
        "title": "即时聊天与订单协同时序图",
        "participants": ["用户", "ChatController", "ChatServiceImpl", "WebSocketController", "OrderServiceImpl"],
        "activations": [(1, 180, 850), (2, 260, 540), (3, 560, 160), (4, 760, 180)],
        "steps": [
            {"from": 0, "to": 1, "y": 220, "text": "1. 发起私聊并创建聊天室", "note_w": 330},
            {"from": 1, "to": 2, "y": 300, "text": "2. 创建聊天室并返回聊天数据", "note_w": 360},
            {"from": 0, "to": 3, "y": 560, "text": "3. 建立 WebSocket 并发送消息", "note_w": 350},
            {"from": 3, "to": 2, "y": 640, "text": "4. 消息落库并广播", "note_w": 260},
            {"from": 0, "to": 1, "y": 780, "text": "5. 提交订单创建请求", "note_w": 300},
            {"from": 1, "to": 4, "y": 860, "text": "6. 创建订单并写入交易信息", "note_w": 350},
            {"from": 4, "to": 1, "y": 940, "text": "7. 返回订单结果", "note_w": 250},
            {"from": 1, "to": 0, "y": 1020, "text": "8. 前台进入付款流程", "note_w": 290},
        ],
    },
    "05-report-sequence": {
        "title": "投诉举报与申诉治理时序图",
        "participants": ["用户", "ReportController", "ReportServiceImpl", "AiAssistantServiceImpl", "AdminReportController"],
        "activations": [(1, 180, 330), (2, 260, 560), (3, 390, 140), (4, 760, 240)],
        "steps": [
            {"from": 0, "to": 1, "y": 220, "text": "1. 提交订单投诉或二次申诉", "note_w": 350},
            {"from": 1, "to": 2, "y": 300, "text": "2. 创建举报记录并校验关系", "note_w": 350},
            {"from": 2, "to": 3, "y": 390, "text": "3. 请求 AI 初步核对", "note_w": 290},
            {"from": 3, "to": 2, "y": 480, "text": "4. 返回 AI 处理建议", "note_w": 280},
            {"from": 2, "to": 0, "y": 570, "text": "5. 返回投诉结果", "note_w": 250},
            {"from": 0, "to": 4, "y": 820, "text": "6. 管理员人工处理投诉", "note_w": 320},
            {"from": 4, "to": 2, "y": 900, "text": "7. 更新终局处理状态", "note_w": 310},
            {"from": 2, "to": 0, "y": 990, "text": "8. 前台显示处理结果", "note_w": 300},
        ],
    },
    "06-admin-sequence": {
        "title": "后台管理与审核时序图",
        "participants": ["管理员", "AdminUserController", "AdminProductController", "AdminReportController", "ServiceLayer"],
        "activations": [(1, 180, 250), (2, 520, 200), (3, 790, 200), (4, 260, 780)],
        "steps": [
            {"from": 0, "to": 1, "y": 220, "text": "1. 查询用户与认证资料", "note_w": 310},
            {"from": 1, "to": 4, "y": 300, "text": "2. 更新用户与认证状态", "note_w": 320},
            {"from": 4, "to": 0, "y": 390, "text": "3. 返回用户审核结果", "note_w": 280},
            {"from": 0, "to": 2, "y": 560, "text": "4. 查询商品并执行审核", "note_w": 320},
            {"from": 2, "to": 4, "y": 640, "text": "5. 更新商品审核状态", "note_w": 300},
            {"from": 4, "to": 0, "y": 720, "text": "6. 返回商品审核结果", "note_w": 280},
            {"from": 0, "to": 3, "y": 840, "text": "7. 查询投诉并提交处理", "note_w": 320},
            {"from": 3, "to": 4, "y": 920, "text": "8. 更新治理结果", "note_w": 260},
            {"from": 4, "to": 0, "y": 1000, "text": "9. 返回后台处理结果", "note_w": 300},
        ],
    },
    "07-ai-sequence": {
        "title": "AI客服与智能推荐时序图",
        "participants": ["用户", "AiCustomerServiceController", "ProductService", "AiAssistantServiceImpl", "AiProperties / API"],
        "activations": [(1, 180, 820), (2, 280, 220), (3, 520, 340), (4, 620, 160)],
        "alts": [{"x": 60, "y": 340, "w": 1630, "h": 720, "label": "推荐与定价"}],
        "steps": [
            {"from": 0, "to": 1, "y": 220, "text": "1. 提交 AI 推荐或定价请求", "note_w": 330},
            {"from": 1, "to": 2, "y": 300, "text": "2. 检索站内参考商品", "note_w": 290},
            {"from": 2, "to": 1, "y": 390, "text": "3. 返回候选商品集合", "note_w": 300},
            {"from": 1, "to": 3, "y": 520, "text": "4. 传入请求与参考样本", "note_w": 320},
            {"from": 3, "to": 4, "y": 620, "text": "5. 读取配置并调用模型接口", "note_w": 340},
            {"from": 4, "to": 3, "y": 710, "text": "6. 返回建议结果文本", "note_w": 280},
            {"from": 3, "to": 1, "y": 820, "text": "7. 封装统一返回结果", "note_w": 280},
            {"from": 1, "to": 0, "y": 930, "text": "8. 前台展示 AI 结果", "note_w": 290},
        ],
    },
}


CLASS_CONFIGS = {
    "01-user-class": {
        "title": "User Authentication and Verification Class Diagram",
        "relations": [
            {"from": 0, "to": 1, "label": "call"},
            {"from": 1, "to": 2, "label": "token"},
            {"from": 0, "to": 4, "label": "resolve"},
        ],
        "connectors": [
            {"points": [(300, 250), (300, 360), (545, 360), (545, 500)], "label": "call", "label_pos": (340, 340)},
            {"points": [(877, 255), (877, 380), (1240, 380), (1240, 500)], "label": "token", "label_pos": (960, 360)},
            {"points": [(545, 670), (545, 820), (1250, 820), (1250, 1040)], "label": "resolve user", "label_pos": (770, 800)},
        ],
        "boxes": [
            {"rect": (70, 90, 460, 160), "title": "AuthController", "members": ["- userService : UserService", "- currentUserResolver : CurrentUserResolver", "+ register()", "+ login()", "+ submitVerification()"]},
            {"rect": (650, 90, 455, 165), "title": "UserServiceImpl", "members": ["- passwordEncoder : PasswordEncoder", "- jwtUtils : JwtUtils", "+ register()", "+ login()", "+ submitStudentVerification()"]},
            {"rect": (1220, 90, 465, 160), "title": "JwtUtils", "members": ["- secret / expiration", "+ generateToken()", "+ validateToken()", "+ getUsernameFromToken()"]},
            {"rect": (300, 500, 490, 170), "title": "User", "members": ["id / username / password", "studentId / school / verified", "creditScore / role / status"]},
            {"rect": (1050, 1040, 520, 170), "title": "CurrentUserResolver", "members": ["- userService : UserService", "+ requireUser()", "+ resolveUser()", "+ resolveUserId()"]},
        ],
    },
    "02-product-class": {
        "title": "Product Publishing and Review Class Diagram",
        "relations": [
            {"from": 0, "to": 1, "label": "call"},
            {"from": 2, "to": 1, "label": "review"},
            {"from": 1, "to": 4, "label": "AI audit"},
            {"from": 1, "to": 3, "label": "entity"},
        ],
        "connectors": [
            {"points": [(285, 250), (285, 360), (590, 360), (590, 500)], "label": "call", "label_pos": (350, 340)},
            {"points": [(590, 670), (590, 820), (1220, 820), (1220, 1040)], "label": "AI audit", "label_pos": (790, 800)},
            {"points": [(1220, 250), (1220, 360), (1535, 360), (1535, 500)], "label": "review", "label_pos": (1290, 340)},
        ],
        "boxes": [
            {"rect": (60, 90, 450, 160), "title": "ProductController", "members": ["- productService : ProductService", "- currentUserResolver : CurrentUserResolver", "+ publishProduct()", "+ getProductPage()", "+ wantProduct()"]},
            {"rect": (360, 500, 460, 170), "title": "ProductServiceImpl", "members": ["- userService / userWantMapper", "- aiAssistantService", "+ publishProduct()", "+ updateProduct()", "+ listAiReferenceProducts()"]},
            {"rect": (990, 90, 460, 160), "title": "AdminProductController", "members": ["- productService : ProductService", "+ getProducts()", "+ aiReviewProduct()", "+ approveProduct()", "+ rejectProduct()"]},
            {"rect": (1290, 500, 430, 170), "title": "Product", "members": ["title / description / price", "category / conditionLevel", "status / auditStatus / auditSource"]},
            {"rect": (970, 1040, 500, 170), "title": "AiAssistantServiceImpl", "members": ["- aiProperties / aiRestTemplate", "+ reviewProduct()", "+ recommendProducts()", "+ buildPricingSuggestion()"]},
        ],
    },
    "03-request-class": {
        "title": "Purchase Request Class Diagram",
        "relations": [
            {"from": 0, "to": 1, "label": "call"},
            {"from": 1, "to": 2, "label": "entity"},
        ],
        "connectors": [
            {"points": [(300, 250), (300, 360), (605, 360), (605, 500)], "label": "call", "label_pos": (370, 340)},
            {"points": [(605, 670), (605, 810), (1130, 810), (1130, 1040)], "label": "return", "label_pos": (770, 790)},
        ],
        "boxes": [
            {"rect": (70, 90, 460, 160), "title": "PurchaseRequestController", "members": ["- purchaseRequestService", "- currentUserResolver", "+ publishRequest()", "+ getRequestPage()", "+ getRequestDetail()"]},
            {"rect": (380, 500, 450, 170), "title": "PurchaseRequestServiceImpl", "members": ["- userService : UserService", "+ publishRequest()", "+ updateRequest()", "+ getRequestPage()", "+ incrementViewCount()"]},
            {"rect": (920, 1040, 420, 170), "title": "PurchaseRequest", "members": ["title / description", "budgetMin / budgetMax", "category / tradeLocation / status"]},
        ],
    },
    "04-chat-order-class": {
        "title": "Chat and Order Collaboration Class Diagram",
        "relations": [
            {"from": 0, "to": 2, "label": "chat"},
            {"from": 1, "to": 2, "label": "message"},
            {"from": 2, "to": 3, "label": "room"},
            {"from": 0, "to": 4, "label": "order"},
        ],
        "connectors": [
            {"points": [(250, 250), (250, 360), (530, 360), (530, 500)], "label": "chat", "label_pos": (300, 340)},
            {"points": [(877, 250), (877, 360), (1230, 360), (1230, 500)], "label": "message", "label_pos": (960, 340)},
            {"points": [(530, 670), (530, 820), (1480, 820), (1480, 1040)], "label": "create order", "label_pos": (860, 800)},
        ],
        "boxes": [
            {"rect": (50, 90, 400, 160), "title": "ChatController", "members": ["- chatService / orderService", "- currentUserResolver", "+ getOrCreateRoom()", "+ getMessages()", "+ createOrder()"]},
            {"rect": (670, 90, 420, 160), "title": "WebSocketController", "members": ["- chatService / userService", "- simpMessagingTemplate", "+ sendMessage()", "+ handleTyping()"]},
            {"rect": (300, 500, 460, 170), "title": "ChatServiceImpl", "members": ["- messageMapper / userService", "- simpMessagingTemplate", "+ getOrCreateRoom()", "+ getMessages()", "+ sendMessage()"]},
            {"rect": (1010, 500, 440, 170), "title": "ChatRoom", "members": ["productId / requestId", "user1Id / user2Id", "lastMessage / lastMessageTime"]},
            {"rect": (1240, 1040, 480, 170), "title": "OrderServiceImpl", "members": ["- productService / requestService", "- userService / reviewService", "+ createOrder()", "+ payOrder()", "+ submitReview()"]},
        ],
    },
    "05-report-class": {
        "title": "Report and Appeal Governance Class Diagram",
        "relations": [
            {"from": 0, "to": 1, "label": "submit"},
            {"from": 2, "to": 1, "label": "admin"},
            {"from": 1, "to": 3, "label": "entity"},
            {"from": 1, "to": 4, "label": "AI review"},
        ],
        "connectors": [
            {"points": [(265, 250), (265, 360), (560, 360), (560, 500)], "label": "submit", "label_pos": (330, 340)},
            {"points": [(560, 670), (560, 820), (1220, 820), (1220, 1040)], "label": "AI review", "label_pos": (770, 800)},
            {"points": [(1220, 250), (1220, 360), (1490, 360), (1490, 500)], "label": "admin handle", "label_pos": (1280, 340)},
        ],
        "boxes": [
            {"rect": (60, 90, 410, 160), "title": "ReportController", "members": ["- reportService / currentUserResolver", "+ createReport()", "+ createAppeal()", "+ getMyReports()"]},
            {"rect": (330, 500, 460, 170), "title": "ReportServiceImpl", "members": ["- orderService / userService", "- aiAssistantService", "+ createOrderReport()", "+ createAppealReport()", "+ handleReport()"]},
            {"rect": (1040, 90, 430, 160), "title": "AdminReportController", "members": ["- reportService / currentUserResolver", "+ getReports()", "+ aiReviewReport()", "+ handleReport()"]},
            {"rect": (1260, 500, 420, 170), "title": "Report", "members": ["reporterId / reportedUserId", "reason / description / status", "decisionSource / handleResult"]},
            {"rect": (980, 1040, 480, 170), "title": "AiAssistantServiceImpl", "members": ["- aiProperties / aiRestTemplate", "+ reviewOrderReport()", "+ recommendProducts()", "+ buildPricingSuggestion()"]},
        ],
    },
    "06-admin-class": {
        "title": "Administration and Review Class Diagram",
        "relations": [
            {"from": 0, "to": 3, "label": "user service"},
            {"from": 1, "to": 4, "label": "product service"},
            {"from": 2, "to": 5, "label": "report service"},
        ],
        "connectors": [
            {"points": [(220, 250), (220, 360), (220, 500)], "label": "user admin", "label_pos": (235, 340)},
            {"points": [(877, 250), (877, 360), (877, 500)], "label": "product review", "label_pos": (892, 340)},
            {"points": [(1530, 250), (1530, 360), (1530, 500)], "label": "report admin", "label_pos": (1545, 340)},
            {"points": [(220, 670), (220, 820), (540, 820), (540, 1040)], "label": "user service", "label_pos": (300, 800)},
            {"points": [(877, 670), (877, 820), (877, 1040)], "label": "product service", "label_pos": (892, 800)},
            {"points": [(1530, 670), (1530, 820), (1215, 820), (1215, 1040)], "label": "report service", "label_pos": (1320, 800)},
        ],
        "boxes": [
            {"rect": (40, 90, 360, 160), "title": "AdminUserController", "members": ["- userService : UserService", "+ getUsers()", "+ updateUserStatus()", "+ updateVerification()"]},
            {"rect": (655, 90, 445, 160), "title": "AdminProductController", "members": ["- productService : ProductService", "+ getProducts()", "+ approveProduct()", "+ rejectProduct()"]},
            {"rect": (1320, 90, 420, 160), "title": "AdminReportController", "members": ["- reportService : ReportService", "+ getReports()", "+ aiReviewReport()", "+ handleReport()"]},
            {"rect": (320, 1040, 440, 170), "title": "UserServiceImpl", "members": ["+ getAdminUsers()", "+ adminUpdateStatus()", "+ adminUpdateVerification()"]},
            {"rect": (645, 1040, 465, 170), "title": "ProductServiceImpl", "members": ["+ getAdminProductPage()", "+ approveProduct()", "+ rejectProduct()"]},
            {"rect": (995, 1040, 440, 170), "title": "ReportServiceImpl", "members": ["+ getAdminReports()", "+ aiReviewReport()", "+ handleReport()"]},
        ],
    },
    "07-ai-class": {
        "title": "AI Customer Service and Recommendation Class Diagram",
        "relations": [
            {"from": 0, "to": 1, "label": "reference"},
            {"from": 0, "to": 5, "label": "call AI"},
            {"from": 5, "to": 2, "label": "config"},
            {"from": 0, "to": 3, "label": "chat input"},
            {"from": 0, "to": 4, "label": "pricing input"},
            {"from": 5, "to": 6, "label": "response"},
        ],
        "connectors": [
            {"points": [(250, 250), (250, 360), (585, 360), (585, 500)], "label": "controller", "label_pos": (330, 340)},
            {"points": [(877, 250), (877, 360), (585, 360), (585, 500)], "label": "reference", "label_pos": (700, 340)},
            {"points": [(1495, 250), (1495, 360), (1230, 360), (1230, 500)], "label": "config", "label_pos": (1340, 340)},
            {"points": [(585, 670), (585, 820), (250, 820), (250, 1040)], "label": "chat input", "label_pos": (330, 800)},
            {"points": [(1230, 670), (1230, 820), (877, 820), (877, 1040)], "label": "pricing input", "label_pos": (980, 800)},
            {"points": [(1230, 670), (1230, 820), (1495, 820), (1495, 1040)], "label": "response", "label_pos": (1320, 800)},
        ],
        "boxes": [
            {"rect": (50, 90, 400, 160), "title": "AiCustomerServiceController", "members": ["- aiAssistantService", "- productService", "+ recommendProducts()", "+ buildPricingSuggestion()"]},
            {"rect": (655, 90, 445, 160), "title": "ProductService", "members": ["+ listAiReferenceProducts()", "+ getProductPage()", "+ getProductDetail()"]},
            {"rect": (1290, 90, 410, 160), "title": "AiProperties", "members": ["enabled / apiUrl / model", "timeoutMs / maxTokens / logDir"]},
            {"rect": (300, 1040, 420, 170), "title": "AiChatRequestDTO", "members": ["message / category / conditionLevel", "limit / scene input"]},
            {"rect": (690, 1040, 430, 170), "title": "AiPricingDTO", "members": ["title / description / category", "conditionLevel / originalPrice"]},
            {"rect": (995, 500, 470, 170), "title": "AiAssistantServiceImpl", "members": ["- aiProperties / aiRestTemplate", "+ recommendProducts()", "+ buildPricingSuggestion()", "+ reviewProduct()"]},
            {"rect": (1265, 1040, 460, 170), "title": "AiSuggestionResponse", "members": ["success / title / summary", "suggestion / reason / rawContent"]},
        ],
    },
}


def main():
    for name, cfg in SEQUENCE_CONFIGS.items():
        (BASE / f"{name}.svg").write_text(draw_sequence(cfg), encoding="utf-8")
    for name, cfg in CLASS_CONFIGS.items():
        (BASE / f"{name}.svg").write_text(draw_class(cfg), encoding="utf-8")
    for name, cfg in SEQUENCE_CONFIGS.items():
        render_sequence_png(cfg, BASE / f"{name}.png")
    for name, cfg in CLASS_CONFIGS.items():
        render_class_png(cfg, BASE / f"{name}.png")


if __name__ == "__main__":
    main()
