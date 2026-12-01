package fr.miage.collectivit.usersservice.datagen;

import java.util.List;

public final class LilleLocationPool {

  private static final String CAT_ALIMENTATION = "Alimentation";

  private static final String IMG_BAKERY =
      "https://images.unsplash.com/photo-1509440159596-0249088772ff";
  private static final String IMG_BOOKS =
      "https://images.unsplash.com/photo-1526721940322-10fb6e3ae94a";
  private static final String IMG_CHOCOLATE =
      "https://images.unsplash.com/photo-1549007994-cb92caebd54b";
  private static final String IMG_CHEESE =
      "https://images.unsplash.com/photo-1452195100486-9cc805987862";
  private static final String IMG_WINE_BEER =
      "https://images.unsplash.com/photo-1510812431401-41d2bd2722f3";
  private static final String IMG_FLOWERS =
      "https://images.unsplash.com/photo-1526047932273-341f2a7631f9";
  private static final String IMG_FASHION =
      "https://images.unsplash.com/photo-1441986300917-64674bd600d8";
  private static final String IMG_GROCERY =
      "https://images.unsplash.com/photo-1578916171728-46686eac8d58";
  private static final String IMG_COFFEE =
      "https://images.unsplash.com/photo-1447933601403-0c6688de566e";
  private static final String IMG_PASTRY =
      "https://images.unsplash.com/photo-1559553156-2e97137af16f";
  private static final String IMG_LEATHER =
      "https://images.unsplash.com/photo-1548036328-c9fa89d128fa";
  private static final String IMG_SOAP =
      "https://images.unsplash.com/photo-1607006314188-75c138cf15d3";
  private static final String IMG_DELI =
      "https://images.unsplash.com/photo-1534483509719-3feaee7c30da";
  private static final String IMG_MEAT =
      "https://images.unsplash.com/photo-1607623814075-e51df1bdc82f";
  private static final String IMG_BIO = "https://images.unsplash.com/photo-1542838132-92c53300491e";
  private static final String IMG_BIKE =
      "https://images.unsplash.com/photo-1485965120184-e220f721d03e";
  private static final String IMG_SPICES =
      "https://images.unsplash.com/photo-1596040033229-a9821ebd058d";
  private static final String IMG_CROISSANT =
      "https://images.unsplash.com/photo-1555507036-ab1f4038808a";
  private static final String IMG_TEA =
      "https://images.unsplash.com/photo-1576092768241-dec231879fc3";
  private static final String IMG_JAM =
      "https://images.unsplash.com/photo-1589135233689-d56d81e35ff9";

  private LilleLocationPool() {}

  public record ShopTemplate(
      String name,
      String address,
      String category,
      double latitude,
      double longitude,
      String imageUrl) {}

  public record ProductTemplate(
      String reference,
      String name,
      String description,
      double price,
      int stockQuantity,
      String imageUrl) {}

  public record GiftTemplate(String name, String description, int pointsCost, String imageUrl) {}

