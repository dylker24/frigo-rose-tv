import json,sys,collections
sys.argv=["x"]
src=open("essai/photos.py").read().split("import os;os.makedirs")[0];exec(src)
err=collections.Counter()
for k in(0,3,6,30,46,64):
    w=idees[k];ps=pages(w);print("##",w["dom"],w["app"],len(ps))
    for t,u in ps[:12]:
        try:p=get(u,900_000).decode("utf-8","ignore");e="ok %d og=%d"%(len(p),"og:image"in p)
        except Exception as x:e=type(x).__name__+" "+str(x)[:50]
        err[e.split(" og")[0][:22]]+=1;print("  ",t[:60],"|",u[:90],"|",e)
    try:
        r=json.loads(get("https://world.openfoodfacts.org/cgi/search.pl?"+urllib.parse.urlencode({"search_terms":(w["dom"]+" "+w["app"]).strip(),"json":1,"page_size":5,"fields":"product_name,brands,image_front_url"})));print("  OFF",r.get("count"),[(p.get("brands"),p.get("product_name"),bool(p.get("image_front_url")))for p in r["products"]][:4])
    except Exception as x:print("  OFF",x)
print(log)
