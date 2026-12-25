"""Essai : vins ayant une photo dans Open Food Facts (base ouverte), rangés par appellation, pour contrôle à l'oeil."""
import json,re,io,os,time,unicodedata,urllib.parse,urllib.request,concurrent.futures as cf
from PIL import Image,ImageDraw,ImageOps
UA={"User-Agent":"LaCaveASam/1.0 (appli perso, github.com/dylker24/frigo-rose-tv)"}
def get(u):return urllib.request.urlopen(urllib.request.Request(u,headers=UA),timeout=60).read()
def norm(s):return " "+re.sub(r"\s+"," ",re.sub(r"[^a-z0-9]+"," ",unicodedata.normalize("NFD",(s or"").lower()).encode("ascii","ignore").decode())).replace(" st "," saint ").strip()+" "
P=[];rate=0
for page in range(1,71):
    u="https://world.openfoodfacts.org/api/v2/search?"+urllib.parse.urlencode({"categories_tags":"en:wines","countries_tags":"en:france","sort_by":"unique_scans_n","page_size":100,"page":page,"fields":"code,product_name,product_name_fr,brands,quantity,image_front_url,unique_scans_n,categories_tags"})
    for e in range(4):
        try:r=json.loads(get(u))["products"];break
        except Exception as x:r=None;print(page,x);time.sleep(12)
    if r is None:
        rate+=1
        if rate>4:break
        continue
    P+=r
    if len(r)<100:break
    time.sleep(6.5)
print("produits",len(P),"avec photo",sum(bool(p.get("image_front_url"))for p in P))
D=json.load(open("essai/idees.json"));os.makedirs("essai/res",exist_ok=True)
P=[p for p in P if p.get("image_front_url")]
for p in P:p["n"]=norm((p.get("brands")or"")+" "+(p.get("product_name_fr")or p.get("product_name")or""))
A=sorted([(norm(a).replace(" d alsace "," "),a)for a in D["a"]],key=lambda x:-len(x[0]))
G={}
for p in P:
    a=next((a for n,a in A if n in p["n"]),None)
    if a:G.setdefault(a,[]).append(p)
STOP=set("chateau domaine clos de du des da la le les d et e mas l".split())
for i in D["i"]:
    m=[x for x in norm(i["dom"]).split()if x not in STOP]
    for p in G.get(i["app"],[]):
        if all(f" {x} "in p["n"]for x in m):p["top"]=1
C={a:sorted(l,key=lambda p:(-p.get("top",0),-(p.get("unique_scans_n")or 0)))[:12]for a,l in G.items()}
def dl(p):
    try:im=ImageOps.exif_transpose(Image.open(io.BytesIO(get(p["image_front_url"])))).convert("RGB")
    except Exception:return
    p["s"]=im.size
    if im.width<=im.height*1.05:im.thumbnail((118,200));p["im"]=im
with cf.ThreadPoolExecutor(6)as ex:list(ex.map(dl,[p for l in C.values()for p in l]))
K=[a for a in D["a"]if a in C];out={}
for part in range(0,len(K),9):
    W=Image.new("RGB",(130+12*124,9*222),"#ddd");d=ImageDraw.Draw(W)
    for r,a in enumerate(K[part:part+9]):
        l=[p for p in C[a]if"im"in p];out[a]=[{k:p.get(k)for k in("code","product_name_fr","product_name","brands","image_front_url","quantity","unique_scans_n","top")}for p in l]
        d.text((3,r*222+20),norm(a).strip().replace(" ","\n")[:60],"black")
        for c,p in enumerate(l):W.paste(p["im"],(130+c*124,r*222+14));d.text((130+c*124,r*222),f"{c}{'*'if p.get('top')else''} "+norm(p.get("brands")or p["n"]).strip()[:17],"red")
    W.save(f"essai/res/p{part//9:02}.jpg",quality=80)
json.dump(out,open("essai/res/off.json","w"),ensure_ascii=False)
print("appellations",len(K),"idées trouvées",sum(any(p.get("top")for p in l)for l in C.values()))
