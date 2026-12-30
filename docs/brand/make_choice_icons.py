"""Draws the app icons the user can choose from (T-739): one SVG master per icon in docs/brand/icons/.

Every master is 108 x 108 (adaptive icon grid) with two groups: "bg" fills the square, "fg" is the mark and stays inside
the safe circle (radius 33 around 54, 54), so round and squircle launcher masks cut nothing off.
Run from the repository root: python3 docs/brand/make_choice_icons.py
"""
import math
import os

OUT = 'docs/brand/icons'


def play(cx, cy, r, fill, rnd=3.0):
    """Play sign with round corners; cx, cy is the centre of its circumscribed circle."""
    p = [(cx + r * math.cos(a), cy + r * math.sin(a)) for a in (0, 2 * math.pi / 3, 4 * math.pi / 3)]
    d = 'M' + 'L'.join(f'{x:.2f} {y:.2f}' for x, y in p) + 'Z'
    return f'<path d="{d}" fill="{fill}" stroke="{fill}" stroke-width="{rnd}" stroke-linejoin="round"/>'


def lin(i, a, b, x2=0, y2=1):
    return (f'<linearGradient id="{i}" x1="0" y1="0" x2="{x2}" y2="{y2}"><stop offset="0" stop-color="{a}"/>'
            f'<stop offset="1" stop-color="{b}"/></linearGradient>')


def full(fill):
    return f'<rect width="108" height="108" fill="{fill}"/>'


def remote():
    # The mark of DESIGN.md section 5 (docs/brand/ipvio-mark.svg), scaled into the safe circle.
    return (lin('body', '#4ADE80', '#2DD4BF', .4) + lin('back', '#12241F', '#07100E') +
            '<mask id="cut" maskUnits="userSpaceOnUse" x="0" y="0" width="100" height="100"><rect width="100" height="100" fill="#fff"/>'
            '<circle cx="50" cy="34" r="14"/><rect x="42" y="57" width="16" height="5.5" rx="2.75"/>'
            '<rect x="42" y="67" width="16" height="5.5" rx="2.75"/><circle cx="50" cy="81" r="3"/></mask>',
            full('url(#back)'),
            '<g transform="translate(54 54) scale(.68) translate(-50 -50)">'
            '<rect x="28" y="5" width="44" height="90" rx="22" fill="url(#body)" mask="url(#cut)"/>'
            '<path d="M46.5 28.5L56 34L46.5 39.5Z" fill="#fff" stroke="#fff" stroke-width="2.5" stroke-linejoin="round"/></g>')


def retro_tv():
    return (lin('back', '#F7A440', '#E4572E'), full('url(#back)'),
            '<path d="M43 26L54 38L66 25" fill="none" stroke="#3B2218" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"/>'
            '<circle cx="43" cy="26" r="2.6" fill="#3B2218"/><circle cx="66" cy="25" r="2.6" fill="#3B2218"/>'
            '<path d="M39 74L36 80M69 74L72 80" stroke="#3B2218" stroke-width="4" stroke-linecap="round"/>'
            '<rect x="27" y="37" width="54" height="39" rx="8" fill="#FFF1D6"/>'
            '<rect x="32" y="42" width="34" height="29" rx="7" fill="#234B55"/>' + play(47.6, 56.5, 7.2, '#FFF1D6', 2.4) +
            '<circle cx="73.5" cy="48" r="3.2" fill="#E4572E"/><circle cx="73.5" cy="57" r="3.2" fill="#3B2218"/>'
            '<path d="M71 65H76M71 69H76" stroke="#3B2218" stroke-width="1.6" stroke-linecap="round"/>')


def paper():
    # Flat version of the ribbon play mark: three folded strips around an empty play sign.
    cx, cy, ro, ri = 50, 54, 34, 11
    ang = [0, 2 * math.pi / 3, 4 * math.pi / 3]
    o = [(cx + ro * math.cos(a), cy + ro * math.sin(a)) for a in ang]
    n = [(cx + ri * math.cos(a), cy + ri * math.sin(a)) for a in ang]

    def meet(p, q, r, s):
        d = (p[0] - q[0]) * (r[1] - s[1]) - (p[1] - q[1]) * (r[0] - s[0])
        a, b = p[0] * q[1] - p[1] * q[0], r[0] * s[1] - r[1] * s[0]
        return ((a * (r[0] - s[0]) - (p[0] - q[0]) * b) / d, (a * (r[1] - s[1]) - (p[1] - q[1]) * b) / d)

    def inset(pts, d):
        # Moves every side inwards by d, so the gaps between the strips are equally wide.
        mx, my = sum(p[0] for p in pts) / 4, sum(p[1] for p in pts) / 4
        side = []
        for i, a in enumerate(pts):
            b = pts[(i + 1) % 4]
            nx, ny = b[1] - a[1], a[0] - b[0]
            k = d / math.hypot(nx, ny) * (1 if (mx - a[0]) * nx + (my - a[1]) * ny > 0 else -1)
            side.append(((a[0] + nx * k, a[1] + ny * k), (b[0] + nx * k, b[1] + ny * k)))
        return [meet(*side[i - 1], *side[i]) for i in range(4)]
    x = [meet(n[i - 1], n[i], o[i], o[(i + 1) % 3]) for i in range(3)]
    fg = ''
    for i, c in enumerate(['#FF7A45', '#6D4AFF', '#14B8A6']):
        j = (i + 1) % 3
        pts = [x[i], o[j], x[j], n[i]]
        pts = inset(pts, 2.4)
        fg += (f'<path d="M{"L".join(f"{a:.2f} {b:.2f}" for a, b in pts)}Z" fill="{c}" stroke="{c}" '
               'stroke-width="3" stroke-linejoin="round"/>')
    return '', full('#F6F7F9'), fg


