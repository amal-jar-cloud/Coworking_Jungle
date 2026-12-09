
package com.coworkingjungle.soap.client;

import javax.xml.namespace.QName;
import jakarta.xml.bind.JAXBElement;
import jakarta.xml.bind.annotation.XmlElementDecl;
import jakarta.xml.bind.annotation.XmlRegistry;


/**
 * This object contains factory methods for each 
 * Java content interface and Java element interface 
 * generated in the com.coworkingjungle.soap.client package. 
 * <p>An ObjectFactory allows you to programmatically 
 * construct new instances of the Java representation 
 * for XML content. The Java representation of XML 
 * content can consist of schema derived interfaces 
 * and classes representing the binding of schema 
 * type definitions, element declarations and model 
 * groups.  Factory methods for each of these are 
 * provided in this class.
 * 
 */
@XmlRegistry
public class ObjectFactory {

    private static final QName _BookingFault_QNAME = new QName("http://coworkingjungle.com/booking", "BookingFault");
    private static final QName _CancelBooking_QNAME = new QName("http://coworkingjungle.com/booking", "cancelBooking");
    private static final QName _CancelBookingResponse_QNAME = new QName("http://coworkingjungle.com/booking", "cancelBookingResponse");
    private static final QName _CreateBooking_QNAME = new QName("http://coworkingjungle.com/booking", "createBooking");
    private static final QName _CreateBookingResponse_QNAME = new QName("http://coworkingjungle.com/booking", "createBookingResponse");
    private static final QName _GetFreeSeats_QNAME = new QName("http://coworkingjungle.com/booking", "getFreeSeats");
    private static final QName _GetFreeSeatsResponse_QNAME = new QName("http://coworkingjungle.com/booking", "getFreeSeatsResponse");

    /**
     * Create a new ObjectFactory that can be used to create new instances of schema derived classes for package: com.coworkingjungle.soap.client
     * 
     */
    public ObjectFactory() {
    }

    /**
     * Create an instance of {@link BookingFaultInfo }
     * 
     * @return
     *     the new instance of {@link BookingFaultInfo }
     */
    public BookingFaultInfo createBookingFaultInfo() {
        return new BookingFaultInfo();
    }

    /**
     * Create an instance of {@link CancelBooking }
     * 
     * @return
     *     the new instance of {@link CancelBooking }
     */
    public CancelBooking createCancelBooking() {
        return new CancelBooking();
    }

    /**
     * Create an instance of {@link CancelBookingResponse }
     * 
     * @return
     *     the new instance of {@link CancelBookingResponse }
     */
    public CancelBookingResponse createCancelBookingResponse() {
        return new CancelBookingResponse();
    }

    /**
     * Create an instance of {@link CreateBooking }
     * 
     * @return
     *     the new instance of {@link CreateBooking }
     */
    public CreateBooking createCreateBooking() {
        return new CreateBooking();
    }

    /**
     * Create an instance of {@link CreateBookingResponse }
     * 
     * @return
     *     the new instance of {@link CreateBookingResponse }
     */
    public CreateBookingResponse createCreateBookingResponse() {
        return new CreateBookingResponse();
    }

    /**
     * Create an instance of {@link GetFreeSeats }
     * 
     * @return
     *     the new instance of {@link GetFreeSeats }
     */
    public GetFreeSeats createGetFreeSeats() {
        return new GetFreeSeats();
    }

    /**
     * Create an instance of {@link GetFreeSeatsResponse }
     * 
     * @return
     *     the new instance of {@link GetFreeSeatsResponse }
     */
    public GetFreeSeatsResponse createGetFreeSeatsResponse() {
        return new GetFreeSeatsResponse();
    }

    /**
     * Create an instance of {@link Booking }
     * 
     * @return
     *     the new instance of {@link Booking }
     */
    public Booking createBooking() {
        return new Booking();
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link BookingFaultInfo }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link BookingFaultInfo }{@code >}
     */
    @XmlElementDecl(namespace = "http://coworkingjungle.com/booking", name = "BookingFault")
    public JAXBElement<BookingFaultInfo> createBookingFault(BookingFaultInfo value) {
        return new JAXBElement<>(_BookingFault_QNAME, BookingFaultInfo.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link CancelBooking }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link CancelBooking }{@code >}
     */
    @XmlElementDecl(namespace = "http://coworkingjungle.com/booking", name = "cancelBooking")
    public JAXBElement<CancelBooking> createCancelBooking(CancelBooking value) {
        return new JAXBElement<>(_CancelBooking_QNAME, CancelBooking.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link CancelBookingResponse }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link CancelBookingResponse }{@code >}
     */
    @XmlElementDecl(namespace = "http://coworkingjungle.com/booking", name = "cancelBookingResponse")
    public JAXBElement<CancelBookingResponse> createCancelBookingResponse(CancelBookingResponse value) {
        return new JAXBElement<>(_CancelBookingResponse_QNAME, CancelBookingResponse.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link CreateBooking }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link CreateBooking }{@code >}
     */
    @XmlElementDecl(namespace = "http://coworkingjungle.com/booking", name = "createBooking")
    public JAXBElement<CreateBooking> createCreateBooking(CreateBooking value) {
        return new JAXBElement<>(_CreateBooking_QNAME, CreateBooking.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link CreateBookingResponse }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link CreateBookingResponse }{@code >}
     */
    @XmlElementDecl(namespace = "http://coworkingjungle.com/booking", name = "createBookingResponse")
    public JAXBElement<CreateBookingResponse> createCreateBookingResponse(CreateBookingResponse value) {
        return new JAXBElement<>(_CreateBookingResponse_QNAME, CreateBookingResponse.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link GetFreeSeats }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link GetFreeSeats }{@code >}
     */
    @XmlElementDecl(namespace = "http://coworkingjungle.com/booking", name = "getFreeSeats")
    public JAXBElement<GetFreeSeats> createGetFreeSeats(GetFreeSeats value) {
        return new JAXBElement<>(_GetFreeSeats_QNAME, GetFreeSeats.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link GetFreeSeatsResponse }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link GetFreeSeatsResponse }{@code >}
     */
    @XmlElementDecl(namespace = "http://coworkingjungle.com/booking", name = "getFreeSeatsResponse")
    public JAXBElement<GetFreeSeatsResponse> createGetFreeSeatsResponse(GetFreeSeatsResponse value) {
        return new JAXBElement<>(_GetFreeSeatsResponse_QNAME, GetFreeSeatsResponse.class, null, value);
    }

}
