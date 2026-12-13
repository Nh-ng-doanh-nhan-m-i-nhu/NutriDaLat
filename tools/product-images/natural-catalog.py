import argparse
import hashlib
import importlib.util
import json
import math
from collections import defaultdict
from concurrent.futures import ThreadPoolExecutor
from functools import lru_cache
from pathlib import Path, PurePosixPath
from shutil import copyfile

from PIL import Image, ImageDraw, ImageFilter, ImageOps

from catalog import (
    GROUPS, VIEWS, contact_sheet, make_label, make_product, prep_view, source_image, template_for,
    weight_grams, write_manifest,
)
from compose import project_label, scale, write_once
from retail_label import REVISION as LABEL_REVISION, render_label

SIZE = 2000
METHOD = 'ImageGen daylight surface and retail pack sources, NutriDaLat SVG and two-view photo compositing'
PHOTO_TEMPLATES = {
    'mut-dau-tay-da-lat-nguyen-mieng': 'strawberryJam',
    'mut-dau-tam-nguyen-trai': 'mulberryJam',
    'hat-dieu-rang-muoi-vo-lua': 'cashew',
    'hat-hanh-nhan-nguyen-vi-rang-moc': 'almond',
    'hon-hop-6-loai-hat-dinh-duong': 'mixedNuts',
}
FRUIT_PET = 'dau-tay-say-gion-thang-hoa'


def pilot_module():
    location = Path(__file__).with_name('compose-v3.py')
    spec = importlib.util.spec_from_file_location('pilot_v3', location)
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


