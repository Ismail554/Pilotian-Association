# Permission Implementation Guide

## Overview

The app implements a comprehensive permission-based access control system where:
- **User Type 1 (Admin)**: Gets all permissions automatically
- **User Type 2 (Committee)**: Requires specific permissions from the server
- **User Type 3 (Member)**: Requires specific permissions from the server

## How Permissions Work

### 1. Permission Storage
Permissions are automatically saved to SharedPreferences when the user logs in:
- Location: `SessionManager.java` - `savePermissions(List<String> permissions)`
- Key: `KEY_USER_PERMISSIONS`
- Format: `Set<String>` stored in SharedPreferences

### 2. Permission Checking
The system provides multiple ways to check permissions:

#### Basic Permission Check
```java
// Check single permission
if (sessionManager.hasPermission(PermissionConstants.EVENT_STORE)) {
    // User can add events
}

// Check multiple permissions (any)
if (sessionManager.hasAnyPermission(Arrays.asList(
    PermissionConstants.BILL_PAID_LIST, 
    PermissionConstants.BILL_UNPAID_LIST))) {
    // User can view bills
}

// Check multiple permissions (all)
if (sessionManager.hasAllPermissions(Arrays.asList(
    PermissionConstants.ROLE_CREATE, 
    PermissionConstants.ROLE_ASSIGN))) {
    // User can create and assign roles
}
```

#### Using PermissionHelper
```java
PermissionHelper permissionHelper = new PermissionHelper(this);

// Check if user can access an activity
if (permissionHelper.canAccessActivity("event")) {
    // User can access event activities
}

// Check if user can perform an action
if (permissionHelper.canPerformAction("add_event")) {
    // User can add events
}
```

## Implementation Examples

### 1. Activity-Level Permission Check

Add to any activity's `onCreate()` method:

```java
public class YourActivity extends AppCompatActivity {
    private SessionManager sessionManager;
    private PermissionHelper permissionHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_your_activity);

        // Initialize
        sessionManager = new SessionManager(this);
        permissionHelper = new PermissionHelper(this);

        // Check permission and finish if denied
        if (!permissionHelper.checkActionPermission("your_action", "perform this action")) {
            finish();
            return;
        }

        // Continue with normal activity setup
        setupViews();
    }
}
```

### 2. Button-Level Permission Check

```java
// Setup button with permission check
Button addButton = findViewById(R.id.btnAdd);
permissionHelper.setupActionButton(addButton, "add_member", "add members", v -> {
    // Your click listener code here
    startActivity(new Intent(this, AddMemberActivity.class));
});
```

### 3. View Visibility Based on Permissions

```java
// Show/hide views based on permissions
View adminPanel = findViewById(R.id.admin_panel);
permissionHelper.setViewVisibility(adminPanel, PermissionConstants.ROLE_CREATE);

// Or with custom visibility states
permissionHelper.setViewVisibility(adminPanel, PermissionConstants.ROLE_CREATE, 
    View.VISIBLE, View.GONE);
```

### 4. Image Button Permission Check

```java
ImageButton editButton = findViewById(R.id.btnEdit);
permissionHelper.setupActionImageButton(editButton, "edit_member", "edit members", v -> {
    // Your click listener code here
    startActivity(new Intent(this, EditMemberActivity.class));
});
```

## Available Permissions

### Bill Permissions
- `BILL_GENERATE` - Generate bills
- `BILL_PAID_LIST` - View paid bills
- `BILL_PRINT` - Print bills
- `BILL_UNPAID_LIST` - View unpaid bills
- `BILL_EDIT` - Edit bills
- `BILL_COLLECTION` - Collect bill payments

### Role Permissions
- `ROLE_ASSIGN` - Assign roles
- `ROLE_REVOKE` - Revoke roles
- `ROLE_CREATE` - Create roles
- `ROLE_DELETE` - Delete roles
- `ROLE_EDIT` - Edit roles
- `ROLE_LIST` - View role list
- `ROLE_ASSIGN_LIST` - View role assignments

### Member Permissions
- `MEMBER_STORE` - Add members
- `MEMBER_EDIT` - Edit members
- `MEMBER_DELETE` - Delete members
- `MEMBER_STATUS_UPDATE` - Update member status
- `MEMBER_APPLICANT_LIST` - View applicant list
- `MEMBER_LIST` - View member list
- `MEMBER_LINK` - Link members

