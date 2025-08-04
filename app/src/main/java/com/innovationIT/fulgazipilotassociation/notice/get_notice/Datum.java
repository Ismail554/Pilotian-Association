package com.innovationIT.fulgazipilotassociation.notice.get_notice;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class Datum {

@SerializedName("id")
@Expose
private Integer id;
@SerializedName("title")
@Expose
private String title;
@SerializedName("description")
@Expose
private String description;
@SerializedName("image")
@Expose
private List<Object> image;
@SerializedName("created_by_ip")
@Expose
private String createdByIp;
@SerializedName("updated_by_ip")
@Expose
private Object updatedByIp;
@SerializedName("created_at")
@Expose
private String createdAt;
@SerializedName("updated_at")
@Expose
private Object updatedAt;
@SerializedName("posting_time")
@Expose
private String postingTime;

public Integer getId() {
    return id;
}

public void setId(Integer id) {
    this.id = id;
}

public String getTitle() {
    return title;
}

public void setTitle(String title) {
    this.title = title;
}

public String getDescription() {
    return description;
}

public void setDescription(String description) {
    this.description = description;
}

public List<Object> getImage() {
    return image;
}

public void setImage(List<Object> image) {
    this.image = image;
}

public String getCreatedByIp() {
    return createdByIp;
}

public void setCreatedByIp(String createdByIp) {
    this.createdByIp = createdByIp;
}

public Object getUpdatedByIp() {
    return updatedByIp;
}

public void setUpdatedByIp(Object updatedByIp) {
    this.updatedByIp = updatedByIp;
}

public String getCreatedAt() {
    return createdAt;
}

public void setCreatedAt(String createdAt) {
    this.createdAt = createdAt;
}

public Object getUpdatedAt() {
    return updatedAt;
}

public void setUpdatedAt(Object updatedAt) {
    this.updatedAt = updatedAt;
}

public String getPostingTime() {
    return postingTime;
}

public void setPostingTime(String postingTime) {
    this.postingTime = postingTime;
}
}
