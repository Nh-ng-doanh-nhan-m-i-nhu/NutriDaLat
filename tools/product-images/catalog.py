import argparse
import csv
import hashlib
import json
import math
import re
from collections import Counter, defaultdict
from concurrent.futures import ThreadPoolExecutor
from functools import lru_cache
from pathlib import Path

from PIL import Image, ImageDraw
from compose import center_text, font, inspect, project_label, scale, write_once

SIZE = 2000
CREAM = '#FAF5EA'
INK = '#203F32'
ACCENTS = ('#203F32', '#55715C', '#92502E', '#BA7A48', '#55715C')
GROUPS = ('tra-da-lat', 'ca-phe-cau-dat', 'matcha', 'trai-cay-say-mut', 'hat')
VIEWS = ('hero', 'angle', 'detail')
FILES_PER_VARIANT = 7
METHOD = 'ImageGen retail template, resized by net weight, original NutriDaLat SVG, projection, label close-up'


def weight_grams(value):
    number, unit = value.split()
    return int(number) * (1000 if unit.lower() == 'kg' else 1)


def template_for(row):
    spec = row['variant']['labelSpec'].casefold()
    grams = weight_grams(row['variant']['weight'])
    if spec.startswith('hộp nhựa'):
        return 'tub'
    if 'thiếc' in spec:
        return 'tin'
    if spec.startswith('hộp gỗ'):
        return 'wood'
    if 'thủy tinh' in spec:
        return 'glass'
    if 'pet' in spec:
        return 'petmetal' if 'nắp nhôm' in spec else 'pet'
    if spec.startswith('thanh'):
        return 'bar'
    if spec.startswith('hộp 2 thanh'):
        return 'barbox'
    if spec.startswith('hộp'):
        return 'narrow' if grams <= 140 else 'carton'
    if 'van' in spec:
        return 'coffeebig' if grams >= 450 else 'coffeesmall'
    if 'bạc' in spec or 'nhôm' in spec:
        return 'foil'
    if 'kraft' in spec or 'zip mộc' in spec:
        return 'kraft'
    if spec.startswith(('gói', 'túi')):
        return 'zip'
    raise ValueError(f'No package template for {row["slug"]} · {spec}')


def variant_note(row):
    spec = row['variant']['labelSpec']
    if row['group'] == 'ca-phe-cau-dat':
        if re.search(r'\b(?:bột|xay sẵn)\b', spec, re.I) or (row['variant']['sku'] or '').endswith('250B'):
            return 'Bột'
        if re.search(r'\bhạt\b', spec, re.I) or (row['variant']['sku'] or '').endswith('250H'):
            return 'Hạt'
    quantity = re.search(r'(\d+)\s+(túi|gói|phin|thanh)\s*[×x]\s*\d+\s*g', spec, re.I)
    return ' '.join(quantity.groups()) if quantity else None


@lru_cache(maxsize=12)
def source_image(path):
    return Image.open(path).convert('RGBA')


def prep_view(source, spec, reference_width):
    ratio = source.width / reference_width
    left, top, right, bottom = (round(x * ratio) for x in spec['bounds'])
    panel = source.crop((left, top, right, bottom))
    mask = panel.getchannel('A').point(lambda a: 255 if a >= 253 else 0 if a <= 2 else a)
    if mask.getextrema() != (0, 255):
        raise ValueError('View lacks a valid alpha cutout')
    solid = mask.point(lambda a: 255 if a >= 110 else 0).getbbox()
    extent = mask.getbbox()
    panel.putalpha(mask)
    points = [(x*ratio-left-extent[0],y*ratio-top-extent[1]) for x,y in spec['quad']]
    for x,y in spec['quad']:
        if mask.getpixel((round(x*ratio-left),round(y*ratio-top))) < 160:
            raise ValueError(f'Label outside the template face: {x}, {y}')
    return panel.crop(extent), (solid[0]-extent[0], solid[1]-extent[1], solid[2]-extent[0], solid[3]-extent[1]), points


