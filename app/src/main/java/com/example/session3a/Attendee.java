package com.example.session3a;

public class Attendee {
    private int id;
    private String fullName, email, phone, city, region, ticketType, categoryName;
    private int categoryId;

    public Attendee() {}

    public int getId() { return id; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getCity() { return city; }
    public String getRegion() { return region; }
    public String getTicketType() { return ticketType; }
    public int getCategoryId() { return categoryId; }
    public String getCategoryName() { return categoryName; }

    public void setId(int id) { this.id = id; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setCity(String city) { this.city = city; }
    public void setRegion(String region) { this.region = region; }
    public void setTicketType(String ticketType) { this.ticketType = ticketType; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
}