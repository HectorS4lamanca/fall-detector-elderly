package com.azfar.falldemo;

public class User {
    private String id;
    private String fullName;
    private String disease;
    private String age;
    private String icNo;

    public User() {
    }

    public User(String id, String fullName, String disease, String age, String icNo) {
        this.id = id;
        this.fullName = fullName;
        this.disease = disease;
        this.age = age;
        this.icNo = icNo;
    }


    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return fullName;
    }

    public void setName(String fullName) {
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

    public String getIc() {
        return icNo;
    }

    public void setIc(String icNo) {
        this.icNo = icNo;
    }
}