def text_lines(name, aspect):
    if aspect > .95 or len(name) < 15:
        return name
    words = name.split()
    if len(words) < 3:
        return name
    split = min(range(1,len(words)), key=lambda point:
                abs(len(' '.join(words[:point])) - len(' '.join(words[point:]))))
    return ' '.join(words[:split]) + '\n' + ' '.join(words[split:])


def make_label(row, logo, aspect):
    height = round(900 / aspect)
    image = Image.new('RGBA', (900, height))
    draw = ImageDraw.Draw(image)
    logo = logo.copy()
    logo.thumbnail((608, round(.216 * height)), Image.Resampling.LANCZOS)
    image.alpha_composite(logo, ((900-logo.width)//2, round(.079*height)))
    accent = ACCENTS[hashlib.sha256(row['slug'].encode()).digest()[0] % len(ACCENTS)]
    line_y = round(.37*height)
    draw.line((388,line_y,512,line_y), fill=accent, width=5)
    title = text_lines(row['name'],aspect)
    size = min(113, round(.183*height))
    while max(draw.textlength(line,font=font('cambriab.ttf',size)) for line in title.splitlines()) > 785:
        size -= 3
    center_text(draw,title,font('cambriab.ttf',size),round((.515 if '\n' in title else .56)*height),
                INK,round(.145*height))
    center_text(draw,row['variant']['weight'],font('segoeuib.ttf',min(85,round(.145*height))),round(.782*height),INK)
    note=variant_note(row)
    if note:
        center_text(draw,note,font('segoeui.ttf',min(51,round(.085*height))),round(.905*height),'#47594C')
    return image


def make_product(view, row, logo, factor, label_renderer=make_label):
    panel, box, quad = view
    zoom = factor * min(1540/(box[2]-box[0]), 1500/(box[3]-box[1]))
    x0 = round(SIZE/2-(box[0]+box[2])/2*zoom)
    y0 = round(1735-box[3]*zoom)
    cut = Image.new('RGBA',(SIZE,SIZE))
    cut.alpha_composite(panel.resize((round(panel.width*zoom),round(panel.height*zoom)),Image.Resampling.LANCZOS),(x0,y0))
    quad = [(x*zoom+x0,y*zoom+y0) for x,y in quad]
    w = (math.dist(quad[0],quad[1])+math.dist(quad[2],quad[3]))/2
    h = (math.dist(quad[0],quad[3])+math.dist(quad[1],quad[2]))/2
    label=project_label(label_renderer(row, logo, w/h),quad)
    assert label.getbbox() and label.getchannel('A').getextrema()[1] >= 100
    cut.alpha_composite(label)
    opaque=Image.new('RGBA',(SIZE,SIZE),CREAM)
    opaque.alpha_composite(cut)
    return opaque.convert('RGB'),cut,quad


def close_up(image, quad):
    xs,ys=zip(*quad)
    size=min(SIZE,max(620,round(max(max(xs)-min(xs),max(ys)-min(ys))*1.28)))
    x=max(0,min(SIZE-size,round((max(xs)+min(xs)-size)/2)))
    y=max(0,min(SIZE-size,round((max(ys)+min(ys)-size)/2)))
    return image.crop((x,y,x+size,y+size)).resize((SIZE,SIZE),Image.Resampling.LANCZOS)


def write_webp(path, image):
    if path.exists():
        return
    path.parent.mkdir(parents=True,exist_ok=True)
    temp=path.with_suffix('.webp.tmp')
    for q in (82, 78, 73, 67):
        image.save(temp,format='WEBP',quality=q,method=2)
        if temp.stat().st_size <= 250_000:
            temp.replace(path)
            return
    raise ValueError(f'WebP remains above 250 KB: {path}')


def audit(path, size, alpha, detail=False):
    if detail:
        with Image.open(path) as im:
            im.load()
            assert im.mode=='RGB' and im.format=='WEBP' and im.size==(size,size),path
    else:
        inspect(path,size,alpha)
    assert path.stat().st_size<=250_000,path
    return {'bytes':path.stat().st_size,'sha256':hashlib.sha256(path.read_bytes()).hexdigest()}


def expected_files(row):
    main=row['plannedFile']
    base,filename=main.rsplit('/',1)
    return {'webp':main,'thumbnail':f'{base}/thumbnails/{filename}',
            'cutout':f'{base}/cutouts/{filename}' if row['type']=='hero' else None}


def output_for(row, public):
    return {k:public/url.removeprefix('/products/') for k,url in expected_files(row).items() if url}


def export_variant(rows, templates, sources, masters, public, logo, max_weights):
    row=rows[0]
    key=template_for(row)
    recipe=templates[key]
    wt=weight_grams(row['variant']['weight'])
    factor=max(.70,(wt/max_weights[row['slug']])**.28)
    main_dir=masters/row['group']/row['slug']/row['variant']['slug']
    outputs={item['type']:output_for(item,public) for item in rows}
    masters_ready=all((main_dir/(view+'.png')).exists() for view in VIEWS) and (main_dir/'hero-alpha.png').exists()
    if not masters_ready or not all(f.is_file() for paths in outputs.values() for f in paths.values()):
        source=source_image(sources/recipe['source'])
        hero,cut,quad=make_product(prep_view(source,recipe['views'][0],recipe['width']),row,logo,factor)
        angle,_,_=make_product(prep_view(source,recipe['views'][1],recipe['width']),row,logo,factor)
        images={'hero':hero,'angle':angle,'detail':close_up(hero,quad)}
        for view,image in images.items():
            write_once(main_dir/(view+'.png'),image,format='PNG',compress_level=3)
            write_webp(outputs[view]['webp'],scale(image,1600))
            write_webp(outputs[view]['thumbnail'],scale(image,600))
        write_once(main_dir/'hero-alpha.png',cut,format='PNG',compress_level=3)
        write_webp(outputs['hero']['cutout'],scale(cut,1600))

    for item in rows:
        paths=outputs[item['type']]
        item['files']=expected_files(item)
        item['proof']={
            role:audit(path,600 if role=='thumbnail' else 1600,role=='cutout',item['type']=='detail')
            for role,path in paths.items()}
        item.update({'status':'generated','generationMethod':METHOD,'template':key})


def contact_sheet(group, rows, public, review):
    variants=defaultdict(list)
    for row in rows:
        variants[(row['slug'],row['variant']['slug'])].append(row)
    columns=3
    width=1540
    cell=506
    row_h=205
    height=90+math.ceil(len(variants)/columns)*row_h
    sheet=Image.new('RGB',(width,height),CREAM)
    draw=ImageDraw.Draw(sheet)
    draw.text((22,16),f'NutriDaLat  /  {group}',font=font('cambriab.ttf',37),fill=INK)
    draw.text((22,60),'Ảnh minh họa AI cho đồ án  •  Chính diện / Góc nghiêng / Chi tiết',font=font('segoeui.ttf',19),fill=INK)
    for i, group_rows in enumerate(variants.values()):
        x,y=12+(i%columns)*cell,86+(i//columns)*row_h
        row=group_rows[0]
        draw.text((x+8,y+1),row['name']+'  ·  '+row['variant']['weight'],font=font('segoeuib.ttf',20),fill=INK)
        ordered=sorted(group_rows,key=lambda a:VIEWS.index(a['type']))
        for index,item in enumerate(ordered):
            path=public/item['files']['thumbnail'].removeprefix('/products/')
            with Image.open(path) as image:
                sheet.paste(scale(image,159),(x+index*164,y+32))
    sheet.save(review/f'catalog-{group}.jpg',quality=88)


def write_manifest(target, doc, rows):
    statuses=Counter(row['status'] for row in rows)
    all_files=[file for row in rows for file in row['files'].values() if file]
    assert len(set(all_files))==len(all_files)
    file_sizes=[x['bytes'] for row in rows for x in row.get('proof',{}).values()]
    counts={'products':len({r['slug'] for r in rows}),
            'variants':len({(r['slug'],r['variant']['slug']) for r in rows}),
            'approvedViews':statuses['approved'],'generatedViews':statuses['generated'],
            'pendingViews':statuses['pending'],'optimizedFiles':len(all_files),
            'webpTotalBytes':sum(file_sizes),'largestFileBytes':max(file_sizes)}
    views_per_variant = defaultdict(set)
    for row in rows:
        views_per_variant[row['slug'], row['variant']['slug']].add(row['type'])
    assert len(rows) == len(views_per_variant) * len(VIEWS)
    assert all(views == set(VIEWS) for views in views_per_variant.values())
    doc['counts']=counts
    doc['images']=rows
    manifest_file=target/'manifest.json'
    tmp=manifest_file.with_suffix('.json.tmp')
    tmp.write_text(json.dumps(doc,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    tmp.replace(manifest_file)
    with (target/'manifest.csv').open('w',encoding='utf-8-sig',newline='') as f:
        writer=csv.writer(f)
        writer.writerow(['brand','product_name','source_name','product_group','product_slug','product_id_local','product_status','variant','variant_sku','pack_type','weight','label_spec','variant_status','image_type','file','thumbnail','cutout','planned_file','status','generation_method','template'])
        for row in rows:
            v=row['variant']
            files=row['files']
            writer.writerow([row['brand'],row['name'],row['dataName'],row['group'],row['slug'],row['productIdLocal'],row['dataStatus'],v['slug'],v['sku'],v['packType'],v['weight'],v['labelSpec'],v['variantStatus'],row['type'],files['webp'],files['thumbnail'],files['cutout'],row['plannedFile'],row['status'],row['generationMethod'],row.get('template')])
    print(json.dumps(counts),flush=True)


def run(group, public, assets):
    manifest=public/'manifest.json'
    doc=json.loads(manifest.read_text(encoding='utf-8'))
    templates=json.loads((assets/'catalog-templates.json').read_text(encoding='utf-8-sig'))
    sources,masters,review=(assets/p for p in ('nguon','masters','review'))
    review.mkdir(parents=True,exist_ok=True)
    logo=source_image(assets/'logo-nutridalat.png')
    rows=doc['images']
    max_weights=defaultdict(int)
    variants=defaultdict(list)
    for row in rows:
        if row['status']=='pilot':
            row['status']='approved'
        if row['group']!=group:
            continue
        assert row['brand']=='NutriDaLat' and not re.search(r'da.?lat.?farm',row['dataName'],re.I)
        max_weights[row['slug']]=max(max_weights[row['slug']],weight_grams(row['variant']['weight']))
        if row['status']!='approved':
            variants[(row['slug'],row['variant']['slug'])].append(row)
    packs=list(variants.values())
    needed={template_for(x[0]) for x in packs}
    assert needed.issubset(templates),needed-templates.keys()
    for key in needed:
        recipe=templates[key]
        source=source_image(sources/recipe['source'])
        for spec in recipe['views']:
            try:
                prep_view(source,spec,recipe['width'])
            except ValueError as err:
                raise ValueError(f'{key}: {err}') from err
    for start in range(0,len(packs),3):
        batch=packs[start:start+3]
        assert sum(len(x) for x in batch)<=10
        with ThreadPoolExecutor(max_workers=3) as pool:
            list(pool.map(lambda p:export_variant(p,templates,sources,masters,public,logo,max_weights),batch))
        print(group,'batch',start//3+1,'views',sum(len(x) for x in batch),flush=True)

    completed=[r for r in rows if r['group']==group]
    assert all(r['status'] in ('approved','generated') for r in completed)
    contact_sheet(group,completed,public,review)
    sizes=[x['bytes'] for row in completed for x in row['proof'].values()]
    output={'group':group,'products':len({r['slug'] for r in completed}),
            'variants':len({(r['slug'],r['variant']['slug']) for r in completed}),
            'views':len(completed),'files':len(sizes),'bytes':sum(sizes),'maxBytes':max(sizes),
            'templates':sorted(needed)}
    (review/f'catalog-{group}.json').write_text(json.dumps(output,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    write_manifest(public,doc,rows)


if __name__=='__main__':
    cli=argparse.ArgumentParser()
    cli.add_argument('group',choices=GROUPS)
    cli.add_argument('--public',type=Path,default=Path('frontend/public/products'))
    cli.add_argument('--assets',type=Path,required=True)
    args=cli.parse_args()
    run(args.group,args.public,args.assets)
