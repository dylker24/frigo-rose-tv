"""Actus du vin pour La Cave à Sam : titres, liens et image d'aperçu, écrits dans actus.json."""
import concurrent.futures as cf, datetime as dt, email.utils, html, json, re, sys, urllib.parse, urllib.request
import xml.etree.ElementTree as ET

SUJETS = {
    "À la une": "vin viticulture when:7d",
    "Sud-Ouest": "(vin OR vignoble) (Bergerac OR Pécharmant OR Bordeaux OR Cahors) when:14d",
    "Prix et foires": '"foire aux vins" OR "prix du vin" OR "enchères vin" when:21d',
    "Dégustation": "(vin OR champagne) (dégustation OR sommelier OR millésime) when:14d",
}
VIN = re.compile(r"\b(vins?|vign\w+|viti\w+|vini\w+|champagnes?|crus?|millésimes?|sommeli\w+|cépages?|bouteilles?|caves?|cavistes?|châteaux?|œnolog\w+|raisins?|vendanges?)\b", re.I)
BING = {
    "À la une": ["vin viticulture", "vignerons", "vins de France"],
    "Sud-Ouest": ["vin Bordeaux vignoble", "vin Bergerac Dordogne", "vin Cahors Madiran"],
    "Prix et foires": ["prix du vin", "foire aux vins", "enchères vin"],
    "Dégustation": ["dégustation vin", "sommelier vin", "champagne millésime"],
}
UA = {"User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0 Safari/537.36", "Accept-Language": "fr-FR,fr;q=0.9"}


def lire(url, n=3_000_000):
    return urllib.request.urlopen(urllib.request.Request(url, headers=UA), timeout=20).read(n)


def bing(q):
    """Bing Actualités donne le lien direct du journal, ce qui permet de trouver l'image."""
    url = "https://www.bing.com/news/search?" + urllib.parse.urlencode({"q": q, "format": "rss", "setlang": "fr", "cc": "FR", "mkt": "fr-FR"})
    for it in ET.fromstring(lire(url)).iter("item"):
        d = {e.tag.split("}")[-1]: (e.text or "").strip() for e in it}
        lien = d.get("link", "")
        lien = urllib.parse.parse_qs(urllib.parse.urlparse(lien).query).get("url", [lien])[0]
        yield d.get("title", ""), lien, d.get("Source", ""), d.get("pubDate", ""), d.get("Image", "")


def google(q):
    url = "https://news.google.com/rss/search?" + urllib.parse.urlencode({"q": q, "hl": "fr", "gl": "FR", "ceid": "FR:fr"})
    for it in ET.fromstring(lire(url)).iter("item"):
        src, t = (it.findtext("source") or "").strip(), (it.findtext("title") or "").strip()
        if src and t.endswith(" - " + src):
            t = t[: -len(src) - 3]
        yield t, it.findtext("link") or "", src, it.findtext("pubDate"), ""


def image(x):
    """Image d'aperçu choisie par le journal (og:image), sinon la vignette de Bing."""
    try:
        page = lire(x["u"], 400_000).decode("utf-8", "ignore")
        for m in re.findall(r"<meta[^>]+>", page):
            if re.search(r"""(property|name)=["'](og:image|twitter:image)["']""", m):
                c = re.search(r"""content=["']([^"']+)""", m)
                u = urllib.parse.urljoin(x["u"], html.unescape(c.group(1))) if c else ""
                if u.startswith("https://") and not re.search(r"logo|default|placeholder", u, re.I):
                    x["i"] = u
                    return
    except Exception:
        pass
    v = x.pop("v", "")
    if v:
        x["i"] = html.unescape(v).replace("http://", "https://", 1) + ("&" if "?" in v else "?") + "w=640&h=360&c=14"


items, vus = [], set()
limite = dt.datetime.now(dt.timezone.utc) - dt.timedelta(days=30)


def ajoute(cat, flux, maxi):
    n = 0
    for t, lien, src, date, v in flux:
        lien = lien.replace("http://", "https://", 1)
        cle = re.sub(r"\W+", "", t.lower())[:60]
        if n >= maxi or not lien.startswith("https://") or cle in vus or not VIN.search(t):
            continue
        try:
            d = email.utils.parsedate_to_datetime(date)
        except Exception:
            continue
        if d < limite:
            continue
        vus.add(cle)
        items.append({"t": t, "u": lien, "s": re.sub(r" (via|on) MSN$", "", src) or urllib.parse.urlparse(lien).netloc.removeprefix("www."), "c": cat, "d": int(d.timestamp() * 1000), "v": v})
        n += 1
    return n


for cat in SUJETS:
    n = 0
    for q in BING[cat]:
        try:
            n += ajoute(cat, bing(q), 8)
        except Exception as e:
            print("Échec Bing", q, e)
    print(cat, n)
if len(items) < 15:  # secours seulement : ces liens passent par Google avant d'arriver au journal
    for cat, q in SUJETS.items():
        try:
            ajoute(cat, google(q), 10)
        except Exception as e:
            print("Échec Google", cat, e)
with cf.ThreadPoolExecutor(12) as ex:
    list(ex.map(image, [x for x in items if "news.google.com" not in x["u"]]))
for x in items:
    x.pop("v", None)
print("avec image :", sum("i" in x for x in items), "sur", len(items))
if len(items) < 5:
    sys.exit("Trop peu d'actus, on garde celles d'hier.")
items.sort(key=lambda x: -x["d"])
json.dump({"maj": dt.datetime.now(dt.timezone.utc).isoformat(), "items": items}, open(sys.argv[1], "w"), ensure_ascii=False)