def signal():
    def arc(r, w, op):
        s = math.radians(48)
        dx, dy = r * math.cos(s), r * math.sin(s)
        return ''.join(f'<path d="M{54 + k * dx:.2f} {54 - dy:.2f}A{r} {r} 0 0 {1 if k > 0 else 0} {54 + k * dx:.2f} {54 + dy:.2f}" '
                       f'fill="none" stroke="#fff" stroke-opacity="{op}" stroke-width="{w}" stroke-linecap="round"/>' for k in (1, -1))
    return (lin('back', '#3B82F6', '#1E2A8A', .6), full('url(#back)'),
            arc(19.5, 4.6, 1) + arc(29.5, 4.6, .6) + play(52.8, 54, 9.5, '#fff', 3.4))


def popcorn():
    puffs = [(38, 43, 7), (70, 43, 7), (46, 35.5, 7.5), (62, 35.5, 7.5), (54, 31, 7), (54, 42, 8)]
    # Stripes run towards the narrow bottom of the box.
    top, bot = [33 + 6 * i for i in range(8)], [38.5 + 31 / 7 * i for i in range(8)]
    stripes = ''.join(f'<path d="M{top[i]} 45L{top[i + 1]} 45L{bot[i + 1]:.2f} 82L{bot[i]:.2f} 82Z" fill="{"#E11D2E" if i % 2 == 0 else "#FFFFFF"}"/>'
                      for i in range(7))
    return (lin('back', '#4A1020', '#1C060D') +
            '<clipPath id="box"><path d="M33 45H75L70.2 78.5Q69.7 82 66.2 82H41.8Q38.3 82 37.8 78.5Z"/></clipPath>',
            full('url(#back)'),
            ''.join(f'<circle cx="{a}" cy="{b}" r="{r}" fill="{"#FFE08A" if i % 2 else "#FFD15C"}"/>' for i, (a, b, r) in enumerate(puffs)) +
            '<rect x="37" y="40" width="34" height="8" fill="#FFD15C"/>' +
            f'<g clip-path="url(#box)">{stripes}</g><circle cx="54" cy="62" r="10.5" fill="#1C060D"/>' + play(53, 62, 5.4, '#FFD15C', 2))


def football():
    r, fg = 28, '<circle cx="54" cy="54" r="28" fill="#fff"/>'
    ink = '#10251A'
    edge = ''
    for k in range(3):
        a = 2 * math.pi / 3 * k
        # Seam from every corner of the play sign to a patch at the rim, and rim patches joined in between.
        pt = lambda rad, off: (54 + rad * math.cos(a + off), 54 + rad * math.sin(a + off))
        s, e = pt(11, 0), pt(21, 0)
        edge += f'<path d="M{s[0]:.2f} {s[1]:.2f}L{e[0]:.2f} {e[1]:.2f}" stroke="{ink}" stroke-width="2.4"/>'
        patch = [pt(20, 0), pt(23.5, .36), pt(32, .33), pt(32, -.33), pt(23.5, -.36)]
        edge += f'<path d="M{"L".join(f"{x:.2f} {y:.2f}" for x, y in patch)}Z" fill="{ink}"/>'
        m, p1, p2 = pt(20, math.pi / 3), pt(24.5, .28), pt(24.5, 2 * math.pi / 3 - .28)
        out = pt(30, math.pi / 3)
        edge += (f'<path d="M{p1[0]:.2f} {p1[1]:.2f}L{m[0]:.2f} {m[1]:.2f}L{p2[0]:.2f} {p2[1]:.2f}M{m[0]:.2f} {m[1]:.2f}L{out[0]:.2f} {out[1]:.2f}" '
                 f'fill="none" stroke="{ink}" stroke-width="2.4" stroke-linejoin="round"/>')
    return (lin('back', '#22A95B', '#0B5F35') + f'<clipPath id="ball"><circle cx="54" cy="54" r="{r}"/></clipPath>',
            full('url(#back)') + '<path d="M54 0V108M0 54H7M101 54H108" stroke="#fff" stroke-opacity=".22" stroke-width="2.5"/>'
            '<circle cx="54" cy="54" r="40" fill="none" stroke="#fff" stroke-opacity=".22" stroke-width="2.5"/>',
            fg + f'<g clip-path="url(#ball)">{edge}</g>' + play(54, 54, 10.5, ink, 3))


def gold():
    # Monogram: the "I" of IPVIO beside a play sign.
    return (lin('au', '#FBE7A1', '#B9832B', .5) + lin('back', '#1B1B1F', '#050506'), full('url(#back)'),
            '<g fill="none" stroke="url(#au)"><circle cx="54" cy="54" r="30.5" stroke-width="2.2"/></g>'
            '<rect x="37" y="38.5" width="8" height="31" rx="2.5" fill="url(#au)"/>'
            '<path d="M52 41L73 54L52 67Z" fill="url(#au)" stroke="url(#au)" stroke-width="4.5" stroke-linejoin="round"/>')


ICONS = {'remote': remote, 'retro-tv': retro_tv, 'paper': paper, 'signal': signal,
         'popcorn': popcorn, 'football': football, 'gold': gold}

if __name__ == '__main__':
    os.makedirs(OUT, exist_ok=True)
    for name, make in ICONS.items():
        defs, bg, fg = make()
        with open(f'{OUT}/{name}.svg', 'w', encoding='utf-8') as f:
            f.write('<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 108 108" width="432" height="432">\n'
                    f'<defs>{defs}</defs>\n<g id="bg">{bg}</g>\n<g id="fg">{fg}</g>\n</svg>\n')
        print(name)
