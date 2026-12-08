package com.coworkingjungle.soap;

import jakarta.xml.ws.WebFault;

/** SOAP Fault returned when a booking cannot be made or cancelled. The code tells the client why. */
@WebFault(name = "BookingFault", targetNamespace = "http://coworkingjungle.com/booking")
public class BookingFault extends Exception {

    private static final long serialVersionUID = 1L;

    private final BookingFaultInfo faultInfo;

    public BookingFault(String message, String code) {
        super(message);
        this.faultInfo = new BookingFaultInfo(code, message);
    }

    public BookingFaultInfo getFaultInfo() {
        return faultInfo;
    }
}