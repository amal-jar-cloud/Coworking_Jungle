package com.coworkingjungle.soap;

import com.smartreservation.common.dto.CreateReservationCommand;
import com.smartreservation.common.dto.ReservationDto;
import com.smartreservation.common.exception.InvalidReservationException;
import com.smartreservation.common.exception.ReservationConflictException;
import com.smartreservation.common.exception.ResourceNotFoundException;
import com.smartreservation.common.exception.ResourceUnavailableException;
import com.smartreservation.common.exception.SrmsException;
import com.smartreservation.common.exception.UserNotFoundException;
import com.smartreservation.client.RemoteServiceUnavailableException;
import com.smartreservation.client.ReservationClient;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;
import java.time.Instant;
import javax.xml.datatype.XMLGregorianCalendar;

/**
 * SOAP endpoint for workspace bookings. The class is the skeleton: JAX-WS generates the contract (WSDL)
 * from these annotations, and each call is forwarded to the RMI core through the ReservationClient proxy.
 */
@WebService(serviceName = "BookingService", portName = "BookingPort",
        targetNamespace = "http://coworkingjungle.com/booking")
public class BookingSoapService {

    private final ReservationClient reservations;

    public BookingSoapService(ReservationClient reservations) {
        this.reservations = reservations;
    }

    @WebMethod(operationName = "createBooking")
    public Booking createBooking(@WebParam(name = "userId") long userId,
                                 @WebParam(name = "resourceId") long resourceId,
                                 @WebParam(name = "startTime") XMLGregorianCalendar startTime,
                                 @WebParam(name = "endTime") XMLGregorianCalendar endTime,
                                 @WebParam(name = "seats") int seats,
                                 @WebParam(name = "purpose") String purpose) throws BookingFault {
        try {
            ReservationDto created = reservations.create(new CreateReservationCommand(
                    userId, resourceId, toInstant(startTime), toInstant(endTime), purpose, seats));
            return Booking.from(created);
        } catch (ReservationConflictException e) {
            throw new BookingFault(e.getMessage(), "CAPACITY_EXCEEDED");
        } catch (ResourceNotFoundException e) {
            throw new BookingFault(e.getMessage(), "RESOURCE_NOT_FOUND");
        } catch (UserNotFoundException e) {
            throw new BookingFault(e.getMessage(), "USER_NOT_FOUND");
        } catch (ResourceUnavailableException e) {
            throw new BookingFault(e.getMessage(), "RESOURCE_UNAVAILABLE");
        } catch (InvalidReservationException e) {
            throw new BookingFault(e.getMessage(), "INVALID_REQUEST");
        } catch (SrmsException e) {
            throw new BookingFault(e.getMessage(), "BUSINESS_ERROR");
        } catch (RemoteServiceUnavailableException e) {
            throw new BookingFault("The reservation core is unavailable", "SERVICE_UNAVAILABLE");
        }
    }

    @WebMethod(operationName = "cancelBooking")
    public Booking cancelBooking(@WebParam(name = "bookingId") long bookingId,
                                 @WebParam(name = "userId") long userId) throws BookingFault {
        try {
            return Booking.from(reservations.cancel(bookingId, userId, false));
        } catch (ResourceNotFoundException | com.smartreservation.common.exception.ReservationNotFoundException e) {
            throw new BookingFault(e.getMessage(), "BOOKING_NOT_FOUND");
        } catch (com.smartreservation.common.exception.ForbiddenOperationException e) {
            throw new BookingFault(e.getMessage(), "FORBIDDEN");
        } catch (SrmsException e) {
            throw new BookingFault(e.getMessage(), "BUSINESS_ERROR");
        } catch (RemoteServiceUnavailableException e) {
            throw new BookingFault("The reservation core is unavailable", "SERVICE_UNAVAILABLE");
        }
    }

    @WebMethod(operationName = "getFreeSeats")
    public int getFreeSeats(@WebParam(name = "resourceId") long resourceId,
                            @WebParam(name = "startTime") XMLGregorianCalendar startTime,
                            @WebParam(name = "endTime") XMLGregorianCalendar endTime) throws BookingFault {
        try {
            return reservations.freeSeats(resourceId, toInstant(startTime), toInstant(endTime));
        } catch (SrmsException e) {
            throw new BookingFault(e.getMessage(), "BUSINESS_ERROR");
        } catch (RemoteServiceUnavailableException e) {
            throw new BookingFault("The reservation core is unavailable", "SERVICE_UNAVAILABLE");
        }
    }

    private static Instant toInstant(XMLGregorianCalendar xml) throws BookingFault {
        if (xml == null) {
            throw new BookingFault("Date and time are required", "INVALID_REQUEST");
        }
        return Instant.ofEpochMilli(xml.toGregorianCalendar().getTimeInMillis());
    }
}