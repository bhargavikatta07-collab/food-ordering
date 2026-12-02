package com.foodapp.model;

public class User {
    public int id;
    public String name, email, phone, role;
    public transient String passwordHash; // never sent to the browser
    public boolean isAdmin() { return "ADMIN".equals(role); }
}