@lru_cache(maxsize=8)
def backdrop(w, index):
    source = source_image(w/'stage.png')
    mid_x,mid_y=source.width//2,source.height//2
    left,top=(index%2)*mid_x,(index//2)*mid_y
    return source.crop((left+3,top+3,left+mid_x-3,top+mid_y-3)).convert('RGB')


def natural_shot(pack, quad, w, index, shift=0):
    source=backdrop(w,index)
    # A small lateral crop changes framing without moving the package relative to its shadow.
    padding=12+abs(shift)//14
    region=source.crop((padding+shift//12,8,source.width-padding+shift//12,source.height-8))
    background=ImageOps.fit(region,(SIZE,SIZE),Image.Resampling.LANCZOS).convert('RGBA')
    alpha=pack.getchannel('A')
    solid=alpha.point(lambda a:255 if a>=120 else 0).getbbox()
    left,top,right,bottom=solid
    extent=alpha.getbbox()
    raw=pack.crop(extent)
    width,height=right-left,bottom-top
    zoom=min(1.02,1545/max(width,height))
    loaded=raw.resize((round(raw.width*zoom),round(raw.height*zoom)),Image.Resampling.LANCZOS)
    body_mid=(left+right)/2-extent[0]
    x=round(1010+shift-body_mid*zoom)
    y=round(1712-(bottom-extent[1])*zoom)
    rendered_width=width*zoom
    contact=Image.new('RGBA',(SIZE,SIZE))
    c=ImageDraw.Draw(contact)
    cx=1010+shift
    c.ellipse((cx-rendered_width*.48,1685,cx+rendered_width*.68,1742),fill=(58,41,26,87))
    background.alpha_composite(contact.filter(ImageFilter.GaussianBlur(20)))
    ambient=Image.new('RGBA',(SIZE,SIZE))
    a=ImageDraw.Draw(ambient)
    a.ellipse((cx-rendered_width*.34,1640,cx+rendered_width*.82,1763),fill=(72,51,32,46))
    background.alpha_composite(ambient.filter(ImageFilter.GaussianBlur(52)))
    background.alpha_composite(loaded,(x,y))
    projected=[(x+(px-extent[0])*zoom,y+(py-extent[1])*zoom) for px,py in quad]
    return background.convert('RGB'),projected


def detail_view(photo,quad):
    xs,ys=zip(*quad)
    size=min(1700,max(820,round(max(max(xs)-min(xs),max(ys)-min(ys))*1.6)))
    x=max(0,min(SIZE-size,round((max(xs)+min(xs)-size)/2)))
    y=max(0,min(SIZE-size,round((max(ys)+min(ys)-size)/2)))
    return photo.crop((x,y,x+size,y+size)).resize((SIZE,SIZE),Image.Resampling.LANCZOS)


def label_on_photo(photo, quad, row, logo, render):
    width = (math.dist(quad[0], quad[1]) + math.dist(quad[2], quad[3])) / 2
    height = (math.dist(quad[0], quad[3]) + math.dist(quad[1], quad[2])) / 2
    photo.alpha_composite(project_label(render(row, logo, width / height), quad))


def approved_hero(sample, p, row, logo, revised):
    keys = {
        'ca-phe-culi-arabica-cau-dat': ('coffee', [(215,236),(403,236),(403,478),(215,478)],
                                      [(225,249),(395,248),(394,466),(226,463)]),
        'mut-dau-tay-da-lat-nguyen-mieng': ('jam', [(158,265),(480,265),(480,470),(158,470)],
                                           [(176,283),(455,279),(453,448),(178,455)]),
    }
    key, detail_quad, label_quad = keys[row['slug']]
    if revised:
        photo = source_image(p/(key+'-source.png')).resize((SIZE, SIZE), Image.Resampling.LANCZOS)
        label_on_photo(photo, [(x*SIZE/640, y*SIZE/640) for x,y in label_quad], row, logo, render_label)
    else:
        photo = source_image(p/(key+'-master-2000.png'))
    mask=Image.new('L',(SIZE,SIZE))
    ImageDraw.Draw(mask).polygon([(round(x*SIZE/640),round(y*SIZE/640)) for x,y in sample['shape']],fill=255)
    cut=photo.copy()
    cut.putalpha(mask.filter(ImageFilter.GaussianBlur(1.15)))
    return photo.convert('RGB'), cut, [(x*SIZE/640, y*SIZE/640) for x,y in detail_quad]


def approved_angle(work, row, logo, label_renderer):
    source=source_image(work/'sample-angles.png')
    is_coffee=row['slug']=='ca-phe-culi-arabica-cau-dat'
    half=source.width//2
    left=0 if is_coffee else half
    photo=source.crop((left,0,left+half,source.height)).resize((SIZE,SIZE),Image.Resampling.LANCZOS)
    coords=[(139,149),(241,150),(236,307),(139,301)] if is_coffee else [(108,180),(298,181),(294,282),(109,285)]
    quad=[(x*SIZE/400,y*SIZE/400) for x,y in coords]
    label_on_photo(photo, quad, row, logo, label_renderer)
    return photo.convert('RGB')


def webp(file,img):
    if file.is_file():
        return
    file.parent.mkdir(parents=True,exist_ok=True)
    temp=file.with_suffix('.webp.tmp')
    for quality in (82,77,72,66,59,52):
        img.save(temp,format='WEBP',quality=quality,method=2)
        if temp.stat().st_size<=250_000:
            temp.replace(file)
            return
    raise ValueError(f'Image exceeds 250 KB: {file}')


def verify(path,size,alpha=False):
    with Image.open(path) as img:
        img.load()
        assert img.format=='WEBP' and img.size==(size,size),path
        if alpha:
            assert img.mode=='RGBA' and img.getchannel('A').getextrema()==(0,255),path
        else:
            assert img.mode=='RGB',path
    data=path.read_bytes()
    assert len(data)<=250_000,path
    return {'bytes':len(data),'sha256':hashlib.sha256(data).hexdigest()}


def natural_paths(base, edition_cutout):
    files={}
    for role,url in base.items():
        if not url:
            files[role]=None
        elif role=='cutout' and not edition_cutout:
            files[role]=url
        else:
            files[role]=url.removesuffix('.webp')+'-tu-nhien.webp'
    return files


def relabeled_paths(row):
    kind = row['type']
    name = f"{row['variant']['slug']}--0{VIEWS.index(kind) + 1}-{kind}-{LABEL_REVISION}.webp"
    return {
        role: str(PurePosixPath(url).with_name(name)) if url else None
        for role, url in row['files'].items()
    }


def weight_for_scale(variant):
    label = variant['weight']
    return weight_grams(label) if label.endswith((' g', ' kg')) else 0


def apply_variant(pack, studio, original, config, pilot, max_weights, profiles, roots, logo, revised=False):
    public,library,work,approved,master_root=roots
    row=pack[0]
    variant=row['variant']
    slug,sku=row['slug'],variant['sku']
    sample=next((item for item in config['approvedSamples'].values() if (item['slug'],item['sku'])==(slug,sku)),None)
    archive = {
        item['type']: studio[slug, variant['slug'], item['type']]
        for item in pack if (slug, variant['slug'], item['type']) in studio
    }
    new_style = PHOTO_TEMPLATES.get(slug) if archive else None
    label = variant['labelSpec'].casefold()
    if archive and slug == FRUIT_PET and 'hũ pet' in label and 'nhôm' not in label:
        new_style = 'driedStrawberry'
    previous = {item['type']: item['files'] for item in archive.values()}
    new_cutout = bool(revised or new_style or sample or not archive)
    label_renderer = render_label if revised else make_label
    if revised:
        paths = {item['type']: relabeled_paths(item) for item in pack}
        master_root = master_root / LABEL_REVISION
    elif archive:
        paths = {kind: natural_paths(value, new_cutout) for kind, value in previous.items()}
    else:
        paths = {item['type']: item['files'] for item in pack}
    photo_root=master_root/row['group']/slug/variant['slug']
    to_path=lambda url:public/url.removeprefix('/products/')
    required=[to_path(url) for roles in paths.values() for role,url in roles.items() if url]
    if not all(path.is_file() for path in required) or not all((photo_root/(view+'.png')).exists() for view in VIEWS):
        digest=hashlib.sha256(slug.encode()).digest()
        scene=digest[0]%4
        shift=(digest[1]%7-3)*16
        weight = weight_for_scale(variant)
        max_weight = max_weights[slug, row.get('photoBatch')]
        factor = max(.70, (weight / max_weight) ** .28) if weight else 1
        if new_style or not archive or archive['hero']['status'] != 'approved':
            template = template_for(row) if archive else row['template']
            recipe = config['templates'][new_style] if new_style else original[template]
            source=source_image((work if new_style else library/'nguon')/recipe['source'])
            views=[make_product(prep_view(source,spec,recipe['width']),row,logo,factor,label_renderer)
                   for spec in recipe['views']]
            _,hero_cut,hero_quad=views[0]
            _,angle_cut,angle_quad=views[1]
        else:
            record,i=profiles[slug,sku]
            source=source_image(profiles['source']/record['source'])
            panels=[source.crop(tuple(round(x*source.width/960) for x in spec['bounds'])).getchannel('A')
                    for view in record['templates'] for spec in view]
            bounds=[view.point(lambda a:255 if a>=110 else 0).getbbox() for view in panels]
            zoom=min(1610/max(r-l for l,t,r,b in bounds),1500/max(b-t for l,t,r,b in bounds))
            pilot_label = (lambda aspect: render_label(row, logo, aspect)) if revised else None
            cutouts=[pilot.compose(source,spec,record,record['variants'][i],logo,zoom,pilot_label)[1]
                     for spec in record['templates'][i][:2]]
            hero_cut,angle_cut=cutouts
            hero_quad,angle_quad=[],[]
            for img,quad in [(hero_cut,hero_quad),(angle_cut,angle_quad)]:
                l,t,r,b=img.getchannel('A').point(lambda a:255 if a>=120 else 0).getbbox()
                quad.extend([(l+w*(r-l),t+h*(b-t)) for w,h in ((.18,.37),(.82,.37),(.82,.76),(.18,.76))])
        hero,detail_quad=natural_shot(hero_cut,hero_quad,work,scene,shift)
        angle,_=natural_shot(angle_cut,angle_quad,work,scene,shift+22)
        if sample:
            hero,hero_cut,detail_quad = approved_hero(sample, approved, row, logo, revised)
            angle = approved_angle(work, row, logo, label_renderer)
        frames={'hero':hero,'angle':angle,'detail':detail_view(hero,detail_quad)}
        for kind,photo in frames.items():
            write_once(photo_root/(kind+'.png'),photo,format='PNG',compress_level=2)
            file=to_path(paths[kind]['webp'])
            if sample and kind == 'hero' and not revised:
                file.parent.mkdir(parents=True,exist_ok=True)
                if not file.exists():
                    copyfile(approved/sample['asset'],file)
            else:
                webp(file,scale(photo,1600))
            webp(to_path(paths[kind]['thumbnail']),scale(photo,600))
        if new_cutout:
            webp(to_path(paths['hero']['cutout']),scale(hero_cut,1600))
            write_once(photo_root/'hero-alpha.png',hero_cut,format='PNG',compress_level=2)

    for item in pack:
        kind=item['type']
        if archive:
            item['studioFiles'] = previous[kind]
        if revised and item.get('labelRevision') != LABEL_REVISION:
            if 'previousLabel' in item:
                item.setdefault('originalLabel', item['previousLabel'])
            item['previousLabel'] = {
                key: item[key] for key in ('files', 'proof', 'status', 'generationMethod', 'labelRevision')
                if key in item
            }
        item['files']=paths[kind]
        item['proof']={role:verify(to_path(url),600 if role=='thumbnail' else 1600,role=='cutout')
                       for role,url in paths[kind].items() if url}
        item['status'] = 'approved' if sample and kind == 'hero' and not revised else 'generated'
        item['generationMethod'] = METHOD + (', printed label ' + LABEL_REVISION if revised else '')
        if revised:
            item['labelRevision'] = LABEL_REVISION
        if new_style:
            item['naturalPack']=new_style
        if sample and kind == 'hero':
            if not revised:
                assert (approved/sample['asset']).read_bytes()==to_path(item['files']['webp']).read_bytes()
            item['naturalPack']='approved-photo-sample'


def run(group, roots, pilot_folder, extra_plan=None, label_products=None):
    public,library,work,approved,master_root=roots
    doc=json.loads((public/'manifest.json').read_text(encoding='utf-8'))
    old=json.loads((work/'studio-manifest.json').read_text(encoding='utf-8'))
    original=json.loads((library/'catalog-templates.json').read_text(encoding='utf-8-sig'))
    config=json.loads((work/'natural-templates.json').read_text(encoding='utf-8-sig'))
    pilot_cfg=json.loads((pilot_folder/'pilot-recipe.json').read_text(encoding='utf-8-sig'))
    logo=source_image(library/'logo-nutridalat.png')
    pilot=pilot_module()
    profiles={'source':pilot_folder/'nguon'}
    for record in pilot_cfg.values():
        for i,v in enumerate(record['variants']):
            profiles[record['slug'],v['sku']]=record,i
    studio={(r['slug'],r['variant']['slug'],r['type']):r for r in old['images']}
    weights = defaultdict(int)
    packs = defaultdict(list)
    covered = {(row['slug'], row['variant']['slug'], row['type']) for row in doc['images']}
    if extra_plan:
        extra = json.loads(extra_plan.read_text(encoding='utf-8'))
        doc['images'].extend(
            row for row in extra
            if row['group'] == group and (row['slug'], row['variant']['slug'], row['type']) not in covered
        )
    for row in doc['images']:
        if row['group'] != group:
            continue
        assert row['brand'] == 'NutriDaLat'
        weight_key = row['slug'], row.get('photoBatch')
        weights[weight_key] = max(weights[weight_key], weight_for_scale(row['variant']))
        if label_products:
            selected = row['slug'] in label_products
        else:
            selected = not row.get('labelRevision') and (not extra_plan or row.get('photoBatch') == 'sku-coverage')
        if selected:
            packs[row['slug'], row['variant']['slug']].append(row)
    rows=list(packs.values())
    if not rows:
        return
    for start in range(0,len(rows),3):
        batch=rows[start:start+3]
        assert sum(map(len,batch))<=10
        with ThreadPoolExecutor(max_workers=3) as pool:
            list(pool.map(lambda p: apply_variant(p, studio, original, config, pilot, weights, profiles,
                                                  roots, logo, revised=bool(label_products)), batch))
        print(group,'batch',start//3+1,'views',sum(map(len,batch)),flush=True)
    review = work / (LABEL_REVISION if label_products else 'coverage-review' if extra_plan else 'review')
    review.mkdir(parents=True, exist_ok=True)
    contact_sheet(group, [item for pack in rows for item in pack], public, review)
    doc['photoRevision']='natural-light'
    write_manifest(public,doc,doc['images'])


if __name__=='__main__':
    cli=argparse.ArgumentParser()
    cli.add_argument('group',choices=GROUPS)
    for key in ('public','library','work','approved','masters','pilot'):
        cli.add_argument('--'+key,required=True,type=Path)
    mode = cli.add_mutually_exclusive_group()
    mode.add_argument('--extra-plan', type=Path)
    mode.add_argument('--label-products', nargs='+')
    a = cli.parse_args()
    run(a.group, (a.public, a.library, a.work, a.approved, a.masters), a.pilot, a.extra_plan, a.label_products)
