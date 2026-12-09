package com.coworkingjungle.xml;

import java.nio.file.Path;
import java.util.Collections;
import java.util.Iterator;
import javax.xml.XMLConstants;
import javax.xml.namespace.NamespaceContext;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;

/** XPath queries on the exported bookings. The prefix cb is bound to the booking namespace. */
public final class XPathQueries {

    static final String NS = "http://coworkingjungle.com/xml/booking";

    private XPathQueries() {
    }

    public static void run(Path xml) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        Document doc = factory.newDocumentBuilder().parse(xml.toFile());

        XPath xp = XPathFactory.newInstance().newXPath();
        xp.setNamespaceContext(new NamespaceContext() {
            @Override
            public String getNamespaceURI(String prefix) {
                return "cb".equals(prefix) ? NS : XMLConstants.NULL_NS_URI;
            }

            @Override
            public String getPrefix(String uri) {
                return NS.equals(uri) ? "cb" : null;
            }

            @Override
            public Iterator<String> getPrefixes(String uri) {
                return Collections.emptyIterator();
            }
        });

        System.out.println("--- XPath queries ---");
        number(xp, doc, "Confirmed bookings",
                "count(//cb:booking[cb:status='CONFIRMED'])");
        number(xp, doc, "Seats booked (confirmed)",
                "sum(//cb:booking[cb:status='CONFIRMED']/cb:seats)");
        nodes(xp, doc, "Bookings with more than one seat",
                "//cb:booking[cb:seats > 1]/cb:resourceName");
        nodes(xp, doc, "Resources booked by Student Two",
                "//cb:booking[cb:userName='Student Two' and cb:status='CONFIRMED']/cb:resourceName");
    }

    private static void number(XPath xp, Document doc, String label, String expr) throws Exception {
        double value = (Double) xp.evaluate(expr, doc, XPathConstants.NUMBER);
        System.out.println(label + ": " + (long) value);
    }

    private static void nodes(XPath xp, Document doc, String label, String expr) throws Exception {
        NodeList list = (NodeList) xp.evaluate(expr, doc, XPathConstants.NODESET);
        System.out.println(label + ": " + list.getLength());
        for (int i = 0; i < list.getLength(); i++) {
            System.out.println("  - " + list.item(i).getTextContent());
        }
    }
}