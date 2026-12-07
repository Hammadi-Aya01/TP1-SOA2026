package tn.fss.tp1;

import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpression;
import javax.xml.xpath.XPathFactory;
import java.io.File;

public class Main {

    private static final String XML_FILE = "src/main/resources/restaurant.xml";
    private static final String XSD_FILE = "src/main/resources/restaurant.xsd";

    public static void main(String[] args) throws Exception {
        // 1. Validation XML/XSD
        boolean valide = validerXML(XML_FILE, XSD_FILE);

        // 2. Interrogation XPath (seulement si le document est valide)
        if (valide) {
            interrogerXPath(XML_FILE);
        }
    }

    // ===================== 1. Validation XML / XSD =====================
    public static boolean validerXML(String xmlPath, String xsdPath) {
        try {
            SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            Schema schema = factory.newSchema(new File(xsdPath));
            Validator validator = schema.newValidator();
            validator.validate(new StreamSource(new File(xmlPath)));
            System.out.println("Le document XML est VALIDE par rapport au schéma XSD.");
            return true;
        } catch (SAXException e) {
            System.out.println("Le document XML est INVALIDE : " + e.getMessage());
            return false;
        } catch (Exception e) {
            System.out.println("Erreur : " + e.getMessage());
            return false;
        }
    }

    // ===================== 2. Interrogation XPath =====================
    public static void interrogerXPath(String xmlPath) throws Exception {
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = dbf.newDocumentBuilder();
        Document doc = builder.parse(new File(xmlPath));

        XPath xpath = XPathFactory.newInstance().newXPath();

        // Requête 1 : noms de tous les plats
        afficherListe(doc, xpath, "Noms de tous les plats :",
                "/restaurant/plats/plat/nom/text()");

        // Requête 2 : plats en promotion
        afficherListe(doc, xpath, "Plats en promotion :",
                "/restaurant/plats/plat[@promotion='true']/nom/text()");

        // Requête 3 : plats disponibles dont le prix est inférieur à 10 DT
        afficherListe(doc, xpath, "Plats disponibles à moins de 10 DT :",
                "/restaurant/plats/plat[disponible='true' and prix < 10]/nom/text()");

        // Requête 4 : plats de la catégorie "Plat principal" (jointure par id)
        afficherListe(doc, xpath, "Plats principaux :",
                "/restaurant/plats/plat[@categorie = /restaurant/categories/categorie[.='Plat principal']/@id]/nom/text()");

        // Requête 5 : plats contenant de l'oeuf
        afficherListe(doc, xpath, "Plats contenant de l'oeuf :",
                "/restaurant/plats/plat[ingredients/ingredient='Oeuf']/nom/text()");

        // Requête 6 : nombre total de plats
        XPathExpression exprCount = xpath.compile("count(/restaurant/plats/plat)");
        Double nb = (Double) exprCount.evaluate(doc, XPathConstants.NUMBER);
        System.out.println("\nNombre total de plats : " + nb.intValue());

        // Requête 7 : plat le plus cher
        XPathExpression exprMax = xpath.compile(
                "/restaurant/plats/plat[not(prix < /restaurant/plats/plat/prix)]/nom/text()");
        String plusCher = (String) exprMax.evaluate(doc, XPathConstants.STRING);
        System.out.println("Plat le plus cher : " + plusCher);
    }

    private static void afficherListe(Document doc, XPath xpath, String titre, String requete) throws Exception {
        XPathExpression expr = xpath.compile(requete);
        NodeList nodes = (NodeList) expr.evaluate(doc, XPathConstants.NODESET);
        System.out.println("\n" + titre);
        for (int i = 0; i < nodes.getLength(); i++) {
            System.out.println("  - " + nodes.item(i).getNodeValue());
        }
    }
}
