from PIL import Image, ImageDraw
import os
BASE = os.path.join(os.path.dirname(__file__), '..', 'src/main/resources/assets/trollhunters/textures')
T=(0,0,0,0)
NAVY=(24,42,98,255); NAVY_D=(12,22,60,255); NAVY_L=(40,70,150,255)
SILV=(196,207,225,255); SILV_D=(130,146,176,255); SILV_L=(238,244,253,255)
CY=(111,232,255,255); CY2=(60,185,255,255)

def put(img,x,y,c):
    if 0<=x<img.width and 0<=y<img.height: img.putpixel((x,y),c)
def fillr(img,x,y,w,h,c):
    for i in range(x,x+w):
        for j in range(y,y+h): put(img,i,j,c)
def hline(img,x,y,l,c): fillr(img,x,y,l,1,c)
def vline(img,x,y,l,c): fillr(img,x,y,1,l,c)
def outline(img,x,y,w,h,c):
    hline(img,x,y,w,c); hline(img,x,y+h-1,w,c); vline(img,x,y,h,c); vline(img,x+w-1,y,h,c)
def faces(x,y,w,h,d):
    return {'top':(x+d,y,w,d),'bottom':(x+d+w,y,w,d),'right':(x,y+d,d,h),
            'front':(x+d,y+d,w,h),'left':(x+d+w,y+d,d,h),'back':(x+2*d+w,y+d,w,h)}
def box(img,x,y,w,h,d,base,rim,rows=None,topc=SILV,botc=SILV_D):
    r0,r1=rows if rows else (0,h)
    F=faces(x,y,w,h,d)
    for n,(fx,fy,fw,fh) in F.items():
        if n=='top':
            if r0>0: continue
            fillr(img,fx,fy,fw,fh,topc); outline(img,fx,fy,fw,fh,rim)
        elif n=='bottom':
            if r1<h: continue
            fillr(img,fx,fy,fw,fh,botc); outline(img,fx,fy,fw,fh,rim)
        else:
            yy=fy+r0; hh=r1-r0
            fillr(img,fx,yy,fw,hh,base); outline(img,fx,yy,fw,hh,rim)
    return F

