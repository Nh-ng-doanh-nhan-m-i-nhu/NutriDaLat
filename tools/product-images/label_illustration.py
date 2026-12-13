from math import cos, pi, sin

from PIL import Image, ImageDraw

SIZE = 360

PALETTES = {
    'tra-da-lat': ('#274934', '#55715C', '#DDE4CA', '#C5D3B4', '#E6B477'),
    'ca-phe-cau-dat': ('#663923', '#92502E', '#EEDBC0', '#DCC09D', '#D99454'),
    'matcha': ('#384E26', '#62763B', '#E5E8C9', '#CCD5A5', '#E1B571'),
    'trai-cay-say-mut': ('#6E3432', '#A45040', '#F0D9C9', '#E1BFAE', '#E3AC69'),
    'hat': ('#62452E', '#8A5F38', '#EFDFC3', '#DECCA6', '#D9AA60'),
}


def curve(start, *segments):
    points = [start]
    for control_a, control_b, end in segments:
        origin = points[-1]
        for step in range(1, 19):
            t = step / 18
            s = 1 - t
            points.append(tuple(
                s**3 * origin[i] + 3*s*s*t*control_a[i] + 3*s*t*t*control_b[i] + t**3*end[i]
                for i in (0, 1)
            ))
    return points


def leaf(draw, at, tip, breadth, fill, ink):
    dx, dy = tip[0] - at[0], tip[1] - at[1]
    length = (dx**2 + dy**2)**.5
    nx, ny = -dy / length * breadth, dx / length * breadth
    left = (at[0] + .34*dx + nx, at[1] + .34*dy + ny)
    right = (at[0] + .68*dx - nx, at[1] + .68*dy - ny)
    points = curve(at, (left, (left[0] + .18*dx, left[1] + .18*dy), tip),
                   (right, (right[0] - .18*dx, right[1] - .18*dy), at))
    draw.polygon(points, fill=fill)
    draw.line(points, fill=ink, width=2)
    draw.line([at, tip], fill=ink, width=2)
    for f in (.34, .49, .64):
        mid = at[0] + f*dx, at[1] + f*dy
        for side in (-1, 1):
            short = (mid[0] + .13*dx + side*.44*nx, mid[1] + .13*dy + side*.44*ny)
            draw.line([mid, short], fill=ink, width=1)


def pine(draw, x, y, tall, fill):
    draw.polygon([(x, y-tall), (x-.20*tall, y-.56*tall), (x-.10*tall, y-.58*tall),
                  (x-.27*tall, y-.29*tall), (x-.16*tall, y-.30*tall), (x-.32*tall, y-.07*tall),
                  (x-.035*tall, y-.09*tall), (x-.03*tall, y), (x+.035*tall, y),
                  (x+.04*tall, y-.09*tall), (x+.32*tall, y-.07*tall), (x+.16*tall, y-.30*tall),
                  (x+.27*tall, y-.29*tall), (x+.10*tall, y-.58*tall), (x+.20*tall, y-.56*tall)], fill=fill)


def landscape(draw, theme):
    ink, accent, pale, shade, gold = theme
    draw.rectangle((0, 0, SIZE, SIZE), fill=pale)
    draw.ellipse((233, 36, 289, 92), fill=gold)
    for y in (58, 69, 82):
        draw.line((50, y, 218, y), fill=shade, width=2)
    ridges = [
        (173, -17, shade),
        (208, 14, accent),
        (247, -8, ink),
    ]
    for y, rise, color in ridges:
        points = curve((0, y), ((70, y+rise), (108, y-32), (174, y-10)),
                       ((242, y+22), (300, y-48), (SIZE, y-25)))
        draw.polygon(points + [(SIZE, SIZE), (0, SIZE)], fill=color)
    for x, y, tall in ((41, 264, 57), (68, 268, 42), (308, 254, 46), (328, 249, 34)):
        pine(draw, x, y, tall, ink)
    for i in range(5):
        y = 276 + i * 13
        points = curve((3, y), ((98, y+10), (137, y-25), (217, y-6)),
                       ((259, y+3), (322, y-16), (358, y-19)))
        draw.line(points, fill=accent, width=2)


def tea(draw, theme):
    ink, accent, pale, shade, _ = theme
    draw.line(curve((125, 296), ((162, 242), (196, 164), (216, 85))), fill=shade, width=8)
    draw.line(curve((125, 296), ((162, 242), (196, 164), (216, 85))), fill=ink, width=4)
    for at, tip, breadth, color in (
        ((152, 247),(91, 170),24,pale), ((159, 230),(257, 213),20,shade),
        ((178, 194),(114, 120),26,shade), ((186, 175),(276, 129),24,pale),
        ((204, 133),(188, 74),16,pale), ((212, 107),(244, 63),14,accent),
    ):
        leaf(draw, at, tip, breadth, color, ink)


