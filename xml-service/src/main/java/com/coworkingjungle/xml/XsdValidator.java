package com.coworkingjungle.xml;

import java.io.IOException;
import java.net.URL;
import java.nio.file.Path;
import javax.xml.XMLConstants;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import org.xml.sax.SAXException;

/** Validates XML files against bookings.xsd using the JAXP validation API. */
public final class XsdValidator {

    private XsdValidator() {
    }

    public static Schema loadSchema() throws SAXException {
        URL url = XsdValidator.class.getResource("/bookings.xsd");
        if (url == null) {
            throw new IllegalStateException("bookings.xsd is not on the classpath");
        }
        return SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI).newSchema(url);
    }

    /** Returns null if the file is valid, otherwise the first validation error. */
    public static String validate(Path xml, Schema schema) {
        try {
            schema.newValidator().validate(new StreamSource(xml.toFile()));
            return null;
        } catch (SAXException e) {
            return e.getMessage();
        } catch (IOException e) {
            return "cannot read file: " + e.getMessage();
        }
    }
}