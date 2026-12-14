package com.azfar.falldemo;

public class Caretaker {
    private String name;
    private String ic;
    private String phoneNumber;
    private String username;
    private String imageUrl;
    private String userEmail;


    public Caretaker() {

    }


    public Caretaker(String name, String ic, String phoneNumber, String username) {
        this.name = name;
        this.ic = ic;
        this.phoneNumber = phoneNumber;
        this.username = username;
    }


    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getIc() {
        return ic;
    }

    public void setIc(String ic) {
        this.ic = ic;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }
}
