# -*- coding: utf-8 -*-
"""Regenerate every Tunova launcher icon from the 5 user-provided artworks.

Default launcher = Liquid Glass artwork; the other four variants map 1:1 to the
in-app icon picker (Old-school, Minimalism Light, Minimalism Dark, Pixel).
Also refreshes the in-app icons (app_icon / circle_app_icon), the notification
mono glyph (from the Minimalism Dark artwork) and the Settings picker previews.
"""
from PIL import Image, ImageDraw, ImageOps
import os

TMP = r'C:/Users/USER/AppData/Local/Temp'
RES = 'androidApp/src/main/res'
DRAWD = 'composeApp/src/commonMain/composeResources/drawable'

VARIANTS = {
    '':                    os.path.join(TMP, 'icon_liquid_glass.png'),      # default = Liquid Glass
    '_old_school':         os.path.join(TMP, 'icon_old_school.png'),
    '_minimalism_light':   os.path.join(TMP, 'icon_minimalism_light.png'),
    '_minimalism_dark':    os.path.join(TMP, 'icon_minimalism_dark.png'),
    '_pixel':              os.path.join(TMP, 'icon_pixel.png'),
}

# mipmap density -> (legacy launcher px, adaptive layer px)
DENSITIES = {
    'mdpi': (48, 108),
    'hdpi': (72, 162),
    'xhdpi': (96, 216),
    'xxhdpi': (144, 324),
    'xxxhdpi': (192, 432),
}

GLASS = Image.open(VARIANTS['']).convert('RGBA')
DARK = Image.open(VARIANTS['_minimalism_dark']).convert('RGBA')

def circle_crop(img):
    """Circle-masked RGBA copy of a square image."""
    size = img.size[0]
    mask = Image.new('L', (size * 4, size * 4), 0)
    ImageDraw.Draw(mask).ellipse((0, 0, size * 4 - 1, size * 4 - 1), fill=255)
    mask = mask.resize((size, size), Image.LANCZOS)
    out = img.copy().convert('RGBA')
    out.putalpha(mask)
    return out

def glyph_white(img):
    """White-glyph RGBA from a black-bg/white-glyph artwork (alpha = brightness)."""
    gray = ImageOps.grayscale(img)
    return Image.merge('RGBA', (Image.new('L', img.size, 255),) * 3 + (gray,))

GLYPH = glyph_white(DARK)

def save_webp(img, path, q=92):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.save(path, 'WEBP', quality=q)

# --- 1) launcher webps per variant ------------------------------------------------
for suffix, src_path in VARIANTS.items():
    src = Image.open(src_path).convert('RGBA')
    for density, (legacy_px, layer_px) in DENSITIES.items():
        d = os.path.join(RES, 'mipmap-' + density)
        # legacy square + round
        save_webp(src.resize((legacy_px, legacy_px), Image.LANCZOS), os.path.join(d, 'ic_launcher%s.webp' % suffix))
        save_webp(circle_crop(src.resize((legacy_px, legacy_px), Image.LANCZOS)), os.path.join(d, 'ic_launcher_round%s.webp' % suffix))
        # adaptive full-bleed background + transparent foreground
        save_webp(src.resize((layer_px, layer_px), Image.LANCZOS), os.path.join(d, 'ic_launcher%s_bg.webp' % suffix))
        fg = Image.new('RGBA', (layer_px, layer_px), (0, 0, 0, 0))
        save_webp(fg, os.path.join(d, 'ic_launcher%s_fg.webp' % suffix))
    print('launcher webps done:', suffix or 'default')

# --- 2) shared monochrome glyph (66dp safe zone on the 108dp canvas) ---------------
for density, (_legacy_px, layer_px) in DENSITIES.items():
    d = os.path.join(RES, 'mipmap-' + density)
    px = round(layer_px * 66 / 108)
    glyph = GLYPH.resize((px, px), Image.LANCZOS)
    canvas = Image.new('RGBA', (layer_px, layer_px), (0, 0, 0, 0))
    canvas.paste(glyph, ((layer_px - px) // 2, (layer_px - px) // 2), glyph)
    save_webp(canvas, os.path.join(d, 'ic_launcher_monochrome.webp'))
print('monochrome done')

# --- 3) adaptive icon xmls ---------------------------------------------------------
ADAPTIVE = '''<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@mipmap/ic_launcher{S}_bg"/>
    <foreground android:drawable="@mipmap/ic_launcher{S}_fg"/>
    <monochrome android:drawable="@mipmap/ic_launcher_monochrome"/>
</adaptive-icon>
'''
os.makedirs(os.path.join(RES, 'mipmap-anydpi-v26'), exist_ok=True)
for suffix in VARIANTS:
    base = 'ic_launcher' if suffix == '' else 'ic_launcher%s' % suffix
    if suffix == '':
        xml_name = 'ic_launcher.xml'
        round_name = 'ic_launcher_round.xml'
    else:
        xml_name = 'ic_launcher%s.xml' % suffix
        round_name = None
    xml = ADAPTIVE.replace('{S}', suffix)
    with open(os.path.join(RES, 'mipmap-anydpi-v26', xml_name), 'w') as f:
        f.write(xml)
    if round_name:
        with open(os.path.join(RES, 'mipmap-anydpi-v26', round_name), 'w') as f:
            f.write(xml)
print('adaptive xmls done')

# --- 4) in-app icons ---------------------------------------------------------------
save_webp(GLASS.resize((512, 512), Image.LANCZOS), os.path.join(DRAWD, 'app_icon.png'), 95)
circle_crop(GLASS.resize((512, 512), Image.LANCZOS)).save(os.path.join(DRAWD, 'circle_app_icon.png'), 'PNG')
print('in-app icons done')

# --- 5) picker previews ------------------------------------------------------------
for suffix, src_path in VARIANTS.items():
    if not suffix:
        continue
    src = Image.open(src_path).convert('RGBA')
    src.resize((512, 512), Image.LANCZOS).save(
        os.path.join(DRAWD, 'app_icon_option%s.png' % suffix), 'PNG')
print('picker previews done')

# --- 6) notification mono glyph (white, transparent bg) -----------------------------
mono = GLYPH.resize((512, 512), Image.LANCZOS)
mono.save(os.path.join(RES, 'drawable-nodpi', 'mono.png'), 'PNG')
mono.save(os.path.join(RES, 'drawable-nodpi', 'monochrome.png'), 'PNG')
print('notification glyph done')
