"""Essai : cherche la photo publique (image d'aperçu) de chaque vin suggéré, pour contrôle à l'oeil."""
import json,re,io,html,unicodedata,urllib.parse,urllib.request,concurrent.futures as cf,xml.etree.ElementTree as ET
from PIL import Image,ImageDraw
UA={"User-Agent":"Mozilla/5.0 (compatible; CaveSam/1.0)","Accept-Language":"fr-FR,fr;q=0.9"}
def get(u,n=3_000_000):return urllib.request.urlopen(urllib.request.Request(u,headers=UA),timeout=20).read(n)
def norm(s):return re.sub(r"[^a-z0-9]+"," ",unicodedata.normalize("NFD",s.lower()).encode("ascii","ignore").decode())
STOP=set("chateau domaine clos de du des da la le les d et e mas l alsace".split())
COL={"rp":"rouge","rr":"rouge","rl":"rouge","bv":"blanc","ba":"blanc","bx":"blanc","ro":"rosé"}
idees=json.load(open("essai/idees.json"));log=[]
def pages(w):
    out=[]
    for q in(f'{w["dom"]} {w["cuv"]} {w["app"].replace(" - "," ")} {COL.get(w["sty"],"")} bouteille acheter',f'{w["dom"]} {w["app"].replace(" - "," ")} vin 75cl prix'):
        try:
            r=ET.fromstring(get("https://www.bing.com/search?"+urllib.parse.urlencode({"q":q,"format":"rss","setlang":"fr","cc":"FR","mkt":"fr-FR","count":20})))
            out+=[(i.findtext("title")or"",i.findtext("link")or"")for i in r.iter("item")]
        except Exception as e:log.append(f"bing {w['dom']} {e}")
    vu=set();return[x for x in out if x[1].startswith("https://")and not(x[1]in vu or vu.add(x[1]))]
def cand(a):
    k,w=a;mots=[m for m in norm(w["dom"]).split()if m not in STOP];appm=[m for m in norm(w["app"]).split()if m not in STOP and len(m)>3];out=[];c=[]
    for t,u in pages(w):
        try:p=get(u,900_000).decode("utf-8","ignore")
        except Exception:continue
        tt=re.search(r"<title[^>]*>(.*?)</title>",p,re.S);tt=html.unescape(tt.group(1)).strip()if tt else t
        n=norm(tt+" "+urllib.parse.unquote(u))
        if not all(m in n for m in mots)or not(all if not mots else any)(m in n for m in appm):continue
        im=[]
        for m in re.findall(r"<meta[^>]+>",p):
            if re.search(r"""(property|name)=["']og:image(:secure_url)?["']""",m):
                x=re.search(r"""content=["']([^"']+)""",m)
                if x:im.append(urllib.parse.urljoin(u,html.unescape(x.group(1))))
        for m in re.findall(r'"@type"\s*:\s*"Product".{0,1500}?"image"\s*:\s*\[?\s*"([^"]+)"',p,re.S):im.append(urllib.parse.urljoin(u,m.replace("\\/","/")))
        for i in dict.fromkeys(im):c.append((tt,u,i))
    vu=set()
    for t,u,i in c:
        i=i.replace("http://","https://",1)
        if i in vu or len(out)>=7 or re.search(r"logo|\.svg|placeholder",i,re.I):continue
        vu.add(i)
        try:im=Image.open(io.BytesIO(get(i)));im.load()
        except Exception:continue
        if min(im.size)<120 or im.width>im.height*1.25:continue
        im=im.convert("RGBA");b=Image.new("RGBA",im.size,"white");b.alpha_composite(im);im=b.convert("RGB");s=im.size;im.thumbnail((170,230));out.append({"t":t[:120],"u":u,"i":i,"s":s,"im":im})
    return k,out
import os;os.makedirs("essai/res",exist_ok=True)
res=dict(cf.ThreadPoolExecutor(8).map(cand,enumerate(idees)))
for part in range(0,len(idees),10):
    W=Image.new("RGB",(150+7*176,10*250),"#ddd");d=ImageDraw.Draw(W)
    for r,k in enumerate(range(part,min(part+10,len(idees)))):
        d.text((4,r*250+20),f"{k}\n{norm(idees[k]['dom'])[:22]}\n{norm(idees[k]['app'])[:22]}\n{idees[k]['sty']}","black")
        for c,x in enumerate(res[k]):W.paste(x["im"],(150+c*176,r*250+14));d.text((150+c*176,r*250),str(c)+" "+urllib.parse.urlparse(x["u"]).netloc.replace("www.","")[:24],"red")
    W.save(f"essai/res/p{part//10}.jpg",quality=80)
for v in res.values():
    for x in v:x.pop("im")
json.dump({"res":res,"log":log},open("essai/res/res.json","w"),ensure_ascii=False)
print({k:len(v)for k,v in res.items()});print(log[:10])
