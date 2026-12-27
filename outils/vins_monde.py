"""Fabrique web/cave-sam/vins-monde.json à partir de X-Wines (100 646 vins, CC0).
Source : de Azambuja, R.X.; Morais, A.J.; Filipe, V. X-Wines: A Wine Dataset for Recommender Systems and Machine Learning.
Big Data Cogn. Comput. 2023, 7, 20. https://doi.org/10.3390/bdcc7010020 — https://github.com/rogerioxavier/X-Wines
Usage : python3 outils/vins_monde.py XWines_Full_100K_wines.csv web/cave-sam/vins-monde.json"""
import csv, html, json, re, sys
PAYS = dict(x.split("=") for x in "France=France|Italy=Italie|United States=États-Unis|Spain=Espagne|Portugal=Portugal|Germany=Allemagne|Australia=Australie|Chile=Chili|Argentina=Argentine|South Africa=Afrique du Sud|Austria=Autriche|Brazil=Brésil|New Zealand=Nouvelle-Zélande|Greece=Grèce|Switzerland=Suisse|Hungary=Hongrie|Romania=Roumanie|Canada=Canada|Israel=Israël|Slovenia=Slovénie|Croatia=Croatie|Moldova=Moldavie|Bulgaria=Bulgarie|Georgia=Géorgie|Uruguay=Uruguay|Lebanon=Liban|Turkey=Turquie|Mexico=Mexique|United Kingdom=Royaume-Uni|Czech Republic=République tchèque|Slovakia=Slovaquie|Luxembourg=Luxembourg|Japan=Japon|China=Chine|India=Inde|Peru=Pérou|Bolivia=Bolivie|Morocco=Maroc|Tunisia=Tunisie|Algeria=Algérie|Cyprus=Chypre|Malta=Malte|Serbia=Serbie|Republic of Macedonia=Macédoine du Nord|Macedonia=Macédoine du Nord|North Macedonia=Macédoine du Nord|Montenegro=Monténégro|Bosnia and Herzegovina=Bosnie-Herzégovine|Ukraine=Ukraine|Russia=Russie|Armenia=Arménie|Belgium=Belgique|Netherlands=Pays-Bas|Denmark=Danemark|Poland=Pologne|Sweden=Suède|Norway=Norvège|Thailand=Thaïlande|Indonesia=Indonésie|Egypt=Égypte|Jordan=Jordanie|Syria=Syrie|Palestine=Palestine|Ethiopia=Éthiopie|Azerbaijan=Azerbaïdjan|Kazakhstan=Kazakhstan|Albania=Albanie|Kosovo=Kosovo|San Marino=Saint-Marin|Venezuela=Venezuela|Colombia=Colombie|Ireland=Irlande|Liechtenstein=Liechtenstein|Vietnam=Viêt Nam|Taiwan=Taïwan|South Korea=Corée du Sud|Belarus=Biélorussie|Myanmar=Birmanie".split("|"))
PLAT = dict(x.split("=") for x in "Poultry=Volaille|Beef=Bœuf|Lamb=Agneau|Game Meat=Gibier|Pork=Porc|Shellfish=Fruits de mer|Veal=Veau|Pasta=Pâtes|Rich Fish=Saumon, thon|Vegetarian=Plats végétariens|Cured Meat=Charcuterie|Spicy Food=Plats épicés|Soft Cheese=Fromages à pâte molle|Maturated Cheese=Fromages affinés|Hard Cheese=Comté, pâtes dures|Lean Fish=Poisson blanc|Appetizer=Apéritif|Aperitif=Apéritif|Snack=Grignotage|Sweet Dessert=Desserts|Dessert=Desserts|Goat Cheese=Fromage de chèvre|Mushrooms=Champignons|Blue Cheese=Fromages bleus|Fruit Dessert=Desserts aux fruits|Fruit=Fruits|Fish=Poisson|Barbecue=Barbecue|Seafood=Fruits de mer|Cheese=Fromage|Mild Cheese=Fromages doux|Salad=Salades|Pizza=Pizza|Chicken=Poulet|Codfish=Morue|Risotto=Risotto|Lasagna=Lasagnes|Cake=Gâteaux|Sushi=Sushi|Sashimi=Sashimi|Chocolate=Chocolat|Meat=Viande|Grilled=Grillades|Duck=Canard|Ham=Jambon|Paella=Paella|Roast=Rôti|Asian Food=Cuisine asiatique|Cold Cuts=Charcuterie".split("|"))
CEP = dict(x.split("=") for x in "Syrah/Shiraz=Syrah|Sauvignon Blanc=Sauvignon|Mourvedre=Mourvèdre|Tinta Roriz=Tempranillo|Aragonez=Tempranillo|Glera/Prosecco=Glera|Carmenère=Carménère|Chenin Blanc=Chenin|Garnacha=Grenache|Carignan/Cariñena=Carignan|Pinot Meunier=Meunier|Gewürztraminer=Gewurztraminer|Spätburgunder=Pinot Noir|Gamay Noir=Gamay|Pinot Grigio=Pinot Gris|Grauburgunder=Pinot Gris|Weissburgunder=Pinot Blanc|Muscat/Moscato=Muscat|Muscat Blanc=Muscat|Grenache Blanc=Grenache blanc".split("|"))
REG = dict(x.split("=") for x in "Toscana=Toscane|Piemonte=Piémont|Sicilia=Sicile|Terre Siciliane=Sicile, Terre Siciliane|Puglia=Pouilles|Veneto=Vénétie|Lombardia=Lombardie|Sardegna=Sardaigne|Campania=Campanie|Umbria=Ombrie|Abruzzo=Abruzzes|Marche=Marches|California=Californie|Catalunya=Catalogne|Castilla y León=Castille-et-León|Castilla=Castille|Navarra=Navarre|Mosel=Moselle|Pfalz=Palatinat|Rheinhessen=Hesse rhénane|Loire Valley=Vallée de la Loire|Rhone Valley=Vallée du Rhône|Southern Rhône=Rhône méridional|Northern Rhône=Rhône septentrional|South West France=Sud-Ouest|Lisboa=Lisbonne|South Eastern Australia=Sud-est de l'Australie|South Australia=Australie-Méridionale|Central Valley (CL)=Vallée centrale|Südtirol-Alto Adige=Haut-Adige|Muscadet-Sevre et Maine=Muscadet Sèvre-et-Maine".split("|"))
TYPE = {"Red": "R", "White": "B", "Rosé": "O", "Sparkling": "S", "Dessert": "D", "Dessert/Port": "P"}
CORPS = {"Very light-bodied": 1, "Light-bodied": 2, "Medium-bodied": 3, "Full-bodied": 4, "Very full-bodied": 5}
B36 = "0123456789abcdefghijklmnopqrstuvwxyz"
def b36(n):
    s = ""
    while True:
        n, r = divmod(n, 36); s = B36[r] + s
        if not n: return s
