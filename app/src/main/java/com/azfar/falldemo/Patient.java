package com.azfar.falldemo;

public class Patient {
    private String userId;
    private String fullName;
    private String disease;
    private String age;
    private String icNo;
    private String ImageUrl;


    public Patient() {

    }


    public Patient(String userId, String fullName, String disease, String age, String icNo, String imageUrl) {
        this.userId = userId;
        this.fullName = fullName;
        this.disease = disease;
        this.age = age;
        this.icNo = icNo;
        this.ImageUrl = imageUrl;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getDisease() {
        return disease;
    }

    public void setDisease(String disease) {
        this.disease = disease;
    }

    public String getAge() {
        return age;
    }

    public void setAge(String age) {
        this.age = age;
    }

    public String getIcNo() {
        return icNo;
    }

    public void setIcNo(String icNo) {
        this.icNo = icNo;
    }

    public String getImageUrl() {
        return ImageUrl;
    }

    public void setImageUrl(String ImageUrl) {
        this.ImageUrl = ImageUrl;
    }
}
