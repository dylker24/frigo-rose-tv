/* Repères de La Cave à Sam. Prix = fourchette indicative en magasin/caviste pour une cuvée classique de 75 cl.
   Appellation | région | styles | cépages | prix bas | prix haut | fin de jeunesse | début d'apogée | fin d'apogée (en années) */
const STYLES={
 rp:{n:"Rouge puissant",c:"Rouge",t:"16 à 18 °C",k:"Carafe 1 à 2 h avant s'il est jeune."},
 rr:{n:"Rouge rond",c:"Rouge",t:"15 à 17 °C",k:"Ouvre-le 30 min avant."},
 rl:{n:"Rouge léger",c:"Rouge",t:"13 à 15 °C",k:"Un quart d'heure au frigo avant de servir."},
 bv:{n:"Blanc sec et vif",c:"Blanc",t:"8 à 10 °C",k:"Sors-le du frigo au dernier moment."},
 ba:{n:"Blanc ample",c:"Blanc",t:"11 à 13 °C",k:"Pas trop froid, sinon il se ferme."},
 bx:{n:"Blanc aromatique",c:"Blanc",t:"9 à 11 °C",k:"Un verre un peu large pour les arômes."},
 mo:{n:"Moelleux ou liquoreux",c:"Moelleux",t:"8 à 10 °C",k:"De petits verres suffisent."},
 ro:{n:"Rosé",c:"Rosé",t:"8 à 11 °C",k:"À boire dans ses deux ans, en général."},
 bu:{n:"Bulles",c:"Bulles",t:"7 à 9 °C",k:"Au seau à glace, pas au congélateur."},
 vd:{n:"Vin doux naturel",c:"Muté",t:"12 à 15 °C",k:"Se garde quelques semaines une fois ouvert."}};
