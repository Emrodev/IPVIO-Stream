"""Renders the pictures of the home page. Usage:
python3 scene.py room <screen.png> <out.png> [width]    living room, prints where the screen is
python3 scene.py remote <mark.png> <out.png> [width]    remote from the front, transparent
python3 scene.py turn <mark.png> <outdir> <frames>      the remote turning, transparent
python3 scene.py phone <phone.png> <screen.png> <out.png> [width]
Needs: pip install bpy numpy, and outfit_bold.ttf of the app (res/font) in the current folder"""
import bpy, sys, math, os, random
from mathutils import Vector
from bpy_extras.object_utils import world_to_camera_view
a = sys.argv[1:]; mode = a[0]; random.seed(4)
bpy.ops.wm.read_factory_settings(use_empty=True)
S = bpy.context.scene; S.render.engine = "CYCLES"; S.cycles.use_denoising = True; S.view_settings.view_transform = "AgX"; S.view_settings.look = "AgX - Medium High Contrast"
S.cycles.max_bounces = 7; S.cycles.sample_clamp_indirect = 6
G, B, M = (.05, 1, .22), (.02, .42, 1), (1, .03, .5)

def mat(name, col=(.5,)*3, rough=.5, metal=0, emit=None, e=1, coat=0, noise=None, spec=.5):
    m = bpy.data.materials.new(name); m.use_nodes = True; N = m.node_tree.nodes; L = m.node_tree.links; p = N["Principled BSDF"]
    p.inputs["Base Color"].default_value = (*col, 1); p.inputs["Roughness"].default_value = rough; p.inputs["Metallic"].default_value = metal; p.inputs["Coat Weight"].default_value = coat; p.inputs["Specular IOR Level"].default_value = spec
    if emit: p.inputs["Emission Color"].default_value = (*emit, 1); p.inputs["Emission Strength"].default_value = e
    if noise:   # wood: stretched noise between two colours
        c2, sc = noise; t = N.new("ShaderNodeTexCoord"); mp = N.new("ShaderNodeMapping"); mp.inputs["Scale"].default_value = sc; n = N.new("ShaderNodeTexNoise"); n.inputs["Scale"].default_value = 3; n.inputs["Detail"].default_value = 9; n.inputs["Distortion"].default_value = .8
        r = N.new("ShaderNodeValToRGB"); r.color_ramp.elements[0].position = .32; r.color_ramp.elements[1].position = .7; r.color_ramp.elements[0].color = (*col, 1); r.color_ramp.elements[1].color = (*c2, 1)
        L.new(t.outputs["Object"], mp.inputs[0]); L.new(mp.outputs[0], n.inputs["Vector"]); L.new(n.outputs[0], r.inputs[0]); L.new(r.outputs[0], p.inputs["Base Color"])
    return m
def picture(path, strength, alpha=False):
    m = bpy.data.materials.new("pic"); m.use_nodes = True; N = m.node_tree.nodes; L = m.node_tree.links; i = N.new("ShaderNodeTexImage"); i.image = bpy.data.images.load(os.path.abspath(path)); em = N.new("ShaderNodeEmission"); em.inputs[1].default_value = strength; L.new(i.outputs[0], em.inputs[0]); o = em.outputs[0]
    if alpha: t = N.new("ShaderNodeBsdfTransparent"); x = N.new("ShaderNodeMixShader"); L.new(i.outputs[1], x.inputs[0]); L.new(t.outputs[0], x.inputs[1]); L.new(o, x.inputs[2]); o = x.outputs[0]
    L.new(o, N["Material Output"].inputs[0]); return m
def box(loc, size, m, bevel=.01, seg=4, parent=None):
    bpy.ops.mesh.primitive_cube_add(size=1, location=loc); o = bpy.context.object; o.scale = size; bpy.ops.object.transform_apply(location=False, rotation=False, scale=True)
    if bevel: b = o.modifiers.new("b", "BEVEL"); b.width = bevel; b.segments = seg; bpy.ops.object.shade_smooth()
    o.data.materials.append(m); o.parent = parent; return o