  private static final List<ShopTemplate> SHOPS =
      List.of(
          // Lille Centre & Grand Place
          new ShopTemplate(
              "Boulangerie du Théâtre",
              "12 Place du Théâtre, 59000 Lille",
              CAT_ALIMENTATION,
              50.6375,
              3.0645,
              IMG_BAKERY),
          new ShopTemplate(
              "Librairie Le Furet Lillois",
              "15 Place du Général-de-Gaulle, 59000 Lille",
              "Culture & Loisirs",
              50.6368,
              3.0632,
              IMG_BOOKS),
          new ShopTemplate(
              "Chocolaterie Meert & Co",
              "27 Rue Esquermoise, 59800 Lille",
              CAT_ALIMENTATION,
              50.6385,
              3.0610,
              IMG_CHOCOLATE),
          new ShopTemplate(
              "Fromagerie Philippe Olivier",
              "3 Rue du Curé Saint-Étienne, 59800 Lille",
              CAT_ALIMENTATION,
              50.6371,
              3.0618,
              IMG_CHEESE),
          new ShopTemplate(
              "Cave des Grands Crus Lillois",
              "45 Rue de Béthune, 59000 Lille",
              "Boissons & Vins",
              50.6342,
              3.0620,
              IMG_WINE_BEER),
          new ShopTemplate(
              "Fleuriste L'Écrin Végétal",
              "8 Rue Faidherbe, 59000 Lille",
              "Fleurs & Maison",
              50.6365,
              3.0675,
              IMG_FLOWERS),
          new ShopTemplate(
              "Optique Flandres Vision",
              "18 Rue Nationale, 59000 Lille",
              "Santé & Beauté",
              50.6358,
              3.0605,
              "https://images.unsplash.com/photo-1591076482161-42ce6da69f67"),
          new ShopTemplate(
              "Boutique Mode & Lin",
              "62 Rue de la Grande Chaussée, 59800 Lille",
              "Mode & Habillement",
              50.6402,
              3.0635,
              IMG_FASHION),
          new ShopTemplate(
              "Épicerie Fine Du Nord",
              "14 Rue Basse, 59800 Lille",
              CAT_ALIMENTATION,
              50.6391,
              3.0625,
              IMG_GROCERY),
          new ShopTemplate(
              "Torréfaction Flandre Café",
              "5 Rue Bartholomé Masurel, 59800 Lille",
              "Boissons & Café",
              50.6395,
              3.0640,
              IMG_COFFEE),

          // Vieux-Lille
          new ShopTemplate(
              "Boulangerie Paul Vieux-Lille",
              "8 Rue Doudin, 59800 Lille",
              CAT_ALIMENTATION,
              50.6415,
              3.0592,
              IMG_BAKERY),
          new ShopTemplate(
              "Pâtisserie Aux Merveilleux",
              "67 Rue de la Monnaie, 59800 Lille",
              CAT_ALIMENTATION,
              50.6408,
              3.0630,
              IMG_PASTRY),
          new ShopTemplate(
              "Maroquinerie du Vieux-Lille",
              "22 Rue de la Clef, 59800 Lille",
              "Mode & Accessoires",
              50.6380,
              3.0650,
              IMG_LEATHER),
          new ShopTemplate(
              "Bijouterie L'Étoile du Nord",
              "34 Rue Lepelletier, 59800 Lille",
              "Bijouterie",
              50.6388,
              3.0638,
              "https://images.unsplash.com/photo-1515562141207-7a88fb7ce338"),
          new ShopTemplate(
              "Herboristerie Flamande",
              "19 Rue de Pétérinck, 59800 Lille",
              "Santé & Bien-être",
              50.6410,
              3.0615,
              "https://images.unsplash.com/photo-1509316975850-ff9c5deb0cd9"),
          new ShopTemplate(
              "Galerie Art & Cadres",
              "5 Place aux Oignons, 59800 Lille",
              "Décoration & Art",
              50.6401,
              3.0598,
              "https://images.unsplash.com/photo-1513519245088-0e12902e5a38"),
          new ShopTemplate(
              "Savonnerie Artisanale Lilloise",
              "11 Rue des Chats-Bossus, 59800 Lille",
              "Cosmétique",
              50.6398,
              3.0628,
              IMG_SOAP),
          new ShopTemplate(
              "Boutique Gourmande Des Flandres",
              "4 Rue Jean-Jacques Rousseau, 59800 Lille",
              CAT_ALIMENTATION,
              50.6412,
              3.0642,
              IMG_DELI),

          // Wazemmes & Gambetta
          new ShopTemplate(
              "Primeur Marché Wazemmes",
              "38 Place Nouvelle Aventure, 59000 Lille",
              CAT_ALIMENTATION,
              50.6272,
              3.0495,
              "https://images.unsplash.com/photo-1610832958506-aa56368176cf"),
          new ShopTemplate(
              "Boucherie Halles de Wazemmes",
              "12 Rue Gambetta, 59000 Lille",
              CAT_ALIMENTATION,
              50.6285,
              3.0515,
              IMG_MEAT),
          new ShopTemplate(
              "Bazar Bio Gambetta",
              "142 Rue Léon Gambetta, 59000 Lille",
              "Bio & Écologie",
              50.6265,
              3.0470,
              IMG_BIO),
          new ShopTemplate(
              "Atelier Cycles Wazemmes",
              "21 Rue des Sarrazins, 59000 Lille",
              "Sport & Mobilité",
              50.6258,
              3.0482,
              IMG_BIKE),
          new ShopTemplate(
              "Quincaillerie Gambetta",
              "89 Rue Léon Gambetta, 59000 Lille",
              "Maison & Bricolage",
              50.6290,
              3.0535,
              "https://images.unsplash.com/photo-1581783342308-f792dbdd27c5"),
          new ShopTemplate(
              "Mille et Une Épices",
              "5 Rue Jules Guesde, 59000 Lille",
              "Épicerie du monde",
              50.6248,
              3.0510,
              IMG_SPICES),

          // La Madeleine & Saint-Maurice Pellevoisin
          new ShopTemplate(
              "Boulangerie Saint-Maurice",
              "52 Rue du Faubourg de Roubaix, 59000 Lille",
              CAT_ALIMENTATION,
              50.6425,
              3.0810,
              IMG_BAKERY),
          new ShopTemplate(
              "Pharmacie de la Madeleine",
              "74 Rue du Général de Gaulle, 59110 La Madeleine",
              "Santé & Beauté",
              50.6480,
              3.0725,
              "https://images.unsplash.com/photo-1586015555751-63bb77f4322a"),
          new ShopTemplate(
              "Poissonnerie Madeleinoise",
              "29 Rue Jeanne d'Arc, 59110 La Madeleine",
              CAT_ALIMENTATION,
              50.6495,
              3.0690,
              IMG_DELI),
          new ShopTemplate(
              "Cave Vins & Terroirs La Madeleine",
              "105 Rue du Général de Gaulle, 59110 La Madeleine",
              "Boissons & Vins",
              50.6510,
              3.0745,
              IMG_WINE_BEER),

          // Lambersart
          new ShopTemplate(
              "Pâtisserie de l'Avenue",
              "14 Avenue de l'Hippodrome, 59130 Lambersart",
              CAT_ALIMENTATION,
              50.6445,
              3.0320,
              IMG_PASTRY),
          new ShopTemplate(
              "Fleuriste Côté Jardin Lambersart",
              "88 Rue de la Carnoy, 59130 Lambersart",
              "Fleurs & Décoration",
              50.6470,
              3.0250,
              IMG_FLOWERS),
          new ShopTemplate(
              "Boucherie Traditionnelle du Canon d'Or",
              "42 Rue de Lille, 59130 Lambersart",
              CAT_ALIMENTATION,
              50.6460,
              3.0390,
              IMG_MEAT),

          // Marcq-en-Barœul
          new ShopTemplate(
              "Maison Fromagère Marcquoise",
              "32 Place du Général Leclerc, 59700 Marcq-en-Barœul",
              CAT_ALIMENTATION,
              50.6720,
              3.0950,
              IMG_CHEESE),
          new ShopTemplate(
              "Boulangerie du Croisé Laroche",
              "15 Boulevard Clemenceau, 59700 Marcq-en-Barœul",
              CAT_ALIMENTATION,
              50.6625,
              3.1080,
              IMG_BAKERY),
          new ShopTemplate(
              "Pressing Écologique du Parc",
              "9 Avenue Foch, 59700 Marcq-en-Barœul",
              "Services & Entretien",
              50.6680,
              3.0910,
              "https://images.unsplash.com/photo-1517677208171-0bc6725a3e60"),

          // Villeneuve d'Ascq
          new ShopTemplate(
              "Librairie Universitaire d'Ascq",
              "4 Boulevard de Valmy, 59650 Villeneuve-d'Ascq",
              "Culture & Fournitures",
              50.6210,
              3.1310,
              IMG_BOOKS),
          new ShopTemplate(
              "Coop Bio des Prés",
              "18 Rue des Vétérans, 59650 Villeneuve-d'Ascq",
              CAT_ALIMENTATION,
              50.6300,
              3.1420,
              IMG_BIO),
          new ShopTemplate(
              "Cycles & Réparations du Lac",
              "2 Avenue du Pont de Bois, 59650 Villeneuve-d'Ascq",
              "Sport & Mobilité",
              50.6275,
              3.1250,
              IMG_BIKE),

          // Roubaix
          new ShopTemplate(
              "Atelier Textile & Couture Roubaix",
              "45 Rue de l'Alma, 59100 Roubaix",
              "Mode & Artisanat",
              50.6930,
              3.1740,
              IMG_FASHION),
          new ShopTemplate(
              "Boulangerie La Roubaisienne",
              "12 Grand Place, 59100 Roubaix",
              CAT_ALIMENTATION,
              50.6915,
              3.1730,
              IMG_BAKERY),
          new ShopTemplate(
              "Épicerie Solidaire du Centre",
              "78 Boulevard de Paris, 59100 Roubaix",
              CAT_ALIMENTATION,
              50.6870,
              3.1680,
              IMG_GROCERY),

          // Tourcoing
          new ShopTemplate(
              "Café Brûlerie de Tourcoing",
              "18 Rue de Tournai, 59200 Tourcoing",
              "Boissons & Café",
              50.7230,
              3.1590,
              IMG_COFFEE),
          new ShopTemplate(
              "Librairie Carnot Tourcoing",
              "34 Boulevard Carnot, 59200 Tourcoing",
              "Culture & Loisirs",
              50.7210,
              3.1550,
              IMG_BOOKS));

