package com.mycompany.keynest;

public class PasswordEntry {
    private String name;
    private String user;
    private String password;

    public PasswordEntry(String name, String user, String password) {
        this.name = name;
        this.user = user;
        this.password = password;
    }

    public String getName() {
        return name;
    }

    public String getUser() {
        return user;
    }

    public String getPassword() {
        return password;
    }
}