def coffee(draw, theme):
    ink, accent, pale, shade, gold = theme
    branch = curve((108, 281), ((151, 243), (188, 155), (235, 95)))
    draw.line(branch, fill=pale, width=8)
    draw.line(branch, fill=ink, width=4)
    for at, tip, breadth in (((147,233),(98,154),24), ((157,205),(243,199),22),
                            ((183,166),(139,87),22), ((201,139),(281,112),23)):
        leaf(draw, at, tip, breadth, shade, ink)
    for x, y, rad, color in ((159,206,17,accent),(171,228,17,gold),(192,163,17,accent),
                             (207,179,18,gold),(224,147,15,accent),(189,188,12,accent)):
        draw.ellipse((x-rad, y-rad, x+rad, y+rad), fill=color, outline=ink, width=2)
        draw.arc((x-rad+5, y-rad+4, x+rad-4, y+rad-3), 177, 275, fill=pale, width=2)
    for x, y in ((232, 254), (261, 274)):
        draw.ellipse((x-19,y-11,x+19,y+11), fill=accent, outline=ink, width=2)
        draw.line(curve((x-14,y),((x-4,y+7),(x+4,y-5),(x+13,y-1))), fill=pale, width=2)


def matcha(draw, theme):
    ink, accent, pale, shade, gold = theme
    handle = curve((260,90), ((271,83),(280,92),(276,105)),
                   ((273,120),(257,145),(247,166)),
                   ((253,185),(229,214),(209,223)),
                   ((224,199),(224,180),(232,159)),
                   ((241,133),(249,102),(260,90)))
    draw.polygon(handle, fill=gold)
    draw.line(handle, fill=ink, width=3)
    for i in range(8):
        x = 238 + i * 2
        thread = curve((x,151), ((x-7,177),(x-2,188),(216+i*4,215)))
        draw.line(thread, fill=ink, width=2)
    cup = curve((93,201), ((103,231),(121,265),(153,271)),
                ((180,280),(222,268),(239,241)), ((253,225),(266,215),(267,197)))
    draw.polygon(cup+[(93,201)], fill=pale)
    draw.line(cup, fill=ink, width=4)
    draw.ellipse((93, 172, 267, 217), fill=shade, outline=ink, width=4)
    draw.arc((109, 179, 251, 211), 182, 347, fill=accent, width=4)
    for i in range(4):
        y=231 + i*8
        draw.arc((110+i*5, y-16, 250-i*7, y+20), 15, 157, fill=accent, width=2)
    draw.line((143,277,220,277), fill=gold, width=5)


def strawberry(draw, theme):
    ink, accent, pale, shade, gold = theme
    for x, y, factor in ((169,169,1),(240,223,.57)):
        def p(a,b):
            return x+a*factor, y+b*factor
        fruit = curve(p(0,-32), (p(-48,-59),p(-61,-9),p(-46,17)),
                      (p(-37,38),p(-8,65),p(5,64)), (p(23,60),p(51,25),p(53,3)),
                      (p(59,-31),p(31,-53),p(0,-32)))
        draw.polygon(fruit, fill=accent)
        draw.line(fruit, fill=ink, width=3)
        for j, n in enumerate((4,5,4,3,1)):
            for i in range(n):
                a, b = (i-(n-1)/2)*17 + (j%2)*2, -18+j*15
                tx, ty = p(a,b)
                draw.ellipse((tx-2.1,ty-3.2,tx+2.1,ty+3.2), fill=gold)
        draw.line([p(-20,-33),p(9,-62),p(25,-70)], fill=pale, width=4)
        leaf(draw, p(5,-37), p(-41,-42), 10*factor, shade, ink)
        leaf(draw, p(2,-43), p(45,-58), 12*factor, shade, ink)
        leaf(draw, p(3,-40), p(8,-79), 10*factor, pale, ink)


def nuts(draw, theme):
    ink, accent, pale, shade, gold = theme
    for x, y, turn, f in ((145,182,-18,1),(225,237,32,.83),(227,137,101,.65)):
        angle = turn*pi/180
        def p(a,b):
            return (x+f*(a*cos(angle)-b*sin(angle)), y+f*(a*sin(angle)+b*cos(angle)))
        kernel = curve(p(-10,-52), (p(-65,-54),p(-72,7),p(-42,40)),
                       (p(-18,70),p(30,59),p(45,35)), (p(61,4),p(25,-12),p(10,12)),
                       (p(-4,29),p(-23,16),p(-20,-3)), (p(-15,-24),p(12,-52),p(-10,-52)))
        draw.polygon(kernel, fill=gold)
        draw.line(kernel, fill=ink, width=3)
        seam = curve(p(-13,-45), (p(-58,-30),p(-61,12),p(-32,36)), (p(-9,54),p(25,47),p(39,28)))
        draw.line(seam, fill=accent, width=3)
        for n in range(4):
            draw.line([p(-38+n*8,31+n*3),p(-29+n*8,27+n*4)], fill=pale, width=2)


