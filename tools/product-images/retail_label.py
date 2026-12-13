import re

from PIL import Image, ImageDraw

from catalog import variant_note
from compose import font
from label_illustration import PALETTES, vignette

REVISION = 'tem-03'
WIDTH = 900
TAGLINE = 'Cao nguyên trong từng món quà'
GROUP_LABELS = {
    'tra-da-lat': 'TRÀ ĐÀ LẠT',
    'ca-phe-cau-dat': 'CÀ PHÊ',
    'matcha': 'BỘT MATCHA',
    'trai-cay-say-mut': 'MỨT & TRÁI CÂY SẤY',
    'hat': 'HẠT DINH DƯỠNG',
}
PACK_TYPES = (
    ('hộp gỗ', 'Hộp gỗ'),
    ('hộp thiếc', 'Hộp thiếc'),
    ('hộp tròn', 'Hộp tròn'),
    ('hũ thủy tinh', 'Hũ thủy tinh'),
    ('hũ pet', 'Hũ PET'),
    ('van', 'Gói có van'),
    ('túi bạc', 'Túi bạc'),
    ('hút chân không', 'Túi hút chân không'),
    ('túi zip', 'Túi zip'),
)


def package_caption(row):
    variant = row['variant']
    spec = variant['labelSpec'].casefold()
    caption = next((label for key, label in PACK_TYPES if key in spec), variant['packType'])
    note = variant_note(row)
    count = re.search(r'\b(\d+)\s+(túi lọc|gói|phin|hũ)\b', spec)
    if count and not variant['weight'].startswith(count[0]):
        return count[0]
    return f'{note} · {caption}' if note in ('Hạt', 'Bột') else caption


def fit(draw, text, family, size, max_width):
    face = font(family, size)
    while max(draw.textlength(line, font=face) for line in text.splitlines()) > max_width:
        size -= 2
        face = font(family, size)
    missing = bytes(face.getmask(chr(0x10ffff)))
    if any(bytes(face.getmask(char)) == missing for char in text if not char.isspace()):
        raise ValueError('Font thiếu ký tự: ' + repr(text))
    return face


def title_lines(draw, text, size, width):
    face = font('cambriab.ttf', size)
    if draw.textlength(text, font=face) <= 1.20 * width:
        return text
    words = text.split()
    if len(words) < 2:
        return text
    segments = [(' '.join(words[:i]), ' '.join(words[i:])) for i in range(1, len(words))]
    left, right = min(segments, key=lambda lines: max(draw.textlength(line, font=face) for line in lines))
    return left + '\n' + right


def ornament(draw, x, y, accent):
    draw.line((x-51, y, x-12, y), fill=accent, width=3)
    draw.line((x+12, y, x+51, y), fill=accent, width=3)
    draw.polygon(((x-7, y), (x, y-5), (x+7, y), (x, y+5)), fill=accent)


def set_logo(image, logo, center_x, top, max_width, max_height):
    brand = logo.copy()
    brand.thumbnail((max_width, max_height), Image.Resampling.LANCZOS)
    image.alpha_composite(brand, (round(center_x - brand.width / 2), round(top)))


def set_art(image, art, center_x, top, size):
    stamp = art.resize((size, size), Image.Resampling.LANCZOS)
    image.alpha_composite(stamp, (round(center_x - size/2), round(top)))


def label_group(row):
    slug = row['slug']
    if row['group'] == 'matcha' and 'matcha' not in slug:
        if 'socola' in slug:
            return 'SÔ CÔ LA'
        if 'cacao' in slug:
            return 'CACAO'
        if 'houjicha' in slug:
            return 'TRÀ RANG'
        if 'ngu-coc' in slug:
            return 'NGŨ CỐC'
        return 'BỘT RAU'
    return GROUP_LABELS[row['group']]


