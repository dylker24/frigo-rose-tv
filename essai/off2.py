import json,re,io,os,time,unicodedata,urllib.parse,urllib.request
from PIL import Image,ImageDraw,ImageOps
UA={"User-Agent":"LaCaveASam/1.0 (appli perso, github.com/dylker24/frigo-rose-tv)"}
def get(u):return urllib.request.urlopen(urllib.request.Request(u,headers=UA),timeout=20).read()
def norm(s):return " "+re.sub(r"\s+"," ",re.sub(r"[^a-z0-9]+"," ",unicodedata.normalize("NFD",(s or"").lower()).encode("ascii","ignore").decode())).replace(" st "," saint ").strip()+" "
D=json.load(open("essai/passe2.json"));os.makedirs("essai/res/ph",exist_ok=True)
def image(code,u):
    f=f"essai/res/ph/{code}.jpg"
    if os.path.exists(f):return Image.open(f)
    try:im=ImageOps.exif_transpose(Image.open(io.BytesIO(get(u)))).convert("RGB")
    except Exception as e:print("image",code,e);return
    im.thumbnail((420,520));im.save(f,quality=80);time.sleep(.3);return im
for s in D["sel"]:image(s["code"],s["u"])
def ph(p):
    """adresse de la photo de face à partir de la fiche (règle publique d'Open Food Facts)"""
    c=p["code"].zfill(13);im=p.get("images")or{};k=next((k for k in("front_fr","front_en","front")if k in im),None)or next((k for k in im if k.startswith("front")),None)
    return k and f"https://images.openfoodfacts.org/images/products/{c[:3]}/{c[3:6]}/{c[6:9]}/{c[9:]}/{k}.{im[k].get('rev')}.400.jpg"
out={};T0=time.time()
for a in D["manque"]:
    q=a.replace(" d'Alsace","").replace(" - "," ")
    if time.time()-T0>520:print("temps écoulé avant",a);break
    u="https://search.openfoodfacts.org/search?"+urllib.parse.urlencode({"q":'"'+q+'"',"langs":"fr,en","page_size":50})
    r=None
    for e in range(2):
        try:r=json.loads(get(u))["hits"];break
        except urllib.error.HTTPError as x:print(a,x.code,x.read()[:300],flush=True);time.sleep(3)
        except Exception as x:print(a,x,flush=True);time.sleep(5)
    for p in r or[]:
        plat=lambda v:v if isinstance(v,str)else" ".join(plat(x)for x in(v.values()if isinstance(v,dict)else v)if x)if v else""
        p["product_name"]=" ".join(dict.fromkeys(plat(v)for k,v in p.items()if k.startswith("product_name")and v));p["product_name_fr"]=""
        p["brands"]=re.sub(r"\bxx:","",plat(p.get("brands")))
        if isinstance(p.get("brands"),list):p["brands"]=", ".join(p["brands"])
        p["image_front_url"]=p.get("image_front_url")or p.get("image_url")or ph(p)
    if r and a==D["manque"][0]:print(json.dumps({k:v for k,v in r[0].items()if"name"in k or"image"in k or k in("brands","code")},ensure_ascii=False)[:2500])
    l=[p for p in r or[]if any(re.search("wine|vin",c)for c in (p.get("categories_tags")or p.get("categories")or[]))and p.get("image_front_url")and norm(q)in norm((p.get("brands")or"")+" "+(p.get("product_name_fr")or p.get("product_name")or""))]
    out[a]=[]
    for p in l:
        if len(out[a])>=6:break
        im=image(p["code"],p["image_front_url"])
        if im and im.width<=im.height*1.05:out[a].append(p)
    print(a,len(r or[]),len(out[a]),flush=True);time.sleep(2)
K=[a for a in out if out[a]]
for part in range(0,len(K),9):
    W=Image.new("RGB",(130+9*150,9*222),"#ddd");d=ImageDraw.Draw(W)
    for r,a in enumerate(K[part:part+9]):
        d.text((3,r*222+20),norm(a).strip().replace(" ","\n")[:60],"black")
        for c,p in enumerate(out[a]):
            im=Image.open(f"essai/res/ph/{p['code']}.jpg");im.thumbnail((144,204));W.paste(im,(130+c*150,r*222+14));d.text((130+c*150,r*222),f"{c} "+norm(p.get("brands")or"").strip()[:20],"red")
    W.save(f"essai/res/r{part//9:02}.jpg",quality=82)
json.dump(out,open("essai/res/off3.json","w"),ensure_ascii=False)