  private static final List<ProductTemplate> PRODUCTS_CATALOG =
      List.of(
          new ProductTemplate(
              "PRD-BAG-01",
              "Baguette Tradition Label Rouge",
              "Baguette artisanale croustillante à fermentation lente",
              1.35,
              120,
              IMG_BAKERY),
          new ProductTemplate(
              "PRD-CRO-02",
              "Croissant au beurre AOP",
              "Pur beurre Charentes-Poitou feuilletage maison",
              1.50,
              80,
              IMG_CROISSANT),
          new ProductTemplate(
              "PRD-PAI-03",
              "Pain au Chocolat Maison",
              "Deux barres de chocolat noir pur beurre de cacao",
              1.65,
              75,
              IMG_CROISSANT),
          new ProductTemplate(
              "PRD-MER-04",
              "Merveilleux Spéculoos Petit Format",
              "Meringue fondante enrobée de crème fouettée spéculoos",
              3.90,
              45,
              IMG_PASTRY),
          new ProductTemplate(
              "PRD-MAR-05",
              "Marolles Fermier Affiné 350g",
              "Fromage au lait cru typique des Flandres affiné en cave",
              6.80,
              30,
              IMG_CHEESE),
          new ProductTemplate(
              "PRD-MIM-06",
              "Mimolette Vieille 18 mois 250g",
              "Pâte pressée non cuite au goût fruité et intense",
              7.20,
              35,
              IMG_CHEESE),
          new ProductTemplate(
              "PRD-BIE-07",
              "Bière Artisanale Blonde des Flandres 75cl",
              "Bière de dégustation houblonnée à cru 6.8%",
              5.90,
              60,
              IMG_WINE_BEER),
          new ProductTemplate(
              "PRD-CAF-08",
              "Café Grains Flandre Blend 250g",
              "Mélange Arabica d'Amérique du Sud torréfaction artisanale",
              6.50,
              50,
              IMG_COFFEE),
          new ProductTemplate(
              "PRD-THE-09",
              "Thé Noir Cité Lilloise 100g",
              "Thé noir parfumé aux agrumes et pétales de bleuet",
              7.90,
              40,
              IMG_TEA),
          new ProductTemplate(
              "PRD-CON-10",
              "Confiture Maison Chicorée & Pommes 220g",
              "Recette traditionnelle nordiste sans conservateurs",
              4.50,
              35,
              IMG_JAM),
          new ProductTemplate(
              "PRD-CHO-11",
              "Boîte de Gaufres Farcies Vergeoise x6",
              "Gaufres lilloises traditionnelles fourrées vergeoise",
              9.80,
              50,
              IMG_CHOCOLATE),
          new ProductTemplate(
              "PRD-TER-12",
              "Terrine Flamande au Genièvre 180g",
              "Terrine de porc fermier relevée au genièvre artisanal",
              5.20,
              40,
              IMG_DELI),
          new ProductTemplate(
              "PRD-LIV-13",
              "Guide Historique du Vieux-Lille",
              "Livre relié et illustré des secrets d'architecture de Lille",
              19.90,
              25,
              IMG_BOOKS),
          new ProductTemplate(
              "PRD-BOU-14",
              "Bouquet Champêtre des Flandres",
              "Fleurs fraîches de saison cultivées localement",
              24.00,
              20,
              IMG_FLOWERS),
          new ProductTemplate(
              "PRD-SAV-15",
              "Savon Bio à l'Huile de Lin 100g",
              "Savon artisanal saponifié à froid aux huiles locales",
              4.90,
              70,
              IMG_SOAP));