def wide_label(image, draw, row, logo, art, theme):
    h = image.height
    dark, accent, _, shade, _ = theme
    left, right = 76, 504
    center_y = .493 * h
    art_size = min(340, round(.785 * h))
    set_art(image, art, 681, center_y - art_size/2, art_size)
    set_logo(image, logo, 248, .088 * h, 344, round(.172 * h))
    category = label_group(row)
    draw.text((left, .323*h), category, font=fit(draw, category, 'segoeuib.ttf', min(38, round(.065*h)), 435),
              fill=accent, anchor='lm')
    size = min(88, round(.153*h))
    title = title_lines(draw, row['name'], size, right-left)
    title_font = fit(draw, title, 'cambriab.ttf', size, right-left)
    draw.multiline_text((left, .501*h), title, font=title_font, fill=dark, anchor='lm',
                        align='left', spacing=round(.008*h))
    draw.line((left, .688*h, right, .688*h), fill=accent, width=3)
    caption = package_caption(row)
    weight = row['variant']['weight']
    draw.text((left, .769*h), caption,
              font=fit(draw, caption, 'segoeuib.ttf', min(43, round(.075*h)), 278), fill=dark, anchor='lm')
    draw.text((right, .769*h), weight,
              font=fit(draw, weight, 'segoeuib.ttf', min(52, round(.089*h)), 139), fill=dark, anchor='rm')
    draw.line((left, .832*h, right, .832*h), fill=shade, width=2)
    draw.text((left, .895*h), TAGLINE,
              font=fit(draw, TAGLINE, 'cambriai.ttf', min(37, round(.066*h)), right-left), fill=accent, anchor='lm')


def tall_label(image, draw, row, logo, art, theme):
    h = image.height
    dark, accent, _, shade, _ = theme
    center = WIDTH // 2
    set_logo(image, logo, center, .069*h, 500, round(.150*h))
    draw.text((center, .224*h), TAGLINE,
              font=fit(draw, TAGLINE, 'cambriai.ttf', min(46, round(.054*h)), 750), fill=accent, anchor='mm')
    ornament(draw, center, round(.269*h), accent)
    category = label_group(row)
    draw.text((center, .325*h), category, font=fit(draw, category, 'segoeuib.ttf', min(49, round(.064*h)), 716),
              fill=accent, anchor='mm')
    size = min(118, round(.108*h))
    title = title_lines(draw, row['name'], size, 720)
    title_font = fit(draw, title, 'cambriab.ttf', size, 720)
    draw.multiline_text((center, .424*h), title, font=title_font, fill=dark, anchor='mm',
                        align='center', spacing=round(.005*h))
    art_size = min(530, round(.313*h))
    set_art(image, art, center, .520*h, art_size)
    draw.line((84, .855*h, 816, .855*h), fill=accent, width=3)
    y = .909*h
    caption = package_caption(row)
    weight = row['variant']['weight']
    draw.text((86, y), caption, font=fit(draw, caption, 'segoeuib.ttf', min(52, round(.066*h)), 492),
              fill=dark, anchor='lm')
    draw.line((612, .879*h, 612, .935*h), fill=shade, width=3)
    draw.text((814, y), weight, font=fit(draw, weight, 'segoeuib.ttf', min(64, round(.080*h)), 179),
              fill=dark, anchor='rm')


def render_label(row, logo, aspect):
    height = round(WIDTH / aspect)
    image = Image.new('RGBA', (WIDTH, height))
    draw = ImageDraw.Draw(image)
    theme = PALETTES[row['group']]
    _, accent, _, shade, _ = theme
    draw.rounded_rectangle((26, .036 * height, 874, .964 * height), radius=14, outline=accent, width=3)
    draw.rounded_rectangle((37, .056 * height, 863, .944 * height), radius=10, outline=shade, width=2)
    art = vignette(row['group'], row['slug'])
    layout = wide_label if aspect >= .93 else tall_label
    layout(image, draw, row, logo, art, theme)
    return image
