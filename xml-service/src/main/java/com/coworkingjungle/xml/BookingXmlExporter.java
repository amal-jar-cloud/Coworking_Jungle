package com.coworkingjungle.xml;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import javax.xml.validation.Schema;

/** Reads the bookings from PostgreSQL and writes them as XML. */
public final class BookingXmlExporter {

    private static final String SQL = """
            SELECT r.id, r.resource_id, res.name AS resource_name, u.full_name AS user_name,
                   r.start_time, r.end_time, r.status, r.seats, r.purpose
            FROM reservations r
            JOIN resources res ON res.id = r.resource_id
            JOIN users u ON u.id = r.user_id
            ORDER BY r.id""";

    private BookingXmlExporter() {
    }

    public static Bookings loadFromDatabase() throws SQLException {
        String url = System.getenv().getOrDefault("SRMS_DB_URL", "jdbc:postgresql://localhost:5432/srms");
        String user = System.getenv().getOrDefault("SRMS_DB_USER", "srms");
        String password = System.getenv().getOrDefault("SRMS_DB_PASSWORD", "change_me_postgres");

        Bookings result = new Bookings();
        try (Connection c = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = c.prepareStatement(SQL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Booking b = new Booking();
                b.setId(rs.getLong("id"));
                b.setResourceId(rs.getLong("resource_id"));
                b.setResourceName(rs.getString("resource_name"));
                b.setUserName(rs.getString("user_name"));
                b.setStartTime(rs.getObject("start_time", OffsetDateTime.class).toInstant().toString());
                b.setEndTime(rs.getObject("end_time", OffsetDateTime.class).toInstant().toString());
                b.setStatus(rs.getString("status"));
                b.setSeats(rs.getInt("seats"));
                b.setPurpose(rs.getString("purpose"));
                result.getBooking().add(b);
            }
        }
        return result;
    }

    /** The marshaller validates against the schema before writing, so an invalid export fails loudly. */
    public static void write(Bookings data, Path target, Schema schema) throws JAXBException {
        JAXBContext context = JAXBContext.newInstance(Bookings.class);
        Marshaller marshaller = context.createMarshaller();
        marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
        marshaller.setProperty(Marshaller.JAXB_ENCODING, "UTF-8");
        marshaller.setSchema(schema);
        marshaller.marshal(data, target.toFile());
    }
}