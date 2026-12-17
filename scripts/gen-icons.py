#!/usr/bin/env python3
"""Generate PICXY monochrome icons into a Firefox branding directory.

Usage: gen-icons.py <branding-dir>
Overwrites every .png/.ico found there with the PICXY mark
(black rounded square #080808, soft-white letter P #F4F4F0).
Never fails the build: warnings go to stdout, exit code stays 0.
"""
import glob
import os
import sys

def _resample():
    try:
        from PIL import Image
        return Image.Resampling.LANCZOS
    except Exception:
        from PIL import Image
        return Image.LANCZOS

def make(size: int):
    from PIL import Image, ImageDraw, ImageFont
    S = max(int(size), 16)
    img = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    r = max(2, S // 6)
    lw = max(1, S // 48)
    d.rounded_rectangle(
        [0, 0, S - 1, S - 1],
        radius=r,
        fill=(8, 8, 8, 255),
        outline=(244, 244, 240, 255),
        width=lw,
    )
    font = None
    for fp in (
        r"C:\Windows\Fonts\segoeuib.ttf",
        r"C:\Windows\Fonts\arialbd.ttf",
        r"C:\Windows\Fonts\arial.ttf",
    ):
        try:
            font = ImageFont.truetype(fp, max(8, int(S * 0.58)))
            break
        except Exception:
            continue
    if font is None:
        font = ImageFont.load_default()
    bbox = d.textbbox((0, 0), "P", font=font)
    w, h = bbox[2] - bbox[0], bbox[3] - bbox[1]
    d.text(((S - w) / 2 - bbox[0], (S - h) / 2 - bbox[1]), "P", font=font,
           fill=(244, 244, 240, 255))
    return img

def fit(size_w: int, size_h: int):
    from PIL import Image
    side = max(size_w, size_h)
    master = make(side)
    if (size_w, size_h) == (side, side):
        return master
    scale = min(size_w, size_h)
    sq = master.resize((scale, scale), _resample())
    canvas = Image.new("RGBA", (size_w, size_h), (0, 0, 0, 0))
    canvas.paste(sq, ((size_w - scale) // 2, (size_h - scale) // 2), sq)
    return canvas

def main() -> int:
    if len(sys.argv) < 2:
        print("usage: gen-icons.py <branding-dir>")
        return 0
    brand = sys.argv[1]
    if not os.path.isdir(brand):
        print(f"WARN: not a directory: {brand}")
        return 0
    try:
        from PIL import Image  # noqa: F401
    except Exception:
        print("WARN: Pillow not available; keeping upstream icons")
        return 0

    targets = glob.glob(os.path.join(brand, "**", "*.png"), recursive=True)
    targets += glob.glob(os.path.join(brand, "**", "*.ico"), recursive=True)
    ico = os.path.join(brand, "default.ico")
    if not os.path.exists(ico):
        targets.append(ico)
    if not targets:
        print("WARN: no icon files discovered; creating default.ico only")
        targets = [ico]

    for t in sorted(set(targets)):
        try:
            ext = os.path.splitext(t)[1].lower()
            if ext == ".ico":
                make(256).save(
                    t, format="ICO",
                    sizes=[(16, 16), (32, 32), (48, 48), (64, 64), (128, 128), (256, 256)],
                )
            else:
                try:
                    with Image.open(t) as im:
                        w, h = im.size
                except Exception:
                    w = h = 64
                fit(w, h).save(t)
            print(f"icon wrote: {t}")
        except Exception as e:
            print(f"WARN: could not write {t}: {e}")
    print("icons done")
    return 0

if __name__ == "__main__":
    sys.exit(main())
