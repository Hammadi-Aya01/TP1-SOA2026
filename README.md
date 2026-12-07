# TP1 : Modélisation XML et Interrogation XPath avec Maven en Java

**Matière :** Architecture SOA et services web — LSI3
**Domaine choisi :** Restaurant (catégories, plats, commandes)

## 1. Structure du projet

```
tp1-xml-xpath/
├── pom.xml
├── README.md
└── src/main/
    ├── java/tn/fss/tp1/Main.java
    └── resources/
        ├── restaurant.xml
        └── restaurant.xsd
```

## 2. Modélisation XML

Le document a pour racine `<restaurant nom="...">` et contient trois parties :

| Entité | Élément | Contenu |
|---|---|---|
| Catégorie | `<categorie id="...">` | libellé (Entrée, Plat principal, Dessert) |
| Plat | `<plat id="..." categorie="..." promotion="...">` | `nom`, `prix`, `disponible`, `ingredients/ingredient` |
| Commande | `<commande id="..." table="..." date="...">` | une ou plusieurs `<ligne plat="..." quantite="..."/>` |

**Choix de modélisation :**
- Les identifiants (`id`) et les liens (`categorie`, `plat`) ainsi que l'indicateur `promotion` sont des **attributs** : ce sont des métadonnées.
- Les données descriptives d'un plat (nom, prix, disponibilité, ingrédients) sont des **éléments** : plus lisibles et extensibles.
- Les relations sont faites par **référence** (un plat référence sa catégorie, une ligne de commande référence un plat) pour éviter la duplication.
- Un plat contient une liste d'ingrédients et une commande contient plusieurs lignes (relation 1..n).

## 3. Schéma XSD

Le fichier `restaurant.xsd` décrit la structure attendue :
- **Types complexes** : `PlatType`, `CommandeType`, `LigneType` avec `xs:sequence` pour l'ordre des éléments.
- **Contenu simple avec attribut** : `CategorieType` (texte + attribut `id`) via `xs:simpleContent` / `xs:extension`.
- **Type simple restreint** : `PrixType` = décimal strictement positif (`minExclusive 0`).
- **Types prédéfinis** : `xs:boolean` (disponible, promotion), `xs:positiveInteger` (table, quantité), `xs:date` (date).
- **Contraintes d'intégrité** : `xs:ID` / `xs:IDREF`, et `xs:key` / `xs:keyref` pour garantir qu'un plat référence une catégorie existante et qu'une ligne de commande référence un plat existant.
- `maxOccurs="unbounded"` pour les listes (catégories, plats, ingrédients, commandes, lignes).

## 4. Projet Maven (pom.xml)

- Java 1.8 (`maven.compiler.source/target`).
- L'API JAXP (`javax.xml.validation`, `javax.xml.xpath`, `javax.xml.parsers`) est incluse dans le JDK.
- Dépendance ajoutée : `xerces:xercesImpl` (implémentation du parseur et du validateur XML/XSD).

## 5. Classe principale `Main.java`

### 5.1 Validation XML/XSD
1. `SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI)` crée une fabrique de schémas W3C.
2. `factory.newSchema(new File("restaurant.xsd"))` charge le schéma.
3. `schema.newValidator()` crée un `Validator`.
4. `validator.validate(new StreamSource(...))` valide le XML ; une `SAXException` est levée si le document est invalide.

### 5.2 Interrogation XPath
1. Le document est chargé en DOM avec `DocumentBuilderFactory` / `DocumentBuilder`.
2. `XPathFactory.newInstance().newXPath()` crée un objet `XPath`.
3. Chaque requête est compilée avec `xpath.compile(...)` en `XPathExpression`, puis évaluée avec `evaluate(doc, XPathConstants.NODESET / NUMBER / STRING)`.

## 6. Requêtes XPath utilisées

| # | Objectif | Expression XPath |
|---|---|---|
| 1 | Noms de tous les plats | `/restaurant/plats/plat/nom/text()` |
| 2 | Plats en promotion | `/restaurant/plats/plat[@promotion='true']/nom/text()` |
| 3 | Plats disponibles à moins de 10 DT | `/restaurant/plats/plat[disponible='true' and prix < 10]/nom/text()` |
| 4 | Plats de la catégorie « Plat principal » | `/restaurant/plats/plat[@categorie = /restaurant/categories/categorie[.='Plat principal']/@id]/nom/text()` |
| 5 | Plats contenant de l'oeuf | `/restaurant/plats/plat[ingredients/ingredient='Oeuf']/nom/text()` |
| 6 | Nombre total de plats | `count(/restaurant/plats/plat)` |
| 7 | Plat le plus cher | `/restaurant/plats/plat[not(prix < /restaurant/plats/plat/prix)]/nom/text()` |

## 7. Test et résultats

Exécution de `Main` :

```
Le document XML est VALIDE par rapport au schéma XSD.

Noms de tous les plats :
  - Brik à l'oeuf
  - Salade méchouia
  - Couscous au poisson
  - Ojja merguez
  - Assida zgougou

Plats en promotion :
  - Salade méchouia
  - Ojja merguez

Plats disponibles à moins de 10 DT :
  - Brik à l'oeuf
  - Salade méchouia
  - Assida zgougou

Plats principaux :
  - Couscous au poisson
  - Ojja merguez

Plats contenant de l'oeuf :
  - Brik à l'oeuf
  - Ojja merguez

Nombre total de plats : 5
Plat le plus cher : Couscous au poisson
```

**Test d'un document invalide :** si on met par exemple `<prix>-8</prix>`, la validation affiche :

```
Le document XML est INVALIDE : cvc-minExclusive-valid: Value '-8' is not facet-valid with respect to minExclusive '0.0' for type 'PrixType'.
```

et les requêtes XPath ne sont pas exécutées.
