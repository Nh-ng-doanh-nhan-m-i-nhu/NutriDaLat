import argparse
import json
import math
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw, ImageFont

SIZE = 2000
CREAM = '#FAF5EA'
INK = '#203F32'
SOURCE_WIDTH = 960
FONT_DIR = Path('C:/Windows/Fonts')
METHOD = 'ImageGen blank template, NutriDaLat SVG rasterized unchanged, Pillow label and perspective composite'


def font(file, size):
    return ImageFont.truetype(str(FONT_DIR / file), size)


def center_text(draw, text, typeface, y, fill, line_gap=62):
    missing = bytes(typeface.getmask(chr(0x10ffff)))
    if any(bytes(typeface.getmask(c)) == missing for c in text if not c.isspace()):
        raise ValueError('Font fails Unicode glyph check: ' + repr(text))
    for index, line in enumerate(text.splitlines()):
        draw.text((450, y + index * line_gap), line, font=typeface, anchor='mm', fill=fill)


def label_image(group, variant, logo, aspect):
    height = round(900 / aspect)
    image = Image.new('RGBA', (900, height))
    draw = ImageDraw.Draw(image)
    logotype = logo.copy()
    logotype.thumbnail((510, round(.21 * height)), Image.Resampling.LANCZOS)
    image.alpha_composite(logotype, ((900 - logotype.width) // 2, round(.09 * height)))
    rule_y = round(.384 * height)
    draw.line((385, rule_y, 515, rule_y), fill=group['palette'], width=4)
    title = group.get('layoutTitle', group['label'])
    size = 73 if len(max(title.splitlines(), key=len)) <= 19 else 61
    title_size = min(size, round(.15 * height))
    center_text(draw, title, font('cambriab.ttf', title_size), round((.53 if '\n' in title else .58) * height), INK, round(.13 * height))
    center_text(draw, variant['weight'], font('segoeuib.ttf', min(64, round(.12 * height))), round(.795 * height), INK)
    if variant.get('note'):
        center_text(draw, variant['note'], font('segoeui.ttf', min(40, round(.08 * height))), round(.905 * height), '#47594c')
    return image


def project_label(label, quad):
    corners = [(0, 0), (label.width, 0), (label.width, label.height), (0, label.height)]
    rows = []
    values = []
    for (x, y), (u, v) in zip(quad, corners):
        rows += [[x, y, 1, 0, 0, 0, -u*x, -u*y], [0, 0, 0, x, y, 1, -v*x, -v*y]]
        values += [u, v]
    coeff = np.linalg.solve(np.array(rows, dtype=float), np.array(values, dtype=float))
    return label.transform((SIZE, SIZE), Image.Transform.PERSPECTIVE, coeff, Image.Resampling.BICUBIC)


def compose(source, spec, group, variant, logo):
    ratio = source.width / SOURCE_WIDTH
    left, right = (round(x * ratio) for x in spec['bounds'])
    panel = source.crop((left, 0, right, source.height))
    mask = panel.getchannel('A')
    if mask.getextrema() != (0, 255):
        raise ValueError('Blank template panel lacks a valid alpha silhouette')
    solid = mask.point(lambda a: 255 if a >= 110 else 0)
    box = solid.getbbox()
    alpha_box = mask.getbbox()
    if not box or not alpha_box:
        raise ValueError('Blank packaging panel is empty')
    panel = panel.crop(alpha_box)
    border_x = left + alpha_box[0]
    border_y = alpha_box[1]
    kw, kh = variant['shape']
    zoom = min(1480 / (box[2] - box[0]), 1530 / (box[3] - box[1]))
    sx, sy = zoom * kw, zoom * kh
    w, h = round(panel.width * sx), round(panel.height * sy)
    # Align the lower edge of the solid silhouette to a shared baseline.
    pos_x = round(SIZE / 2 - ((box[0]+box[2])/2 - alpha_box[0]) * sx)
    pos_y = round(1735 - (box[3] - alpha_box[1]) * sy)
    quad = [(pos_x + (x * ratio - border_x) * sx, pos_y + (y * ratio - border_y) * sy) for x, y in spec['quad']]
    cutout = Image.new('RGBA', (SIZE, SIZE))
    cutout.alpha_composite(panel.resize((w, h), Image.Resampling.LANCZOS), (pos_x, pos_y))
    width = (math.dist(quad[0], quad[1]) + math.dist(quad[2], quad[3])) / 2
    height = (math.dist(quad[0], quad[3]) + math.dist(quad[1], quad[2])) / 2
    cutout.alpha_composite(project_label(label_image(group, variant, logo, width / height), quad))
    opaque = Image.new('RGBA', (SIZE, SIZE), CREAM)
    opaque.alpha_composite(cutout)
    return opaque.convert('RGB'), cutout


def write_once(file, image, **options):
    if file.exists():
        return
    file.parent.mkdir(parents=True, exist_ok=True)
    file_tmp = file.with_suffix(file.suffix + '.tmp')
    image.save(file_tmp, **options)
    file_tmp.replace(file)


def webp(file, image):
    if file.exists():
        return
    for quality in (82, 78, 72, 65):
        file.parent.mkdir(parents=True, exist_ok=True)
        tmp = file.with_suffix('.webp.tmp')
        image.save(tmp, format='WEBP', quality=quality, method=5)
        if tmp.stat().st_size <= 250_000 or quality == 65:
            tmp.replace(file)
            break


def scale(image, length):
    image = image.copy()
    image.thumbnail((length, length), Image.Resampling.LANCZOS)
    return image


def inspect(file, size, alpha):
    with Image.open(file) as image:
        image.load()
        assert max(image.size) == size, file
        if alpha:
            assert image.mode == 'RGBA' and image.getchannel('A').getextrema() == (0,255), file
        else:
            assert image.mode == 'RGB', file
            corner = image.getpixel((0,0))
            assert max(abs(x-y) for x,y in zip(corner,(250,245,234))) < 6, file
    return {'file': str(file), 'longEdgePx': size, 'alpha': alpha, 'bytes': file.stat().st_size}


def run(group_key, cfg, review, public, masters, draft):
    group = cfg[group_key]
    source = Image.open(review / 'nguon' / group['source']).convert('RGBA')
    logo = Image.open(review / 'logo-nutridalat.png').convert('RGBA')
    sheet = Image.new('RGB', (1100, 815), CREAM)
    db = ImageDraw.Draw(sheet)
    db.text((25, 25), group['label'], font=font('cambriab.ttf', 32), fill=INK)
    db.text((25, 68), 'NutriDaLat  •  Ảnh minh họa AI cho đồ án', font=font('segoeui.ttf', 18), fill=INK)
    records = []
    for v, variant in enumerate(group['variants']):
        for i, spec in enumerate(group['templates']):
            opaque, cutout = compose(source, spec, group, variant, logo)
            k = spec['kind']
            name = f"{group['slug']}--{variant['key']}--{i+1:02}-{k}-v2"
            rel = Path(group['group']) / group['slug'] / variant['key']
            parent = public / rel
            if not draft:
                master = masters / rel / (name+'.png')
                main = parent / (name+'.webp')
                thumbnail = parent / 'thumbnails' / (name+'.webp')
                write_once(master, opaque, format='PNG')
                webp(main, scale(opaque,1600))
                webp(thumbnail, scale(opaque,600))
                checks = [inspect(main,1600,False),inspect(thumbnail,600,False)]
                cut = None
                if k == 'hero':
                    cut = parent / 'cutouts' / (name+'.webp')
                    cut_master = masters / rel / 'cutouts' / (name+'.png')
                    write_once(cut_master, cutout, format='PNG')
                    webp(cut, scale(cutout,1600))
                    checks.append(inspect(cut,1600,True))
                records.append({
                    'slug':group['slug'], 'name':group['label'], 'brand':'NutriDaLat',
                    'group':group['group'], 'variant':{'slug':variant['key'],'sku':variant['sku'],
                        'packType':variant['format'],'weight':variant['weight'],'note':variant.get('note')},
                    'type':k,'hero':k=='hero','file':'/products/'+main.relative_to(public).as_posix(),
                    'thumbnail':'/products/'+thumbnail.relative_to(public).as_posix(),
                    'cutout':'/products/'+cut.relative_to(public).as_posix() if cut else None,
                    'dataStatus':'existing','status':'pilot','generationMethod':METHOD,'fileChecks':checks
                })
            x, y = 25 + i * 355, 108 + v * 346
            sheet.paste(scale(opaque, 310), (x, y))
            db.text((x+155,y+314), f"{variant['weight']}  /  {['Chính diện','Góc nghiêng','Cùng nguyên liệu'][i]}",
               font=font('segoeui.ttf', 18), fill=INK, anchor='mt')
    prefix = 'draft-' if draft else 'pilot-'
    sheet.save(review / 'review' / (prefix+group['group']+'.jpg'), quality=91)
    if not draft:
        (review / 'review' / (group_key+'.json')).write_text(json.dumps(records,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    print(group_key, 'template source', source.size, 'variants', len(group['variants']), 'verified ' + str(len(records)) if not draft else 'draft')


if __name__ == '__main__':
    cli = argparse.ArgumentParser()
    cli.add_argument('group')
    cli.add_argument('--review', required=True, type=Path)
    cli.add_argument('--public', required=True, type=Path)
    cli.add_argument('--masters', required=True, type=Path)
    cli.add_argument('--draft', action='store_true')
    args = cli.parse_args()
    config = json.loads((args.review/'pilot-recipe.json').read_text(encoding='utf-8-sig'))
    run(args.group, config, args.review, args.public, args.masters, args.draft)
