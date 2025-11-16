package com.example.cleaner_dashboard;

public class Cleaner {
    private String cleanerId;
    private String name;
    private String email;
    private String phone;
    private String address;
    private int experience;
    private String specialization;
    private String availability;

    // Default constructor required for Firebase
    public Cleaner() {
    }

    public Cleaner(String cleanerId, String name, String email, String phone, String address,
                   int experience, String specialization, String availability) {
        this.cleanerId = cleanerId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.experience = experience;
        this.specialization = specialization;
        this.availability = availability;
    }

    // Getters and setters
    public String getCleanerId() { return cleanerId; }
    public void setCleanerId(String cleanerId) { this.cleanerId = cleanerId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public int getExperience() { return experience; }
    public void setExperience(int experience) { this.experience = experience; }

    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }

    public String getAvailability() { return availability; }
    public void setAvailability(String availability) { this.availability = availability; }
}