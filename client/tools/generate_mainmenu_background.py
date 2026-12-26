"""Bake Figma's #e83085 CSS color blend over the supplied menu photograph."""

from pathlib import Path
import numpy as np
from PIL import Image, ImageFilter


ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / "src/main/resources/assets/nightix/textures/menu/mainmenu_figma.png"
OUTPUT = ROOT / "src/main/resources/assets/nightix/textures/menu/mainmenu_figma_pink.png"
BLURRED = ROOT / "src/main/resources/assets/nightix/textures/menu/mainmenu_figma_pink_blur.png"


def luminosity(rgb):
    return rgb[..., 0] * 0.3 + rgb[..., 1] * 0.59 + rgb[..., 2] * 0.11


def main():
    background = np.asarray(Image.open(SOURCE).convert("RGB"), dtype=np.float32) / 255.0
    saturation = background.max(axis=2) - background.min(axis=2)
    # setSat(#e83085, sat(backdrop)): red is max, green min, blue middle.
    color = np.stack((saturation, np.zeros_like(saturation), saturation * 85.0 / 184.0), axis=2)
    target_luminosity = luminosity(background)
    color += (target_luminosity - luminosity(color))[..., None]
    current_luminosity = luminosity(color)
    low = color.min(axis=2)
    negative = low < 0
    color[negative] = current_luminosity[negative, None] + (
        (color[negative] - current_luminosity[negative, None])
        * current_luminosity[negative, None]
        / (current_luminosity[negative, None] - low[negative, None])
    )
    high = color.max(axis=2)
    over = high > 1
    color[over] = current_luminosity[over, None] + (
        (color[over] - current_luminosity[over, None])
        * (1 - current_luminosity[over, None])
        / (high[over, None] - current_luminosity[over, None])
    )
    pink = Image.fromarray(np.uint8(np.clip(color * 255, 0, 255)))
    pink.save(OUTPUT)
    # The multiplayer and accounts frames add a 26.5 px backdrop blur and 15% black.
    blurred = pink.resize((1920, 1080), Image.Resampling.LANCZOS).filter(ImageFilter.GaussianBlur(26.5))
    dimmed = (np.asarray(blurred, dtype=np.float32) * 0.85).astype(np.uint8)
    Image.fromarray(dimmed).save(BLURRED)


if __name__ == "__main__":
    main()
