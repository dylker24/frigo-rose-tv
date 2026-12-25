"""Actus du vin pour La Cave à Sam : titres + liens (flux Google Actualités), écrits dans actus.json."""
import datetime as dt, email.utils, json, re, sys, urllib.parse, urllib.request
import xml.etree.ElementTree as ET

SUJETS = {
    "À la une": "vin viticulture when:7d",
    "Sud-Ouest": "(vin OR vignoble) (Bergerac OR Pécharmant OR Bordeaux OR Cahors) when:14d",
    "Prix et foires": '"foire aux vins" OR "prix du vin" OR "enchères vin" when:21d',
    "Dégustation": "(vin OR champagne) (dégustation OR sommelier OR millésime) when:14d",
}
VIN = re.compile(r"\b(vins?|vign\w+|viti\w+|vini\w+|champagnes?|crus?|millésimes?|sommeli\w+|cépages?|bouteilles?|caves?|cavistes?|châteaux?|œnolog\w+|raisins?|vendanges?)\b", re.I)
items, vus = [], set()
for cat, q in SUJETS.items():
    url = "https://news.google.com/rss/search?" + urllib.parse.urlencode({"q": q, "hl": "fr", "gl": "FR", "ceid": "FR:fr"})
    try:
        req = urllib.request.Request(url, headers={"User-Agent": "Mozilla/5.0"})
        racine = ET.fromstring(urllib.request.urlopen(req, timeout=30).read())
    except Exception as e:
        print("Échec", cat, e)
        continue
    n = 0
    for it in racine.iter("item"):
        src = (it.findtext("source") or "").strip()
        t = (it.findtext("title") or "").strip()
        if src and t.endswith(" - " + src):
            t = t[: -len(src) - 3]
        lien = it.findtext("link") or ""
        cle = re.sub(r"\W+", "", t.lower())[:60]
        if not lien.startswith("https://") or cle in vus or not VIN.search(t):
            continue
        try:
            d = email.utils.parsedate_to_datetime(it.findtext("pubDate"))
        except Exception:
            continue
        vus.add(cle)
        items.append({"t": t, "u": lien, "s": src, "c": cat, "d": int(d.timestamp() * 1000)})
        n += 1
        if n >= 15:
            break
    print(cat, n)
if len(items) < 5:
    sys.exit("Trop peu d'actus, on garde celles d'hier.")
items.sort(key=lambda x: -x["d"])
json.dump({"maj": dt.datetime.now(dt.timezone.utc).isoformat(), "items": items}, open(sys.argv[1], "w"), ensure_ascii=False)
