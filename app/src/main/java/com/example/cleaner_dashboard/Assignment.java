package com.example.cleaner_dashboard;

public class Assignment {
    private String bookingId;
    private String customerName;

    private String customerEmail;
    private String customerPhone;
    private String address;
    private String serviceType;
    private String bookingDate;
    private String timeSlot;
    private String status;
    private String notes;
    private long assignedTimestamp;
    private long acceptedTimestamp;
    private long completedTimestamp;
    private String price;

    // Default constructor
    public Assignment() {}

    // Getters and setters
    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public String getCustomerPhone() { return customerPhone; }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getServiceType() { return serviceType; }
    public void setServiceType(String serviceType) { this.serviceType = serviceType; }

    public String getBookingDate() { return bookingDate; }
    public void setBookingDate(String bookingDate) { this.bookingDate = bookingDate; }

    public String getTimeSlot() { return timeSlot; }
    public void setTimeSlot(String timeSlot) { this.timeSlot = timeSlot; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public long getAssignedTimestamp() { return assignedTimestamp; }
    public void setAssignedTimestamp(long assignedTimestamp) { this.assignedTimestamp = assignedTimestamp; }

    public long getAcceptedTimestamp() { return acceptedTimestamp; }
    public void setAcceptedTimestamp(long acceptedTimestamp) { this.acceptedTimestamp = acceptedTimestamp; }

    public long getCompletedTimestamp() { return completedTimestamp; }
    public void setCompletedTimestamp(long completedTimestamp) { this.completedTimestamp = completedTimestamp; }

    public String getPrice() { return price; }
    public void setPrice(String price) { this.price = price; }
}