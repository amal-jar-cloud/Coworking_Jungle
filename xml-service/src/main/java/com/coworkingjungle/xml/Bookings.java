package com.coworkingjungle.xml;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import java.util.ArrayList;
import java.util.List;

/** Root element of the export: a list of bookings. */
@XmlRootElement(name = "bookings")
@XmlAccessorType(XmlAccessType.FIELD)
public class Bookings {

    @XmlElement(name = "booking")
    private List<Booking> booking = new ArrayList<>();

    public List<Booking> getBooking() {
        return booking;
    }
}