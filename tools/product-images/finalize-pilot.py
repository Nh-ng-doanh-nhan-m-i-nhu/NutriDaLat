import argparse
import csv
import hashlib
import json
import re
import unicodedata
from pathlib import Path

from PIL import Image

KINDS = ('hero','angle','detail')
KEYS = ('tea','coffee','matcha','fruit','nuts')
DISCLAIMER = 'Ảnh minh họa AI cho đồ án, với sản phẩm và bao bì hư cấu. Hình ảnh không xác nhận nguồn gốc, cơ sở sản xuất hay chứng nhận.'


def make_slug(value):
    ascii_text = unicodedata.normalize('NFKD', value.lower().replace('đ','d')).encode('ascii','ignore').decode()
    return re.sub(r'[^a-z0-9]+','-',ascii_text).strip('-')


def group_assets(review):
    assets = {}
    for group in KEYS:
        rows = json.loads((review / 'review' / f'{group}.json').read_text(encoding='utf-8'))
        assert len(rows) == 6, group
        for row in rows:
            key = (row['slug'],row['variant']['sku'],row['type'])
            assert key not in assets, key
            assets[key] = row
    return assets


def merge_record(p, kind, index, row):
    group = p['thu_muc_anh']
    slug = p['product_slug']
    sku = p['sku'] or None
    key = make_slug(sku or p['quy_cach_nhan'])
    fmt = row['variant']['packType'] if row else None
    weight = row['variant']['weight'] if row else None
    if not row:
        # Keep the full seed/proposed spec available for review. No separate weights are inferred from a count.
        weight_found = re.search(r'\((\d+\s*(?:kg|g))\)', p['quy_cach_nhan'], flags=re.I)
        if not weight_found and not re.search(r'[x×]\s*\d+\s*(?:kg|g)', p['quy_cach_nhan'], flags=re.I):
            weight_found = re.search(r'(\d+\s*(?:kg|g))\b', p['quy_cach_nhan'], flags=re.I)
        weight = re.sub(r'(?<=\d)(?=[kg])', ' ', weight_found.group(1)) if weight_found else None
        if weight is None:
            parts = re.search(r'(\d+)\s+(?:túi|gói|phin|thanh|khay)\s*[x×]\s*(\d+)\s*(g|kg)\b', p['quy_cach_nhan'], flags=re.I)
            if parts:
                weight = f'{int(parts[1]) * int(parts[2])} {parts[3]}'
        assert weight, p['quy_cach_nhan']
        fmt = p['quy_cach_nhan'].split(' ')[0]
    variant = {
        'slug':row['variant']['slug'] if row else key,'sku':sku,'packType':fmt,'weight':weight,
        'labelSpec':p['quy_cach_nhan'],'dataSpec':p['quy_cach_seed'] or None,
        'variantIdLocal':int(p['variant_id_local']) if p['variant_id_local'] else None,
        'variantStatus':p['variant_status']
    }
    if row:
        files = {'webp': row['file'], 'thumbnail': row['thumbnail'], 'cutout': row['cutout']}
        method = row['generationMethod']
    else:
        files = {'webp': None,'thumbnail': None,'cutout': None}
        method = 'Dự kiến dùng một mẫu bao bì trống sinh bằng ImageGen, ghép SVG gốc và nhãn qua script.'
    folder = f"/products/{group}/{slug}/{variant['slug']}"
    planned = f"{folder}/{slug}--{variant['slug']}--{index:02}-{kind}.webp"
    return {
        'brand':'NutriDaLat', 'name':p['label_name'],'dataName':p['product_name'],'slug':slug,'group':group,
        'dataGroup':p['nhom_repo'],'productIdLocal':int(p['product_id_local']) if p['product_id_local'] else None,
        'dataStatus':p['product_status'],'variant':variant,'type':kind,'files':files,
        'plannedFile': None if row else planned, 'status':'pilot' if row else 'pending',
        'generationMethod':method
    }


