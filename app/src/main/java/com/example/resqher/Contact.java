package com.example.resqher;

public class Contact {
    private String id; // Firestore document ID
    private String name;
    private String phone;

    // Default constructor (needed for Firestore)
    public Contact() {}

    // Constructor to initialize with name and phone
    public Contact(String name, String phone) {
        this.name = name;
        this.phone = phone;
    }

    // Getters and setters for all fields
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
