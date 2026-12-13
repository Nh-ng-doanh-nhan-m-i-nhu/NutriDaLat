import argparse
import json
import math
from pathlib import Path

from compose import center_text, font, inspect, project_label, scale, webp, write_once
from PIL import Image, ImageDraw, ImageFont

SIZE = 2000
CREAM = '#FAF5EA'
INK = '#203F32'
SOURCE_WIDTH = 960
METHOD = 'ImageGen two-size retail-pack template, original NutriDaLat SVG, perspective label overlay'


def label_image(group, variant, logo, aspect):
    height = round(900 / aspect)
    image = Image.new('RGBA', (900, height))
    draw = ImageDraw.Draw(image)
    logotype = logo.copy()
    logotype.thumbnail((600, round(.21 * height)), Image.Resampling.LANCZOS)
    image.alpha_composite(logotype, ((900 - logotype.width) // 2, round(.09 * height)))
    rule_y = round(.384 * height)
    draw.line((385, rule_y, 515, rule_y), fill=group['palette'], width=4)
    title = group.get('layoutTitle', group['label'])
    title = 'Trà atisô\ntúi lọc' if aspect < .85 and title == 'Trà atisô túi lọc' else title
    size = 108
    while max(draw.textlength(line, font=font('cambriab.ttf', size)) for line in title.splitlines()) > 790:
        size -= 3
    title_size = min(size, round(.15 * height))
    center_text(draw, title, font('cambriab.ttf', title_size), round((.53 if '\n' in title else .58) * height), INK, round(.13 * height))
    center_text(draw, variant['weight'], font('segoeuib.ttf', min(82, round(.135 * height))), round(.795 * height), INK)
    if variant.get('note'):
        center_text(draw, variant['note'], font('segoeui.ttf', min(51, round(.085 * height))), round(.905 * height), '#47594c')
    return image


def compose(source, spec, group, variant, logo, zoom, label_renderer=None):
    ratio = source.width / SOURCE_WIDTH
    left, top, right, bottom = (round(x * ratio) for x in spec['bounds'])
    panel = source.crop((left, top, right, bottom))
    mask = panel.getchannel('A').point(lambda a: 255 if a >= 253 else 0 if a <= 2 else a)
    panel.putalpha(mask)
    if mask.getextrema() != (0, 255):
        raise ValueError('Blank template panel lacks a valid alpha silhouette')
    solid = mask.point(lambda a: 255 if a >= 110 else 0)
    box = solid.getbbox()
    alpha_box = mask.getbbox()
    if not box or not alpha_box:
        raise ValueError('Blank packaging panel is empty')
    panel = panel.crop(alpha_box)
    border_x = left + alpha_box[0]
    border_y = top + alpha_box[1]
    sx = sy = zoom
    w, h = round(panel.width * sx), round(panel.height * sy)
    # Align the lower edge of the solid silhouette to a shared baseline.
    pos_x = round(SIZE / 2 - ((box[0]+box[2])/2 - alpha_box[0]) * sx)
    pos_y = round(1735 - (box[3] - alpha_box[1]) * sy)
    quad = [(pos_x + (x * ratio - border_x) * sx, pos_y + (y * ratio - border_y) * sy) for x, y in spec['quad']]
    cutout = Image.new('RGBA', (SIZE, SIZE))
    cutout.alpha_composite(panel.resize((w, h), Image.Resampling.LANCZOS), (pos_x, pos_y))
    width = (math.dist(quad[0], quad[1]) + math.dist(quad[2], quad[3])) / 2
    height = (math.dist(quad[0], quad[3]) + math.dist(quad[1], quad[2])) / 2
    label = label_renderer(width / height) if label_renderer else label_image(group, variant, logo, width / height)
    cutout.alpha_composite(project_label(label, quad))
    opaque = Image.new('RGBA', (SIZE, SIZE), CREAM)
    opaque.alpha_composite(cutout)
    return opaque.convert('RGB'), cutout


def run(group_key, cfg, review, public, masters, draft):
    group = cfg[group_key]
    source = Image.open(review / 'nguon' / group['source']).convert('RGBA')
    logo = Image.open(review / 'logo-nutridalat.png').convert('RGBA')
    sheet = Image.new('RGB', (1100, 815), CREAM)
    db = ImageDraw.Draw(sheet)
    db.text((25, 25), group['label'], font=font('cambriab.ttf', 32), fill=INK)
    db.text((25, 68), 'NutriDaLat  •  Ảnh minh họa AI cho đồ án', font=font('segoeui.ttf', 18), fill=INK)
    records = []
    ratio = source.width / SOURCE_WIDTH
    panels = [source.crop(tuple(round(x * ratio) for x in spec['bounds'])).getchannel('A')
              for row in group['templates'] for spec in row]
    boxes = [panel.point(lambda a: 255 if a >= 110 else 0).getbbox() for panel in panels]
    if any(box is None for box in boxes):
        raise ValueError('Empty packaging cell')
    zoom = min(1610 / max(x2-x1 for x1,y1,x2,y2 in boxes),
               1500 / max(y2-y1 for x1,y1,x2,y2 in boxes))
    for v, variant in enumerate(group['variants']):
        for i, spec in enumerate(group['templates'][v]):
            opaque, cutout = compose(source, spec, group, variant, logo, zoom)
            k = spec['kind']
            name = f"{group['slug']}--{variant['key']}--{i+1:02}-{k}-v3"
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
            db.text((x+155,y+314), f"{variant['weight']}  /  {['Chính diện','Góc nghiêng','Ảnh chi tiết'][i]}",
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
