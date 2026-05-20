# -*- coding: utf-8 -*-
from pathlib import Path
import re
import xml.etree.ElementTree as ET

from PIL import Image, ImageDraw, ImageFont


SRC = Path(r"D:\homework\docs\campus-trade-architecture.svg")
OUT = Path(r"D:\homework\docs\campus-trade-architecture-4k-xl-text.png")
TARGET_WIDTH = 3840

FONT_REG = r"C:\Windows\Fonts\msyh.ttc"
FONT_BOLD = r"C:\Windows\Fonts\msyhbd.ttc"


CLASS_STYLES = {
    "bg": {"fill": "#ffffff", "stroke": None, "stroke_width": 0},
    "layer": {"fill": "#ffffff", "stroke": "#000000", "stroke_width": 2},
    "panel": {"fill": None, "stroke": "#000000", "stroke_width": 2},
    "box": {"fill": "#ffffff", "stroke": "#000000", "stroke_width": 2},
    "label": {"fill": "#ffffff", "stroke": "#000000", "stroke_width": 1.8},
    "arrow": {"fill": "#ffffff", "stroke": "#000000", "stroke_width": 1.8},
    "title": {"font_size": 24, "bold": True, "fill": "#000000", "anchor": "middle"},
    "panel-title": {"font_size": 19, "bold": False, "fill": "#000000", "anchor": "middle"},
    "box-text": {"font_size": 19, "bold": False, "fill": "#000000", "anchor": "middle"},
    "mini-text": {"font_size": 17, "bold": False, "fill": "#000000", "anchor": "middle"},
}


def strip_ns(tag):
    return tag.split("}", 1)[-1]


def px(value, scale=1.0, default=0):
    if value is None:
        return default
    return float(str(value).replace("px", "")) * scale


def color(value):
    if value in (None, "none"):
        return None
    if value == "#fff":
        return "#ffffff"
    if value == "#000":
        return "#000000"
    return value


def get_font(size, bold):
    return ImageFont.truetype(FONT_BOLD if bold else FONT_REG, max(1, int(round(size))))


def main():
    tree = ET.parse(SRC)
    root = tree.getroot()
    src_width = px(root.attrib.get("width"))
    src_height = px(root.attrib.get("height"))
    scale = TARGET_WIDTH / src_width
    target_height = int(round(src_height * scale))

    img = Image.new("RGB", (TARGET_WIDTH, target_height), "white")
    draw = ImageDraw.Draw(img)
    last_rect = None

    for elem in root.iter():
        tag = strip_ns(elem.tag)
        if tag in {"svg", "defs", "style", "tspan"}:
            continue

        cls = elem.attrib.get("class", "")
        style = CLASS_STYLES.get(cls, {})

        if tag == "rect":
            x = px(elem.attrib.get("x"), scale)
            y = px(elem.attrib.get("y"), scale)
            w = px(elem.attrib.get("width"), scale)
            h = px(elem.attrib.get("height"), scale)
            rx = px(elem.attrib.get("rx"), scale)
            fill = color(style.get("fill"))
            stroke = color(style.get("stroke"))
            width = max(1, int(round(style.get("stroke_width", 1) * scale)))
            bbox = (x, y, x + w, y + h)
            if rx:
                draw.rounded_rectangle(bbox, radius=rx, fill=fill, outline=stroke, width=width)
            else:
                draw.rectangle(bbox, fill=fill, outline=stroke, width=width)
            last_rect = {"class": cls, "x": x, "y": y, "w": w, "h": h}

        elif tag == "polygon":
            raw = elem.attrib.get("points", "")
            nums = [float(v) for v in re.split(r"[,\s]+", raw.strip()) if v]
            points = [(nums[i] * scale, nums[i + 1] * scale) for i in range(0, len(nums), 2)]
            fill = color(style.get("fill"))
            stroke = color(style.get("stroke"))
            width = max(1, int(round(style.get("stroke_width", 1) * scale)))
            draw.polygon(points, fill=fill)
            if stroke and len(points) > 1:
                draw.line(points + [points[0]], fill=stroke, width=width, joint="curve")

        elif tag == "text":
            font_size = style.get("font_size", 48) * scale
            bold = style.get("bold", False)
            ft = get_font(font_size, bold)
            fill = color(style.get("fill", "#000000"))
            anchor = "ms" if style.get("anchor") == "middle" else "ls"

            tspans = [child for child in elem if strip_ns(child.tag) == "tspan"]
            if last_rect and last_rect["class"] in {"box", "label"}:
                texts = [(child.text or "") for child in tspans] if tspans else [(elem.text or "").strip()]
                max_text_width = max((draw.textbbox((0, 0), text, font=ft)[2] for text in texts if text), default=0)
                allowed_width = last_rect["w"] * 0.86
                if max_text_width > allowed_width:
                    font_size *= allowed_width / max_text_width
                    ft = get_font(font_size, bold)

            if tspans:
                for child in tspans:
                    txt = child.text or ""
                    x = px(child.attrib.get("x", elem.attrib.get("x")), scale)
                    y = px(child.attrib.get("y", elem.attrib.get("y")), scale)
                    draw.text((x, y), txt, font=ft, fill=fill, anchor=anchor)
            else:
                txt = (elem.text or "").strip()
                if txt:
                    x = px(elem.attrib.get("x"), scale)
                    y = px(elem.attrib.get("y"), scale)
                    draw.text((x, y), txt, font=ft, fill=fill, anchor=anchor)

    img.save(OUT, quality=100)
    print(OUT)
    print(TARGET_WIDTH, target_height)


if __name__ == "__main__":
    main()
