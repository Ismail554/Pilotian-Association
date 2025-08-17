package com.innovationit.fulgazipilotassociation.model;

public class Member {
    private String name;
    private String userID;
    private String phone;
    private String imageUrl;

    public Member(String name, String userID, String phone, String imageUrl) {
        this.name = name;
        this.userID = userID;
        this.phone = phone;
        this.imageUrl = imageUrl;
    }

    public String getName() {
        return name;
    }

    public String getUserID() {
        return userID;
    }

    public String getPhone() {
        return phone;
    }

    public String getImageUrl() {
        return imageUrl;
    }
} 