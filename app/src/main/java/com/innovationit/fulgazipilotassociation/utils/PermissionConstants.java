package com.innovationit.fulgazipilotassociation.utils;

import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;

public class PermissionConstants {
    
    // Bill Permissions
    public static final String BILL_GENERATE = "bill generate";
    public static final String BILL_PAID_LIST = "bill paid list";
    public static final String BILL_PRINT = "bill print";
    public static final String BILL_UNPAID_LIST = "bill unpaid list";
    public static final String BILL_EDIT = "bill edit";
    public static final String BILL_COLLECTION = "bill collection";
    
    // Role Permissions
    public static final String ROLE_ASSIGN = "role assign";
    public static final String ROLE_REVOKE = "role revoke";
    public static final String ROLE_CREATE = "role create";
    public static final String ROLE_DELETE = "role delete";
    public static final String ROLE_EDIT = "role edit";
    public static final String ROLE_LIST = "role list";
    public static final String ROLE_ASSIGN_LIST = "role assign list";
    
    // Member Permissions
    public static final String MEMBER_STORE = "member store";
    public static final String MEMBER_EDIT = "member edit";
    public static final String MEMBER_DELETE = "member delete";
    public static final String MEMBER_STATUS_UPDATE = "member status update";
    public static final String MEMBER_APPLICANT_LIST = "member applicant list";
    public static final String MEMBER_LIST = "member list";
    public static final String MEMBER_LINK = "member link";
    
    // Report Permissions
    public static final String REPORT_ADD = "report add";
    public static final String REPORT_LIST = "report list";
    public static final String REPORT_PRINT = "report print";
    
    // Committee Permissions
    public static final String COMMITTEE_LIST = "committee list";
    public static final String COMMITTEE_EDIT = "committee edit";
    public static final String COMMITTEE_STORE = "committee store";
    public static final String COMMITTEE_DELETE = "committee delete";
    
    // Account Permissions
    public static final String ACCOUNT_LIST = "account list";
    public static final String ACCOUNT_STORE = "account store";
    
    // Notice Permissions
    public static final String NOTICE_LIST = "notice list";
    public static final String NOTICE_EDIT = "notice edit";
    public static final String NOTICE_DELETE = "notice delete";
    public static final String NOTICE_STORE = "notice store";
    public static final String NOTICE_DELETE_IMAGE = "notice delete image";
    
    // Event Permissions
    public static final String EVENT_STORE = "event store";
    public static final String EVENT_LIST = "event list";
    public static final String EVENT_EDIT = "event edit";
    public static final String EVENT_DELETE = "event delete";
    public static final String EVENT_DELETE_IMAGE = "event delete image";
    
    // Membership Permissions
    public static final String MEMBERSHIP_ADD = "membership add";
    
    // Permission Groups for easier checking
    public static final List<String> BILL_PERMISSIONS = Arrays.asList(
            BILL_GENERATE, BILL_PAID_LIST, BILL_PRINT, BILL_UNPAID_LIST, BILL_EDIT, BILL_COLLECTION
    );
    
    public static final List<String> ROLE_PERMISSIONS = Arrays.asList(
            ROLE_ASSIGN, ROLE_REVOKE, ROLE_CREATE, ROLE_DELETE, ROLE_EDIT, ROLE_LIST, ROLE_ASSIGN_LIST
    );
    
    public static final List<String> MEMBER_PERMISSIONS = Arrays.asList(
            MEMBER_STORE, MEMBER_EDIT, MEMBER_DELETE, MEMBER_STATUS_UPDATE, 
            MEMBER_APPLICANT_LIST, MEMBER_LIST, MEMBER_LINK
    );
    
    public static final List<String> REPORT_PERMISSIONS = Arrays.asList(
            REPORT_ADD, REPORT_LIST, REPORT_PRINT
    );
    
    public static final List<String> COMMITTEE_PERMISSIONS = Arrays.asList(
            COMMITTEE_LIST, COMMITTEE_EDIT, COMMITTEE_STORE, COMMITTEE_DELETE
    );
    
    public static final List<String> ACCOUNT_PERMISSIONS = Arrays.asList(
            ACCOUNT_LIST, ACCOUNT_STORE
    );
    
    public static final List<String> NOTICE_PERMISSIONS = Arrays.asList(
            NOTICE_LIST, NOTICE_EDIT, NOTICE_DELETE, NOTICE_STORE, NOTICE_DELETE_IMAGE
    );
    
    public static final List<String> EVENT_PERMISSIONS = Arrays.asList(
            EVENT_STORE, EVENT_LIST, EVENT_EDIT, EVENT_DELETE, EVENT_DELETE_IMAGE
    );
    
    public static final List<String> MEMBERSHIP_PERMISSIONS = Arrays.asList(
            MEMBERSHIP_ADD
    );
    
    // Permission ID mapping based on server response
    private static final java.util.Map<String, String> PERMISSION_ID_MAP = new java.util.HashMap<String, String>() {{
        put("bill generate", "1");
        put("bill paid list", "2");
        put("role assign", "3");
        put("bill print", "5");
        put("bill unpaid list", "6");
        put("bill edit", "7");
        put("bill collection", "8");
        put("member store", "9");
        put("member edit", "10");
        put("member delete", "11");
        put("member status update", "12");
        put("member list", "13");
        put("member applicant list", "14");
        put("report list", "15");
        put("report add", "16");
        put("report print", "17");
        put("committee list", "18");
        put("committee edit", "19");
        put("committee store", "20");
        put("committee delete", "21");
        put("account list", "22");
        put("account store", "23");
        put("notice list", "24");
        put("notice edit", "25");
        put("notice delete", "26");
        put("notice store", "27");
        put("event store", "29");
        put("event list", "30");
        put("event edit", "31");
        put("event delete", "32");
        put("role revoke", "34");
        put("role create", "35");
        put("role delete", "36");
        put("role edit", "37");
        put("role list", "38");
        put("role assign list", "39");
        put("member link", "40");
        put("notice delete image", "41");
        put("event delete image", "42");
        put("membership add", "43");
        put("membership store", "44");
        put("membership list", "45");
        put("membership edit", "46");
        put("membership status update", "47");
        put("designation store", "48");
        put("designation list", "49");
        put("designation edit", "50");
        put("designation delete", "51");
        put("account status update", "53");
        put("account edit", "54");
    }};
    
    /**
     * Get permission ID by permission name
     */
    public static String getPermissionId(String permissionName) {
        return PERMISSION_ID_MAP.get(permissionName);
    }
    
    /**
     * Convert list of permission names to list of permission IDs
     */
    public static List<String> getPermissionIds(List<String> permissionNames) {
        List<String> permissionIds = new ArrayList<>();
        for (String permissionName : permissionNames) {
            String permissionId = getPermissionId(permissionName);
            if (permissionId != null) {
                permissionIds.add(permissionId);
            }
        }
        return permissionIds;
    }
} 