  private static final List<GiftTemplate> LOYALTY_GIFTS_TEMPLATES =
      List.of(
          new GiftTemplate(
              "Pain d'Épices Artisanal 250g",
              "Pain d'épices traditionnel pur miel de forêt et épices douces",
              35,
              IMG_BAKERY),
          new GiftTemplate(
              "Boîte de Palets Flamands au Beurre",
              "Biscuits sablés croustillants au beurre d'Arras",
              40,
              IMG_CHOCOLATE),
          new GiftTemplate(
              "Pot de Miel de Fleurs des Flandres 250g",
              "Miel récolté artisanalement dans la métropole lilloise",
              45,
              IMG_JAM),
          new GiftTemplate(
              "Sachet de Bêtises Menthe 200g",
              "Confiserie emblématique au sucre cuit et menthe fraîche",
              30,
              IMG_CHOCOLATE),
          new GiftTemplate(
              "Bière Triple Artisanale 33cl",
              "Bière cuivrée de dégustation médaillée d'or 8.5%",
              35,
              IMG_WINE_BEER),
          new GiftTemplate(
              "Tasse en Céramique ShopLoc Lille",
              "Mug artisanal émaillé aux couleurs des artisans de la MEL",
              50,
              "https://images.unsplash.com/photo-1514432324607-a09d9b4aefdd"),
          new GiftTemplate(
              "Savon Artisanal Lavande & Lin 100g",
              "Savon surgras enrichi à l'huile de lin biologique locale",
              40,
              IMG_SOAP),
          new GiftTemplate(
              "Paquet de Café Torréfié Vieux-Lille 250g",
              "Café moulu sélection d'altitude torréfié à la commande",
              60,
              IMG_COFFEE),
          new GiftTemplate(
              "Ramequin de Confit d'Oignons à la Bière 150g",
              "Accompagnement raffiné pour fromages et viandes de terroir",
              35,
              IMG_JAM),
          new GiftTemplate(
              "Carnet de Notes Toilé Faubourg de Lille",
              "Carnet ligné couverture lin beige avec ruban marque-page",
              45,
              IMG_BOOKS),
          new GiftTemplate(
              "Duo de Croissants & Baguette Tradition",
              "Viennoiseries fraîches du jour et baguette croustillante",
              30,
              IMG_CROISSANT),
          new GiftTemplate(
              "Petite Brioche au Sucre Perlé",
              "Brioche pur beurre fondante parsemée de perles de sucre",
              35,
              IMG_BAKERY),
          new GiftTemplate(
              "Jus de Pommes des Vergers du Nord 1L",
              "Jus de fruits 100% pur jus pressé artisanalement",
              40,
              IMG_BIO),
          new GiftTemplate(
              "Tablette Chocolat Noir Éclats de Gaufre 100g",
              "Chocolat de couverture 72% aux brisures de gaufres lilloises",
              45,
              IMG_CHOCOLATE),
          new GiftTemplate(
              "Pâté Flamand en Bocal 180g",
              "Pâté de campagne aux épices douces et bière ambrée",
              50,
              IMG_DELI));

