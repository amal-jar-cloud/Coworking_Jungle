package com.coworkingjungle.soap;

import com.smartreservation.common.dto.ReservationDto;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.GregorianCalendar;
import javax.xml.datatype.DatatypeConfigurationException;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;

/** A booking as exchanged over SOAP. JAXB needs a no-argument constructor and getters and setters. */
public class Booking {

    private long id;
    private long resourceId;
    private String resourceName;
    private String userName;
    private XMLGregorianCalendar startTime;
    private XMLGregorianCalendar endTime;
    private String status;

    public Booking() {
    }

    /** Converts the core's DTO into the SOAP shape. */
    public static Booking from(ReservationDto dto) {
        Booking b = new Booking();
        b.id = dto.id();
        b.resourceId = dto.resourceId();
        b.resourceName = dto.resourceName();
        b.userName = dto.userName();
        b.startTime = toXml(dto.startTime());
        b.endTime = toXml(dto.endTime());
        b.status = dto.status().name();
        return b;
    }

    static XMLGregorianCalendar toXml(Instant instant) {
        try {
            GregorianCalendar cal = GregorianCalendar.from(ZonedDateTime.ofInstant(instant, ZoneOffset.UTC));
            return DatatypeFactory.newInstance().newXMLGregorianCalendar(cal);
        } catch (DatatypeConfigurationException e) {
            throw new IllegalStateException("Cannot create XML date", e);
        }
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getResourceId() { return resourceId; }
    public void setResourceId(long resourceId) { this.resourceId = resourceId; }

    public String getResourceName() { return resourceName; }
    public void setResourceName(String resourceName) { this.resourceName = resourceName; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public XMLGregorianCalendar getStartTime() { return startTime; }
    public void setStartTime(XMLGregorianCalendar startTime) { this.startTime = startTime; }

    public XMLGregorianCalendar getEndTime() { return endTime; }
    public void setEndTime(XMLGregorianCalendar endTime) { this.endTime = endTime; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}