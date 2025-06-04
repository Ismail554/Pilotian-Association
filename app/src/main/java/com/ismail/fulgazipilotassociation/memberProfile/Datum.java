package com.ismail.fulgazipilotassociation.memberProfile;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class Datum {
    @SerializedName("id")
    @Expose
    private Integer id;
    @SerializedName("user_id")
    @Expose
    private Integer userId;
    @SerializedName("name")
    @Expose
    private String name;
    @SerializedName("total_seat")
    @Expose
    private Integer totalSeat;
    @SerializedName("father_name")
    @Expose
    private String fatherName;
    @SerializedName("mother_name")
    @Expose
    private String motherName;
    @SerializedName("dob")
    @Expose
    private String dob;
    @SerializedName("gender")
    @Expose
    private String gender;
    @SerializedName("present_address")
    @Expose
    private String presentAddress;
    @SerializedName("permanent_address")
    @Expose
    private String permanentAddress;
    @SerializedName("phone")
    @Expose
    private String phone;
    @SerializedName("emergency_phone")
    @Expose
    private String emergencyPhone;
    @SerializedName("email")
    @Expose
    private Object email;
    @SerializedName("nid_or_birth_or_pass_no")
    @Expose
    private String nidOrBirthOrPassNo;
    @SerializedName("blood_group")
    @Expose
    private Object bloodGroup;
    @SerializedName("education")
    @Expose
    private Object education;
    @SerializedName("company_or_business_name")
    @Expose
    private String companyOrBusinessName;
    @SerializedName("company_or_business_address")
    @Expose
    private String companyOrBusinessAddress;
    @SerializedName("designation")
    @Expose
    private String designation;
    @SerializedName("is_expatic")
    @Expose
    private Integer isExpatic;
    @SerializedName("nomini_name")
    @Expose
    private String nominiName;
    @SerializedName("rel_with_nomini")
    @Expose
    private String relWithNomini;
    @SerializedName("nomini_identity_no")
    @Expose
    private String nominiIdentityNo;
    @SerializedName("nomini_phone")
    @Expose
    private String nominiPhone;
    @SerializedName("image")
    @Expose
    private List<Object> image;
    @SerializedName("response_by")
    @Expose
    private Object responseBy;
    @SerializedName("created_by_ip")
    @Expose
    private String createdByIp;
    @SerializedName("updated_by_ip")
    @Expose
    private Object updatedByIp;
    @SerializedName("is_active")
    @Expose
    private Integer isActive;
    @SerializedName("created_at")
    @Expose
    private String createdAt;
    @SerializedName("updated_at")
    @Expose
    private String updatedAt;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getTotalSeat() {
        return totalSeat;
    }

    public void setTotalSeat(Integer totalSeat) {
        this.totalSeat = totalSeat;
    }

    public String getFatherName() {
        return fatherName;
    }

    public void setFatherName(String fatherName) {
        this.fatherName = fatherName;
    }

    public String getMotherName() {
        return motherName;
    }

    public void setMotherName(String motherName) {
        this.motherName = motherName;
    }

    public String getDob() {
        return dob;
    }

    public void setDob(String dob) {
        this.dob = dob;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getPresentAddress() {
        return presentAddress;
    }

    public void setPresentAddress(String presentAddress) {
        this.presentAddress = presentAddress;
    }

    public String getPermanentAddress() {
        return permanentAddress;
    }

    public void setPermanentAddress(String permanentAddress) {
        this.permanentAddress = permanentAddress;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmergencyPhone() {
        return emergencyPhone;
    }

    public void setEmergencyPhone(String emergencyPhone) {
        this.emergencyPhone = emergencyPhone;
    }

    public CharSequence getEmail() {
        return (CharSequence) email;
    }

    public void setEmail(Object email) {
        this.email = email;
    }

    public String getNidOrBirthOrPassNo() {
        return nidOrBirthOrPassNo;
    }

    public void setNidOrBirthOrPassNo(String nidOrBirthOrPassNo) {
        this.nidOrBirthOrPassNo = nidOrBirthOrPassNo;
    }

    public CharSequence getBloodGroup() {
        return (CharSequence) bloodGroup;
    }

    public void setBloodGroup(Object bloodGroup) {
        this.bloodGroup = bloodGroup;
    }

    public CharSequence getEducation() {
        return (CharSequence) education;
    }

    public void setEducation(Object education) {
        this.education = education;
    }

    public String getCompanyOrBusinessName() {
        return companyOrBusinessName;
    }

    public void setCompanyOrBusinessName(String companyOrBusinessName) {
        this.companyOrBusinessName = companyOrBusinessName;
    }

    public String getCompanyOrBusinessAddress() {
        return companyOrBusinessAddress;
    }

    public void setCompanyOrBusinessAddress(String companyOrBusinessAddress) {
        this.companyOrBusinessAddress = companyOrBusinessAddress;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public Integer getIsExpatic() {
        return isExpatic;
    }

    public void setIsExpatic(Integer isExpatic) {
        this.isExpatic = isExpatic;
    }

    public String getNominiName() {
        return nominiName;
    }

    public void setNominiName(String nominiName) {
        this.nominiName = nominiName;
    }

    public String getRelWithNomini() {
        return relWithNomini;
    }

    public void setRelWithNomini(String relWithNomini) {
        this.relWithNomini = relWithNomini;
    }

    public String getNominiIdentityNo() {
        return nominiIdentityNo;
    }

    public void setNominiIdentityNo(String nominiIdentityNo) {
        this.nominiIdentityNo = nominiIdentityNo;
    }

    public String getNominiPhone() {
        return nominiPhone;
    }

    public void setNominiPhone(String nominiPhone) {
        this.nominiPhone = nominiPhone;
    }

    public List<Object> getImage() {
        return image;
    }

    public void setImage(List<Object> image) {
        this.image = image;
    }

    public Object getResponseBy() {
        return responseBy;
    }

    public void setResponseBy(Object responseBy) {
        this.responseBy = responseBy;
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

    public Integer getIsActive() {
        return isActive;
    }

    public void setIsActive(Integer isActive) {
        this.isActive = isActive;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }
}
