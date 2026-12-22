"""Renders the made-up titles of the demo (own pictures, no stock). Usage: python3 art.py <name> <out.png> [width]
Needs: pip install bpy numpy"""
import bpy, sys, math, numpy as np
from mathutils import Vector
name, out = sys.argv[1:3]; W = int(sys.argv[3]) if len(sys.argv) > 3 else 960
bpy.ops.wm.read_factory_settings(use_empty=True)
S = bpy.context.scene; S.render.engine = "CYCLES"; S.cycles.samples = 72; S.cycles.use_denoising = True
S.render.resolution_x = W; S.render.resolution_y = W * 9 // 16; S.view_settings.view_transform = "AgX"
rng = np.random.default_rng(7)

def noise(x, y, seed):
    g = np.random.default_rng(seed).random((257, 257)); xi = np.floor(x).astype(int); yi = np.floor(y).astype(int)
    fx = x - xi; fy = y - yi; fx = fx*fx*fx*(fx*(fx*6-15)+10); fy = fy*fy*fy*(fy*(fy*6-15)+10)
    a = g[xi % 256, yi % 256]; b = g[(xi+1) % 256, yi % 256]; c = g[xi % 256, (yi+1) % 256]; d = g[(xi+1) % 256, (yi+1) % 256]
    return (a*(1-fx)+b*fx)*(1-fy) + (c*(1-fx)+d*fx)*fy
def fbm(x, y, o=7, seed=1, ridged=False, gain=.5):
    s = 0; a = 1; w = 1
    for i in range(o):
        n = noise(x*2**i + 31*i, y*2**i + 17*i, seed+i)
        if ridged: n = (1-abs(2*n-1))**2; s = s + a*n*w; w = np.clip(n*1.6, 0, 1)
        else: s = s + a*n
        a *= gain
    return s
def grid(f, sx, sy, n=700, y0=0):
    X, Y = np.meshgrid(np.linspace(-sx/2, sx/2, n), np.linspace(y0, y0+sy, n), indexing="ij"); Z = f(X, Y)
    v = np.stack([X, Y, Z], -1).reshape(-1, 3); i = np.arange(n*n).reshape(n, n)
    q = np.stack([i[:-1, :-1], i[1:, :-1], i[1:, 1:], i[:-1, 1:]], -1).reshape(-1, 4)
    m = bpy.data.meshes.new("t"); m.from_pydata(v.tolist(), [], q.tolist()); m.polygons.foreach_set("use_smooth", [True]*len(m.polygons))
    o = bpy.data.objects.new("t", m); S.collection.objects.link(o); return o
def mat(o, col, rough=.8, haze=None, d0=20, d1=200, extra=None, metal=0, spec=.3):
    m = bpy.data.materials.new("m"); m.use_nodes = True; N = m.node_tree.nodes; L = m.node_tree.links; b = N["Principled BSDF"]
    b.inputs["Base Color"].default_value = (*col, 1); b.inputs["Roughness"].default_value = rough; b.inputs["Metallic"].default_value = metal; b.inputs["Specular IOR Level"].default_value = spec
    if extra: extra(N, L, b)
    if haze:
        c = N.new("ShaderNodeCameraData"); r = N.new("ShaderNodeMapRange"); r.inputs[1].default_value = d0; r.inputs[2].default_value = d1; r.interpolation_type = "SMOOTHSTEP"
        e = N.new("ShaderNodeEmission"); e.inputs[0].default_value = (*haze, 1); x = N.new("ShaderNodeMixShader")
        L.new(c.outputs["View Distance"], r.inputs[0]); L.new(r.outputs[0], x.inputs[0]); L.new(b.outputs[0], x.inputs[1]); L.new(e.outputs[0], x.inputs[2]); L.new(x.outputs[0], N["Material Output"].inputs[0])
    o.data.materials.append(m); return m
def cam(loc, at, lens=35):
    c = bpy.data.cameras.new("c"); c.lens = lens; c.clip_end = 5000; o = bpy.data.objects.new("c", c); o.location = loc
    o.rotation_euler = (Vector(at)-Vector(loc)).to_track_quat("-Z", "Y").to_euler(); S.collection.objects.link(o); S.camera = o
def sun(rot, e, col, ang=1):
    l = bpy.data.lights.new("s", "SUN"); l.energy = e; l.color = col; l.angle = math.radians(ang); o = bpy.data.objects.new("s", l); o.rotation_euler = [math.radians(a) for a in rot]; S.collection.objects.link(o)
