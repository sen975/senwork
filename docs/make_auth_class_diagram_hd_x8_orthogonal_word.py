from pathlib import Path
from PIL import Image, ImageFilter
import importlib.util


BASE_SCRIPT = Path(r"D:\homework\docs\render_auth_class_diagram_4k_word_xxl.py")
BASE_IMAGE = Path(r"D:\homework\docs\campus-trade-auth-class-diagram-4k-word-xxl.png")
OUT = Path(r"D:\homework\docs\campus-trade-auth-class-diagram-hd-x8-orthogonal-word.png")


def run_base_renderer():
    spec = importlib.util.spec_from_file_location("auth_xxl_renderer", BASE_SCRIPT)
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    module.main()


def main():
    run_base_renderer()
    img = Image.open(BASE_IMAGE).convert("RGB")
    hd = img.resize((img.width * 2, img.height * 2), Image.Resampling.LANCZOS)
    hd = hd.filter(ImageFilter.UnsharpMask(radius=1.1, percent=115, threshold=3))
    hd.save(OUT, quality=100, dpi=(600, 600))


if __name__ == "__main__":
    main()
