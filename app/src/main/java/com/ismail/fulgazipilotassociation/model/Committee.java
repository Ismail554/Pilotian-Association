package com.ismail.fulgazipilotassociation.model;

import android.widget.TextView;

public class Committee {
    private String name;
    private String father;
    private String mobile;
    private int profileImage;

    public Committee(String name, String address, String mobile, int profileImage) {
        this.name = name;
        this.father = father;
        this.mobile = mobile;
        this.profileImage = profileImage;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getFather() {
        return father;
    }

    public void setFather(String userID) {
        this.father = father;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public int getProfileImage() {
        return profileImage;
    }

    public void setProfileImage(int profileImage) {
        this.profileImage = profileImage;
    }


}
