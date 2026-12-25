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
Choucroute|saucisse chou alsace|Viande blanche|bv|Riesling d'Alsace, Sylvaner d'Alsace, Pinot Blanc d'Alsace|La vivacité du riesling allège le plat.
Charcuterie|saucisson jambon planche pate rillettes apero|Apéro et entrées|rl,ro|Brouilly, Saumur-Champigny, Marcillac|Un rouge frais et gourmand.
Plateau de fruits de mer|huitres crevettes bulots crustaces|Poisson et mer|bv,bu|Muscadet Sèvre-et-Maine, Chablis, Picpoul de Pinet|Sec, vif et un peu salin.
Huîtres|coquillages fruits de mer noel|Poisson et mer|bv,bu|Muscadet Sèvre-et-Maine, Entre-deux-Mers, Chablis|Un blanc tranchant, jamais un rouge tannique.
Moules-frites|moules marinieres|Poisson et mer|bv|Muscadet Sèvre-et-Maine, Picpoul de Pinet, Entre-deux-Mers|Simple, sec, frais.
Coquilles Saint-Jacques|st jacques noix|Poisson et mer|ba,bv|Chablis Premier Cru, Meursault, Savennières|Un blanc fin et ample pour leur douceur.
Homard, langouste|crustace homard langoustine gambas|Poisson et mer|ba,bu|Puligny-Montrachet, Champagne, Pessac-Léognan|Plat noble, grand blanc.
Saumon grillé|poisson pave|Poisson et mer|ba,ro,rl|Saint-Véran, Tavel, Sancerre|Poisson gras : du volume, ou un rouge très léger.
Saumon fumé|toast blinis noel|Apéro et entrées|bv,bu|Chablis, Riesling d'Alsace, Champagne|L'acidité nettoie le gras et le fumé.
Poisson blanc au four|cabillaud bar dorade lieu colin sole|Poisson et mer|bv,ba|Cassis, Sancerre, Chablis|Un blanc net qui laisse parler le poisson.
Poisson en sauce, beurre blanc|sandre brochet creme|Poisson et mer|ba|Savennières, Vouvray, Pouilly-Fuissé|Le chenin adore le beurre blanc.
Thon rouge|thon grille mi cuit|Poisson et mer|rl,ro|Pinot Noir d'Alsace, Tavel, Saumur-Champigny|Presque une viande : un rouge léger passe très bien.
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
Tarte aux pommes, tatin|dessert fruit caramel|Dessert|mo|Coteaux du Layon, Jurançon, Monbazillac|La pomme caramélisée adore le chenin doux.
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