### Report Permissions
- `REPORT_ADD` - Add reports
- `REPORT_LIST` - View reports
- `REPORT_PRINT` - Print reports

### Committee Permissions
- `COMMITTEE_LIST` - View committee list
- `COMMITTEE_EDIT` - Edit committees
- `COMMITTEE_STORE` - Add committees
- `COMMITTEE_DELETE` - Delete committees

### Account Permissions
- `ACCOUNT_LIST` - View accounts
- `ACCOUNT_STORE` - Add accounts

### Notice Permissions
- `NOTICE_LIST` - View notices
- `NOTICE_EDIT` - Edit notices
- `NOTICE_DELETE` - Delete notices
- `NOTICE_STORE` - Add notices
- `NOTICE_DELETE_IMAGE` - Delete notice images

### Event Permissions
- `EVENT_STORE` - Add events
- `EVENT_LIST` - View events
- `EVENT_EDIT` - Edit events
- `EVENT_DELETE` - Delete events
- `EVENT_DELETE_IMAGE` - Delete event images

### Membership Permissions
- `MEMBERSHIP_ADD` - Add memberships

## Activity Access Mapping

The following activities require specific permissions:

### Account Management
- `AccountActivity` → `ACCOUNT_LIST`

### Committee Management
- `CommitteeList` → `COMMITTEE_LIST`
- `NewCommittee` → `COMMITTEE_STORE`

### Member Management
- `member_list` → `MEMBER_LIST`
- `Waiting_memberList` → `MEMBER_APPLICANT_LIST`

### Event Management
- `EventActivity` → `EVENT_LIST`
- `AddEventActivity` → `EVENT_STORE`
- `EditEventActivity` → `EVENT_EDIT`

### Notice Management
- `NoticeActivity` → `NOTICE_LIST`
- `AddNoticeActivity` → `NOTICE_STORE`
- `EditNoticeActivity` → `NOTICE_EDIT`

### Bill/Transaction Management
- `TransactionActivity` → `BILL_PAID_LIST` or `BILL_UNPAID_LIST`
- `EditBillActivity` → `BILL_EDIT`

### Role Management
- `AddNew_Role` → `ROLE_CREATE`
- `UpdateRoleActivity` → `ROLE_EDIT`

## Best Practices

### 1. Always Check Permissions Early
Check permissions in `onCreate()` before setting up the UI to avoid unnecessary work.

### 2. Use PermissionHelper for UI Elements
Use `PermissionHelper` methods for buttons, views, and other UI elements instead of manual checks.

### 3. Provide Clear Feedback
When permissions are denied, show clear messages to users about what they can't access.

### 4. Test Different User Types
Always test with different user types (1, 2, 3) to ensure proper permission enforcement.

### 5. Use Constants
Always use `PermissionConstants` instead of hardcoded strings for permission names.

## Debugging Permissions

### Check Current Permissions
```java
// Get all user permissions
Set<String> permissions = sessionManager.getAllPermissions();
Log.d("Permissions", "User has: " + permissions.toString());

// Check specific permission
boolean canAddEvents = sessionManager.hasPermission(PermissionConstants.EVENT_STORE);
Log.d("Permissions", "Can add events: " + canAddEvents);
```

### Developer Mode
The `SessionManager` has a `DEVELOPER_MODE` flag that can be set to `true` to bypass all permission checks for testing.

## Migration Guide

To add permission checks to existing activities:

1. **Add imports**:

```java
import com.innovationit.fulgazipilotassociation.utils.PermissionHelper;
import com.innovationit.fulgazipilotassociation.utils.PermissionConstants;
```

2. **Initialize PermissionHelper**:
```java
private PermissionHelper permissionHelper;

@Override
protected void onCreate(Bundle savedInstanceState) {
    // ... existing code ...
    permissionHelper = new PermissionHelper(this);
    // ... rest of code ...
}
```

3. **Add permission checks**:
```java
// For activities that require specific permissions
if (!permissionHelper.checkActionPermission("your_action", "description")) {
    finish();
    return;
}

// For UI elements
permissionHelper.setupActionButton(button, "action", "description", clickListener);
```

This system ensures that users can only access features they have permission for, while providing a clean and maintainable way to manage permissions throughout the app. 