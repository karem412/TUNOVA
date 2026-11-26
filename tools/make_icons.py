"""Generate the full Tunova icon set from the user's logo (white T + swoosh on black)."""
from PIL import Image, ImageDraw, ImageOps
import os

SRC = r"C:\Users\USER\.deepai-code\user-data\attachments\placeholder"
SRC = r"C:/Users/USER/.deepai-code/userdata/attachments/4570e0b1-bbaf-42df-961c-aa011647d5ef-438b1337-9ddb-4827-86a3-b65e0b64acc3.png"
ROOT = r"C:/Users/USER/.deepai-code/projects/Tunova"

src = Image.open(SRC).convert("L")
# Bounding box of the glyph (white on black)
mask_full = src.point(lambda p: 255 if p > 40 else 0)
bbox = mask_full.getbbox()
glyph_src = src.crop(bbox)

def glyph_rgba(size_w, size_h=None, tint=(255, 255, 255)):
    """White (or tinted) glyph with alpha from luminance, scaled to fit size_w x size_h, preserving aspect."""
    if size_h is None:
        size_h = size_w
    ratio = glyph_src.height / glyph_src.width
    if ratio >= size_h / size_w:
        w = int(size_h / ratio)
        h = size_h
    else:
        w = size_w
        h = int(size_w * ratio)
    g = glyph_src.resize((w, h), Image.LANCZOS)
    alpha = g
    out = Image.new("RGBA", (w, h), tint + (0,))
    out.putalpha(alpha)
    return out

def paste_center(canvas, glyph):
    x = (canvas.width - glyph.width) // 2
    y = (canvas.height - glyph.height) // 2
    canvas.alpha_composite(glyph, (x, y))
    return canvas

BLACK = (5, 5, 5, 255)

def square_icon(size, glyph_frac):
    """Full square icon: near-black background, glyph centered at glyph_frac of width."""
    c = Image.new("RGBA", (size, size), BLACK)
    paste_center(c, glyph_rgba(int(size * glyph_frac), int(size * glyph_frac)))
    return c

def round_icon(size, glyph_frac):
    c = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    d = ImageDraw.Draw(c)
    d.ellipse([0, 0, size - 1, size - 1], fill=BLACK)
    paste_center(c, glyph_rgba(int(size * glyph_frac), int(size * glyph_frac)))
    return c

def adaptive_foreground(size, glyph_frac=0.58):
    """Adaptive-icon foreground layer: transparent, glyph centered inside the safe zone."""
    c = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    paste_center(c, glyph_rgba(int(size * glyph_frac), int(size * glyph_frac)))
    return c

densities = {"mdpi": 1.0, "hdpi": 1.5, "xhdpi": 2.0, "xxhdpi": 3.0, "xxxhdpi": 4.0}

MP = ROOT + "/androidApp/src/main/res"

# --- legacy launcher icons (square + round) ---
for d, s in densities.items():
    size = int(48 * s)
    p = f"{MP}/mipmap-{d}"
    square_icon(size, 0.62).save(p + "/ic_launcher.webp", "WEBP", lossless=True)
    round_icon(size, 0.55).save(p + "/ic_launcher_round.webp", "WEBP", lossless=True)
    # --- adaptive foregrounds (108dp grid) ---
    fsize = int(108 * s)
    fg = adaptive_foreground(fsize)
    for name in ["ic_launcher_foreground", "ic_launcher_round_foreground",
                 "ic_launcher_minimalism_dark_foreground", "ic_launcher_minimalism_light_foreground",
                 "ic_launcher_old_school_foreground"]:
        fg.save(f"{p}/{name}.webp", "WEBP", lossless=True)

# --- drawable PNGs (replace vector xmls) ---
ND = MP + "/drawable-nodpi"
os.makedirs(ND, exist_ok=True)
# adaptive foreground referenced as @drawable (pixel variant + old v24 xml)
adaptive_foreground(432).save(ND + "/ic_launcher_foreground.png", "PNG")
adaptive_foreground(432).save(ND + "/ic_launcher_pixel_foreground.png", "PNG")
# themed (monochrome) icon layer
adaptive_foreground(432, 0.58).save(ND + "/monochrome.png", "PNG")
# notification small icon: white glyph on transparent
adaptive_foreground(432, 0.60).save(ND + "/mono.png", "PNG")

# --- in-app icons ---
appicon = square_icon(432, 0.70)
appicon.save(MP + "/drawable/app_icon.png", "PNG")

CR = ROOT + "/composeApp/src/commonMain/composeResources/drawable"
appicon.save(CR + "/app_icon.png", "PNG")

# circular in-app icon: match existing size
try:
    csize = Image.open(CR + "/circle_app_icon.png").size
    csize = csize[0]
except Exception:
    csize = 432
round_icon(csize, 0.60).save(CR + "/circle_app_icon.png", "PNG")

# icon-picker option previews: all six become the new icon, keep each existing size
for name in ["app_icon_option_liquid_glass.png", "app_icon_option_minimalism_dark.png",
             "app_icon_option_minimalism_light.png", "app_icon_option_old_school.png",
             "app_icon_option_pixel.png"]:
    p = CR + "/" + name
    try:
        s = Image.open(p).size[0]
    except Exception:
        s = 432
    square_icon(s, 0.70).save(p, "PNG")

# --- widget preview: swap the old cyan logo for the white T ---
pw = Image.open(CR + "/preview_widget.png").convert("RGBA")
bgc = pw.getpixel((860, 15))
# find the old logo bbox in the right 25% of the image
right = pw.crop((pw.width - int(pw.width * 0.25), 0, pw.width, pw.height)).convert("RGB")
diff = ImageOps.invert(right.convert("L"))
lb = diff.point(lambda v: 255 if v > 30 else 0).getbbox()
if lb:
    x0 = pw.width - int(pw.width * 0.25) + lb[0]
    y0, x1, y1 = lb[1], pw.width - int(pw.width * 0.25) + lb[2], lb[3]
    d = ImageDraw.Draw(pw)
    d.rectangle([x0 - 4, y0 - 4, x1 + 4, y1 + 4], fill=bgc)
    h = y1 - y0
    w = x1 - x0
    g = glyph_rgba(w, h)
    pw.alpha_composite(g, (x0, y0))
pw.convert("RGB").save(CR + "/preview_widget.png", "PNG")

print("done", bbox)
