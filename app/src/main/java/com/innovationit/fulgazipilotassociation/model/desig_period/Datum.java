package com.innovationit.fulgazipilotassociation.model.desig_period;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Datum {
    @SerializedName("from_year")
    @Expose
    private String fromYear;
    @SerializedName("to_year")
    @Expose
    private String toYear;

    public String getFromYear() {
        return fromYear;
    }

    public void setFromYear(String fromYear) {
        this.fromYear = fromYear;
    }

    public String getToYear() {
        return toYear;
    }

    public void setToYear(String toYear) {
        this.toYear = toYear;
    }
}
