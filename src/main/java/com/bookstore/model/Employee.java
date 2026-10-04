package com.bookstore.model;

public class Employee {
    public static final String ADMIN = "ADMIN", STAFF = "STAFF";

    private String employeeId, name, role, username, password;
    private boolean active = true;

    public Employee() {}
    public Employee(String employeeId, String name, String role, String username, String password, boolean active) {
        this.employeeId = employeeId; this.name = name; this.role = role;
        this.username = username; this.password = password; this.active = active;
    }

    public boolean isAdmin() { return ADMIN.equals(role); }

    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
