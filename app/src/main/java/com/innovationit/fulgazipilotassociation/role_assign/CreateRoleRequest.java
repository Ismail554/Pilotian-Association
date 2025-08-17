package com.innovationit.fulgazipilotassociation.role_assign;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class CreateRoleRequest {
    @SerializedName("name")
    private String name;
    @SerializedName("permissions")
    private List<String> permissions;

    public CreateRoleRequest(String name, List<String> permissions) {
        this.name = name;
        this.permissions = permissions;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<String> getPermissions() {
        return permissions;
    }

    public void setPermissions(List<String> permissions) {
        this.permissions = permissions;
    }
} 