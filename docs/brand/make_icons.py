"""Builds the app icon and TV banner from docs/brand/app-icon-source.png.
Run from the repository root: python3 docs/brand/make_icons.py (needs Pillow and numpy)."""
from PIL import Image, ImageDraw, ImageFont, ImageFilter
import numpy as np
R='app/src/main/res'
SRC=Image.open('docs/brand/app-icon-source.png').convert('RGB')   # 1254 px, black background
CX,CY=627.5,597.5          # centre of the rounded square
SQ=905                     # rounded square width incl. rim (175..1080)
def logo(px):
    """the logo scaled so the rounded square is px wide, as an RGB image of the full source"""
    s=px/SQ; return SRC.resize((round(1254*s),round(1254*s)),Image.LANCZOS),s
def place(canvas,px,cx,cy):
    im,s=logo(px); canvas.paste(im,(round(cx-CX*s),round(cy-CY*s))); return canvas
# 1) adaptive foreground 432 px (108 dp @4x); square 232 px wide stays inside the 66 dp safe circle
fg=place(Image.new('RGB',(432,432),(0,0,0)),232,216,216); fg.save(f'{R}/drawable/ic_logo_fg.png',optimize=True)
# 2) legacy mipmaps (API 24/25): square fills the icon, round version with a circular mask
big=place(Image.new('RGB',(1024,1024),(0,0,0)),860,512,512)
mask=Image.new('L',(4096,4096),0); ImageDraw.Draw(mask).ellipse((0,0,4095,4095),fill=255)
for d,n in [('mdpi',48),('hdpi',72),('xhdpi',96),('xxhdpi',144),('xxxhdpi',192)]:
    sq=big.resize((n,n),Image.LANCZOS); sq.save(f'{R}/mipmap-{d}/ic_launcher.webp',lossless=True)
    rb=place(Image.new('RGB',(1024,1024),(0,0,0)),700,512,512).resize((n,n),Image.LANCZOS).convert('RGBA')
    rb.putalpha(mask.resize((n,n),Image.LANCZOS)); rb.save(f'{R}/mipmap-{d}/ic_launcher_round.webp',lossless=True)
# 3) TV banner 640x360 (320x180 dp @2x)
W,H=640,360
ban=Image.new('RGB',(W,H),(0,0,0))
# faint colour wash so the banner is not flat black
g=np.zeros((H,W,3)); xx=np.linspace(0,1,W)[None,:,None]; yy=np.linspace(0,1,H)[:,None,None]
wash=np.array([20,200,255])*np.exp(-((xx-0.2)**2/0.08+(yy-0.5)**2/0.25))*0.10+np.array([160,40,255])*np.exp(-((xx-1.0)**2/0.15+(yy-1)**2/0.3))*0.08
ban=Image.fromarray(np.clip(wash,0,255).astype('uint8'))
lg,s=logo(236); lgm=Image.fromarray((np.asarray(lg).max(2)>0).astype('uint8')*255)
# paste logo with "lighten" so its black background blends into the wash
lx,ly=round(150-CX*s),round(180-CY*s)
reg=np.asarray(ban.crop((lx,ly,lx+lg.width,ly+lg.height))).astype(int)
mixed=np.maximum(reg,np.asarray(lg).astype(int)[:reg.shape[0],:reg.shape[1]])
ban.paste(Image.fromarray(mixed.astype('uint8')),(lx,ly))
F='app/src/main/res/font/'
d=ImageDraw.Draw(ban)
f1=ImageFont.truetype(F+'inter_extrabold.otf',96); f2=ImageFont.truetype(F+'inter_semibold.otf',33)
d.text((300,108),'IPVIO',font=f1,fill=(255,255,255))
# gradient "STREAM" with letter spacing
tm=Image.new('L',(W,H),0); td=ImageDraw.Draw(tm); x=305
for ch in 'STREAM':
    td.text((x,226),ch,font=f2,fill=255); x+=td.textlength(ch,font=f2)+15
stops=[(0,(43,240,106)),(.35,(18,214,255)),(.65,(76,92,255)),(1,(176,69,240))]
x0,x1=305,x
grad=np.zeros((H,W,3))
t=np.clip((np.arange(W)-x0)/(x1-x0),0,1)
for c in range(3):
    grad[:,:,c]=np.interp(t,[p for p,_ in stops],[col[c] for _,col in stops])[None,:]
ban=Image.composite(Image.fromarray(grad.astype('uint8')),ban,tm)
ban.save(f'{R}/drawable/banner.png',optimize=True)
