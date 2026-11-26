"""Generate the Tunova icon set: white T+swoosh glyph on Tunova blue (#0286FD)."""
from PIL import Image, ImageDraw, ImageOps
import os

SRC = r"C:/Users/USER/.deepai-code/userdata/attachments/4570e0b1-bbaf-42df-961c-aa011647d5ef-616ff6f6-bdea-4070-9f00-e149eec79452.png"
ROOT = r"C:/Users/USER/.deepai-code/projects/Tunova"
BLUE = (2, 134, 253, 255)

src = Image.open(SRC).convert("L")
# White glyph on blue: alpha ramp so blue (~L114) -> 0, white -> 255
alpha_full = src.point(lambda v: 0 if v < 150 else min(255, int((v - 150) / 105 * 255)))
bbox = alpha_full.getbbox()
glyph_src = alpha_full.crop(bbox)

def glyph_rgba(box_w, box_h, tint=(255, 255, 255)):
    """White (or tinted) glyph with the source alpha, scaled to fit the box, aspect preserved."""
    ratio = glyph_src.height / glyph_src.width
    if ratio >= box_h / box_w:
        w = int(box_h / ratio)
        h = int(box_h)
    else:
        w = int(box_w)
        h = int(box_w * ratio)
    g = glyph_src.resize((w, h), Image.LANCZOS)
    out = Image.new("RGBA", (w, h), tint + (0,))
    out.putalpha(g)
    return out

def paste_center(canvas, glyph):
    x = (canvas.width - glyph.width) // 2
    y = (canvas.height - glyph.height) // 2
    canvas.alpha_composite(glyph, (x, y))
    return canvas

def square_icon(size, fw, fh):
    c = Image.new("RGBA", (size, size), BLUE)
    paste_center(c, glyph_rgba(size * fw, size * fh))
    return c

def round_icon(size, fw, fh):
    c = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    d = ImageDraw.Draw(c)
    d.ellipse([0, 0, size - 1, size - 1], fill=BLUE)
    paste_center(c, glyph_rgba(size * fw, size * fh))
    return c

def adaptive_foreground(size, fw, fh):
    c = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    paste_center(c, glyph_rgba(size * fw, size * fh))
    return c

densities = {"mdpi": 1.0, "hdpi": 1.5, "xhdpi": 2.0, "xxhdpi": 3.0, "xxxhdpi": 4.0}

# proportions from the user's reference: glyph 0.365w x 0.319h of the full icon.
FULL_W, FULL_H = 0.365, 0.319
# adaptive foreground: visible area after launcher mask (~72%) must match the reference
FG_W, FG_H = FULL_W * 0.72, FULL_H * 0.72

MP = ROOT + "/androidApp/src/main/res"

for d, s in densities.items():
    size = int(48 * s)
    p = f"{MP}/mipmap-{d}"
    square_icon(size, FULL_W, FULL_H).save(p + "/ic_launcher.webp", "WEBP", lossless=True)
    round_icon(size, FULL_W * 0.95, FULL_H * 0.95).save(p + "/ic_launcher_round.webp", "WEBP", lossless=True)
    fsize = int(108 * s)
    fg = adaptive_foreground(fsize, FG_W, FG_H)
    for name in ["ic_launcher_foreground", "ic_launcher_round_foreground",
                 "ic_launcher_minimalism_dark_foreground", "ic_launcher_minimalism_light_foreground",
                 "ic_launcher_old_school_foreground"]:
        fg.save(f"{p}/{name}.webp", "WEBP", lossless=True)

ND = MP + "/drawable-nodpi"
os.makedirs(ND, exist_ok=True)
adaptive_foreground(432, FG_W, FG_H).save(ND + "/ic_launcher_foreground.png", "PNG")
adaptive_foreground(432, FG_W, FG_H).save(ND + "/ic_launcher_pixel_foreground.png", "PNG")
adaptive_foreground(432, 0.34, 0.30).save(ND + "/monochrome.png", "PNG")
adaptive_foreground(432, 0.36, 0.32).save(ND + "/mono.png", "PNG")

appicon = square_icon(432, FULL_W, FULL_H)
appicon.save(MP + "/drawable/app_icon.png", "PNG")

CR = ROOT + "/composeApp/src/commonMain/composeResources/drawable"
appicon.save(CR + "/app_icon.png", "PNG")

try:
    csize = Image.open(CR + "/circle_app_icon.png").size[0]
except Exception:
    csize = 432
round_icon(csize, FULL_W * 0.95, FULL_H * 0.95).save(CR + "/circle_app_icon.png", "PNG")

for name in ["app_icon_option_liquid_glass.png", "app_icon_option_minimalism_dark.png",
             "app_icon_option_minimalism_light.png", "app_icon_option_old_school.png",
             "app_icon_option_pixel.png"]:
    p = CR + "/" + name
    try:
        s = Image.open(p).size[0]
    except Exception:
        s = 432
    square_icon(s, FULL_W, FULL_H).save(p, "PNG")

# --- widget preview: white glyph (widget bg stays teal) ---
pw = Image.open(CR + "/preview_widget.png").convert("RGBA")
frac = 0.25
right = pw.crop((pw.width - int(pw.width * frac), 0, pw.width, pw.height)).convert("RGB")
lb = ImageOps.invert(right.convert("L")).point(lambda v: 255 if v > 30 else 0).getbbox()
if lb:
    x0 = pw.width - int(pw.width * frac) + lb[0]
    y0, x1, y1 = lb[1], pw.width - int(pw.width * frac) + lb[2], lb[3]
    bgc = pw.getpixel((pw.width - 5, 5))
    d = ImageDraw.Draw(pw)
    d.rectangle([x0 - 6, y0 - 6, x1 + 6, y1 + 6], fill=bgc)
    w, h = x1 - x0, y1 - y0
    g = glyph_rgba(w * 0.50, h * 0.50)
    pw.alpha_composite(g, (x0 + (w - g.width) // 2, y0 + (h - g.height) // 2))
pw.convert("RGB").save(CR + "/preview_widget.png", "PNG")

print("done", bbox)
