package com.coworkingjungle.xml;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.xml.validation.Schema;

/** Exports the bookings, validates good and bad files, and runs the XPath queries. */
public final class XmlDemo {

    private XmlDemo() {
    }

    public static void main(String[] args) throws Exception {
        Path dir = Paths.get(args.length > 0 ? args[0] : "samples");
        Files.createDirectories(dir);
        Schema schema = XsdValidator.loadSchema();

        Bookings data = BookingXmlExporter.loadFromDatabase();
        Path good = dir.resolve("bookings.xml");
        BookingXmlExporter.write(data, good, schema);
        System.out.println("Exported " + data.getBooking().size() + " bookings to " + good.toAbsolutePath());

        report("bookings.xml", good, schema);
        report("invalid-bookings.xml", dir.resolve("invalid-bookings.xml"), schema);

        XPathQueries.run(good);
    }

    private static void report(String name, Path file, Schema schema) {
        String error = XsdValidator.validate(file, schema);
        System.out.println("Validation of " + name + ": " + (error == null ? "VALID" : "INVALID -> " + error));
    }
}