  private static final List<GiftTemplate> VFP_PRIVILEGES_TEMPLATES =
      List.of(
          new GiftTemplate(
              "Panier Terroir Prestige des Flandres",
              "Gourmandises régionales d'exception, terrines, confitures et biscuits fins",
              250,
              IMG_GROCERY),
          new GiftTemplate(
              "Coffret Dégustation Bières Rares & Calice",
              "Sélection de 6 bières de micro-brasseries nordistes avec calice gravé",
              180,
              IMG_WINE_BEER),
          new GiftTemplate(
              "Bouteille Millésimée Champagne Brut Grand Cru",
              "Cuvée de prestige pour célébrer les moments uniques",
              350,
              IMG_WINE_BEER),
          new GiftTemplate(
              "Coffret Fromages Affinés & Pains Spéciaux",
              "Plateau de fromages d'artisan affineur et assortiment de pains au levain",
              220,
              IMG_CHEESE),
          new GiftTemplate(
              "Séance Privée Dégustation Vins & Chocolats",
              "Atelier découverte 2h avec un sommelier pour 2 personnes",
              400,
              IMG_WINE_BEER),
          new GiftTemplate(
              "Coffret Cosmétique Bio & Soins Sérénité",
              "Gamme complète de soins artisanaux à base d'extraits naturels régionaux",
              280,
              IMG_SOAP),
          new GiftTemplate(
              "Boîte Prestige Gaufres et Douceurs Lilloises",
              "Écrin luxueux de douceurs sucrées emblématiques de la métropole",
              200,
              IMG_CHOCOLATE),
          new GiftTemplate(
              "Sac Cabas Cuir Artisanal Fabriqué à Lille",
              "Cabas en cuir pleine fleur conçu et assemblé par un artisan sellier lillois",
              450,
              IMG_LEATHER),
          new GiftTemplate(
              "Coffret Thés Rares & Infusions du Nord",
              "Sélection de 4 thés d'exception en boîtes métalliques collector",
              190,
              IMG_TEA),
          new GiftTemplate(
              "Menu Dégustation Restaurant Étoilé Lillois",
              "Bon gastronomique valable dans les tables partenaires de la MEL",
              450,
              "https://images.unsplash.com/photo-1517248135467-4c7edcad34c4"),
          new GiftTemplate(
              "Terrine Prestige de Foie Gras au Genièvre 300g",
              "Recette exclusive d'artisan traiteur préparée à l'ancienne",
              320,
              IMG_DELI),
          new GiftTemplate(
              "Tablier Sommelier en Pur Lin des Flandres",
              "Tablier haut de gamme en lin brut naturel tissé dans la région",
              160,
              IMG_FASHION),
          new GiftTemplate(
              "Coffret Découverte Épices Rares & Huiles Nobles",
              "Flacons d'huiles première pression à froid et poivres d'exception",
              210,
              IMG_SPICES),
          new GiftTemplate(
              "Bougie Parfumée Cire Végétale Signature 300g",
              "Senteur boisée et fleurs de houblon coulée à la main à Lille",
              170,
              IMG_SOAP),
          new GiftTemplate(
              "Grand Assortiment Pâtisseries Fines & Macarons",
              "Boîte de 24 pièces fines élaborées par les grands maîtres pâtissiers",
              240,
              IMG_PASTRY));

  public static List<ShopTemplate> getShops() {
    return SHOPS;
  }

  public static List<ProductTemplate> getProductsCatalog() {
    return PRODUCTS_CATALOG;
  }

  public static List<GiftTemplate> getLoyaltyGiftsTemplates() {
    return LOYALTY_GIFTS_TEMPLATES;
  }

  public static List<GiftTemplate> getVfpPrivilegesTemplates() {
    return VFP_PRIVILEGES_TEMPLATES;
  }
}
