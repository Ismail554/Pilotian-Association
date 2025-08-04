package com.innovationIT.fulgazipilotassociation.utils;

import android.content.Context;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

public class PermissionHelper {
    
    private final SessionManager sessionManager;
    private final Context context;
    
    public PermissionHelper(Context context) {
        this.context = context;
        this.sessionManager = new SessionManager(context);
    }
    
    /**
     * Check if user has a specific permission
     */
    public boolean hasPermission(String permission) {
        return sessionManager.hasPermission(permission);
    }
    
    /**
     * Check if user has any of the required permissions
     */
    public boolean hasAnyPermission(List<String> permissions) {
        return sessionManager.hasAnyPermission(permissions);
    }
    
    /**
     * Check if user has all required permissions
     */
    public boolean hasAllPermissions(List<String> permissions) {
        return sessionManager.hasAllPermissions(permissions);
    }
    
    /**
     * Show/hide a view based on permission (default: VISIBLE/GONE)
     */
    public void setViewVisibility(View view, String permission) {
        setViewVisibility(view, permission, View.VISIBLE, View.GONE);
    }
    
    /**
     * Show/hide a view based on permission with custom visibility states
     */
    public void setViewVisibility(View view, String permission, int visibleState, int hiddenState) {
        if (hasPermission(permission)) {
            view.setVisibility(visibleState);
        } else {
            view.setVisibility(hiddenState);
        }
    }
    
    /**
     * Show/hide a view based on permission with custom visibility states and optional callback
     */
    public void setViewVisibility(View view, String permission, int visibleState, int hiddenState, Runnable onPermissionGranted, Runnable onPermissionDenied) {
        if (hasPermission(permission)) {
            view.setVisibility(visibleState);
            if (onPermissionGranted != null) {
                onPermissionGranted.run();
            }
        } else {
            view.setVisibility(hiddenState);
            if (onPermissionDenied != null) {
                onPermissionDenied.run();
            }
        }
    }
    
    /**
     * Enable/disable a button based on permission
     */
    public void setButtonEnabled(Button button, String permission) {
        if (hasPermission(permission)) {
            button.setEnabled(true);
            button.setAlpha(1.0f);
        } else {
            button.setEnabled(false);
            button.setAlpha(0.5f);
        }
    }
    
    /**
     * Enable/disable an image button based on permission
     */
    public void setImageButtonEnabled(ImageButton button, String permission) {
        if (hasPermission(permission)) {
            button.setEnabled(true);
            button.setAlpha(1.0f);
        } else {
            button.setEnabled(false);
            button.setAlpha(0.5f);
        }
    }
    
    /**
     * Show permission denied message
     */
    public void showPermissionDeniedMessage(String action) {
        Toast.makeText(context, "You don't have permission to " + action, Toast.LENGTH_SHORT).show();
    }
    
    /**
     * Check permission and show message if denied
     */
    public boolean checkPermissionWithMessage(String permission, String action) {
        if (!hasPermission(permission)) {
            showPermissionDeniedMessage(action);
            return false;
        }
        return true;
    }
    
    /**
     * Setup a button with permission check and click listener
     */
    public void setupPermissionButton(Button button, String permission, String action, View.OnClickListener clickListener) {
        if (hasPermission(permission)) {
            button.setEnabled(true);
            button.setAlpha(1.0f);
            button.setOnClickListener(clickListener);
        } else {
            button.setEnabled(false);
            button.setAlpha(0.5f);
            button.setOnClickListener(v -> showPermissionDeniedMessage(action));
        }
    }
    
    /**
     * Setup an image button with permission check and click listener
     */
    public void setupPermissionImageButton(ImageButton button, String permission, String action, View.OnClickListener clickListener) {
        if (hasPermission(permission)) {
            button.setEnabled(true);
            button.setAlpha(1.0f);
            button.setOnClickListener(clickListener);
        } else {
            button.setEnabled(false);
            button.setAlpha(0.5f);
            button.setOnClickListener(v -> showPermissionDeniedMessage(action));
        }
    }
    
    /**
     * Get all user permissions
     */
    public java.util.Set<String> getAllPermissions() {
        return sessionManager.getAllPermissions();
    }
    
    /**
     * Check if user is admin (user type 1)
     */
    public boolean isAdmin() {
        return sessionManager.getUserType() == 1;
    }
    
    /**
     * Check if user is committee member (user type 2)
     */
    public boolean isCommittee() {
        return sessionManager.getUserType() == 2;
    }
    
    /**
     * Check if user is regular member (user type 3)
     */
    public boolean isMember() {
        return sessionManager.getUserType() == 3;
    }
    