def sky(stops, stars=False, glow=None):
    w = bpy.data.worlds.new("w"); S.world = w; w.use_nodes = True; N = w.node_tree.nodes; L = w.node_tree.links; bg = N["Background"]
    t = N.new("ShaderNodeTexCoord"); s = N.new("ShaderNodeSeparateXYZ"); r = N.new("ShaderNodeValToRGB"); L.new(t.outputs["Generated"], s.inputs[0]); L.new(s.outputs[2], r.inputs[0])
    e = r.color_ramp.elements
    while len(e) < len(stops): e.new(.5)
    for k, (p, c) in zip(e, stops): k.position = p; k.color = (*c, 1)
    col = r.outputs[0]
    def add(c2, a):
        x = N.new("ShaderNodeMix"); x.data_type = "RGBA"; x.blend_type = "ADD"; x.inputs[0].default_value = 1; L.new(a, x.inputs[6]); L.new(c2, x.inputs[7]); return x.outputs[2]
    if stars:
        v = N.new("ShaderNodeTexVoronoi"); v.inputs["Scale"].default_value = 170; L.new(t.outputs["Generated"], v.inputs["Vector"]); m = N.new("ShaderNodeMapRange"); m.inputs[1].default_value = .09; m.inputs[2].default_value = .02; m.inputs[4].default_value = 2.2; L.new(v.outputs["Distance"], m.inputs[0]); col = add(m.outputs[0], col)
    if glow:
        d, gc, p = glow; dot = N.new("ShaderNodeVectorMath"); dot.operation = "DOT_PRODUCT"; dot.inputs[1].default_value = Vector(d).normalized(); L.new(t.outputs["Generated"], dot.inputs[0])
        mx = N.new("ShaderNodeMath"); mx.operation = "MAXIMUM"; mx.inputs[1].default_value = 0; L.new(dot.outputs["Value"], mx.inputs[0]); pw = N.new("ShaderNodeMath"); pw.operation = "POWER"; pw.inputs[1].default_value = p; L.new(mx.outputs[0], pw.inputs[0])
        c = N.new("ShaderNodeMix"); c.data_type = "RGBA"; c.inputs[6].default_value = (0, 0, 0, 1); c.inputs[7].default_value = (*gc, 1); L.new(pw.outputs[0], c.inputs[0]); col = add(c.outputs[2], col)
    L.new(col, bg.inputs[0])
