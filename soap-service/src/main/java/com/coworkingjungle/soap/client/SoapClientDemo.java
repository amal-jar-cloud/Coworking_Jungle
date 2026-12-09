package com.coworkingjungle.soap.client;

import java.net.URL;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.GregorianCalendar;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;

/** A consumer of the SOAP service: it uses the generated proxy, not raw XML. */
public final class SoapClientDemo {

    public static void main(String[] args) throws Exception {
        URL wsdl = new URL("http://localhost:8090/ws/booking?wsdl");
        BookingService service = new BookingService(wsdl);
        BookingSoapService port = service.getBookingPort();

        XMLGregorianCalendar start = toXml(Instant.now().plus(2, ChronoUnit.DAYS).truncatedTo(ChronoUnit.HOURS));
        XMLGregorianCalendar end = toXml(Instant.now().plus(2, ChronoUnit.DAYS).truncatedTo(ChronoUnit.HOURS).plus(1, ChronoUnit.HOURS));

        // 1. Happy path: book hot desk 81 for one hour, as student 72.
        Booking booked = port.createBooking(72L, 81L, start, end, 1, "Phase 2 client test");
        System.out.println("Booked: id=" + booked.getId() + " status=" + booked.getStatus());

        // 2. Fault path: the same slot again on a one-seat desk must be refused.
        try {
            port.createBooking(72L, 81L, start, end, 1, "Duplicate");
            System.out.println("UNEXPECTED: duplicate booking accepted");
        } catch (BookingFault e) {
            System.out.println("Fault caught: " + e.getFaultInfo().getCode() + " - " + e.getFaultInfo().getMessage());
        }

        // 3. Clean up.
        Booking cancelled = port.cancelBooking(booked.getId(), 72L);
        System.out.println("Cancelled: id=" + cancelled.getId() + " status=" + cancelled.getStatus());
    }

    private static XMLGregorianCalendar toXml(Instant instant) throws Exception {
        GregorianCalendar cal = GregorianCalendar.from(ZonedDateTime.ofInstant(instant, ZoneOffset.UTC));
        return DatatypeFactory.newInstance().newXMLGregorianCalendar(cal);
    }
}
