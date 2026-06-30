package com.enrollment.model;

public class Teacher {
    private int id;
    private String firstName;
    private String lastName;
    private String usernameOrEmail;
    private String password;

    public Teacher() {}

    public Teacher(int id, String firstName, String lastName, String usernameOrEmail, String password) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.usernameOrEmail = usernameOrEmail;
        this.password = password;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getUsernameOrEmail() { return usernameOrEmail; }
    public void setUsernameOrEmail(String usernameOrEmail) { this.usernameOrEmail = usernameOrEmail; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    @Override
    public String toString() {
        return firstName + " " + lastName;
    }
}