def ball(loc, r, seg=128):
    bpy.ops.mesh.primitive_uv_sphere_add(radius=r, location=loc, segments=seg, ring_count=seg//2); o = bpy.context.object; bpy.ops.object.shade_smooth(); return o
def emit(o, col, e):
    m = bpy.data.materials.new("e"); m.use_nodes = True; N = m.node_tree.nodes; x = N.new("ShaderNodeEmission"); x.inputs[0].default_value = (*col, 1); x.inputs[1].default_value = e; m.node_tree.links.new(x.outputs[0], N["Material Output"].inputs[0]); o.data.materials.append(m)

if name == "dunes":
    def f(x, y):
        u = x*.045 + y*.02 + fbm(x*.02, y*.02, 3, 3)*1.6; t = u % 1; r = np.where(t < .72, (t/.72)**1.4, ((1-t)/.28)**1.1)
        return r*9*(.45+.55*fbm(x*.012+4, y*.012, 3, 9)) + np.sin((x*1.6+y*3+fbm(x*.2, y*.2, 3, 5)*9))*.035 - 3
    mat(grid(f, 260, 300, 1100, 4), (.62, .27, .10), .95, (.95, .42, .22), 60, 330)
    sky([(0, (1, .42, .2)), (.12, (.95, .35, .25)), (.4, (.25, .16, .38)), (1, (.05, .06, .2))], glow=((.35, 1, .1), (2.4, 1.1, .4), 60)); sun((78, 0, 161), 5, (1, .62, .35), 1); emit(ball((130, 400, 52), 20), (1, .75, .45), 7); cam((0, -6, 11), (6, 60, 9), 32)
    for i, (x, y) in enumerate([(7, 38), (9.5, 41), (12.4, 44.5)]):
        z = float(f(np.array([float(x)]), np.array([float(y)]))[0]); b = ball((x, y, z+.8), .42, 24); b.scale = (1, .7, 2.1); mat(b, (.03, .02, .03)); h = ball((x, y, z+1.85), .24, 24); mat(h, (.03, .02, .03))
elif name == "ridge":
    def f(x, y):
        k = np.clip((y-25)/90, 0, 1); return fbm(x*.016, y*.016, 9, 21, True, .48)*42*k**1.2 - 6 + fbm(x*.05, y*.05, 4, 2)*2
    def snow(N, L, b):
        g = N.new("ShaderNodeNewGeometry"); s = N.new("ShaderNodeSeparateXYZ"); r = N.new("ShaderNodeValToRGB"); L.new(g.outputs["Normal"], s.inputs[0]); L.new(s.outputs[2], r.inputs[0]); e = r.color_ramp.elements; e[0].position = .42; e[0].color = (.05, .06, .1, 1); e[1].position = .62; e[1].color = (.75, .85, 1, 1); L.new(r.outputs[0], b.inputs["Base Color"])
    mat(grid(f, 330, 300, 1200, 0), (1, 1, 1), .7, (.25, .42, .75), 60, 330, snow)
    sky([(0, (.95, .6, .5)), (.1, (.6, .5, .7)), (.35, (.1, .2, .5)), (1, (.02, .04, .16))], True); sun((68, 0, 65), 4.5, (1, .72, .58)); cam((0, -8, 13), (0, 80, 22), 34)
elif name == "orbit":
    p = ball((14, 60, -22), 34, 256)
    def tex(N, L, b):
        t = N.new("ShaderNodeTexCoord"); n = N.new("ShaderNodeTexNoise"); n.inputs["Scale"].default_value = 3.2; n.inputs["Detail"].default_value = 12; n.inputs["Distortion"].default_value = .6; r = N.new("ShaderNodeValToRGB"); L.new(t.outputs["Generated"], n.inputs["Vector"]); L.new(n.outputs[0], r.inputs[0]); e = r.color_ramp.elements
        e[0].position = .43; e[0].color = (.005, .05, .11, 1); e[1].position = .52; e[1].color = (.04, .24, .2, 1); k = e.new(.6); k.color = (.75, .85, .88, 1); L.new(r.outputs[0], b.inputs["Base Color"])
    mat(p, (1, 1, 1), .6, extra=tex)
    a = ball((14, 60, -22), 35, 256); m = bpy.data.materials.new("atm"); m.use_nodes = True; N = m.node_tree.nodes; L = m.node_tree.links; f = N.new("ShaderNodeLayerWeight"); f.inputs[0].default_value = .22; r = N.new("ShaderNodeValToRGB"); el = r.color_ramp.elements; el[0].position = 0; el[0].color = (0, 0, 0, 1); el[1].position = .75; el[1].color = (.12, .85, 1, 1); k = el.new(1); k.color = (0, 0, 0, 1); em = N.new("ShaderNodeEmission"); tr = N.new("ShaderNodeBsdfTransparent"); ad = N.new("ShaderNodeAddShader"); L.new(f.outputs["Facing"], r.inputs[0]); L.new(r.outputs[0], em.inputs[0]); em.inputs[1].default_value = .9; L.new(em.outputs[0], ad.inputs[0]); L.new(tr.outputs[0], ad.inputs[1]); L.new(ad.outputs[0], N["Material Output"].inputs[0]); a.data.materials.append(m)
    mo = ball((-17, 52, 14), 4.2); mat(mo, (.45, .42, .4), .95); sky([(0, (.004, .008, .02)), (1, (.01, .015, .04))], True); sun((60, 0, -62), 6, (1, .95, .88)); cam((0, -10, 4), (0, 60, 2), 35)
elif name == "harbor":
    o = grid(lambda x, y: fbm(x*.35, y*.8, 5, 4)*.16*(1+y*.004), 400, 400, 1000, 1); mat(o, (.004, .012, .03), .1, spec=.6)
    for i in range(330):
        x = rng.uniform(-150, 150); y = rng.uniform(150, 300); h = rng.gamma(2.2, 7)*(1.5-abs(x+20)/150)+4; w = rng.uniform(4, 9); bpy.ops.mesh.primitive_cube_add(size=1, location=(x, y, h/2)); b = bpy.context.object; b.scale = (w, w, h)
        m = bpy.data.materials.new("b"); m.use_nodes = True; N = m.node_tree.nodes; L = m.node_tree.links; P = N["Principled BSDF"]; P.inputs["Base Color"].default_value = (.012, .018, .04, 1); P.inputs["Roughness"].default_value = .35
        g = N.new("ShaderNodeNewGeometry"); d = N.new("ShaderNodeVectorMath"); d.operation = "DIVIDE"; d.inputs[1].default_value = (1.1, 1.1, 1.5); fl = N.new("ShaderNodeVectorMath"); fl.operation = "FLOOR"; wn = N.new("ShaderNodeTexWhiteNoise"); gt = N.new("ShaderNodeMath"); gt.operation = "GREATER_THAN"; gt.inputs[1].default_value = .7; fr = N.new("ShaderNodeVectorMath"); fr.operation = "FRACTION"; sp = N.new("ShaderNodeSeparateXYZ"); g2 = N.new("ShaderNodeMath"); g2.operation = "GREATER_THAN"; g2.inputs[1].default_value = .45; mu = N.new("ShaderNodeMath"); mu.operation = "MULTIPLY"; mu2 = N.new("ShaderNodeMath"); mu2.operation = "MULTIPLY"; mu2.inputs[1].default_value = 5
        L.new(g.outputs["Position"], d.inputs[0]); L.new(d.outputs[0], fl.inputs[0]); L.new(d.outputs[0], fr.inputs[0]); L.new(fl.outputs[0], wn.inputs["Vector"]); L.new(wn.outputs["Value"], gt.inputs[0]); L.new(fr.outputs[0], sp.inputs[0]); L.new(sp.outputs[2], g2.inputs[0]); L.new(gt.outputs[0], mu.inputs[0]); L.new(g2.outputs[0], mu.inputs[1]); L.new(mu.outputs[0], mu2.inputs[0]); L.new(mu2.outputs[0], P.inputs["Emission Strength"]); P.inputs["Emission Color"].default_value = (*[(1, .62, .3), (1, .8, .5), (.45, .85, 1), (1, .4, .45)][rng.choice(4, p=[.45, .3, .17, .08])], 1); b.data.materials.append(m)
    sky([(0, (.42, .13, .3)), (.12, (.16, .08, .3)), (.4, (.02, .03, .12)), (1, (.004, .008, .03))], True); cam((0, -4, 5), (-8, 200, 24), 42)
elif name == "forest":
    f = lambda x, y: (fbm(x*.018, y*.018, 6, 33)-1)*26*np.clip(y/90, 0, 1.6) - 3
    mat(grid(f, 340, 300, 500, 0), (.02, .06, .045), .95, (.32, .62, .58), 25, 190)
    protos = []
    for k in range(4):
        vs = []; fs = []; n = 9; Hh = 7+k*1.2
        for t in range(9):
            z = 1+t*Hh/9; r = (1-t/9.5)*1.75+.12; b = len(vs)
            for j in range(n): a = j*2*math.pi/n+t*.5+k; q = r*rng.uniform(.75, 1.15); vs.append((math.cos(a)*q, math.sin(a)*q, z-rng.uniform(0, .5)))
            vs.append((0, 0, z+Hh/9*1.7)); fs += [(b+j, b+(j+1) % n, b+n) for j in range(n)]
        m = bpy.data.meshes.new("tree"); m.from_pydata(vs, [], fs); o = bpy.data.objects.new("p", m); mat(o, (.015, .06, .045), .9, (.32, .62, .58), 25, 190); protos.append(m)
    c = 0
    while c < 5200:
        x = rng.uniform(-150, 150); y = 14+rng.random()**1.4*230
        if abs(x) < 5+ (y*.03) and y < 60: continue
        o = bpy.data.objects.new("t", protos[c % 4]); o.location = (x, y, float(f(np.array([x]), np.array([y]))[0])-.4); s = rng.uniform(.7, 1.6); o.scale = (s*.9, s*.9, s*1.15); o.rotation_euler[2] = rng.uniform(0, 6); S.collection.objects.link(o); c += 1
    sky([(0, (.45, .75, .68)), (.2, (.3, .6, .62)), (1, (.06, .2, .3))], glow=((-.25, 1, .22), (1.5, 1.3, .8), 40)); sun((64, 0, 195), 3, (1, .93, .75), 3); cam((0, -4, 9), (-4, 80, 12), 36)
elif name == "tide":
    o = grid(lambda x, y: fbm(x*.09+y*.02, y*.22, 7, 14)*1.7*np.clip(1.15-y/420, .3, 1), 500, 520, 1200, 3); mat(o, (.004, .07, .09), .07, (.95, .5, .42), 200, 560, spec=.7)
    for x, y, s, sd in [(38, 120, 26, 1), (62, 170, 34, 2), (-75, 230, 24, 3)]:
        r = grid(lambda a, b: np.clip(1.25-np.hypot(a, b-1)*1.4, 0, 1)**.55*(.55+fbm(a*2.2+sd*5, b*2.2, 7, 40+sd, True)*.42), 2, 2, 240, 0); r.scale = (s*.6, s*.6, s); r.location = (x, y-s*.6, -3); mat(r, (.05, .04, .06), .9, (.9, .5, .45), 60, 520)
    emit(ball((-28, 430, 26), 19), (1, .6, .35), 8); sky([(0, (1, .5, .35)), (.12, (.95, .4, .4)), (.4, (.3, .2, .45)), (1, (.05, .08, .25))], glow=((-.065, 1, .05), (1.8, .7, .3), 90)); sun((80, 0, 184), 3, (1, .6, .4)); cam((0, -4, 7), (0, 120, 11), 34)
S.render.filepath = out; S.render.image_settings.file_format = "PNG"; bpy.ops.render.render(write_still=True)