def check_public(public, assets):
    seen = set()
    sizes = []
    for row in assets:
        for role, url in row['files'].items():
            if not url:
                continue
            assert url.startswith('/products/'), url
            part = url.removeprefix('/products/')
            f = public.joinpath(part)
            assert part not in seen and f.is_file(), f
            seen.add(part)
            data = f.read_bytes()
            assert len(data) <= 250_000, f
            sizes.append(len(data))
            with Image.open(f) as img:
                img.load()
                assert img.format == 'WEBP' and img.size == ((600,600) if role == 'thumbnail' else (1600,1600)), f
                if role == 'cutout':
                    assert img.mode == 'RGBA' and img.getchannel('A').getextrema() == (0,255), f
                else:
                    v = img.convert('RGB').getpixel((0,0))
                    assert max(abs(a-b) for a,b in zip(v,(250,245,234))) < 6, f
            row.setdefault('proof',{})[role] = {'bytes':len(data),'sha256':hashlib.sha256(data).hexdigest()}
    assert len(seen) == 70, len(seen)
    if any(part.endswith('-v3.webp') for part in seen):
        expected = {f.relative_to(public).as_posix() for f in public.rglob('*-v3.webp')}
    else:
        expected = {f.relative_to(public).as_posix() for f in public.rglob('*.webp')}
    assert seen == expected
    return {'optimizedFiles':len(seen),'webpTotalBytes':sum(sizes),'largestFileBytes':max(sizes)}


def build(plan, review, public):
    generated = group_assets(review)
    with plan.open(encoding='utf-8-sig',newline='') as f:
        rows = list(csv.DictReader(f))
    assert len(rows) == 128 and len({r['product_slug'] for r in rows}) == 63
    manifest = []
    for p in rows:
        for index, kind in enumerate(KINDS,1):
            row=generated.pop((p['product_slug'], p['sku'] or None, kind),None)
            if row:
                assert p['pilot']=='yes' and row['name']==p['label_name'], p
                assert re.sub(r'\s','',row['variant']['weight']) in re.sub(r'\s','',p['quy_cach_nhan']), p
            assert p['brand']=='NutriDaLat' and not re.search(r'da.?lat.?farm', p['product_name'], re.I), p
            manifest.append(merge_record(p,kind,index,row))
    assert not generated, generated
    pilot = [x for x in manifest if x['status']=='pilot']
    assert len(pilot)==30 and len(manifest)==384
    info=check_public(public,pilot)
    counts={'products':63,'variants':128,'pilotViews':len(pilot),'pendingViews':len(manifest)-len(pilot),**info}
    (public/'manifest.json').write_text(json.dumps({'version':1,'pilotRevision':3,'disclaimer':DISCLAIMER,'counts':counts,'images':manifest},ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    with (public/'manifest.csv').open('w',encoding='utf-8-sig',newline='') as f:
        writer=csv.writer(f)
        writer.writerow(['brand','product_name','source_name','product_group','product_slug','product_id_local','product_status','variant','variant_sku','pack_type','weight','label_spec','variant_status','image_type','file','thumbnail','cutout','planned_file','status','generation_method'])
        for x in manifest:
            v=x['variant']
            writer.writerow([x['brand'],x['name'],x['dataName'],x['group'],x['slug'],x['productIdLocal'],x['dataStatus'],v['slug'],v['sku'],v['packType'],v['weight'],v['labelSpec'],v['variantStatus'],x['type'],x['files']['webp'],x['files']['thumbnail'],x['files']['cutout'],x['plannedFile'],x['status'],x['generationMethod']])
    (review/'review'/'file-checks.json').write_text(json.dumps(counts,indent=2)+'\n',encoding='utf-8')
    print(json.dumps(counts))


if __name__ == '__main__':
    parser=argparse.ArgumentParser()
    parser.add_argument('--plan', type=Path, required=True)
    parser.add_argument('--review', type=Path, required=True)
    parser.add_argument('--public', type=Path, required=True)
    args=parser.parse_args()
    build(args.plan,args.review,args.public)
