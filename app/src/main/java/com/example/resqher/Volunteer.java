package com.example.resqher;
public class Volunteer {
    public String id;
    public String name;
    public String aadhar;
    public int helpedCount;
    public int xp;
    public int level;
    public boolean badge1;
    public boolean badge2;
    public boolean badge3;

    public Volunteer() {
        // Default constructor required for Firebase
    }

    public Volunteer(String id, String name, String aadhar) {
        this.id = id;
        this.name = name;
        this.aadhar = aadhar;
        this.helpedCount = 0;
        this.xp = 0;
        this.level = 1;
        this.badge1 = false;
        this.badge2 = false;
        this.badge3 = false;
    }
}