    /**
     * Check if user can access a specific activity based on user type and permissions
     */
    public boolean canAccessActivity(String activityName) {
        // Admin (user type 1) can access everything
        if (isAdmin()) {
            return true;
        }
        
        // For user types 2 and 3, check specific permissions
        switch (activityName.toLowerCase()) {
            case "account":
                return hasPermission(PermissionConstants.ACCOUNT_LIST);
            case "committee":
                return hasPermission(PermissionConstants.COMMITTEE_LIST);
            case "member":
                return hasPermission(PermissionConstants.MEMBER_LIST);
            case "event":
                return hasPermission(PermissionConstants.EVENT_LIST);
            case "notice":
                return hasPermission(PermissionConstants.NOTICE_LIST);
            case "bill":
            case "transaction":
                return hasPermission(PermissionConstants.BILL_PAID_LIST) || 
                       hasPermission(PermissionConstants.BILL_UNPAID_LIST);
            case "role":
                return hasPermission(PermissionConstants.ROLE_LIST);
            case "report":
                return hasPermission(PermissionConstants.REPORT_LIST);
            default:
                return false;
        }
    }
    
    /**
     * Check if user can perform a specific action
     */
    public boolean canPerformAction(String action) {
        // Admin can perform all actions
        if (isAdmin()) {
            return true;
        }
        
        switch (action.toLowerCase()) {
            case "add_member":
                return hasPermission(PermissionConstants.MEMBER_STORE);
            case "edit_member":
                return hasPermission(PermissionConstants.MEMBER_EDIT);
            case "delete_member":
                return hasPermission(PermissionConstants.MEMBER_DELETE);
            case "add_event":
                return hasPermission(PermissionConstants.EVENT_STORE);
            case "edit_event":
                return hasPermission(PermissionConstants.EVENT_EDIT);
            case "delete_event":
                return hasPermission(PermissionConstants.EVENT_DELETE);
            case "add_notice":
                return hasPermission(PermissionConstants.NOTICE_STORE);
            case "edit_notice":
                return hasPermission(PermissionConstants.NOTICE_EDIT);
            case "delete_notice":
                return hasPermission(PermissionConstants.NOTICE_DELETE);
            case "generate_bill":
                return hasPermission(PermissionConstants.BILL_GENERATE);
            case "edit_bill":
                return hasPermission(PermissionConstants.BILL_EDIT);
            case "print_bill":
                return hasPermission(PermissionConstants.BILL_PRINT);
            case "add_committee":
                return hasPermission(PermissionConstants.COMMITTEE_STORE);
            case "edit_committee":
                return hasPermission(PermissionConstants.COMMITTEE_EDIT);
            case "delete_committee":
                return hasPermission(PermissionConstants.COMMITTEE_DELETE);
            case "add_account":
                return hasPermission(PermissionConstants.ACCOUNT_STORE);
            case "create_role":
                return hasPermission(PermissionConstants.ROLE_CREATE);
            case "assign_role":
                return hasPermission(PermissionConstants.ROLE_ASSIGN);
            case "revoke_role":
                return hasPermission(PermissionConstants.ROLE_REVOKE);
            default:
                return false;
        }
    }
    
    /**
     * Setup activity access with permission check
     */
    public void setupActivityAccess(View view, String activityName, View.OnClickListener clickListener) {
        if (canAccessActivity(activityName)) {
            view.setEnabled(true);
            view.setAlpha(1.0f);
            view.setOnClickListener(clickListener);
        } else {
            view.setEnabled(false);
            view.setAlpha(0.5f);
            view.setOnClickListener(v -> showPermissionDeniedMessage("access " + activityName));
        }
    }
    
    /**
     * Setup action button with permission check
     */
    public void setupActionButton(Button button, String action, String actionDescription, View.OnClickListener clickListener) {
        if (canPerformAction(action)) {
            button.setEnabled(true);
            button.setAlpha(1.0f);
            button.setOnClickListener(clickListener);
        } else {
            button.setEnabled(false);
            button.setAlpha(0.5f);
            button.setOnClickListener(v -> showPermissionDeniedMessage(actionDescription));
        }
    }
    
    /**
     * Setup action image button with permission check
     */
    public void setupActionImageButton(ImageButton button, String action, String actionDescription, View.OnClickListener clickListener) {
        if (canPerformAction(action)) {
            button.setEnabled(true);
            button.setAlpha(1.0f);
            button.setOnClickListener(clickListener);
        } else {
            button.setEnabled(false);
            button.setAlpha(0.5f);
            button.setOnClickListener(v -> showPermissionDeniedMessage(actionDescription));
        }
    }
    
    /**
     * Check permission and finish activity if denied
     */
    public boolean checkActivityPermission(String permission, String activityName) {
        if (!hasPermission(permission)) {
            showPermissionDeniedMessage("access " + activityName);
            return false;
        }
        return true;
    }
    
    /**
     * Check action permission and show message if denied
     */
    public boolean checkActionPermission(String action, String actionDescription) {
        if (!canPerformAction(action)) {
            showPermissionDeniedMessage(actionDescription);
            return false;
        }
        return true;
    }
} 