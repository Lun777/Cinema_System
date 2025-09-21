package com.example.cinemasystemclient.schemas;

import java.io.Serializable;

public class UserData implements Serializable {
    private int id;
    private String firstName;
    private String lastName;
    private String phone;
    private String email;
    private String gender;
    private String iconURL;
    private double cash;
    private User user;

    public UserData() {

    }

    public UserData(int id, String firstName, String lastName, String phone, String email, String gender) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
        this.email = email;
        this.gender = gender;
        cash = 0;
        iconURL = "https://t3.ftcdn.net/jpg/03/53/11/00/360_F_353110097_nbpmfn9iHlxef4EDIhXB1tdTD0lcWhG9.jpg";
        user = new User();
    }

    public UserData(int id, String firstName, String lastName, String phone, String email, String gender, String iconURL, double cash) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
        this.email = email;
        this.gender = gender;
        this.iconURL = iconURL;
        this.cash = cash;
        user = new User();
    }

    public UserData(UserData userData) {
        this.id = userData.id;
        this.firstName = userData.firstName;
        this.lastName = userData.lastName;
        this.phone = userData.phone;
        this.email = userData.email;
        this.gender = userData.gender;
        this.iconURL = userData.iconURL;
        this.cash = userData.cash;
        this.user = userData.user;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public void setIconURL(String iconURL) {
        this.iconURL = iconURL;
    }

    public void setCash(double cash) {
        this.cash = cash;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public void addUser(User newUser) {
        newUser.setUserData(this);
        user = newUser;
    }

    public int getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public String getGender() {
        return gender;
    }

    public String getIconURL() {
        return iconURL;
    }

    public double getCash() {
        return cash;
    }

    public User getUser() {
        return user;
    }

    @Override
    public String
    toString() {
        return "UserData{" +
                "id=" + id +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", phone='" + phone + '\'' +
                ", email='" + email + '\'' +
                ", gender='" + gender + '\'' +
                ", iconURL='" + iconURL + '\'' +
                ", cash='" + cash + '\'' +
                ", user=" + user +
                '}';
    }
}
