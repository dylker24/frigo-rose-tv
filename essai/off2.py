import json,re,io,os,time,unicodedata,urllib.parse,urllib.request
from PIL import Image,ImageDraw,ImageOps
UA={"User-Agent":"LaCaveASam/1.0 (appli perso, github.com/dylker24/frigo-rose-tv)"}
def get(u):return urllib.request.urlopen(urllib.request.Request(u,headers=UA),timeout=60).read()
def norm(s):return " "+re.sub(r"\s+"," ",re.sub(r"[^a-z0-9]+"," ",unicodedata.normalize("NFD",(s or"").lower()).encode("ascii","ignore").decode())).replace(" st "," saint ").strip()+" "
D=json.load(open("essai/passe2.json"));os.makedirs("essai/res/ph",exist_ok=True)
def image(code,u):
    f=f"essai/res/ph/{code}.jpg"
    if os.path.exists(f):return Image.open(f)
    try:im=ImageOps.exif_transpose(Image.open(io.BytesIO(get(u)))).convert("RGB")
    except Exception as e:print("image",code,e);return
    im.thumbnail((420,520));im.save(f,quality=80);time.sleep(.3);return im
for s in D["sel"]:image(s["code"],s["u"])
out={}
for a in D["manque"]:
    q=a.replace(" d'Alsace","").replace(" - "," ")
    u="https://world.openfoodfacts.org/cgi/search.pl?"+urllib.parse.urlencode({"search_terms":q,"tagtype_0":"categories","tag_contains_0":"contains","tag_0":"wines","sort_by":"unique_scans_n","json":1,"page_size":40,"fields":"code,product_name,product_name_fr,brands,image_front_url,unique_scans_n"})
    r=None
    for e in range(4):
        try:r=json.loads(get(u))["products"];break
        except Exception as x:print(a,x);time.sleep(30)
    l=[p for p in r or[]if p.get("image_front_url")and norm(q)in norm((p.get("brands")or"")+" "+(p.get("product_name_fr")or p.get("product_name")or""))]
    out[a]=[]
    for p in l:
        if len(out[a])>=9:break
        im=image(p["code"],p["image_front_url"])
        if im and im.width<=im.height*1.05:out[a].append(p)
    print(a,len(r or[]),len(out[a]),flush=True);time.sleep(8)
K=[a for a in out if out[a]]
for part in range(0,len(K),9):
    W=Image.new("RGB",(130+9*150,9*222),"#ddd");d=ImageDraw.Draw(W)
    for r,a in enumerate(K[part:part+9]):
        d.text((3,r*222+20),norm(a).strip().replace(" ","\n")[:60],"black")
        for c,p in enumerate(out[a]):
            im=Image.open(f"essai/res/ph/{p['code']}.jpg");im.thumbnail((144,204));W.paste(im,(130+c*150,r*222+14));d.text((130+c*150,r*222),f"{c} "+norm(p.get("brands")or"").strip()[:20],"red")
    W.save(f"essai/res/q{part//9:02}.jpg",quality=82)
json.dump(out,open("essai/res/off2.json","w"),ensure_ascii=False)
