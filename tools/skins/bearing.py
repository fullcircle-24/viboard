"""Blender 4.5. Orthographic Viboard trackball master. Coordinates in hundredths."""
import bpy, math, os, sys
from mathutils import Vector
from pathlib import Path

args = sys.argv[sys.argv.index('--') + 1:]
dest = Path(args[0]).resolve()
dest.mkdir(exist_ok=True, parents=True)
size = int(args[1])
samples = int(args[2])
pi = math.pi

def srgb(rgb):
    def linear(c):
        a = int(c, 16) / 255
        return a / 12.92 if a <= 0.04045 else ((a + .055) / 1.055) ** 2.4
    return tuple(linear(rgb[i:i+2]) for i in (0, 2, 4)) + (1,)

def surface(name, color, metallic, rough, grit=0):
    mat = bpy.data.materials.new(name)
    mat.diffuse_color = srgb(color)
    mat.use_nodes = True
    nt = mat.node_tree
    p = nt.nodes['Principled BSDF']
    p.inputs['Base Color'].default_value = srgb(color)
    p.inputs['Roughness'].default_value = rough
    p.inputs['Metallic'].default_value = metallic
    if grit:
        tex = nt.nodes.new('ShaderNodeTexNoise')
        tex.inputs['Scale'].default_value = 275
        tex.inputs['Detail'].default_value = 2
        bump = nt.nodes.new('ShaderNodeBump')
        bump.inputs['Strength'].default_value = grit
        bump.inputs['Distance'].default_value = .005
        nt.links.new(tex.outputs['Fac'], bump.inputs['Height'])
        nt.links.new(bump.outputs['Normal'], p.inputs['Normal'])
    return mat

def mesh(name, verts, faces, mat):
    geo = bpy.data.meshes.new(name)
    geo.from_pydata([tuple(c * .01 for c in v) for v in verts], [], faces)
    geo.materials.append(mat)
    ob = bpy.data.objects.new(name, geo)
    bpy.context.collection.objects.link(ob)
    return ob

def turn(name, section, mat):
    verts, faces = [], []
    n = 384
    m = len(section)
    for i in range(n):
        a = 2*pi*i/n
        for j,(r,z) in enumerate(section):
            verts.append((r*math.cos(a), r*math.sin(a), z))
            b = (i+1)%n
            k = (j+1)%m
            faces.append((i*m+j,b*m+j,b*m+k,i*m+k))
    return mesh(name,verts,faces,mat)

def ring(name,r1,r2,z1,z2,mat):
    return turn(name, [(r2,z2),(r1,z1),(r1,z1-3),(r2,z2-3)],mat)

def light(name, loc, w, h, energy, color):
    data=bpy.data.lights.new(name,'AREA')
    data.shape='RECTANGLE'
    data.size=w
    data.size_y=h
    data.energy=energy
    data.color=srgb(color)[:3]
    ob=bpy.data.objects.new(name,data)
    bpy.context.collection.objects.link(ob)
    ob.location=loc
    ob.rotation_euler=(-Vector(loc)).to_track_quat('-Z','Y').to_euler()

def marks(ink,accent):
    for idx in range(60):
        a = 2*pi*idx/60
        cardinal=idx%15==0
        length=13 if cardinal else (11 if idx%5==0 else 6)
        width=1.9 if cardinal else (1.22 if idx%5==0 else .78)
        corners=[(-width,237-length),(width,237-length),(width,237),(-width,237)]
        verts=[(x*math.cos(a)-y*math.sin(a), x*math.sin(a)+y*math.cos(a), 12.06)
               for x,y in corners]
        mesh('Index %02d'%idx,verts,[(0,1,2,3)],accent if cardinal else ink)

def render(name, colors):
    bpy.ops.wm.read_factory_settings(use_empty=True)
    sc=bpy.context.scene
    sc.render.engine='CYCLES'
    sc.cycles.samples=samples
    sc.cycles.use_denoising=True
    sc.cycles.max_bounces=5
    sc.render.resolution_x=sc.render.resolution_y=size
    sc.render.resolution_percentage=100
    sc.render.image_settings.file_format='PNG'
    sc.render.image_settings.color_mode='RGBA'
    sc.render.film_transparent=True
    sc.view_settings.view_transform='AgX'
    sc.view_settings.look='AgX - Medium High Contrast'
    sc.world=bpy.data.worlds.new('Studio')
    sc.world.use_nodes=True
    ambient=sc.world.node_tree.nodes['Background']
    ambient.inputs[0].default_value=(.75,.78,.84,1)
    ambient.inputs[1].default_value=.26
    dark=name=='dark'
    warm=name=='warm'
    ball,face,bezel,trim,tick=colors
    alloy=surface('Brushed alloy',bezel,.78,.30,.14)
    satin=surface('Index ring',face,.22,.47,.10)
    polished=surface('Diamond cut',bezel,.90,.21)
    liner=surface('Inner race','14171b' if dark else ('5c4531' if warm else '435057'),.36,.45)
    ink=surface('Inlaid indices',tick,.17,.43)
    accent=surface('Anodized accent',trim,.42,.32)
    orb=surface('Ceramic sphere',ball,.33 if dark else .35,.42 if dark else .415,.16)
    bpy.ops.mesh.primitive_uv_sphere_add(segments=192,ring_count=128,radius=2.01,location=(0,0,-.31))
    obj=bpy.context.object
    obj.name='Ball | R201'
    obj.data.materials.append(orb)
    bpy.ops.object.shade_smooth()
    turn('Outer seat',[(254,-3),(254,0),(253,2),(251,4),(248,5),(217,4),(197,-3),(180,-90),(254,-90)],liner)
    turn('Case',[(252,2),(251,4),(249,7),(246,9),(242,10),(219,9),(211,2),(206,-9),(252,-10)],alloy)
    ring('Outer glint',246,249,9.5,7.1,polished)
    ring('Chamfer',241,246,12,9.5,alloy)
    ring('Dial',220,241,12,12,satin)
    marks(ink,accent)
    ring('Inner glint',217,220,10,12,polished)
    ring('Inner bevel',212,217,4,10,alloy)
    ring('Isolation groove',209,212,2,4,liner)
    ring('Trim',206,209,1,2,accent)
    ring('Bearing shadow',195,206,-26,1,liner)
    light('Window',(-4.3,5.3,6.8),5,4,1040,'ffecd5' if warm else 'f5faff')
    light('Strip',(5,2,4),1.3,5,120,'fff7e8' if warm else 'e3efff')
    light('Lower bounce',(1,-5,1.8),6,1.8,76,'ffdbb6' if warm else 'b2fff4')
    light('Left rim',(-6,-2,1.7),1.5,3,55,'fef8ef')
    bpy.ops.object.camera_add(location=(0,0,12))
    camera=bpy.context.object
    camera.data.type='ORTHO'
    camera.data.ortho_scale=5.20
    sc.camera=camera
    sc.render.filepath='//viboard_'+name+'_trackball.png'
    bpy.ops.wm.save_as_mainfile(filepath=str(dest/(name+'.blend')),compress=True)
    bpy.ops.render.render(write_still=True)

for key,colors in {
        'dark':('30363e','34383f','707780','52daca','959aa3'),
        'fresh':('e3e9eb','e0e6eb','d4dade','0b9284','7c8a93'),
        'warm':('e9d7bb','e7dac6','e6ba8c','c25a26','957a62')
    }.items():
    render(key,colors)
