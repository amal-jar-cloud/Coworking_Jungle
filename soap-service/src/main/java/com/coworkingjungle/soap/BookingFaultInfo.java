package com.coworkingjungle.soap;

/** The body of a BookingFault: a stable error code plus a readable message. */
public class BookingFaultInfo {

    private String code;
    private String message;

    public BookingFaultInfo() {
    }

    public BookingFaultInfo(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}