package sn.polytech.actualites.soap.endpoint;

import java.io.StringWriter;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

final class SoapXml {

    static final String NAMESPACE = "http://polytech.sn/actualites/soap";

    private SoapXml() {
    }

    static String text(Element root, String tag) {
        NodeList nodes = root.getElementsByTagNameNS(NAMESPACE, tag);
        if (nodes.getLength() == 0) {
            nodes = root.getElementsByTagName(tag);
        }
        return nodes.getLength() == 0 ? "" : nodes.item(0).getTextContent();
    }

    static Document newDocument(String rootName) {
        try {
            Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
            Element root = document.createElementNS(NAMESPACE, "ns2:" + rootName);
            document.appendChild(root);
            return document;
        } catch (Exception e) {
            throw new IllegalStateException("Impossible de creer la reponse SOAP", e);
        }
    }

    static Element add(Element parent, String name, Object value) {
        Element element = parent.getOwnerDocument().createElementNS(NAMESPACE, "ns2:" + name);
        element.setTextContent(value == null ? "" : String.valueOf(value));
        parent.appendChild(element);
        return element;
    }

    static DOMSource source(Document document) {
        return new DOMSource(document);
    }

    static String toText(Document document) {
        try {
            StringWriter writer = new StringWriter();
            var transformer = TransformerFactory.newInstance().newTransformer();
            transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
            transformer.transform(new DOMSource(document), new StreamResult(writer));
            return writer.toString();
        } catch (Exception e) {
            throw new IllegalStateException("Impossible de convertir le XML", e);
        }
    }
}