def artichoke(draw, theme):
    ink, accent, pale, shade, gold = theme
    draw.line(curve((166, 282), ((171, 263), (188, 240), (189, 211))), fill=ink, width=12)
    for at, tip, breadth, fill in (
        ((181,228),(100,160),22,shade), ((185,230),(269,165),22,pale),
        ((178,224),(129,122),22,pale), ((184,221),(242,116),22,shade),
        ((177,205),(156,85),21,shade), ((188,205),(217,77),19,pale),
        ((184,227),(184,110),23,accent), ((183,239),(148,171),18,shade),
        ((186,238),(225,170),18,pale), ((181,245),(183,170),16,gold),
    ):
        leaf(draw, at, tip, breadth, fill, ink)


def persimmon(draw, theme):
    ink, accent, pale, shade, gold = theme
    for x,y,scale in ((158,181,1),(246,235,.60)):
        def p(a,b):
            return x + a*scale, y + b*scale
        shape = curve(p(0,-35), (p(-35,-56),p(-62,-22),p(-58,9)),
                      (p(-55,40),p(-25,55),p(3,49)), (p(30,55),p(61,33),p(59,6)),
                      (p(61,-26),p(34,-52),p(0,-35)))
        draw.polygon(shape, fill=gold)
        draw.line(shape, fill=ink, width=3)
        for start, a, b, end in (
            ((-30,-27),(-45,-14),(-44,18),(-27,34)),
            ((7,-28),(28,-13),(28,18),(17,37)),
            ((19,-31),(44,-16),(42,13),(31,29)),
        ):
            draw.line(curve(p(*start),(p(*a),p(*b),p(*end))),fill=accent,width=2)
        draw.line((p(-2,-35),p(3,-56)), fill=ink, width=4)
        leaf(draw, p(0,-33), p(-34,-46), 12*scale, shade, ink)
        leaf(draw, p(0,-35), p(35,-46), 12*scale, pale, ink)


def almond(draw, theme):
    ink, accent, pale, shade, gold = theme
    for at, tip, breadth, fill in (
        ((131,253),(166,112),38,gold), ((184,261),(268,162),33,shade), ((170,210),(214,91),27,pale),
    ):
        leaf(draw, at, tip, breadth, fill, ink)


def cacao(draw, theme):
    ink, accent, pale, shade, gold = theme
    for at, tip, breadth, fill in (((140,235),(222,103),55,gold), ((178,265),(274,207),33,shade)):
        leaf(draw, at, tip, breadth, fill, ink)
    leaf(draw, (211,133), (285,98), 20, pale, ink)
    leaf(draw, (215,117), (192,68), 11, shade, ink)


def contour(draw, theme):
    ink, accent, pale, shade, gold = theme
    line = curve((21,246), ((95,206),(128,216),(174,183)),
                 ((221,149),(260,166),(342,133)))
    draw.polygon(line + [(342,256),(21,272)], fill=shade)
    draw.line(line, fill=accent, width=3)
    for x, y, tall in ((103,227,71),(122,224,47),(201,195,60),(218,190,46),(233,186,36),(279,171,49)):
        pine(draw, x,y,tall,ink)



def artist_for(group, slug):
    if group == 'tra-da-lat':
        if 'atiso' in slug and 'atiso-do' not in slug:
            return artichoke
        if any(part in slug for part in ('o-long', 'tra-lai', 'tra-xanh', 'hong-tra', 'tra-sen')):
            return tea
    if group == 'ca-phe-cau-dat':
        return coffee
    if group == 'matcha':
        if 'matcha' in slug or 'houjicha' in slug:
            return matcha
        if 'cacao' in slug or 'socola' in slug:
            return cacao
    if group == 'trai-cay-say-mut':
        if 'dau-tay' in slug:
            return strawberry
        if slug.startswith(('hong-treo', 'hong-che')):
            return persimmon
    if group == 'hat':
        if slug.startswith('hat-dieu'):
            return nuts
        if 'hanh-nhan' in slug:
            return almond
    return contour


def vignette(group, slug):
    theme = PALETTES[group]
    ink = theme[0]
    image = Image.new('RGBA', (SIZE, SIZE))
    draw = ImageDraw.Draw(image)
    landscape(draw, theme)
    artist_for(group, slug)(draw, theme)
    mask = Image.new('L', image.size)
    ImageDraw.Draw(mask).rounded_rectangle((10, 7, 349, 352), radius=144, fill=255)
    image.putalpha(mask)
    ImageDraw.Draw(image).rounded_rectangle((10, 7, 349, 352), radius=144, outline=ink, width=3)
    return image