const APPS=`Pécharmant|Sud-Ouest|rp|Merlot, Cabernet Sauvignon, Cabernet Franc, Malbec|9|18|2|5|10
Bergerac|Sud-Ouest|rr,bv,ro|Merlot, Cabernet Sauvignon, Cabernet Franc|5|11|1|2|5
Côtes de Bergerac|Sud-Ouest|rp,mo|Merlot, Cabernet Sauvignon, Cabernet Franc, Malbec|7|15|2|4|8
Monbazillac|Sud-Ouest|mo|Sémillon, Sauvignon, Muscadelle|9|20|2|6|20
Montravel|Sud-Ouest|bv,rp|Sémillon, Sauvignon, Merlot|7|14|1|3|7
Rosette|Sud-Ouest|mo|Sémillon, Sauvignon, Muscadelle|7|12|1|2|6
Saussignac|Sud-Ouest|mo|Sémillon, Sauvignon, Muscadelle|12|25|2|6|18
Cahors|Sud-Ouest|rp|Malbec, Merlot, Tannat|7|18|3|6|14
Madiran|Sud-Ouest|rp|Tannat, Cabernet Franc, Cabernet Sauvignon|8|20|4|7|16
Buzet|Sud-Ouest|rr,ro|Merlot, Cabernet Sauvignon, Cabernet Franc|6|12|1|3|7
Côtes de Duras|Sud-Ouest|rr,bv|Merlot, Cabernet Sauvignon, Sauvignon|5|10|1|2|5
Fronton|Sud-Ouest|rr,ro|Négrette, Syrah, Cabernet Franc|6|11|1|2|6
Gaillac|Sud-Ouest|rr,bv,mo,bu|Duras, Braucol, Syrah, Mauzac|6|13|1|3|6
Irouléguy|Sud-Ouest|rp,ba,ro|Tannat, Cabernet Franc, Cabernet Sauvignon|12|22|3|5|10
Jurançon|Sud-Ouest|mo|Petit Manseng, Gros Manseng|11|25|2|5|15
Jurançon sec|Sud-Ouest|ba|Gros Manseng, Petit Manseng|10|20|1|3|8
Pacherenc du Vic-Bilh|Sud-Ouest|mo,ba|Petit Manseng, Petit Courbu|10|20|2|4|12
Marcillac|Sud-Ouest|rl|Fer Servadou|8|14|1|2|5
Côtes de Gascogne|Sud-Ouest|bv,bx,ro|Colombard, Ugni Blanc, Gros Manseng|5|9|0|1|3
Bordeaux|Bordeaux|rr,bv,ro|Merlot, Cabernet Sauvignon, Cabernet Franc|5|10|1|2|5
Bordeaux Supérieur|Bordeaux|rr|Merlot, Cabernet Sauvignon, Cabernet Franc|6|13|2|3|7
Côtes de Bourg|Bordeaux|rr|Merlot, Cabernet Sauvignon, Malbec|7|15|2|4|9
Blaye - Côtes de Bordeaux|Bordeaux|rr,bv|Merlot, Cabernet Sauvignon|6|13|2|3|7
Castillon - Côtes de Bordeaux|Bordeaux|rr|Merlot, Cabernet Franc|8|16|2|4|9
Francs - Côtes de Bordeaux|Bordeaux|rr|Merlot, Cabernet Franc|8|15|2|4|8
Cadillac - Côtes de Bordeaux|Bordeaux|rr|Merlot, Cabernet Sauvignon|7|13|2|3|7
Fronsac|Bordeaux|rp|Merlot, Cabernet Franc|9|18|3|5|12
Canon-Fronsac|Bordeaux|rp|Merlot, Cabernet Franc|11|20|3|6|13
Saint-Émilion|Bordeaux|rp|Merlot, Cabernet Franc|14|28|3|6|12
Saint-Émilion Grand Cru|Bordeaux|rp|Merlot, Cabernet Franc|20|45|4|8|18
Lussac - Saint-Émilion|Bordeaux|rr|Merlot, Cabernet Franc, Cabernet Sauvignon|9|16|2|4|9
Montagne - Saint-Émilion|Bordeaux|rr|Merlot, Cabernet Franc, Cabernet Sauvignon|9|17|2|4|10
Puisseguin - Saint-Émilion|Bordeaux|rr|Merlot, Cabernet Franc|9|16|2|4|9
Saint-Georges - Saint-Émilion|Bordeaux|rr|Merlot, Cabernet Franc|10|18|2|5|10
Pomerol|Bordeaux|rp|Merlot, Cabernet Franc|30|65|4|8|20
Lalande-de-Pomerol|Bordeaux|rr|Merlot, Cabernet Franc|14|25|3|5|12
Médoc|Bordeaux|rp|Cabernet Sauvignon, Merlot|9|18|3|5|12
Haut-Médoc|Bordeaux|rp|Cabernet Sauvignon, Merlot|12|24|3|6|14
Moulis|Bordeaux|rp|Cabernet Sauvignon, Merlot|18|35|4|8|18
Listrac-Médoc|Bordeaux|rp|Merlot, Cabernet Sauvignon|14|26|4|7|15
Margaux|Bordeaux|rp|Cabernet Sauvignon, Merlot, Petit Verdot|28|60|5|10|22
Saint-Julien|Bordeaux|rp|Cabernet Sauvignon, Merlot|30|65|5|10|24
Pauillac|Bordeaux|rp|Cabernet Sauvignon, Merlot|32|75|6|12|28
Saint-Estèphe|Bordeaux|rp|Cabernet Sauvignon, Merlot|22|50|5|10|22
Graves|Bordeaux|rr,bv|Merlot, Cabernet Sauvignon, Sémillon|10|18|2|4|10
Pessac-Léognan|Bordeaux|rp,ba|Cabernet Sauvignon, Merlot, Sauvignon|22|48|4|8|18
Sauternes|Bordeaux|mo|Sémillon, Sauvignon|22|48|4|10|30
Barsac|Bordeaux|mo|Sémillon, Sauvignon|20|42|4|9|25
Loupiac|Bordeaux|mo|Sémillon, Sauvignon|10|18|2|5|15
Entre-deux-Mers|Bordeaux|bv|Sauvignon, Sémillon, Muscadelle|5|10|0|1|3
Bourgogne|Bourgogne|rl,ba|Pinot Noir, Chardonnay|13|24|1|3|6
Bourgogne Aligoté|Bourgogne|bv|Aligoté|9|18|0|1|4
Hautes-Côtes de Nuits|Bourgogne|rl,ba|Pinot Noir, Chardonnay|18|30|2|4|8
Hautes-Côtes de Beaune|Bourgogne|rl,ba|Pinot Noir, Chardonnay|17|28|2|3|7
Chablis|Bourgogne|bv|Chardonnay|15|27|1|3|7
Chablis Premier Cru|Bourgogne|ba|Chardonnay|24|42|3|5|11
Gevrey-Chambertin|Bourgogne|rp|Pinot Noir|45|85|4|8|17
Vosne-Romanée|Bourgogne|rr|Pinot Noir|60|130|5|9|18
Nuits-Saint-Georges|Bourgogne|rp|Pinot Noir|42|80|4|8|17
Chambolle-Musigny|Bourgogne|rr|Pinot Noir|55|110|4|8|16
Morey-Saint-Denis|Bourgogne|rr|Pinot Noir|45|85|4|8|16
Pommard|Bourgogne|rp|Pinot Noir|40|75|4|8|16
Volnay|Bourgogne|rr|Pinot Noir|40|75|4|7|15
Beaune|Bourgogne|rr,ba|Pinot Noir, Chardonnay|30|55|3|6|12
Aloxe-Corton|Bourgogne|rp|Pinot Noir|38|65|4|7|14
Savigny-lès-Beaune|Bourgogne|rl,ba|Pinot Noir, Chardonnay|26|45|3|5|10
Meursault|Bourgogne|ba|Chardonnay|45|90|3|5|12
Puligny-Montrachet|Bourgogne|ba|Chardonnay|55|110|3|6|13
Chassagne-Montrachet|Bourgogne|ba,rr|Chardonnay, Pinot Noir|48|95|3|6|12
Mercurey|Bourgogne|rr,ba|Pinot Noir, Chardonnay|20|36|2|5|10
Givry|Bourgogne|rr,ba|Pinot Noir, Chardonnay|20|34|2|4|9
Pouilly-Fuissé|Bourgogne|ba|Chardonnay|22|40|2|4|8
Saint-Véran|Bourgogne|ba|Chardonnay|14|24|1|2|5
Mâcon-Villages|Bourgogne|bv|Chardonnay|9|17|0|1|4
Crémant de Bourgogne|Bourgogne|bu|Chardonnay, Pinot Noir|9|16|0|1|4
Beaujolais|Beaujolais|rl|Gamay|6|12|0|1|3
Beaujolais-Villages|Beaujolais|rl|Gamay|7|13|0|1|4
Brouilly|Beaujolais|rl|Gamay|9|16|1|2|5
Fleurie|Beaujolais|rl|Gamay|12|20|1|3|7
Morgon|Beaujolais|rr|Gamay|12|21|2|4|9
Moulin-à-Vent|Beaujolais|rr|Gamay|13|25|2|5|11
Juliénas|Beaujolais|rl|Gamay|10|17|1|3|7
Saint-Amour|Beaujolais|rl|Gamay|11|18|1|2|6
Chiroubles|Beaujolais|rl|Gamay|10|16|1|2|5
Côtes du Rhône|Rhône|rr,bx,ro|Grenache, Syrah, Mourvèdre|6|13|1|2|6
Côtes du Rhône Villages|Rhône|rr|Grenache, Syrah, Mourvèdre|8|16|1|3|7
Châteauneuf-du-Pape|Rhône|rp,ba|Grenache, Syrah, Mourvèdre|28|60|4|8|18
Gigondas|Rhône|rp|Grenache, Syrah, Mourvèdre|17|32|3|6|14
Vacqueyras|Rhône|rp|Grenache, Syrah|13|24|2|5|11
Rasteau|Rhône|rp,vd|Grenache, Syrah, Mourvèdre|12|21|2|4|10
Cairanne|Rhône|rp|Grenache, Syrah, Mourvèdre|11|20|2|4|9
Lirac|Rhône|rp,bx|Grenache, Syrah, Mourvèdre|11|20|2|4|9
Tavel|Rhône|ro|Grenache, Cinsault|10|17|0|1|4
Ventoux|Rhône|rr,ro|Grenache, Syrah|6|12|1|2|5
Luberon|Rhône|rr,bx,ro|Grenache, Syrah|6|13|1|2|5
Crozes-Hermitage|Rhône|rr,ba|Syrah|15|26|2|4|9
Hermitage|Rhône|rp,ba|Syrah|60|130|6|12|28
Saint-Joseph|Rhône|rp,ba|Syrah|18|34|2|5|11
Cornas|Rhône|rp|Syrah|38|75|5|9|19
Côte-Rôtie|Rhône|rp|Syrah, Viognier|50|110|5|9|20
Condrieu|Rhône|bx|Viognier|38|70|1|2|6
Beaumes-de-Venise|Rhône|rp|Grenache, Syrah|11|19|2|4|9
Muscat de Beaumes-de-Venise|Rhône|vd|Muscat|12|20|0|1|5
Saumur|Loire|rl,bv,bu|Cabernet Franc, Chenin|7|14|1|2|6
Saumur-Champigny|Loire|rl|Cabernet Franc|8|16|1|3|7
Chinon|Loire|rr|Cabernet Franc|8|17|2|4|10
Bourgueil|Loire|rr|Cabernet Franc|8|16|2|4|10
Saint-Nicolas-de-Bourgueil|Loire|rl|Cabernet Franc|8|15|1|3|8
Anjou|Loire|rl,ba,ro|Cabernet Franc, Chenin|6|14|1|2|6
Coteaux du Layon|Loire|mo|Chenin|10|20|2|6|20
Savennières|Loire|ba|Chenin|18|34|3|6|14
Vouvray|Loire|ba,mo,bu|Chenin|9|20|2|5|14
Montlouis|Loire|ba,mo,bu|Chenin|11|22|2|4|11
Touraine|Loire|bv,rl|Sauvignon, Gamay|6|12|0|1|4
Sancerre|Loire|bv,rl|Sauvignon, Pinot Noir|16|30|1|2|6
Pouilly-Fumé|Loire|bv|Sauvignon|16|29|1|2|6
Menetou-Salon|Loire|bv,rl|Sauvignon, Pinot Noir|13|22|1|2|5
Quincy|Loire|bv|Sauvignon|12|19|0|1|4
Muscadet Sèvre-et-Maine|Loire|bv|Melon de Bourgogne|6|13|0|1|5
Cabernet d'Anjou|Loire|ro|Cabernet Franc, Cabernet Sauvignon|4|9|0|1|3
Crémant de Loire|Loire|bu|Chenin, Chardonnay, Cabernet Franc|8|14|0|1|4
Riesling d'Alsace|Alsace|bv|Riesling|9|20|1|3|10
Gewurztraminer d'Alsace|Alsace|bx|Gewurztraminer|10|20|1|2|8
Pinot Gris d'Alsace|Alsace|ba|Pinot Gris|9|19|1|3|8
Pinot Blanc d'Alsace|Alsace|bv|Pinot Blanc|7|12|0|1|4
Sylvaner d'Alsace|Alsace|bv|Sylvaner|6|12|0|1|4
Muscat d'Alsace|Alsace|bx|Muscat|9|16|0|1|4
Pinot Noir d'Alsace|Alsace|rl|Pinot Noir|9|22|1|2|6
Alsace Grand Cru|Alsace|ba|Riesling, Gewurztraminer, Pinot Gris|17|38|3|6|16
Crémant d'Alsace|Alsace|bu|Pinot Blanc, Chardonnay|8|15|0|1|3
Champagne|Champagne|bu|Pinot Noir, Meunier, Chardonnay|24|50|0|1|6
Corbières|Languedoc|rr,ro|Carignan, Grenache, Syrah|6|13|1|3|7
Minervois|Languedoc|rr|Syrah, Grenache, Carignan|7|14|1|3|7
Minervois-La Livinière|Languedoc|rp|Syrah, Grenache, Carignan|12|24|2|4|10
Fitou|Languedoc|rp|Carignan, Grenache, Syrah|7|15|2|4|9
Saint-Chinian|Languedoc|rr|Syrah, Grenache, Mourvèdre|7|15|1|3|7
Faugères|Languedoc|rp|Syrah, Grenache, Mourvèdre|9|18|2|4|9
Pic Saint-Loup|Languedoc|rp|Syrah, Grenache, Mourvèdre|12|24|2|4|10
Terrasses du Larzac|Languedoc|rp|Syrah, Grenache, Mourvèdre|14|28|2|5|11
La Clape|Languedoc|rp,ba|Syrah, Grenache, Bourboulenc|11|22|2|4|9
Languedoc|Languedoc|rr,bv,ro|Syrah, Grenache, Carignan|6|13|1|2|5
Picpoul de Pinet|Languedoc|bv|Piquepoul|6|11|0|1|3
Limoux|Languedoc|ba,rr|Chardonnay, Chenin, Merlot|9|17|1|2|6
Blanquette de Limoux|Languedoc|bu|Mauzac, Chardonnay|7|13|0|1|3
Pays d'Oc|Languedoc|rr,bv,ro|Merlot, Cabernet Sauvignon, Chardonnay|4|9|0|1|3
Côtes du Roussillon|Roussillon|rr,ro|Grenache, Syrah, Carignan|6|13|1|2|6
Côtes du Roussillon Villages|Roussillon|rp|Grenache, Syrah, Carignan|8|18|2|4|9
Collioure|Roussillon|rp,ba,ro|Grenache, Syrah, Mourvèdre|12|24|2|4|9
Banyuls|Roussillon|vd|Grenache|13|28|2|5|25
Maury|Roussillon|vd|Grenache|12|25|2|5|20
Rivesaltes|Roussillon|vd|Grenache, Macabeu|10|24|2|5|25
Muscat de Rivesaltes|Roussillon|vd|Muscat|9|15|0|1|4
Côtes de Provence|Provence|ro,rr,bv|Grenache, Cinsault, Syrah|8|18|0|1|3
Bandol|Provence|rp,ro|Mourvèdre, Grenache, Cinsault|18|38|5|8|18
Cassis|Provence|bv|Marsanne, Clairette|15|25|0|1|5
Coteaux d'Aix-en-Provence|Provence|ro,rr|Grenache, Syrah, Cinsault|7|16|0|1|4
Patrimonio|Corse|rp,bv,ro|Nielluccio, Vermentino|13|26|2|4|9
Ajaccio|Corse|rr,ro|Sciaccarello, Grenache|12|24|1|3|7
Vin de Corse|Corse|rr,bv,ro|Nielluccio, Sciaccarello, Vermentino|7|15|1|2|5
Arbois|Jura|rl,ba|Poulsard, Trousseau, Chardonnay|12|24|2|4|9
Côtes du Jura|Jura|ba,rl|Chardonnay, Savagnin|12|24|2|4|10
Château-Chalon|Jura|ba|Savagnin|42|70|3|10|40
Vin de Savoie|Savoie|bv,rl|Jacquère, Mondeuse|7|15|0|1|4
Chignin-Bergeron|Savoie|bx|Roussanne|13|22|1|2|6
Vin de France|France|rr,bv,ro|Assemblage|5|14|0|1|4
Rioja|Espagne|rp|Tempranillo, Garnacha|8|22|2|4|12
Ribera del Duero|Espagne|rp|Tempranillo|13|32|3|5|13
Priorat|Espagne|rp|Garnacha, Cariñena|20|45|3|6|14
Cava|Espagne|bu|Macabeo, Xarel-lo, Parellada|6|14|0|1|3
Chianti Classico|Italie|rr|Sangiovese|13|26|2|4|10
Barolo|Italie|rp|Nebbiolo|38|75|6|10|22
Brunello di Montalcino|Italie|rp|Sangiovese|38|70|5|9|20
Valpolicella|Italie|rl|Corvina, Rondinella|9|20|1|2|5
Amarone|Italie|rp|Corvina, Rondinella|35|65|5|8|20
Primitivo|Italie|rp|Primitivo|7|17|1|2|6
Prosecco|Italie|bu|Glera|7|14|0|0|2
Douro|Portugal|rp|Touriga Nacional, Touriga Franca|9|24|2|4|11
Porto|Portugal|vd|Touriga Nacional, Touriga Franca|11|28|2|5|25
Vinho Verde|Portugal|bv|Alvarinho, Loureiro|5|12|0|1|2
Mendoza|Argentine|rp|Malbec|8|20|1|3|8
Napa Valley|États-Unis|rp|Cabernet Sauvignon|40|90|3|6|15
Barossa Valley|Australie|rp|Shiraz|15|35|2|5|12
Marlborough|Nouvelle-Zélande|bv|Sauvignon|10|18|0|1|3
Autre|Autre|rr,rp,rl,bv,ba,bx,mo,ro,bu,vd||6|15|1|2|6`.split("\n").map(l=>{const[n,r,s,g,lo,hi,a,b,c]=l.split("|");return{n,r,s:s.split(","),g,lo:+lo,hi:+hi,a:+a,b:+b,c:+c}});
const PAYS={Espagne:1,Italie:1,Portugal:1,Argentine:1,"États-Unis":1,Australie:1,"Nouvelle-Zélande":1,Autre:1};
/* Qualité générale du millésime : 1 très bon, 0 correct, -1 difficile */
const MIL={
 Bordeaux:{2005:1,2006:0,2007:-1,2008:0,2009:1,2010:1,2011:0,2012:0,2013:-1,2014:0,2015:1,2016:1,2017:0,2018:1,2019:1,2020:1,2021:-1,2022:1,2023:0,2024:-1},
 Bourgogne:{2005:1,2006:0,2007:0,2008:0,2009:1,2010:1,2011:0,2012:1,2013:0,2014:0,2015:1,2016:0,2017:0,2018:1,2019:1,2020:1,2021:-1,2022:1,2023:0,2024:-1},
 "Rhône":{2005:1,2006:0,2007:1,2008:-1,2009:1,2010:1,2011:0,2012:0,2013:0,2014:-1,2015:1,2016:1,2017:0,2018:0,2019:1,2020:1,2021:-1,2022:0,2023:0,2024:0}};
