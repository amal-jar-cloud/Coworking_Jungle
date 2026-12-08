package com.coworkingjungle.soap;

import com.smartreservation.client.ReservationClient;
import com.smartreservation.client.RmiServiceLocator;
import jakarta.xml.ws.Endpoint;

/** Publishes the BookingService. Start the RMI core first, then this class. The WSDL is at URL?wsdl. */
public final class BookingSoapServer {

    private BookingSoapServer() {
    }

    public static void main(String[] args) {
        String url = System.getProperty("soap.url", "http://localhost:8090/ws/booking");
        String rmiHost = System.getenv().getOrDefault("SRMS_RMI_HOST", "localhost");
        int rmiPort = Integer.parseInt(System.getenv().getOrDefault("SRMS_RMI_PORT", "1099"));

        ReservationClient core = new ReservationClient(new RmiServiceLocator(rmiHost, rmiPort));
        Endpoint.publish(url, new BookingSoapService(core));
        System.out.println("SOAP BookingService published. WSDL: " + url + "?wsdl");
    }
}