def slab(w, h, r, d, y, m, parent, bev=0):   # upright rounded plate, front at y
    c = bpy.data.curves.new("s", "CURVE"); c.dimensions = "2D"; c.fill_mode = "BOTH"; c.extrude = d/2-bev; c.bevel_depth = bev; c.bevel_resolution = 4; pts = []
    for cx, cy, st in ((w/2-r, h/2-r, 0), (-w/2+r, h/2-r, 1), (-w/2+r, -h/2+r, 2), (w/2-r, -h/2+r, 3)): pts += [(cx+(r-bev)*math.cos((st+k/14)*math.pi/2), cy+(r-bev)*math.sin((st+k/14)*math.pi/2)) for k in range(15)]
    sp = c.splines.new("POLY"); sp.points.add(len(pts)-1); sp.use_cyclic_u = True
    for q, p in zip(sp.points, pts): q.co = (*p, 0, 1)
    o = bpy.data.objects.new("s", c); o.rotation_euler = (math.pi/2, 0, 0); o.location = (0, y+d/2, 0); c.materials.append(m); o.parent = parent; S.collection.objects.link(o)
def cyl(loc, r, h, m, bevel=0, parent=None, r2=None, v=96):
    if r2 is None: bpy.ops.mesh.primitive_cylinder_add(radius=r, depth=h, location=loc, vertices=v)
    else: bpy.ops.mesh.primitive_cone_add(radius1=r, radius2=r2, depth=h, location=loc, vertices=v)
    o = bpy.context.object
    if bevel: b = o.modifiers.new("b", "BEVEL"); b.width = bevel; b.segments = 4; b.limit_method = "ANGLE"
    bpy.ops.object.shade_auto_smooth(angle=.7); o.data.materials.append(m); o.parent = parent; return o
def plane(loc, w, h, m, rot=(0, 0, 0), parent=None):
    bpy.ops.mesh.primitive_plane_add(size=1, location=loc, rotation=rot); o = bpy.context.object; o.scale = (w, h, 1); o.data.materials.append(m); o.parent = parent; return o
def area(loc, at, w, h, e, col):
    l = bpy.data.lights.new("a", "AREA"); l.shape = "RECTANGLE"; l.size = w; l.size_y = h; l.energy = e; l.color = col; o = bpy.data.objects.new("a", l); o.location = loc; o.rotation_euler = (Vector(at)-Vector(loc)).to_track_quat("-Z", "Y").to_euler(); S.collection.objects.link(o); o.visible_camera = False; return o
def world(c, e=1):
    w = bpy.data.worlds.new("w"); S.world = w; w.use_nodes = True; w.node_tree.nodes["Background"].inputs[0].default_value = (*c, 1); w.node_tree.nodes["Background"].inputs[1].default_value = e
def cam(loc, at, lens, fstop=None, focus=None):
    c = bpy.data.cameras.new("c"); c.lens = lens; o = bpy.data.objects.new("c", c); o.location = loc; o.rotation_euler = (Vector(at)-Vector(loc)).to_track_quat("-Z", "Y").to_euler(); S.collection.objects.link(o); S.camera = o
    if fstop: c.dof.use_dof = True; c.dof.aperture_fstop = fstop; c.dof.focus_distance = focus
    return o
def shot(out, w, h, n, clear=False):
    S.render.resolution_x = w; S.render.resolution_y = h; S.cycles.samples = n; S.render.film_transparent = clear; S.render.image_settings.file_format = "PNG"; S.render.image_settings.color_mode = "RGBA" if clear else "RGB"; S.render.filepath = os.path.abspath(out); bpy.ops.render.render(write_still=True)

def leaf(m, base, direction, ln, wd, parent=None):
    vs = []; fs = []; n = 10; d = Vector(direction).normalized(); side = d.cross(Vector((0, 0, 1))).normalized()
    for i in range(n+1):
        t = i/n; p = Vector(base)+d*ln*t-Vector((0, 0, 1))*ln*.55*t*t; w = wd*math.sin(math.pi*min(1, t*.93+.07))**.8
        vs += [p-side*w+Vector((0, 0, w*.35)), p, p+side*w+Vector((0, 0, w*.35))]
        if i: k = 3*i; fs += [(k-3, k-2, k+1, k), (k-2, k-1, k+2, k+1)]
    me = bpy.data.meshes.new("l"); me.from_pydata(vs, [], fs); [setattr(p, "use_smooth", True) for p in me.polygons]; o = bpy.data.objects.new("l", me); me.materials.append(m); S.collection.objects.link(o)

