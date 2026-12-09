package com.coworkingjungle.xml;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;

/** One booking as an XML element. Times are ISO 8601 strings, which match xs:dateTime. */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = {"id", "resourceId", "resourceName", "userName", "startTime", "endTime",
        "status", "seats", "purpose"})
public class Booking {

    private long id;
    private long resourceId;
    private String resourceName;
    private String userName;
    private String startTime;
    private String endTime;
    private String status;
    private int seats;
    private String purpose;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getResourceId() { return resourceId; }
    public void setResourceId(long resourceId) { this.resourceId = resourceId; }

    public String getResourceName() { return resourceName; }
    public void setResourceName(String resourceName) { this.resourceName = resourceName; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }

    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getSeats() { return seats; }
    public void setSeats(int seats) { this.seats = seats; }

    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }
}