def layer1():
    im=Image.new('RGBA',(64,64),T)
    # --- casco
    F=box(im,0,0,8,8,8,NAVY,SILV)
    fx,fy,_,_=F['front']
    hline(im,fx,fy+2,8,SILV_L); fillr(im,fx+1,fy+3,6,2,NAVY_D)
    fillr(im,fx+1,fy+3,2,1,CY); fillr(im,fx+5,fy+3,2,1,CY)
    fillr(im,fx,fy+5,2,3,SILV); fillr(im,fx+6,fy+5,2,3,SILV); hline(im,fx+2,fy+7,4,SILV_D)
    for n in('right','left'):
        sx,sy,sw,sh=F[n]; hline(im,sx+1,sy+4,sw-2,CY); hline(im,sx,sy+1,sw,SILV_L)
    bx,by,_,_=F['back']; vline(im,bx+3,by+1,6,CY); vline(im,bx+4,by+1,6,CY)
    # cresta del casco
    box(im,26,32,1,3,10,SILV,SILV_D,topc=CY)
    # --- peto
    F=box(im,16,16,8,12,4,NAVY,SILV)
    fx,fy,_,_=F['front']
    hline(im,fx+1,fy,6,SILV_L); hline(im,fx+1,fy+1,6,SILV)
    for i in range(4):
        put(im,fx+i,fy+2+i,SILV); put(im,fx+7-i,fy+2+i,SILV)
        put(im,fx+i+1,fy+2+i,CY); put(im,fx+6-i,fy+2+i,CY)
    vline(im,fx+3,fy+6,3,NAVY_L); vline(im,fx+4,fy+6,3,NAVY_L)
    hline(im,fx,fy+9,8,SILV); hline(im,fx,fy+10,8,SILV_D); fillr(im,fx+3,fy+9,2,1,CY)
    bx,by,_,_=F['back']
    vline(im,bx+3,by+2,8,CY); vline(im,bx+4,by+2,8,CY); hline(im,bx,by+9,8,SILV)
    # --- brazos / guanteletes (el izquierdo se refleja solo)
    F=box(im,40,16,4,12,4,NAVY,SILV)
    for n in('right','front','left','back'):
        sx,sy,sw,sh=F[n]
        hline(im,sx,sy,sw,SILV); hline(im,sx,sy+3,sw,CY2)
        fillr(im,sx,sy+7,sw,5,SILV); hline(im,sx,sy+7,sw,CY); hline(im,sx,sy+11,sw,SILV_D)
        vline(im,sx+sw//2,sy+8,3,NAVY_L)
    # --- hombreras (en 0,32)
    F=box(im,0,32,6,3,7,SILV,SILV_D,topc=SILV_L,botc=NAVY_D)
    fx,fy,fw,fh=F['front']; hline(im,fx,fy+1,fw,CY)
    for n in('right','left','back'):
        sx,sy,sw,sh=F[n]; hline(im,sx+1,sy+1,sw-2,CY2)
    tx,ty,tw,th=F['top']
    for i in range(min(tw,th)): put(im,tx+i,ty+i,CY2)
    # --- gema y placa pectoral
    box(im,48,32,3,3,1,CY,CY2,topc=CY,botc=CY2)
    F=box(im,0,56,7,5,1,NAVY_L,SILV,topc=SILV,botc=SILV)
    fx,fy,fw,fh=F['front']; hline(im,fx+1,fy+2,fw-2,CY2)
    # --- botas (parte baja de la pierna)
    F=box(im,0,16,4,12,4,NAVY,SILV,rows=(6,12),botc=NAVY_D)
    for n in('right','front','left','back'):
        sx,sy,sw,sh=F[n]
        hline(im,sx,sy+6,sw,SILV_L); hline(im,sx,sy+7,sw,CY)
        fillr(im,sx,sy+9,sw,3,SILV); hline(im,sx,sy+11,sw,SILV_D)
    return im

def layer2():
    im=Image.new('RGBA',(64,64),T)
    F=box(im,16,16,8,12,4,NAVY,SILV,rows=(8,12),topc=T,botc=NAVY_D)
    fx,fy,_,_=F['front']
    hline(im,fx,fy+8,8,SILV_L); hline(im,fx,fy+9,8,SILV); fillr(im,fx+3,fy+9,2,1,CY)
    for i in range(4): put(im,fx+i,fy+10+(i%2),NAVY_L)
    F=box(im,0,16,4,12,4,NAVY,SILV,topc=NAVY_D,botc=NAVY_D)
    for n in('right','front','left','back'):
        sx,sy,sw,sh=F[n]
        hline(im,sx,sy,sw,SILV)
        fillr(im,sx,sy+4,sw,3,SILV); hline(im,sx,sy+5,sw,CY)
        vline(im,sx+sw//2,sy+8,3,CY2); hline(im,sx,sy+11,sw,SILV_D)
    return im

def glow(src):
    g=Image.new('RGBA',src.size,T)
    for x in range(src.width):
        for y in range(src.height):
            if src.getpixel((x,y)) in (CY,CY2): g.putpixel((x,y),src.getpixel((x,y)))
    return g

def save(img,path): img.save(os.path.join(BASE,path))

l1=layer1(); l2=layer2()
save(l1,'models/armor/trollhunter_layer_1.png'); save(l2,'models/armor/trollhunter_layer_2.png')
save(glow(l1),'models/armor/trollhunter_glow_1.png'); save(glow(l2),'models/armor/trollhunter_glow_2.png')

# ---- Amuleto de Merlín (16x16)
a=Image.new('RGBA',(16,16),T); d=ImageDraw.Draw(a)
for p in [(7,0),(8,0),(6,1),(9,1),(5,2),(10,2)]: put(a,*p,SILV_D)
d.ellipse([1,3,14,15],fill=SILV_D); d.ellipse([2,4,13,14],fill=SILV); d.ellipse([3,5,12,13],fill=NAVY_D)
for x,y in [(8,2),(8,3),(1,9),(14,9),(8,15)]: put(a,x,y,SILV_L)
for x,y in [(7,6),(8,6),(6,7),(9,7),(5,8),(10,8),(6,9),(9,9),(7,10),(8,10)]: put(a,x,y,CY2)
fillr(a,7,7,2,3,CY); put(a,7,7,(255,255,255,255))
for x,y in [(7,4),(8,4),(7,12),(8,12),(4,8),(11,8)]: put(a,x,y,SILV_L)
save(a,'item/amulet_of_merlin.png')

# ---- Espada del Cazatroles (16x16)
s=Image.new('RGBA',(16,16),T)
for i in range(9):
    put(s,14-i,1+i,SILV_L); put(s,13-i,1+i,SILV_D); put(s,14-i,2+i,SILV_D)
    put(s,13-i,2+i,CY2) if i%2==0 else None
put(s,15,0,SILV_L); put(s,15,1,SILV_D)
for p in [(3,8),(4,9),(5,10),(6,11),(7,12)]: put(s,*p,SILV)
for p in [(2,8),(3,9),(7,13),(8,12)]: put(s,*p,SILV_D)
put(s,5,10,CY); put(s,4,10,NAVY_L); put(s,5,9,NAVY_L)
for p in [(4,11),(3,12),(2,13)]: put(s,*p,NAVY)
for p in [(5,11),(4,12),(3,13)]: put(s,*p,NAVY_D)
put(s,1,14,CY); put(s,0,15,SILV_D); put(s,1,15,SILV); put(s,0,14,SILV)
save(s,'item/trollhunter_sword.png')

# ---- Iconos de armadura (16x16)
def icon(name,fn):
    im=Image.new('RGBA',(16,16),T); fn(im); save(im,f'item/{name}.png')
def helmet(im):
    fillr(im,3,2,10,9,NAVY); hline(im,4,1,8,NAVY); outline(im,3,2,10,9,SILV)
    fillr(im,7,0,2,6,SILV); fillr(im,4,7,8,3,NAVY_D); put(im,5,8,CY); put(im,6,8,CY); put(im,9,8,CY); put(im,10,8,CY)
    fillr(im,3,10,2,4,SILV_D); fillr(im,11,10,2,4,SILV_D); hline(im,3,2,10,SILV_L)
def chest(im):
    fillr(im,4,3,8,10,NAVY); outline(im,4,3,8,10,SILV)
    fillr(im,1,2,4,4,SILV); fillr(im,11,2,4,4,SILV); hline(im,1,3,4,CY); hline(im,11,3,4,CY)
    fillr(im,0,6,3,5,NAVY); fillr(im,13,6,3,5,NAVY); fillr(im,0,9,3,3,SILV_D); fillr(im,13,9,3,3,SILV_D)
    fillr(im,6,2,4,2,T); fillr(im,7,6,2,3,CY); hline(im,4,11,8,SILV)
def legs(im):
    fillr(im,3,1,10,4,NAVY); outline(im,3,1,10,4,SILV); hline(im,3,3,10,SILV_D); put(im,7,3,CY); put(im,8,3,CY)
    fillr(im,3,5,4,10,NAVY); fillr(im,9,5,4,10,NAVY); outline(im,3,5,4,10,SILV); outline(im,9,5,4,10,SILV)
    fillr(im,4,8,2,2,SILV); fillr(im,10,8,2,2,SILV); vline(im,4,10,4,CY2); vline(im,10,10,4,CY2)
def boots(im):
    for ox in (1,9):
        fillr(im,ox+1,3,4,8,NAVY); fillr(im,ox,10,6,4,NAVY); outline(im,ox,10,6,4,SILV)
        hline(im,ox+1,5,4,CY); hline(im,ox,13,6,SILV_D); fillr(im,ox+1,3,4,1,SILV)
icon('trollhunter_helmet',helmet); icon('trollhunter_chestplate',chest)
icon('trollhunter_leggings',legs); icon('trollhunter_boots',boots)

# ---- Icono del slot vacío del amuleto
e=Image.new('RGBA',(16,16),T); d=ImageDraw.Draw(e)
g=(120,130,150,255)
d.ellipse([2,3,13,14],outline=g); d.ellipse([4,5,11,12],outline=g); put(e,7,1,g); put(e,8,1,g); put(e,6,2,g); put(e,9,2,g)
fillr(e,7,8,2,2,g)
save(e,'slot/empty_amulet_slot.png')
print('texturas ok')
