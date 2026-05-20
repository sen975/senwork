from pathlib import Path
from PIL import Image, ImageFilter
import importlib.util


BASE_SCRIPT = Path(r"D:\homework\docs\render_auth_class_diagram_4k_word.py")
BASE_IMAGE = Path(r"D:\homework\docs\campus-trade-auth-class-diagram-4k-word.png")
OUT = Path(r"D:\homework\docs\campus-trade-auth-class-diagram-hd-word.png")


def run_base_renderer():
    spec = importlib.util.spec_from_file_location("auth_class_renderer", BASE_SCRIPT)
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    module.main()


def main():
    run_base_renderer()
    img = Image.open(BASE_IMAGE).convert("RGB")

    # Use a high-pixel export for Word. Word will downscale it on the page,
    # which keeps text and lines visibly sharper than a low-resolution bitmap.
    target_size = (img.width * 2, img.height * 2)
    hd = img.resize(target_size, Image.Resampling.LANCZOS)
    hd = hd.filter(ImageFilter.UnsharpMask(radius=1.2, percent=120, threshold=3))
    hd.save(OUT, quality=100, dpi=(600, 600))


if __name__ == "__main__":
    main()
