package com.bookstore.model;

public class Customer {
    private String customerId, name, phone;
    private int points;

    public Customer() {}
    public Customer(String customerId, String name, String phone, int points) {
        this.customerId = customerId; this.name = name; this.phone = phone; this.points = points;
    }

    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public int getPoints() { return points; }
    public void setPoints(int points) { this.points = points; }
    @Override public String toString() { return customerId + " - " + name + " (" + points + " điểm)"; }
}