class Dico(dict):
    def __missing__(self, k): self[k] = len(self); return self[k]
P, R, W, G, H = (Dico() for _ in range(5)); L = []; nt = set()
net = lambda s: re.sub(r"\s+", " ", html.unescape(s)).replace("\t", " ").strip()
liste = lambda s: re.findall(r"'([^']+)'|\"([^\"]+)\"", s)
for r in csv.DictReader(open(sys.argv[1], encoding="utf-8-sig")):
    if r["Country"] not in PAYS: nt.add(r["Country"])
    g = list(dict.fromkeys(CEP.get(x, x) for x in (net(a or b) for a, b in liste(r["Grapes"]))))[:5]
    h = list(dict.fromkeys(PLAT[x] for x in (a or b for a, b in liste(r["Harmonize"])) if x in PLAT))[:7]
    y = [int(x) for x in re.findall(r"\b(?:19|20)\d\d\b", r["Vintages"])]
    L.append((net(r["WineryName"]), net(r["WineName"]), "\t".join([net(r["WineName"]), b36(W[net(r["WineryName"])]), b36(R[REG[net(r["RegionName"])] + "|" + net(r["RegionName"]) if net(r["RegionName"]) in REG else net(r["RegionName"])]), b36(P[PAYS.get(r["Country"], r["Country"])]), TYPE[r["Type"]] + str(CORPS.get(r["Body"], 3)) + {"High": "h", "Low": "l"}.get(r["Acidity"], "m"), ".".join(b36(G[x]) for x in g), ".".join(b36(H[x]) for x in h), str(float(r["ABV"] or 0)).removesuffix(".0"), str(min(y)) if y else "", str(max(y)) if y else "", str(len(y))])))
L.sort(key=lambda x: (x[0].lower(), x[1].lower()))
json.dump({"P": list(P), "R": list(R), "W": list(W), "G": list(G), "H": list(H), "V": "\n".join(x[2] for x in L)}, open(sys.argv[2], "w", encoding="utf-8"), ensure_ascii=False, separators=(",", ":"))
print(len(L), "vins", len(P), "pays", len(R), "régions", len(W), "domaines ; pays non traduits :", nt)
