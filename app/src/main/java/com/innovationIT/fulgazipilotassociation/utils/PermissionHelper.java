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
} 