def tvset(x, z, w, screen, strength):
    h = w*9/16; bk = mat("frame", (.008, .008, .01), .3, .6)
    box((x, -.16, z), (w+.05, .035, h+.05), bk, .008); plane((x, -.1795, z), w, h, picture(screen, strength), (math.pi/2, 0, 0))
    for loc, sz, c in [((x-w/2+.1, -.13, z), (.05, .02, h*.86), G), ((x-w*.18, -.13, z+h/2-.08), (w*.55, .02, .05), B), ((x+w*.33, -.13, z+h/2-.08), (w*.28, .02, .05), (.25, .1, 1)), ((x+w/2-.1, -.13, z), (.05, .02, h*.86), M), ((x-w*.2, -.13, z-h/2+.08), (w*.5, .02, .05), B), ((x+w*.28, -.13, z-h/2+.08), (w*.35, .02, .05), M)]:
        box(loc, sz, mat("led", (0, 0, 0), 1, emit=c, e=150), 0)
    return h

if mode == "room":
    W = int(a[3]) if len(a) > 3 else 1000
    wall = mat("wall", (.045, .05, .066), .85); plane((0, 0, 1.5), 14, 7, wall, (math.pi/2, 0, 0))
    slat = mat("slat", (.035, .022, .016), .5, noise=((.10, .06, .038), (9, 9, .7)))
    x = -.72
    while x < 3.6: box((x, -.03, 1.5), (.062, .06, 5), slat, .006, 2); x += .098
    fl = mat("floor", (.022, .014, .011), .22, noise=((.07, .042, .028), (.5, 9, 1)), coat=.25)
    for i in range(34):
        y = -i*.19; off = random.random()*2
        for j in range(-4, 5): box((j*2+off-1, y-.1, -.02), (1.993, .186, .04), fl, .003, 1)
    h = tvset(1.11, 1.74, 2.84, a[1], 1.15)
    wood = mat("walnut", (.06, .028, .015), .36, noise=((.20, .10, .052), (.7, 6, 6)), coat=.15); dark = mat("dk", (.01, .01, .013), .4)
    box((1.15, -.33, .42), (3.5, .46, .36), wood, .012)
    for i in range(4): box((-.16+i*.873, -.566, .42), (.855, .02, .32), wood, .006); box((-.16+i*.873, -.58, .565), (.2, .012, .012), mat("br", (.5, .33, .16), .3, 1), .003)
    for lx in (-.4, 2.7): [cyl((lx, ly, .12), .018, .24, dark, 0) for ly in (-.15, -.5)]
    box((1.11, -.36, .645), (1.25, .1, .075), dark, .03, 6)
    cer = mat("cer", (.62, .58, .54), .55); vz = [cyl((2.42, -.34, .71), .075, .22, cer, .03, r2=.05), cyl((-.32, -.36, .67), .085, .14, mat("c2", (.05, .16, .15), .25, coat=.6), .03)]
    tw = mat("tw", (.05, .032, .022), .8); lf = mat("lf", (.03, .10, .05), .45); lf2 = mat("lf2", (.02, .085, .05), .4)
    for i in range(16): an = i*2.4; leaf(lf, (-.32, -.36, .74), (math.cos(an), math.sin(an)*.8, .9+random.random()*1.4), .17+.1*random.random(), .022)
    for i in range(5): box((2.05, -.36, .612+i*.028), (.24-.012*i, .17, .025), mat("bk", random.choice([(.4, .1, .08), (.08, .16, .3), (.5, .42, .3), (.06, .06, .08)]), .7), .003)
    cyl((3.02, -.62, .2), .19, .4, mat("pot", (.09, .09, .11), .7), .02, r2=.23)
    for i in range(24):
        an = i*2.399; el = 1.1+random.random()*2.6; ln = .55+.5*random.random(); leaf(lf2, (3.02+math.cos(an)*.05, -.62+math.sin(an)*.05, .4+i*.022), (math.cos(an), math.sin(an)*.7, el), ln, .06+.03*random.random())
    rug = mat("rug", (.10, .11, .15), .98); box((.9, -2.2, .008), (4.2, 1.9, .016), rug, .006)
    sofa = mat("sofa", (.045, .055, .085), .95); box((-1.95, -1.0, .3), (1.15, 1.0, .34), sofa, .11, 8); box((-1.95, -.62, .62), (1.15, .26, .62), sofa, .11, 8); box((-1.42, -1.02, .5), (.2, .95, .34), sofa, .08, 8); box((-2.48, -1.02, .5), (.2, .95, .34), sofa, .08, 8); p = box((-1.98, -.86, .66), (.46, .16, .42), mat("pil", (.05, .28, .27), .95), .075, 8); p.rotation_euler = (-.3, .12, .1)
    world((.03, .04, .075), 1); area((-1.6, -3.6, 3.6), (-.9, 0, .8), 2, 1, 190, (1, .72, .5)); area((3, -5, 3.4), (1.2, 0, .3), 2, 2, 150, (.55, .7, 1))
    q = bpy.data.lights.new("wash", "SPOT"); q.energy = 130; q.color = (1, .62, .36); q.spot_size = 1.5; q.spot_blend = 1; q.shadow_soft_size = .2; qo = bpy.data.objects.new("wash", q); qo.location = (-2.3, -.55, 3.7); qo.rotation_euler = (.12, 0, 0); S.collection.objects.link(qo)
    for lx in (-2.42, -1.48): [cyl((lx, ly, .07), .022, .14, dark, 0) for ly in (-.62, -1.36)]
    c = cam((0, -6, 1.35), (0, 0, 1.35), 35); shot(a[2], W, W*10//16, 90 if W > 1200 else 60)
    bpy.context.view_layer.update()
    p = [world_to_camera_view(S, c, Vector((1.11+sx*1.42, -.1795, 1.74+sz*h/2))) for sx, sz in ((-1, 1), (1, -1))]
    print("SCREEN left %.3f%% top %.3f%% width %.3f%% height %.3f%%" % (p[0].x*100, (1-p[0].y)*100, (p[1].x-p[0].x)*100, (p[0].y-p[1].y)*100))

def remote(mark):
    root = bpy.data.objects.new("root", None); S.collection.objects.link(root); k = .1    # 1 unit = 10 mm
    body = mat("body", (.013, .014, .019), .34, .25, coat=.35); btn = mat("btn", (.034, .037, .048), .42); ring = mat("ring", (.02, .022, .03), .22, .5, coat=.5); ink = mat("ink", (.9, .92, .95), .5, emit=(.8, .86, 1), e=.55)
    box((0, 0, 0), (4.7, 16.2, 1.35), body, .62, 12, root)
    cyl((0, 4.1, .66), 1.86, .12, mat("grv", (.004, .004, .006), .6), .02, root); cyl((0, 4.1, .72), 1.78, .16, ring, .07, root); cyl((0, 4.1, .78), .80, .14, mat("ok", (.05, .055, .072), .3, .2, coat=.4), .06, root)
    def txt(s, x, y, z, size):
        c = bpy.data.curves.new("t", "FONT"); c.body = s; c.size = size; c.align_x = "CENTER"; c.align_y = "CENTER"; c.extrude = .004; c.font = bpy.data.fonts.load("outfit_bold.ttf"); o = bpy.data.objects.new("t", c); o.location = (x, y, z); c.materials.append(ink); o.parent = root; S.collection.objects.link(o)
    def line(pts, z, r=.045, cyc=False):
        c = bpy.data.curves.new("l", "CURVE"); c.dimensions = "3D"; c.bevel_depth = r; s = c.splines.new("POLY"); s.points.add(len(pts)-1); s.use_cyclic_u = cyc
        for q, p in zip(s.points, pts): q.co = (p[0], p[1], z, 1)
        o = bpy.data.objects.new("l", c); c.materials.append(ink); o.scale.z = .25; o.location.z = z*.75; o.parent = root; S.collection.objects.link(o)
    txt("OK", 0, 4.1, .853, .62)
    for dx, dy in ((0, 1), (0, -1), (1, 0), (-1, 0)):
        cx, cy = dx*1.31, 4.1+dy*1.31; q = .17; line([(cx-dy*q-dx*q*.55, cy-dx*q-dy*q*.55), (cx+dx*q*.45, cy+dy*q*.45), (cx+dy*q-dx*q*.55, cy+dx*q-dy*q*.55)], .82)
    for x, y in ((-1.2, 1.15), (1.2, 1.15), (0, -.35)): cyl((x, y, .7), .56, .2, btn, .07, root)
    line([(-1.0, .98), (-.98, 1.28), (-1.42, 1.28)], .82); line([(-1.27, 1.44), (-1.44, 1.28), (-1.27, 1.12)], .82)
    line([(.94, 1.15), (1.2, 1.4), (1.46, 1.15)], .82); line([(1.02, 1.12), (1.02, .9), (1.38, .9), (1.38, 1.12)], .82)
    line([(-.2, -.17), (.04, -.35), (-.2, -.53)], .82, cyc=True); line([(.18, -.17), (.18, -.53)], .82); line([(.32, -.17), (.32, -.53)], .82)
    for x, s in ((-1.3, "VOL"), (1.3, "CH")): box((x, -1.95, .7), (.92, 2.1, .22), btn, .1, 6, root).modifiers["b"].width = .1; txt(s, x, -1.95, .825, .29); txt("+", x, -1.3, .825, .55); txt("–", x, -2.6, .825, .5)
    for x, c in ((-1.42, (.75, .02, .03)), (-.47, (.03, .5, .08)), (.47, (.85, .5, .01)), (1.42, (.02, .14, .75))): box((x, -3.75, .69), (.7, .34, .2), mat("k", c, .35, emit=c, e=.25), .08, 5, root)
    plane((0, -5.6, .684), 1.25, 1.25, picture(mark, 1.1, True), parent=root)
    cyl((0, 7.2, .66), .09, .06, mat("mic", (0, 0, 0), .5), parent=root); return root
def studio():
    world((.02, .025, .04), 1); area((-9, 5, 6), (0, 0, 0), 3, 14, 1500, G); area((9, 8, 5), (0, 1, 0), 3, 12, 1700, B); area((8, -9, 5), (0, -3, 0), 4, 9, 1500, M); area((-3, 9, 15), (0, 1, 0), 9, 5, 1500, (1, .97, .94)); area((0, -4, 18), (0, 0, 0), 4, 14, 500, (.9, .95, 1))
if mode == "remote":
    remote(a[1]); studio(); W = int(a[3]) if len(a) > 3 else 420; c = cam((0, 0, 60), (0, 0, 0), 100); c.data.type = "ORTHO"; c.data.ortho_scale = 17; shot(a[2], W, W*17//5, 110, True); print("ortho frame 5.0 x 17 units")
if mode == "turn":
    r = remote(a[1]); studio(); c = cam((0, -4, 40), (0, 0, 0), 72); os.makedirs(a[2], exist_ok=True); n = int(a[3])
    for i in range(n):
        t = i/(n-1); u = t*t*(3-2*t); r.rotation_euler = (-1.0+.95*u, .55-1.15*u+.25*math.sin(t*math.pi), 1.15-1.35*u); f = f"{a[2]}/{i:02d}.png"
        if not os.path.exists(f): shot(f, 640, 720, 44, True)
if mode == "phone":
    W = int(a[4]) if len(a) > 4 else 900
    top = mat("t", (.05, .026, .016), .2, noise=((.13, .07, .04), (.6, 5, 5)), coat=.4); box((0, 0, -.1), (60, 26, .2), top, .05)
    root = bpy.data.objects.new("p", None); S.collection.objects.link(root); al = mat("al", (.10, .11, .14), .25, .9)
    slab(7.2, 15.2, 1.05, .8, -.4, al, root, .14); slab(6.95, 14.95, .95, .02, -.41, mat("gl", (.003, .003, .004), .08, coat=1), root)
    plane((0, -.4125, 0), 6.5, 6.5*1460/660, picture(a[1], 2.1), (math.pi/2, 0, 0), root)
    root.location = (3.0, -2.5, 7.5); root.rotation_euler = (-.2, 0, .3); box((3.35, -1.0, 2.2), (4.2, .5, 4.4), mat("st", (.02, .02, .026), .4), .15, 5).rotation_euler = (-.45, 0, .3)
    plane((-6, 19, 14), 38, 21.4, picture(a[2], 1.5), (math.pi/2, 0, 0)); box((-6, 19.6, 14), (39, 1, 22.4), mat("f", (.005, .005, .006), .4), .1)
    plane((0, 23.5, 15), 160, 80, mat("w", (.05, .055, .075), .9), (math.pi/2, 0, 0))
    for loc, s, c in [((-24.6, 21.2, 14), (.5, .4, 19), G), ((12.6, 21.2, 14), (.5, .4, 19), M), ((-6, 21.2, 24.4), (33, .4, .5), B)]: box(loc, s, mat("led", (0, 0, 0), 1, emit=c, e=60), 0)
    world((.012, .016, .03), 1); area((-14, -14, 20), (3, -2, 7), 6, 10, 2600, (.8, .9, 1)); area((18, -4, 12), (3, -2, 7), 3, 12, 2600, M); area((-22, 2, 15), (3, 0, 9), 3, 10, 5200, G)
    cam((-1.2, -31, 11), (-1.2, 0, 8.3), 40, .12, 28.6); shot(a[3], W, W*3//4, 80 if W > 1000 else 60)