MIL["Sud-Ouest"]=MIL.Bordeaux;MIL.Beaujolais=MIL.Bourgogne;
const NIV={c:["Classique",1],s:["Belle cuvée",1.5],g:["Haut de gamme",2.8]};
const FMT={"37,5 cl":.55,"50 cl":.72,"75 cl":1,"1,5 L":2.2,"3 L":4.8};
/* Plat | mots en plus | famille | styles du plus au moins adapté | appellations à viser | pourquoi */
const PLATS=`Entrecôte, côte de bœuf|steak entrecote faux filet bavette onglet grillade boeuf barbecue|Viande rouge|rp,rr|Pécharmant, Saint-Émilion, Cahors|Le gras et le grillé adoucissent les tanins.
Bœuf bourguignon|boeuf mijote daube joue|Viande rouge|rr,rp|Mercurey, Côtes de Bourg, Gigondas|Un rouge charnu tient tête à la sauce longue.
Pot-au-feu|boeuf bouillon legumes|Viande rouge|rl,rr|Saumur-Champigny, Morgon, Chinon|Plat doux : un rouge souple, pas trop tannique.
Tartare de bœuf|steak tartare cru carpaccio|Viande rouge|rl,ro|Brouilly, Saumur-Champigny, Tavel|Un rouge frais accompagne la viande crue sans l'écraser.
Burger|hamburger cheeseburger frites|Viande rouge|rr,rl|Côtes du Rhône, Bergerac, Mendoza|Un rouge fruité et franc, sans prise de tête.
Steak haché, frites|boeuf enfants|Viande rouge|rl,rr|Bordeaux, Beaujolais-Villages, Buzet|Simple et fruité.
Gigot d'agneau|agneau paques souris epaule|Viande rouge|rp,rr|Pauillac, Pécharmant, Bandol|L'accord classique : agneau et rouge structuré.
Tajine d'agneau|agneau pruneaux epices|Viande rouge|rr,rp|Côtes du Rhône Villages, Corbières, Rasteau|Les rouges du Sud aiment les épices douces.
Couscous|merguez semoule|Monde|rr,ro|Corbières, Côtes du Rhône, Tavel|Du soleil dans le verre pour les épices.
Chevreuil, sanglier|gibier biche cerf civet|Viande rouge|rp|Madiran, Châteauneuf-du-Pape, Cornas|Le gibier demande un vin de caractère, déjà un peu mûr.
Magret de canard|canard|Viande rouge|rp,rr|Pécharmant, Madiran, Cahors|L'accord du Périgord par excellence.
Confit de canard|canard cuisse pommes sarladaises|Viande rouge|rp,rr|Pécharmant, Cahors, Madiran|Les tanins coupent le gras du confit.
Cassoulet|haricots saucisse toulouse|Viande rouge|rp,rr|Cahors, Minervois, Madiran|Plat costaud, rouge costaud.
Foie gras|foie canard oie toast|Apéro et entrées|mo,ba|Monbazillac, Sauternes, Jurançon|Le sucre du vin répond au gras du foie gras.
Poulet rôti|volaille poulet dimanche chapon dinde|Viande blanche|rl,ba,rr|Saint-Véran, Saumur-Champigny, Fleurie|Rouge léger ou blanc rond, les deux marchent.
Chapon, dinde farcie|noel volaille marrons fete|Viande blanche|ba,rr|Meursault, Volnay, Pomerol|Volaille de fête : un grand blanc ou un rouge velouté.
Poulet à la crème, champignons|volaille morilles creme|Viande blanche|ba|Arbois, Meursault, Pouilly-Fuissé|Un blanc ample épouse la crème.
Poulet au curry|curry coco inde indien|Monde|bx,ro|Gewurztraminer d'Alsace, Condrieu, Tavel|Un blanc parfumé calme les épices.
Blanquette de veau|veau creme|Viande blanche|ba,rl|Saint-Véran, Pinot Gris d'Alsace, Givry|Sauce blanche, donc blanc ample.
Côte de veau|veau escalope|Viande blanche|rr,ba|Mercurey, Chinon, Pessac-Léognan|Viande délicate : évite les tanins trop durs.
Rôti de porc|porc filet mignon|Viande blanche|rl,ba|Morgon, Côtes du Rhône, Pinot Gris d'Alsace|Souple et fruité.
Travers de porc, barbecue|ribs saucisses grillades merguez chipolatas barbecue|Viande blanche|rr,ro|Côtes du Rhône Villages, Tavel, Fronton|Le fumé aime les rouges du Sud ou un rosé qui a du corps.
Lapin à la moutarde|lapin|Viande blanche|rl,ba|Chinon, Brouilly, Mâcon-Villages|Un rouge vif supporte bien la moutarde.
Choucroute|saucisse chou alsace|Viande blanche|bv|Riesling d'Alsace, Sylvaner d'Alsace, Pinot Blanc d'Alsace|La vivacité du blanc allège le plat.
Charcuterie|saucisson jambon planche pate rillettes apero|Apéro et entrées|rl,ro|Brouilly, Saumur-Champigny, Marcillac|Un rouge frais et gourmand.
Plateau de fruits de mer|huitres crevettes bulots crustaces|Poisson et mer|bv,bu|Muscadet Sèvre-et-Maine, Chablis, Picpoul de Pinet|Sec, vif et un peu salin.
Huîtres|coquillages fruits de mer noel|Poisson et mer|bv,bu|Muscadet Sèvre-et-Maine, Entre-deux-Mers, Chablis|Un blanc tranchant, jamais un rouge tannique.
Moules-frites|moules marinieres|Poisson et mer|bv|Muscadet Sèvre-et-Maine, Picpoul de Pinet, Entre-deux-Mers|Simple, sec, frais.
Coquilles Saint-Jacques|st jacques noix|Poisson et mer|ba,bv|Chablis Premier Cru, Meursault, Savennières|Un blanc fin et ample pour leur douceur.
Homard, langouste|crustace homard langoustine gambas|Poisson et mer|ba,bu|Puligny-Montrachet, Champagne, Pessac-Léognan|Plat noble, grand blanc.
Saumon grillé|poisson pave|Poisson et mer|ba,ro,rl|Saint-Véran, Tavel, Sancerre|Poisson gras : du volume, ou un rouge très léger.
Saumon fumé|toast blinis noel|Apéro et entrées|bv,bu|Chablis, Riesling d'Alsace, Champagne|L'acidité nettoie le gras et le fumé.
Poisson blanc au four|cabillaud bar dorade lieu colin sole|Poisson et mer|bv,ba|Picpoul de Pinet, Sancerre, Chablis|Un blanc net qui laisse parler le poisson.
Poisson en sauce, beurre blanc|sandre brochet creme|Poisson et mer|ba|Savennières, Vouvray, Pouilly-Fuissé|Le chenin adore le beurre blanc.
Thon rouge|thon grille mi cuit|Poisson et mer|rl,ro|Fleurie, Tavel, Saumur-Champigny|Presque une viande : un rouge léger passe très bien.
Sushi, sashimi|maki japonais poisson cru|Monde|bv,bu|Riesling d'Alsace, Chablis, Crémant de Loire|Pur et vif.
Cuisine asiatique sucrée-salée|chinois wok nouilles canard laque nems thai pad|Monde|bx,ro|Gewurztraminer d'Alsace, Pinot Gris d'Alsace, Vouvray|Un blanc parfumé pour le sucré-salé.
Tacos, fajitas|mexicain chili con carne epice|Monde|rr,ro|Mendoza, Côtes du Rhône, Tavel|Fruité et généreux.
Pizza|margherita reine quatre fromages|Pâtes et pizza|rl,rr,ro|Valpolicella, Chianti Classico, Côtes de Provence|La tomate demande un rouge vif et peu tannique.
Pâtes bolognaise|spaghetti sauce tomate viande|Pâtes et pizza|rr,rl|Chianti Classico, Côtes du Rhône, Bergerac|Rouge fruité avec un peu de fraîcheur.
Pâtes carbonara|spaghetti lardons creme|Pâtes et pizza|ba,bv|Mâcon-Villages, Pinot Blanc d'Alsace, Saint-Véran|Le blanc allège l'œuf et le lard.
Lasagnes|gratin tomate viande|Pâtes et pizza|rr|Chianti Classico, Lussac - Saint-Émilion, Saint-Chinian|Un rouge rond pour la sauce et le fromage.
Risotto aux champignons|cepes truffe riz|Pâtes et pizza|ba,rr|Pouilly-Fuissé, Mercurey, Pomerol|Le sous-bois aime les vins un peu évolués.
Omelette aux truffes ou aux cèpes|truffe cepe perigord oeuf|Légumes et œufs|rr,ba|Pomerol, Pécharmant, Meursault|La truffe appelle un vin mûr et velouté.
Quiche lorraine|tarte salee lardons|Légumes et œufs|bv,rl|Pinot Blanc d'Alsace, Sylvaner d'Alsace, Beaujolais|Un blanc sec tout simple.
Ratatouille, légumes grillés|courgette aubergine poivron vegetarien|Légumes et œufs|ro,rr|Côtes de Provence, Bandol, Ventoux|Le Sud avec le Sud.
Salade composée|cesar nicoise ete froid|Légumes et œufs|bv,ro|Côtes de Provence, Touraine, Côtes de Gascogne|Léger et frais ; la vinaigrette n'aime pas les tanins.
Asperges|legume vert printemps|Légumes et œufs|bx,bv|Muscat d'Alsace, Sylvaner d'Alsace, Sancerre|Le muscat sec est l'accord classique.
Soupe, velouté|potimaron potage|Légumes et œufs|ba,bv|Mâcon-Villages, Pinot Gris d'Alsace, Limoux|Un blanc rond, en petite quantité.
Raclette|fromage montagne hiver pommes de terre|Fromage|bv,rl|Vin de Savoie, Chignin-Bergeron, Chablis|Un blanc vif, bien plus digeste qu'un rouge.
Fondue savoyarde|fromage montagne|Fromage|bv|Vin de Savoie, Mâcon-Villages, Arbois|Le même blanc que dans le caquelon.
Tartiflette|reblochon montagne|Fromage|bv,ba|Chignin-Bergeron, Vin de Savoie, Pinot Gris d'Alsace|Du frais pour le reblochon.
Comté, beaufort|fromage pate dure cantal|Fromage|ba|Arbois, Côtes du Jura, Château-Chalon|Le Jura avec le Jura.
Chèvre, cabécou|fromage rocamadour crottin|Fromage|bv|Sancerre, Pouilly-Fumé, Touraine|Le sauvignon est fait pour lui.
Roquefort, bleu|fromage persille fourme|Fromage|mo,vd|Monbazillac, Sauternes, Banyuls|Le salé contre le sucré, imparable.
Camembert, brie|fromage croute fleurie|Fromage|rl,bu|Saumur-Champigny, Champagne, Fleurie|Souple, sinon l'amertume prend le dessus.
Plateau de fromages|fromages varies|Fromage|ba,bv,rl|Arbois, Savennières, Saumur-Champigny|Le blanc va avec plus de fromages que le rouge.
Fondant au chocolat|dessert gateau noir mousse|Dessert|vd|Banyuls, Maury, Porto|Les vins doux rouges sont les seuls à tenir le chocolat noir.
Tarte aux pommes, tatin|dessert fruit caramel|Dessert|mo|Coteaux du Layon, Jurançon, Monbazillac|La pomme caramélisée adore les vins doux.
Tarte aux fruits rouges|dessert fraise framboise|Dessert|bu,vd|Champagne, Muscat de Beaumes-de-Venise, Crémant de Loire|Des bulles ou un muscat bien frais.
Tarte au citron|dessert meringue|Dessert|mo|Jurançon, Vouvray, Pacherenc du Vic-Bilh|Il faut du sucre et de l'acidité.
Bûche, gâteau à la crème|dessert noel anniversaire|Dessert|bu,mo|Champagne, Crémant de Bourgogne, Monbazillac|Des bulles pour alléger.
Gâteau aux noix|dessert noix perigord|Dessert|vd,mo|Rivesaltes, Banyuls, Monbazillac|Les notes de noix se répondent.
Apéro entre potes|chips cacahuetes olives aperitif tapas|Apéro et entrées|bv,ro,bu|Côtes de Gascogne, Côtes de Provence, Crémant de Loire|Frais, facile, pas cher.`.split("\n").map(l=>{const[n,m,f,s,a,w]=l.split("|");return{n,m,f,s:s.split(","),a:a.split(", "),w}});
/* Idées à acheter : appellation | maison | cuvée | style | particularité. Des domaines connus, sans prix (il change selon la cuvée et le vendeur). */
const IDEES=`Pécharmant|Château de Tiregand||rp|Le sol de Pécharmant cache une couche d'argile et de fer, le « tran », qui donne des rouges solides et de garde.
Pécharmant|Domaine du Haut-Pécharmant||rp|Un Pécharmant classique de Bergerac, charpenté, qui gagne à attendre quelques années.
Bergerac|Château Tour des Gendres||rr|Un domaine en bio qui a beaucoup fait pour l'image de Bergerac. Fruité, facile à table.
Monbazillac|Château de Monbazillac||mo|Un vrai château au milieu des vignes. Liquoreux doré, au miel et aux fruits confits.
Monbazillac|Château Tirecul La Gravière||mo|L'une des grandes signatures de l'appellation, très concentré, fait pour vieillir longtemps.
Cahors|Château du Cèdre||rp|Le malbec dans toute sa puissance : couleur presque noire, fruits mûrs, épices.
Cahors|Clos Triguedina||rp|Une famille de Puy-l'Évêque, au malbec depuis des générations. Dense et de garde.
Madiran|Château Montus||rp|Le tannat, un des cépages les plus tanniques qui soient. Carafe obligatoire s'il est jeune.
Jurançon|Domaine Cauhapé||mo|Petit manseng vendangé tard : sucré, mais avec une acidité qui le garde frais.
Côtes de Gascogne|Domaine Tariquet|Classic|bv|Le blanc d'apéro par excellence : léger, sec, tout en agrumes, et petit prix.
Marcillac|Domaine du Cros||rl|Le fer servadou de l'Aveyron : poivré, frais, parfait avec une planche.
Côtes de Bourg|Château Falfas||rr|Un domaine en biodynamie depuis longtemps, sur les coteaux face au Médoc.
Castillon - Côtes de Bordeaux|Château d'Aiguilhe||rr|Le voisin de Saint-Émilion : même côté merlot velouté, souvent bien moins cher.
Fronsac|Château Dalem||rp|Des coteaux au-dessus de la Dordogne. Un merlot profond, longtemps sous-estimé.
Lussac - Saint-Émilion|Château Lyonnat||rr|L'un des plus grands domaines de Lussac. Rond, fruits rouges, prêt assez vite.
Saint-Émilion Grand Cru|Château Fombrauge||rp|Merlot et cabernet franc : une matière veloutée et des notes boisées.
Haut-Médoc|Château Sociando-Mallet||rp|Resté hors des classements, mais très suivi par les amateurs. Taillé pour la garde.
Moulis|Château Chasse-Spleen||rp|La plus petite appellation du Médoc. Élégant, et son nom fait toujours parler à table.
Pauillac|Château Pédesclaux||rp|Le cabernet sauvignon chez lui : cassis, cèdre, et une longue garde.
Pomerol|Château La Pointe||rp|Le merlot en version soyeuse. À garder pour une grande occasion.
Pessac-Léognan|Château Carbonnieux||ba|Un blanc de Bordeaux sérieux, frais et un peu fumé, qui vieillit très bien.
Sauternes|Château Guiraud||mo|Premier cru classé, en bio. Abricot, orange confite, une bouteille qui traverse les décennies.
Morgon|Marcel Lapierre||rr|Une figure du vin nature en Beaujolais. Du gamay juteux, loin du beaujolais nouveau.
Fleurie|Clos de la Roilette||rl|Un gamay plus corsé que ses voisins, à la limite de Moulin-à-Vent.
Brouilly|Château de la Chaize||rl|Un château du XVIIe siècle entouré de ses vignes. Léger, tout en fruits rouges.
Chablis|William Fèvre||bv|Un chardonnay tendu : l'ancien sol marin, plein de petites huîtres fossiles, lui donne son caractère.
Chablis Premier Cru|La Chablisienne||ba|La cave coopérative de Chablis, une valeur sûre pour découvrir les premiers crus.
Meursault|Château de Meursault||ba|Le blanc de Bourgogne ample : beurre, noisette, et une longue finale.
Pouilly-Fuissé|Château Fuissé||ba|Au pied de la roche de Solutré. Rond et généreux, plus accessible que Meursault.
Mercurey|Château de Chamirey||rr|Un pinot noir de la Côte Chalonnaise, pour goûter la Bourgogne sans se ruiner.
Côtes du Rhône|E. Guigal||rr|Une grande maison d'Ampuis. Son côtes-du-rhône est une des bonnes affaires les plus connues.
Gigondas|Château de Saint Cosme||rp|Au pied des Dentelles de Montmirail. Grenache puissant, épices et garrigue.
Châteauneuf-du-Pape|Domaine du Vieux Télégraphe||rp|Le plateau de La Crau et ses galets roulés, qui rendent la chaleur aux vignes la nuit.
Vacqueyras|Domaine Le Sang des Cailloux||rp|Un rouge du Sud chaleureux et sauvage, pour les viandes grillées.
Crozes-Hermitage|Alain Graillot||rr|La syrah du nord du Rhône : violette, poivre et olive noire.
Tavel|Château d'Aquéria||ro|Tavel ne fait que du rosé, et du costaud : un rosé de repas, pas de piscine.
Condrieu|E. Guigal||bx|Le viognier dans son berceau : abricot, fleurs blanches, texture presque grasse.
Saumur-Champigny|Domaine des Roches Neuves||rl|Cabernet franc en biodynamie, pur et croquant.
Chinon|Charles Joguet||rr|Un des premiers à séparer ses parcelles à Chinon. Framboise, graphite, belle garde.
Bourgueil|Catherine et Pierre Breton||rr|Du cabernet franc en bio, franc et digeste.
Savennières|Domaine du Closel||ba|Un chenin sec et profond, qui a besoin de temps et d'air.
Vouvray|Domaine Huet||ba|Le chenin sous toutes ses formes, du sec au moelleux. Regarde bien l'étiquette avant d'acheter.
Muscadet Sèvre-et-Maine|Domaine de la Pépière||bv|Élevé sur lie, salin, et souvent étonnant après quelques années.
Sancerre|Domaine Vacheron||bv|Un sauvignon net et minéral, l'ami du crottin de Chavignol.
Riesling d'Alsace|Trimbach||bv|Droit, sec et précis : le riesling sans sucre qui traîne.
Gewurztraminer d'Alsace|Hugel||bx|Rose, litchi, épices : on le reconnaît les yeux fermés.
Champagne|Drappier|Carte d'Or|bu|Une maison familiale de l'Aube, très portée sur le pinot noir. Vineux et gourmand.
Crémant de Loire|Langlois-Chateau||bu|Des bulles faites comme en Champagne, pour bien moins cher.
Picpoul de Pinet|Domaine Félines Jourdan||bv|Le blanc des huîtres de Bouzigues : citron et iode.
Pic Saint-Loup|Domaine de l'Hortus||rp|Des vignes entre deux falaises, des nuits fraîches : un Languedoc tout en finesse.
Faugères|Domaine Léon Barral||rp|Vignes sur schiste, travail très naturel. Du caractère.
Terrasses du Larzac|Mas Jullien||rp|Un des domaines qui ont lancé la réputation du coin. Profond et frais.
Bandol|Domaine Tempier||rp|La référence du mourvèdre : cuir, fruits noirs, et des années devant lui.
Côtes de Provence|Château Minuty||ro|Le rosé pâle de la presqu'île de Saint-Tropez.
Cassis|Clos Sainte Magdeleine||bv|Des vignes en terrasses au-dessus de la mer. Un blanc salin, idéal avec le poisson.
Banyuls|Domaine du Mas Blanc||vd|Un vin doux rouge des terrasses de la côte Vermeille. L'accord rêvé du chocolat.
Maury|Mas Amiel||vd|Une partie des vins vieillit dehors, au soleil, dans des bonbonnes de verre. Cacao et pruneau.
Arbois|Domaine Rolet||ba|Le Jura et ses blancs au goût de noix. Dépaysant, et parfait avec le comté.
Château-Chalon|Domaine Macle||ba|Le vin jaune : plus de six ans de fût, une bouteille de 62 cl et une garde immense.
Chignin-Bergeron|André et Michel Quenard||bx|La roussanne de Savoie : abricot et miel, pour les plats de montagne.
Patrimonio|Domaine Leccia||rp|Le nielluccio corse, cousin du sangiovese italien. Maquis et fruits rouges.
Ajaccio|Clos Capitoro||rr|Le sciaccarello, un cépage corse poivré et tout en finesse.`.split("\n").map(l=>{const[app,dom,cuv,sty,w]=l.split("|");return{app,dom,cuv,sty,w}});
/* L'histoire racontée quand on met une bouteille en cave : par appellation, sinon par région */
const HIST=Object.fromEntries(`Pécharmant|Un tout petit vignoble sur les collines au nord-est de Bergerac, uniquement en rouge. Son secret est sous terre : le « tran », une couche d'argile chargée de fer qui donne au vin sa charpente. On le présente souvent comme le plus grand rouge du Bergeracois.
Bergerac|Les vignes suivent la Dordogne, juste à l'est de Bordeaux, avec les mêmes cépages. Au Moyen Âge, ses vins descendaient déjà la rivière en gabare pour partir vers l'Angleterre, puis plus tard vers la Hollande.
Côtes de Bergerac|Le grand frère du bergerac : mêmes coteaux de Dordogne, mais des règles plus strictes et des vins plus concentrés, souvent élevés plus longtemps.
Monbazillac|Au sud de Bergerac, les brouillards d'automne de la Dordogne et du Gardonne réveillent un champignon, la pourriture noble. Il dessèche les raisins et concentre le sucre. Les Hollandais en raffolaient déjà au XVIIe siècle.
Cahors|Le berceau du malbec, planté dans les méandres du Lot. Au Moyen Âge, on parlait du « vin noir » de Cahors. Le gel de 1956 a presque tout détruit, et les vignerons ont tout reconstruit jusqu'à l'AOC de 1971.
Madiran|Au pied des Pyrénées, le royaume du tannat. Les pèlerins de Saint-Jacques en buvaient déjà, et des moines ont fait grandir le vignoble. Le cépage est si tannique que la technique de la micro-oxygénation y a été inventée pour l'assouplir.
Jurançon|Près de Pau, face aux Pyrénées. La légende raconte qu'on a frotté les lèvres du futur Henri IV avec de l'ail et du jurançon à son baptême. Les raisins restent tard sur la vigne et sèchent au vent chaud du sud.
Gaillac|L'un des plus vieux vignobles de France, déjà actif à l'époque romaine sur les bords du Tarn. On y trouve des cépages qui n'existent presque nulle part ailleurs, comme le mauzac, le duras ou le braucol.
Fronton|Entre Toulouse et Montauban, le pays de la négrette, un cépage presque unique au monde au parfum de violette. C'est le vin historique des Toulousains.
Marcillac|Un petit vignoble de l'Aveyron sur des terres rouge vif. Les moines de Conques y ont développé la vigne, et les mineurs de Decazeville ont longtemps été ses meilleurs clients.
Irouléguy|Le vignoble du Pays basque français, accroché en terrasses dans la montagne. Les moines de Roncevaux y cultivaient la vigne pour les pèlerins. Il a failli disparaître avant de renaître au XXe siècle.
Côtes de Bourg|Sur la rive droite de la Gironde, face au Médoc, dans un paysage si vallonné qu'on l'appelle la petite Suisse girondine. La vigne y est installée depuis les Romains, et le malbec y tient plus de place qu'ailleurs à Bordeaux.
Blaye - Côtes de Bordeaux|Des coteaux autour de la citadelle de Blaye, construite par Vauban et classée à l'UNESCO. Un vignoble ancien, longtemps resté dans l'ombre de ses voisins du Médoc, juste en face.
Bordeaux|La plus grande appellation du Bordelais. Tout a décollé en 1152, quand Aliénor d'Aquitaine a épousé le futur roi d'Angleterre : les Anglais sont devenus fous de ce vin qu'ils appellent le « claret ».
Bordeaux Supérieur|Les mêmes terres que le bordeaux, avec des règles plus strictes et un élevage plus long. Souvent le bon plan de la région pour un rouge qui se garde un peu.
Lussac - Saint-Émilion|L'un des quatre « satellites » de Saint-Émilion, juste au nord, de l'autre côté de la petite rivière Barbanne. Même merlot, sols proches, prix plus doux. Les moines cisterciens y cultivaient déjà la vigne au XIIe siècle.
Montagne - Saint-Émilion|Le plus grand des satellites de Saint-Émilion, avec ses moulins et ses églises romanes. Le merlot y règne sur des coteaux d'argile et de calcaire.
Puisseguin - Saint-Émilion|Un satellite de Saint-Émilion perché sur les hauteurs, aux sols d'argile et de calcaire. Des vins francs, pour la table plus que pour la vitrine.
Castillon - Côtes de Bordeaux|Là où s'est jouée en 1453 la bataille de Castillon, qui a mis fin à la guerre de Cent Ans. Les coteaux prolongent ceux de Saint-Émilion.
Fronsac|Des collines au-dessus de la Dordogne, où Charlemagne aurait fait bâtir une forteresse. Aux XVIIIe et XIXe siècles, ses vins étaient plus réputés que beaucoup de ses voisins aujourd'hui célèbres.
Saint-Émilion|Un village médiéval classé à l'UNESCO avec ses vignes, une première mondiale en 1999. Il doit son nom à un moine breton venu vivre ici en ermite au VIIIe siècle. Son église est creusée dans la roche.
Saint-Émilion Grand Cru|Les mêmes paysages classés à l'UNESCO que Saint-Émilion, mais des rendements plus bas et un élevage plus long. Ses meilleurs châteaux ont leur propre classement, revu régulièrement depuis 1955.
Pomerol|Un petit plateau sans village célèbre ni classement officiel, et pourtant certains des vins les plus chers du monde. Une argile bleue très particulière y donne des merlots incroyablement veloutés.
Lalande-de-Pomerol|De l'autre côté de la Barbanne, juste au nord de Pomerol. Les Hospitaliers y accueillaient les pèlerins de Compostelle. Le velours du merlot, sans le prix du voisin.
Médoc|Une presqu'île entre l'océan et la Gironde. C'était un marais, jusqu'à ce que des ingénieurs hollandais l'assèchent au XVIIe siècle et révèlent ses belles croupes de graviers.
Haut-Médoc|Le terroir qui entoure les villages les plus célèbres du Médoc. Ses graviers gardent la chaleur et font mûrir le cabernet sauvignon.
Margaux|La plus étendue des appellations communales du Médoc, sur des graviers très maigres. Ses vins sont connus pour leur finesse et leurs parfums plus que pour leur force.
Pauillac|Trois des cinq premiers crus classés de Bordeaux sont ici : Lafite, Latour et Mouton. Un petit port sur l'estuaire, des graviers profonds, et un cabernet sauvignon au goût de cassis et de cèdre.
Saint-Julien|La plus petite des quatre grandes communes du Médoc, mais la plus forte proportion de crus classés. Le juste milieu entre la puissance de Pauillac et la finesse de Margaux.
Saint-Estèphe|Tout au nord des grandes communes du Médoc. Ses sols plus argileux gardent la fraîcheur, un atout les années très chaudes.
Pessac-Léognan|Le berceau des grands vins de Bordeaux, aux portes de la ville. Haut-Brion y était déjà servi à Londres au XVIIe siècle. Certaines vignes sont aujourd'hui entourées de maisons.
Graves|Son nom vient des graviers déposés par la Garonne. C'est le plus ancien vignoble bordelais réputé, à l'aise en rouge comme en blanc.
Sauternes|Le Ciron, une petite rivière froide, rencontre la Garonne plus tiède : cela fait naître des brouillards et la pourriture noble. On vendange grain par grain, en plusieurs passages. Yquem a son rang à part depuis 1855.
Chablis|Il y a 150 millions d'années, il y avait la mer ici. Le sol est plein de petites huîtres fossiles, et on leur attribue volontiers le côté iodé du vin. Au printemps, on allume des bougies dans les vignes contre le gel.
Gevrey-Chambertin|Neuf grands crus dans une seule commune, un record en Bourgogne. Le chambertin était le vin préféré de Napoléon, qui le coupait d'eau.
Meursault|Un village de blancs, avec son hôtel de ville aux tuiles vernissées. Chaque novembre, la Paulée réunit les vignerons pour un immense repas où chacun apporte ses bouteilles.
Pommard|Un des noms les plus connus de Bourgogne. L'argile et le fer de ses sols donnent un pinot noir plus costaud que ses voisins.
Mercurey|Le village le plus réputé de la Côte Chalonnaise. Son nom viendrait d'un temple dédié au dieu Mercure.
Bourgogne|Ici, les moines de Cluny et de Cîteaux ont étudié la vigne parcelle par parcelle pendant des siècles. Ces petites parcelles, les « climats », sont classées à l'UNESCO depuis 2015.
Beaujolais|Le pays du gamay, chassé de Bourgogne en 1395 par le duc Philippe le Hardi, qui le trouvait indigne. Il a trouvé son bonheur sur les granites du Beaujolais.
Brouilly|Le plus grand des dix crus du Beaujolais, autour du mont Brouilly et de sa chapelle, où les vignerons montent chaque année.
Morgon|Un cru du Beaujolais qui vieillit si bien qu'on dit qu'il « morgonne » : avec l'âge, il se met à ressembler à un bourgogne. Sa colline vedette s'appelle la Côte du Py.
Fleurie|Un cru du Beaujolais au nom parfait, sur des granites roses. La chapelle de la Madone veille sur les vignes.
Moulin-à-Vent|Il porte le nom de son vieux moulin, pas d'un village. Le manganèse de son sol donne le cru le plus solide du Beaujolais.
Saint-Amour|Le cru le plus au nord du Beaujolais. Avec un nom pareil, une bonne partie des bouteilles se vend autour de la Saint-Valentin.
Côtes du Rhône|Les Romains plantaient déjà ici. Au XVIIIe siècle, les tonneaux du coin étaient marqués « CDR » pour éviter les fraudes, bien avant les appellations modernes.
Châteauneuf-du-Pape|Quand les papes vivaient à Avignon, au XIVe siècle, ils ont fait bâtir ici leur château d'été. En 1923, ses vignerons ont écrit des règles qui ont servi de modèle aux AOC françaises.
Gigondas|Au pied des Dentelles de Montmirail. Son nom viendrait du latin « jocunditas », la joie. Les vignes montent en altitude, ce qui garde de la fraîcheur.
Vacqueyras|Le voisin de Gigondas, village du troubadour Raimbaut de Vaqueiras. Il est passé cru en 1990.
Tavel|Uniquement du rosé, depuis toujours. Un rosé coloré et charnu, apprécié à la cour des rois de France.
Hermitage|La légende parle d'un chevalier revenu de croisade, Gaspard de Stérimberg, installé en ermite sur la colline. Au XIXe siècle, on s'en servait même pour renforcer certains bordeaux.
Côte-Rôtie|Des terrasses si raides que tout se fait à la main, face au soleil, d'où la côte « rôtie ». La syrah y est parfois mariée à un peu de viognier, un cépage blanc.
Saint-Joseph|Une longue bande de coteaux sur la rive droite du Rhône. Victor Hugo cite le vin de Mauves, un de ses villages, dans Les Misérables.
Crozes-Hermitage|La grande appellation du nord du Rhône, tout autour de la colline de l'Hermitage. La même syrah, plus facile et plus abordable.
Condrieu|Le viognier a failli disparaître : dans les années 1960, il ne restait que quelques hectares ici. Quelques vignerons têtus l'ont sauvé, et on en plante maintenant dans le monde entier.
Saumur-Champigny|Le tuffeau, cette pierre blanche des châteaux de la Loire, est sous les vignes. Les carrières dont on l'a tirée servent aujourd'hui de caves.
Chinon|Le vin de Rabelais, né tout près et grand amateur de la bouteille du pays. Les caves creusées dans le tuffeau, sous la forteresse, sont immenses.
Bourgueil|Le cabernet franc, qu'on appelle ici « breton », y serait arrivé par les moines de l'abbaye au Moyen Âge.
Saint-Nicolas-de-Bourgueil|Un seul village, voisin de Bourgueil, sur des graviers et des sables qui donnent un cabernet franc léger et croquant.
Vouvray|Des caves creusées dans la roche au bord de la Loire, et un seul cépage roi, le chenin. Selon l'année, il devient sec, moelleux ou pétillant.
Sancerre|Une colline au-dessus de la Loire, bien connue aujourd'hui pour son blanc. Pourtant, avant le phylloxéra, on y buvait surtout du rouge.
Pouilly-Fumé|Le « fumé » vient peut-être du voile gris sur les raisins mûrs, ou du goût de pierre à fusil que donne le silex.
Muscadet Sèvre-et-Maine|Après le terrible gel de 1709, on a replanté près de Nantes un cépage résistant venu de Bourgogne, le melon. Aujourd'hui, on l'élève « sur lie » pour lui donner du relief.
Riesling d'Alsace|Le cépage roi de l'Alsace, à l'abri des Vosges qui arrêtent la pluie. Colmar est l'une des villes les plus sèches de France.
Gewurztraminer d'Alsace|« Gewürz » veut dire épice en allemand. C'est un cousin très parfumé du traminer, avec des raisins roses.
Champagne|Dom Pérignon n'a pas inventé les bulles : ce moine a surtout perfectionné l'art des assemblages. La veuve Clicquot, elle, a trouvé comment rendre le vin limpide. Les caves de craie sont classées à l'UNESCO.
Picpoul de Pinet|Face à l'étang de Thau et à ses parcs à huîtres. « Piquepoul » voudrait dire « pique-lèvre », à cause de sa fraîcheur.
Corbières|Un immense vignoble de garrigue, sous les châteaux cathares. Le carignan de vieilles vignes y fait des merveilles.
Minervois|Il porte le nom de Minerve, une cité cathare assiégée en 1210. Les vignes descendent en gradins de la Montagne Noire.
Fitou|La plus ancienne AOC de rouge du Languedoc, reconnue en 1948, entre la mer et les Corbières.
Pic Saint-Loup|Au nord de Montpellier, sous une grande falaise. Il tombe plus de pluie qu'ailleurs en Languedoc et les nuits sont fraîches, ce qui donne des rouges fins.
Blanquette de Limoux|D'après la tradition, des moines de Saint-Hilaire auraient découvert les bulles ici en 1531, bien avant la Champagne.
Bandol|Les bateaux partaient du port de Bandol avec des tonneaux marqués d'un « B ». Le mourvèdre veut voir la mer, dit-on ici, et les rouges passent au moins 18 mois sous bois.
Côtes de Provence|Le plus vieux vignoble de France : les Grecs ont planté la vigne à Marseille il y a 2 600 ans. Les premiers vins étaient sans doute déjà de couleur claire.
Banyuls|Des terrasses de schiste qui tombent dans la Méditerranée. On ajoute de l'alcool pendant la fermentation pour garder le sucre du raisin, une méthode mise au point à Montpellier au XIIIe siècle.
Maury|Au pied du château cathare de Quéribus, sur des schistes noirs. Le grenache y donne des vins doux au goût de cacao et de pruneau.
Arbois|La ville où Louis Pasteur a grandi. C'est ici qu'il a fait des expériences sur la fermentation du vin. En 1936, Arbois a été l'une des toutes premières AOC de France.
Château-Chalon|Le royaume du vin jaune : au moins six ans et trois mois en fût, sous un voile de levures. La bouteille, le clavelin, fait 62 cl, ce qui resterait d'un litre après tout ce temps.
Ajaccio|Le vignoble de la ville natale de Napoléon, sur des coteaux de granite. Son cépage, le sciaccarello, veut dire « croquant ».
Patrimonio|Au nord de la Corse, à l'entrée du cap. C'est la première AOC de l'île, reconnue en 1968.
Rioja|Au XIXe siècle, des négociants bordelais chassés par les maladies de la vigne sont venus ici avec leurs barriques. L'élevage long en fût est resté la marque de la maison.
Chianti Classico|Entre Florence et Sienne. Le coq noir sur le goulot rappelle une légende : les deux villes auraient fixé leur frontière grâce à une course de cavaliers partis au chant du coq.
Barolo|« Le roi des vins, le vin des rois », dit-on dans le Piémont. Le nebbiolo tirerait son nom de la nebbia, le brouillard d'automne.
Prosecco|Des collines du nord-est de l'Italie. Ses bulles naissent en cuve et non en bouteille, pour garder le fruit tout frais.
Porto|Des Anglais privés de bordeaux par les guerres se sont tournés vers le Portugal. On ajoutait de l'eau-de-vie pour que le vin supporte le voyage. La vallée du Douro est délimitée depuis 1756.
Mendoza|Le malbec, venu du Sud-Ouest de la France au XIXe siècle, a trouvé une deuxième vie au pied des Andes, à plus de 800 mètres d'altitude.`.split("\n").map(l=>{const i=l.indexOf("|");return[l.slice(0,i),l.slice(i+1)]}));
const HREG={
"Sud-Ouest":"Le Sud-Ouest, c'est une mosaïque de petits vignobles entre Dordogne et Pyrénées, avec des cépages qu'on ne trouve presque nulle part ailleurs. Pendant des siècles, Bordeaux gardait la priorité sur ses propres vins et freinait ceux du « haut pays ».",
Bordeaux:"Bordeaux exporte ses vins depuis le Moyen Âge, grâce à son port et à ses clients anglais. Sa force, c'est l'assemblage : plusieurs cépages mariés pour équilibrer le vin chaque année.",
Bourgogne:"En Bourgogne, tout est une histoire de parcelles. Les moines les ont observées pendant des siècles, et ces « climats » sont classés à l'UNESCO depuis 2015. Un rouge, c'est du pinot noir ; un blanc, presque toujours du chardonnay.",
Beaujolais:"Le Beaujolais, c'est le gamay sur le granite. On met les grappes entières en cuve, ce qui donne ces vins juteux et fruités. Ses dix crus n'ont rien à voir avec le beaujolais nouveau.",
"Rhône":"La vallée du Rhône est une route du vin depuis les Romains. Au nord, la syrah s'accroche à des pentes raides ; au sud, le grenache profite du soleil et du mistral.",
Loire:"Le plus long fleuve de France, et l'un de ses vignobles les plus variés. Les rois y ont bâti leurs châteaux et bu les vins du coin. Le style est frais, digeste, tout en finesse.",
Alsace:"Entre les Vosges et le Rhin, l'Alsace a changé plusieurs fois de pays et gardé les deux cultures. C'est l'une des rares régions de France où le nom du cépage est en grand sur l'étiquette.",
Champagne:"Un climat froid, des sols de craie et une deuxième fermentation en bouteille : c'est ce qui fait naître les bulles.",
Languedoc:"Longtemps l'usine à vin de la France, le Languedoc a misé sur la qualité. Garrigue, vieux carignans et vignerons audacieux en font aujourd'hui un beau terrain de bons plans.",
Roussillon:"Au pied des Pyrénées, en pays catalan, avec énormément de soleil et de vent. Des vieilles vignes de grenache, et une grande tradition de vins doux.",
Provence:"Les Grecs ont apporté la vigne à Marseille il y a 2 600 ans : c'est le plus vieux vignoble de France. Aujourd'hui, le rosé y est roi.",
Corse:"Une montagne dans la mer, avec des cépages bien à elle comme le nielluccio et le sciaccarello. Le maquis se retrouve dans le verre.",
Jura:"Un petit vignoble au goût unique, entre Bourgogne et Suisse. Le savagnin élevé sous voile lui donne ses arômes de noix.",
Savoie:"Des vignes au pied des Alpes, sur des pentes parfois très raides, avec des cépages de montagne comme la jacquère ou la mondeuse.",
Espagne:"L'Espagne a la plus grande surface de vignes au monde. Elle aime laisser vieillir ses rouges : « crianza », « reserva » et « gran reserva » indiquent ce temps d'élevage.",
Italie:"Les Grecs appelaient déjà le sud de l'Italie « Œnotria », la terre du vin. Le pays compte des centaines de cépages, presque un par vallée.",
Portugal:"Le Portugal garde précieusement ses propres cépages, plus de 200. Et c'est le pays du liège : une bonne partie des bouchons du monde vient de là.",
Argentine:"La vigne pousse en altitude, au pied des Andes, arrosée par la fonte des neiges.",
"États-Unis":"En 1976, à Paris, des dégustateurs français ont placé à l'aveugle des vins californiens devant de grands crus français. Le monde du vin ne s'en est jamais remis.",
Australie:"Des vignes de syrah parmi les plus vieilles du monde, plantées au XIXe siècle et épargnées par le phylloxéra.",
"Nouvelle-Zélande":"Un vignoble tout jeune : les premiers sauvignons de Marlborough datent des années 1970, et ils ont conquis la planète.",
France:"Un vin sans région précise : le vigneron est libre de ses cépages et de ses mélanges. On y trouve du très simple comme de vraies pépites."};
const CEP={Merlot:"rondeur et fruits noirs","Cabernet Sauvignon":"cassis et structure","Cabernet Franc":"framboise et fraîcheur",Malbec:"mûre et couleur profonde",Tannat:"puissance et tanins",Syrah:"poivre et violette",Shiraz:"épices et fruits mûrs",Grenache:"fruits rouges mûrs et chaleur",Mourvèdre:"cuir et fruits noirs",Carignan:"garrigue et caractère",Cinsault:"légèreté et fruits rouges","Pinot Noir":"cerise et finesse",Gamay:"fruits rouges croquants",Négrette:"violette et réglisse","Fer Servadou":"poivre et cassis",Chardonnay:"fleurs blanches et beurre",Sauvignon:"agrumes et vivacité",Sémillon:"miel et rondeur",Muscadelle:"parfum de fleurs",Chenin:"coing et belle acidité",Riesling:"citron et droiture",Gewurztraminer:"rose et litchi",Viognier:"abricot et fleurs","Petit Manseng":"fruits confits et fraîcheur","Gros Manseng":"agrumes et fruits exotiques","Melon de Bourgogne":"citron et sel",Muscat:"raisin frais",Savagnin:"noix et épices",Nielluccio:"maquis et fruits rouges",Sciaccarello:"poivre et finesse",Tempranillo:"cerise et cuir",Sangiovese:"cerise acidulée",Nebbiolo:"rose et tanins fermes",Meunier:"fruit et souplesse"};
/* Vins avec leur vraie photo : appellation | maison | cuvée | style | photo. Photos : contributeurs Open Food Facts, licence CC BY-SA 3.0 */
`Bergerac|La Cave d'Augustin Florent||rr|3245414914704-d
Côtes de Bergerac|Roc de Breyssac|Moelleux|mo|3256220653091-d
Monbazillac|Château Haut-Marsalet||mo|3423290185450
Cahors|Clos des Batuts||rp|3540803257524-d
Buzet|L'Intact|sans sulfites|rr|08811712
Côtes de Duras|Berticot|BB de Berticot|bv|3259869654917
Gaillac|Domaine de Labarthe||rr|3565461115405
Jurançon|Viguerie Royale|Cuvée du Baptême|mo|3300943335076
Côtes de Gascogne|Domaine Tariquet|Rosé de Pressée|ro|3359880100247
Côtes de Gascogne|Domaine de Joÿ|Saint-André|bx|3760174330637
Bordeaux|Baron de Lestac||rr|3211203433220
Bordeaux|Mouton Cadet||rr|3262151637376
Bordeaux Supérieur|Léo by Léo||rr|3662312014297
Côtes de Bourg|Château Relais de la Poste||rr|3455882015029
Blaye - Côtes de Bordeaux|Château Haut Lalande||rr|3480520300489
Lussac - Saint-Émilion|Vieux Château Chambeau||rr|3507050002185
Montagne - Saint-Émilion|La Cave d'Augustin Florent||rr|3245414538757-d
Médoc|Chevalier de Landérac||rp|3256220367523-d
Haut-Médoc|Château Barreyres||rp|3211209133452
Haut-Médoc|Les Hauts de Trintaudon||rp|3286170807121
Saint-Julien|Château du Glana||rp|3760150610159-d
Graves|Château Les Queyrats||rr|20466961
Sauternes|La Cave d'Augustin Florent||mo|3245414984219-d
Bourgogne|Couvent des Visitandines|Pinot Noir|rl|3040072714631
Aloxe-Corton|Émile Chandesais||rp|3267681356827
Givry|Vignerons de Buxy|Buissonnier|rr|3330540102221
Crémant de Bourgogne|Veuve Ambal|Grande Cuvée|bu|3299641100010
Beaujolais|Domaine du Perchoir||rl|3760011901068-d
Morgon|Arnaud Aucœur|Côte du Py|rr|3760014286209
Brouilly|Expert Club||rl|3250390290544-d
Moulin-à-Vent|Arnaud Aucœur||rr|3760014287466-d
Saint-Amour|Domaine des Préaux||rl|3264380081326
Côtes du Rhône|E. Guigal||rr|3536650501002
Côtes du Rhône|Les Combes de Saint-Sauveur||rr|3211203421852
Côtes du Rhône Villages|Cellier des Dauphins||rr|14001475
Rasteau|Ortas||rp|3271923133015
Cairanne|Famille Perrin|Peyre Blanche|rp|3296180000696
Ventoux|Caroline Bonnefoy|Les 3 Terres|rr|3700412103005
Luberon|Marrenon|Petula|ro|3256811113911
Crozes-Hermitage|Cave de Tain|Les 3 Lys|rr|3234783143433
Saint-Joseph|M. Chapoutier||rp|3222473272303
Muscat de Beaumes-de-Venise|SCA Rhônes||vd|3280790000054-d
Saumur-Champigny|Domaine d'Aunis||rl|3149070028587
Saumur-Champigny|Domaine de la Roberdière||rl|3660989119758-d
Bourgueil|La Cave d'Augustin Florent||rr|3245414712102
Saint-Nicolas-de-Bourgueil|La Cave d'Augustin Florent||rl|3245415839044
Anjou|Baron de la Varière||rl|3464670001519-d
Coteaux du Layon|Expert Club||mo|3250390423881-d
Vouvray|C. Greffe|Brut|bu|3215190002780-d
Touraine|Secrets de Chai|Sauvignon|bv|3215190002513-d
Menetou-Salon|Domaine de Jesmet||bv|3463310025243-d
Quincy|Domaine Philippe Portier||bv|3544980009914
Cabernet d'Anjou|Château de Mauny||ro|3507110014653
Crémant de Loire|Marque U|Brut|bu|3256221981773-d
Riesling d'Alsace|Cave de Beblenheim||bv|3267980900042
Pinot Gris d'Alsace|Wolfberger||ba|3221249450341
Sylvaner d'Alsace|Rosenhof||bv|3256220653381-d
Crémant d'Alsace|Wolfberger|Rosé|bu|3221240002952
Champagne|Nicolas Feuillatte|Grande Réserve|bu|3282946015837
Champagne|G.H. Mumm|Cordon Rouge|bu|3043700103715
Champagne|Veuve Clicquot|Brut|bu|3049610004104-d
Champagne|Deutz|Brut|bu|3359952005005
Champagne|Tsarine|Cuvée Premium|bu|3416181017169
Corbières|Château Vaugelas||rr|3443660001760
Minervois|Artix||rr|3700956501954
Fitou|Réserve des Tamaris||rp|3660989255869-d
Saint-Chinian|Col de la Serre||rr|3379431111713
Faugères|Mas Olivier||rp|3270871036034-d
Picpoul de Pinet|Ormarine||bv|3186127761219
Pays d'Oc|Roche Mazet|Merlot|rr|3175520018655
Banyuls|Itinéraire de nos Régions|Traditionnel|vd|3250390030959-d
Muscat de Rivesaltes|Château de Caladroy||vd|3576781030675
Côtes de Provence|Au Bonheur des Dames||ro|3770010350002-d
Côtes de Provence|Haussmann|Sélection|ro|3438910871217
Bandol|La Cave d'Augustin Florent|Rosé|ro|3245415830959
Vin de Savoie|Domaine Charles Gonnet|Chignin|bv|3416890000100
Rioja|Marqués de Cáceres||rp|8410406311006-d
Prosecco|Riccadonna||bu|8000368202605-d
Porto|Sandeman|Ruby|vd|5601083001585-d
Chablis|Famille Brocard|Sainte Céline|bv|3436804103413
Tavel|Château d'Aquéria||ro|3481661065756
Saumur|Terre de Brézé|Chenin|bv|3760188290514
Pécharmant|Domaine des Costes|Cuvée Tradition|rp|3502680000020-d
Pécharmant|Château Corbiac||rp|3760025600087
Pécharmant|Château Le Charmeil||rp|3392320680725-d
Madiran|Clos de l'Église||rp|3760079840064
Madiran|Domaine Moutha||rp|3270250384657
Meursault|Guy Bocard|Charmes Premier Cru|ba|2000000001497
Saint-Véran|Domaine Clos de Chevigne||ba|3760165608868
Mâcon-Villages|Clos de Pize||bv|3443200820189
Sancerre|Florian Mollet||bv|3285640110525-d
Sancerre|Domaine Pierre Martin|Chavignol|bv|3770002602065
Arbois|Fruitière Vinicole d'Arbois|Savagnin|ba|3305490003546-d
Pomerol|Château du Tailhas||rp|3660989153066
Pomerol|Le Carillon de Rouget||rp|3258691587646
Mercurey|Albert Bichot||rr|3296311134009
Pouilly-Fuissé|Clos Reyssier||ba|3490870262016
Chinon|Domaine de la Morandière||rr|3512673118755
Chinon|Prince de la Devinière||rr|3172250000134
Savennières|Moulin de Chauvigné||ba|3570550000432-d
Muscadet Sèvre-et-Maine|Château de la Métairie||bv|3586260205111-d
Muscadet Sèvre-et-Maine|Domaine Gadais|Tradition|bv|3541740001263-d
Pinot Blanc d'Alsace|Jean-Victor Schutz||bv|3760039905215
Chianti Classico|Valiano||rr|8007674005074-d
Saint-Émilion|Château Grand Bigaroux||rp|3192371104214-d
Saint-Émilion|Léo de la Gaffelière||rp|3662312016949-d
Pessac-Léognan|Château Olivier||rp|3760072792513-d
Entre-deux-Mers|La Cave d'Augustin Florent||bv|3245415566780-d
Fleurie|Domaine de la Madone||rl|3760067610013
Gewurztraminer d'Alsace|Cave de Turckheim||bx|3274550822260-d
Chignin-Bergeron|Jean-François Quénard|Au Pied des Tours|bx|2000000069136
Mendoza|Morador|Malbec|rp|01558098
Fronton|Château Saint-Louis||rr|3760081153046
Pacherenc du Vic-Bilh|Chênaie du Tilh||mo|3270040270139
Marcillac|Les Burons||rl|3373380000210
Pauillac|La Tourelle de Croizet-Bages||rp|3450301123408-d
Chablis Premier Cru|Olivier Tricon|Montée de Tonnerre|ba|3506124250118
Volnay|Hospices de Beaune|Santenots, Cuvée Gauvain|rr|3296311160015
Puligny-Montrachet|Jean Féry et Fils|Les Nosroyes|ba|2000000069109
Beaujolais-Villages|Baronne du Chatelard|Vieilles Vignes|rl|3760050613090
Châteauneuf-du-Pape|Clos de la Font du Pape||rp|3760145709202-d
Gigondas|Le Forlancier||rp|3453169173288
Cornas|Cave de Tain|Grand Classique|rp|3234787103907-d
Condrieu|Roland Grangier|Les Terrasses|bx|3760164011454
Beaumes-de-Venise|Rhonéa|Terres du Trias|rp|3280790011531
Pouilly-Fumé|Domaine Moreux||bv|3453555800057
Muscat d'Alsace|Wolfberger||bx|3221249550348-d
Limoux|Château Villelongue|Chardonnay|ba|3500610112157
Maury|Reflets de France|Grenat|vd|3245390159090-d
Rivesaltes|Vabé||vd|3013010005412
Côtes du Jura|Marcel Cabelier|Chardonnay|ba|3570590109355-d
Château-Chalon|Marcel Cabelier||ba|3570590109379
Valpolicella|Brigaldara||rl|8032610361020-d
Montravel|Château Pique-Sègue||bv|3245390244611-d
Saussignac|Époque||mo|3700898214066
Irouléguy|Domaine Mourguy||rp|3489720000434
Castillon - Côtes de Bordeaux|Château d'Aiguilhe||rr|3258691444741
Castillon - Côtes de Bordeaux|Château La Rose Beauséjour||rr|3230711726020-d
Fronsac|Château La Venelle||rp|3433330059733
Canon-Fronsac|Château Caillou||rp|3433330061873
Saint-Émilion Grand Cru|Château La Grâce Dieu Les Menuts||rp|3760196260141
Puisseguin - Saint-Émilion|Château Fongaban||rr|3770009106023
Lalande-de-Pomerol|Château Vieille Dynastie||rr|3760172290223
Moulis|Château Poujeaux||rp|3441941111108
Listrac-Médoc|Château La Bécade||rp|3326801192049-d
Margaux|Château du Tertre||rp|3277034723404
Saint-Estèphe|Tour des Termes|Préface|rp|3466661401902
Loupiac|Château Pontac||mo|3760237477484
Bourgogne Aligoté|Albert Bichot||bv|0087113111205
Hautes-Côtes de Nuits|Hudelot-Bajard||rl|3463640045805
Hautes-Côtes de Beaune|Albert Bichot||rl|3296311170007
Gevrey-Chambertin|Domaine Trapet||rp|3494967200004
Pommard|Bouchard Père et Fils||rp|3337694099278
Beaune|Henri de Villamont||rr|3760004143635
Chassagne-Montrachet|Louis Latour||ba|3566921151216
Juliénas|Mommessin||rl|3264380082835
Chiroubles|Domaine du Pressoir Fleuri|Vieilles Vignes|rl|3760011909606
Vacqueyras|Rhonéa|Fontimple|rp|3338692320418
Lirac|Château de Montfaucon||rp|3760007340024
Côte-Rôtie|E. Guigal|Brune et Blonde|rp|3536650102001
Montlouis|Domaine de la Taille aux Loups|Rémus|ba|2000000111628-d
Alsace Grand Cru|Wolfberger|Steinert|ba|3221249863158
Minervois-La Livinière|Domaine des Garennes||rp|3245390248329-d
Pic Saint-Loup|Mazet|Cuvée Réserve|rp|3186128028366
Languedoc|Mythique||rr|3308440039435
Côtes du Roussillon Villages|Gérard Bertrand|La Combe du Roy|rp|3514120106650
Côtes du Roussillon|Domaine Cazes|John Wine|rr|3248847750208-d
Collioure|Domaine de la Rectorie|L'Argile|ba|3346040034429
Coteaux d'Aix-en-Provence|Le Cellier de Saint-Louis||ro|3269210254611
Patrimonio|Domaine Leccia||rp|3354720000015-d
Vin de Corse|L'Âme du Terroir||rr|3257981174849`.split("\n").forEach(l=>{const[app,dom,cuv,sty,ph]=l.split("|"),x=IDEES.find(x=>x.dom===dom&&x.app===app&&!x.ph&&!x.cuv===!cuv);if(x)Object.assign(x,{ph,sty,cuv});else IDEES.push({app,dom,cuv,sty,ph,w:""})});
