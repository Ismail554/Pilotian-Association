package com.innovationIT.fulgazipilotassociation.activity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.RetroficClient;
import com.innovationIT.fulgazipilotassociation.api.ApiService;
import com.innovationIT.fulgazipilotassociation.api.UpdateRoleRequest;
import com.innovationIT.fulgazipilotassociation.login.LogoutResponse;
import com.innovationIT.fulgazipilotassociation.utils.SessionManager;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UpdateRoleActivity extends AppCompatActivity {

    private CheckBox cbBillGenerate, cbBillPaidList, cbBillPrint, cbBillUnpaidList, cbBillEdit, cbBillCollection;
    private CheckBox cbRoleAssign, cbRoleRevoke, cbRoleCreate, cbRoleDelete, cbRoleEdit, cbRoleList, cbRoleAssignList;
    private CheckBox cbMemberStore, cbMemberEdit, cbMemberDelete, cbMemberStatusUpdate, cbMemberApplicantList, cbMemberList, cbMemberLink;
    private CheckBox cbReportAdd, cbReportList, cbReportPrint;
    private CheckBox cbCommitteeList, cbCommitteeEdit, cbCommitteeStore, cbCommitteeDelete;
    private CheckBox cbAccountList, cbAccountStore;
    private CheckBox cbNoticeList, cbNoticeEdit, cbNoticeDelete, cbNoticeStore, cbNoticeDeleteImage;
    private CheckBox cbEventStore, cbEventList, cbEventEdit, cbEventDelete, cbEventDeleteImage;
    private CheckBox cdMembershipAdd;
    private Button btnUpdate;
    private int roleId;
    private TextInputEditText etRoleName;
    private Toolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_update_role);

        cbBillGenerate = findViewById(R.id.cbBillGenerate);
        cbBillPaidList = findViewById(R.id.cbBillPaidList);
        cbBillPrint = findViewById(R.id.cbBillPrint);
        cbBillUnpaidList = findViewById(R.id.cbBillUnpaidList);
        cbBillEdit = findViewById(R.id.cbBillEdit);
        cbBillCollection = findViewById(R.id.cbBillCollection);
        cbRoleAssign = findViewById(R.id.cbRoleAssign);
        cbRoleRevoke = findViewById(R.id.cbRoleRevoke);
        cbRoleCreate = findViewById(R.id.cbRoleCreate);
        cbRoleDelete = findViewById(R.id.cbRoleDelete);
        cbRoleEdit = findViewById(R.id.cbRoleEdit);
        cbRoleList = findViewById(R.id.cbRoleList);
        cbRoleAssignList = findViewById(R.id.cbRoleAssignList);
        cbMemberStore = findViewById(R.id.cbMemberStore);
        cbMemberEdit = findViewById(R.id.cbMemberEdit);
        cbMemberDelete = findViewById(R.id.cbMemberDelete);
        cbMemberStatusUpdate = findViewById(R.id.cbMemberStatusUpdate);
        cbMemberApplicantList = findViewById(R.id.cbMemberApplicantList);
        cbMemberList = findViewById(R.id.cbMemberList);
        cbMemberLink = findViewById(R.id.cbMemberLink);
        cbReportAdd = findViewById(R.id.cbReportAdd);
        cbReportList = findViewById(R.id.cbReportList);
        cbReportPrint = findViewById(R.id.cbReportPrint);
        cbCommitteeList = findViewById(R.id.cbCommitteeList);
        cbCommitteeEdit = findViewById(R.id.cbCommitteeEdit);
        cbCommitteeStore = findViewById(R.id.cbCommitteeStore);
        cbCommitteeDelete = findViewById(R.id.cbCommitteeDelete);
        cbAccountList = findViewById(R.id.cbAccountList);
        cbAccountStore = findViewById(R.id.cbAccountStore);
        cbNoticeList = findViewById(R.id.cbNoticeList);
        cbNoticeEdit = findViewById(R.id.cbNoticeEdit);
        cbNoticeDelete = findViewById(R.id.cbNoticeDelete);
        cbNoticeStore = findViewById(R.id.cbNoticeStore);
        cbNoticeDeleteImage = findViewById(R.id.cbNoticeDeleteImage);
        cbEventStore = findViewById(R.id.cbEventStore);
        cbEventList = findViewById(R.id.cbEventList);
        cbEventEdit = findViewById(R.id.cbEventEdit);
        cbEventDelete = findViewById(R.id.cbEventDelete);
        cbEventDeleteImage = findViewById(R.id.cbEventDeleteImage);
        cdMembershipAdd = findViewById(R.id.cdMembershipAdd);
        btnUpdate = findViewById(R.id.btnUpdate);
        etRoleName = findViewById(R.id.etRoleName);

        // Get data from intent
        roleId = getIntent().getIntExtra("role_id", -1);
        String roleName = getIntent().getStringExtra("role_name");
        String rolePermissions = getIntent().getStringExtra("role_permissions");

        // Validate required data
        if (roleId == -1) {
            Toast.makeText(this, "Invalid role ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        if (roleName == null || roleName.trim().isEmpty()) {
            Toast.makeText(this, "Invalid role name", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Debug logging
        android.util.Log.d("UpdateRole", "Role ID: " + roleId);
        android.util.Log.d("UpdateRole", "Role Name: " + roleName);
        android.util.Log.d("UpdateRole", "Role Permissions String: " + rolePermissions);

        // Pre-check permissions
        Set<String> currentPermissions = new HashSet<>();
        if (rolePermissions != null && !rolePermissions.trim().isEmpty()) {
            currentPermissions.addAll(Arrays.asList(rolePermissions.split("\\s*,\\s*")));
        }
        
        android.util.Log.d("UpdateRole", "Parsed Permissions: " + currentPermissions.toString());
        setChecked(cbBillGenerate, currentPermissions);
        setChecked(cbBillPaidList, currentPermissions);
        setChecked(cbBillPrint, currentPermissions);
        setChecked(cbBillUnpaidList, currentPermissions);
        setChecked(cbBillEdit, currentPermissions);
        setChecked(cbBillCollection, currentPermissions);
        setChecked(cbRoleAssign, currentPermissions);
        setChecked(cbRoleRevoke, currentPermissions);
        setChecked(cbRoleCreate, currentPermissions);
        setChecked(cbRoleDelete, currentPermissions);
        setChecked(cbRoleEdit, currentPermissions);
        setChecked(cbRoleList, currentPermissions);
        setChecked(cbRoleAssignList, currentPermissions);
        setChecked(cbMemberStore, currentPermissions);
        setChecked(cbMemberEdit, currentPermissions);
        setChecked(cbMemberDelete, currentPermissions);
        setChecked(cbMemberStatusUpdate, currentPermissions);
        setChecked(cbMemberApplicantList, currentPermissions);
        setChecked(cbMemberList, currentPermissions);
        setChecked(cbMemberLink, currentPermissions);
        setChecked(cbReportAdd, currentPermissions);
        setChecked(cbReportList, currentPermissions);
        setChecked(cbReportPrint, currentPermissions);
        setChecked(cbCommitteeList, currentPermissions);
        setChecked(cbCommitteeEdit, currentPermissions);
        setChecked(cbCommitteeStore, currentPermissions);
        setChecked(cbCommitteeDelete, currentPermissions);
        setChecked(cbAccountList, currentPermissions);
        setChecked(cbAccountStore, currentPermissions);
        setChecked(cbNoticeList, currentPermissions);
        setChecked(cbNoticeEdit, currentPermissions);
        setChecked(cbNoticeDelete, currentPermissions);
        setChecked(cbNoticeStore, currentPermissions);
        setChecked(cbNoticeDeleteImage, currentPermissions);
        setChecked(cbEventStore, currentPermissions);
        setChecked(cbEventList, currentPermissions);
        setChecked(cbEventEdit, currentPermissions);
        setChecked(cbEventDelete, currentPermissions);
        setChecked(cbEventDeleteImage, currentPermissions);
        setChecked(cdMembershipAdd, currentPermissions);

        btnUpdate.setOnClickListener(v -> updateRole());

        toolbar = findViewById(R.id.toolbar_t);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
        toolbar.setTitle("Update Role");

        // Set the role name from intent
        etRoleName.setText(roleName);
    }

    private void setChecked(CheckBox checkBox, Set<String> permissions) {
        String checkBoxText = checkBox.getText().toString().trim();
        
        for (String perm : permissions) {
            String trimmedPerm = perm.trim();
            // Check if the permission matches the checkbox text or any of the permission constants
            if (trimmedPerm.equalsIgnoreCase(checkBoxText) ||
                (checkBox == cbBillGenerate && trimmedPerm.equalsIgnoreCase(com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.BILL_GENERATE)) ||
                (checkBox == cbBillPaidList && trimmedPerm.equalsIgnoreCase(com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.BILL_PAID_LIST)) ||
                (checkBox == cbBillPrint && trimmedPerm.equalsIgnoreCase(com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.BILL_PRINT)) ||
                (checkBox == cbBillUnpaidList && trimmedPerm.equalsIgnoreCase(com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.BILL_UNPAID_LIST)) ||
                (checkBox == cbBillEdit && trimmedPerm.equalsIgnoreCase(com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.BILL_EDIT)) ||
                (checkBox == cbBillCollection && trimmedPerm.equalsIgnoreCase(com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.BILL_COLLECTION)) ||
                (checkBox == cbRoleAssign && trimmedPerm.equalsIgnoreCase(com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.ROLE_ASSIGN)) ||
                (checkBox == cbRoleRevoke && trimmedPerm.equalsIgnoreCase(com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.ROLE_REVOKE)) ||
                (checkBox == cbRoleCreate && trimmedPerm.equalsIgnoreCase(com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.ROLE_CREATE)) ||
                (checkBox == cbRoleDelete && trimmedPerm.equalsIgnoreCase(com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.ROLE_DELETE)) ||
                (checkBox == cbRoleEdit && trimmedPerm.equalsIgnoreCase(com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.ROLE_EDIT)) ||
                (checkBox == cbRoleList && trimmedPerm.equalsIgnoreCase(com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.ROLE_LIST)) ||
                (checkBox == cbRoleAssignList && trimmedPerm.equalsIgnoreCase(com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.ROLE_ASSIGN_LIST)) ||
                (checkBox == cbMemberStore && trimmedPerm.equalsIgnoreCase(com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.MEMBER_STORE)) ||
                (checkBox == cbMemberEdit && trimmedPerm.equalsIgnoreCase(com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.MEMBER_EDIT)) ||
                (checkBox == cbMemberDelete && trimmedPerm.equalsIgnoreCase(com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.MEMBER_DELETE)) ||
                (checkBox == cbMemberStatusUpdate && trimmedPerm.equalsIgnoreCase(com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.MEMBER_STATUS_UPDATE)) ||
                (checkBox == cbMemberApplicantList && trimmedPerm.equalsIgnoreCase(com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.MEMBER_APPLICANT_LIST)) ||
                (checkBox == cbMemberList && trimmedPerm.equalsIgnoreCase(com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.MEMBER_LIST)) ||
                (checkBox == cbMemberLink && trimmedPerm.equalsIgnoreCase(com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.MEMBER_LINK)) ||
                (checkBox == cbReportAdd && trimmedPerm.equalsIgnoreCase(com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.REPORT_ADD)) ||
                (checkBox == cbReportList && trimmedPerm.equalsIgnoreCase(com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.REPORT_LIST)) ||
                (checkBox == cbReportPrint && trimmedPerm.equalsIgnoreCase(com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.REPORT_PRINT)) ||
                (checkBox == cbCommitteeList && trimmedPerm.equalsIgnoreCase(com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.COMMITTEE_LIST)) ||
                (checkBox == cbCommitteeEdit && trimmedPerm.equalsIgnoreCase(com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.COMMITTEE_EDIT)) ||
                (checkBox == cbCommitteeStore && trimmedPerm.equalsIgnoreCase(com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.COMMITTEE_STORE)) ||
                (checkBox == cbCommitteeDelete && trimmedPerm.equalsIgnoreCase(com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.COMMITTEE_DELETE)) ||
                (checkBox == cbAccountList && trimmedPerm.equalsIgnoreCase(com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.ACCOUNT_LIST)) ||
                (checkBox == cbAccountStore && trimmedPerm.equalsIgnoreCase(com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.ACCOUNT_STORE)) ||
                (checkBox == cbNoticeList && trimmedPerm.equalsIgnoreCase(com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.NOTICE_LIST)) ||
                (checkBox == cbNoticeEdit && trimmedPerm.equalsIgnoreCase(com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.NOTICE_EDIT)) ||
                (checkBox == cbNoticeDelete && trimmedPerm.equalsIgnoreCase(com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.NOTICE_DELETE)) ||
                (checkBox == cbNoticeStore && trimmedPerm.equalsIgnoreCase(com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.NOTICE_STORE)) ||
                (checkBox == cbNoticeDeleteImage && trimmedPerm.equalsIgnoreCase(com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.NOTICE_DELETE_IMAGE)) ||
                (checkBox == cbEventStore && trimmedPerm.equalsIgnoreCase(com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.EVENT_STORE)) ||
                (checkBox == cbEventList && trimmedPerm.equalsIgnoreCase(com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.EVENT_LIST)) ||
                (checkBox == cbEventEdit && trimmedPerm.equalsIgnoreCase(com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.EVENT_EDIT)) ||
                (checkBox == cbEventDelete && trimmedPerm.equalsIgnoreCase(com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.EVENT_DELETE)) ||
                (checkBox == cbEventDeleteImage && trimmedPerm.equalsIgnoreCase(com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.EVENT_DELETE_IMAGE)) ||
                (checkBox == cdMembershipAdd && trimmedPerm.equalsIgnoreCase(com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.MEMBERSHIP_ADD))) {
                checkBox.setChecked(true);
                android.util.Log.d("UpdateRole", "Checked: " + checkBoxText + " for permission: " + trimmedPerm);
                break;
            }
        }
    }

    private void updateRole() {
        String name = etRoleName.getText().toString().trim();
        
        // Validate role name
        if (name.isEmpty()) {
            Toast.makeText(this, "Please enter a role name", Toast.LENGTH_SHORT).show();
            return;
        }
        
        List<String> permissions = new ArrayList<>();
        addIfChecked(cbBillGenerate, permissions, com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.BILL_GENERATE);
        addIfChecked(cbBillPaidList, permissions, com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.BILL_PAID_LIST);
        addIfChecked(cbBillPrint, permissions, com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.BILL_PRINT);
        addIfChecked(cbBillUnpaidList, permissions, com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.BILL_UNPAID_LIST);
        addIfChecked(cbBillEdit, permissions, com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.BILL_EDIT);
        addIfChecked(cbBillCollection, permissions, com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.BILL_COLLECTION);
        addIfChecked(cbRoleAssign, permissions, com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.ROLE_ASSIGN);
        addIfChecked(cbRoleRevoke, permissions, com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.ROLE_REVOKE);
        addIfChecked(cbRoleCreate, permissions, com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.ROLE_CREATE);
        addIfChecked(cbRoleDelete, permissions, com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.ROLE_DELETE);
        addIfChecked(cbRoleEdit, permissions, com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.ROLE_EDIT);
        addIfChecked(cbRoleList, permissions, com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.ROLE_LIST);
        addIfChecked(cbRoleAssignList, permissions, com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.ROLE_ASSIGN_LIST);
        addIfChecked(cbMemberStore, permissions, com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.MEMBER_STORE);
        addIfChecked(cbMemberEdit, permissions, com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.MEMBER_EDIT);
        addIfChecked(cbMemberDelete, permissions, com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.MEMBER_DELETE);
        addIfChecked(cbMemberStatusUpdate, permissions, com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.MEMBER_STATUS_UPDATE);
        addIfChecked(cbMemberApplicantList, permissions, com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.MEMBER_APPLICANT_LIST);
        addIfChecked(cbMemberList, permissions, com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.MEMBER_LIST);
        addIfChecked(cbMemberLink, permissions, com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.MEMBER_LINK);
        addIfChecked(cbReportAdd, permissions, com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.REPORT_ADD);
        addIfChecked(cbReportList, permissions, com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.REPORT_LIST);
        addIfChecked(cbReportPrint, permissions, com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.REPORT_PRINT);
        addIfChecked(cbCommitteeList, permissions, com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.COMMITTEE_LIST);
        addIfChecked(cbCommitteeEdit, permissions, com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.COMMITTEE_EDIT);
        addIfChecked(cbCommitteeStore, permissions, com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.COMMITTEE_STORE);
        addIfChecked(cbCommitteeDelete, permissions, com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.COMMITTEE_DELETE);
        addIfChecked(cbAccountList, permissions, com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.ACCOUNT_LIST);
        addIfChecked(cbAccountStore, permissions, com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.ACCOUNT_STORE);
        addIfChecked(cbNoticeList, permissions, com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.NOTICE_LIST);
        addIfChecked(cbNoticeEdit, permissions, com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.NOTICE_EDIT);
        addIfChecked(cbNoticeDelete, permissions, com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.NOTICE_DELETE);
        addIfChecked(cbNoticeStore, permissions, com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.NOTICE_STORE);
        addIfChecked(cbNoticeDeleteImage, permissions, com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.NOTICE_DELETE_IMAGE);
        addIfChecked(cbEventStore, permissions, com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.EVENT_STORE);
        addIfChecked(cbEventList, permissions, com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.EVENT_LIST);
        addIfChecked(cbEventEdit, permissions, com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.EVENT_EDIT);
        addIfChecked(cbEventDelete, permissions, com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.EVENT_DELETE);
        addIfChecked(cbEventDeleteImage, permissions, com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.EVENT_DELETE_IMAGE);
        addIfChecked(cdMembershipAdd, permissions, com.innovationIT.fulgazipilotassociation.utils.PermissionConstants.MEMBERSHIP_ADD);

        // Debug logging
        android.util.Log.d("UpdateRole", "Role ID: " + roleId);
        android.util.Log.d("UpdateRole", "Role Name: " + name);
        android.util.Log.d("UpdateRole", "Permissions: " + permissions.toString());

        // Show loading
        btnUpdate.setEnabled(false);
        btnUpdate.setText("Updating...");
        
        String token = new SessionManager(this).getToken();
        token = "Bearer " + token;
        ApiService apiService = RetroficClient.getRetrofit().create(ApiService.class);
        UpdateRoleRequest request = new UpdateRoleRequest(roleId, name, permissions);
        apiService.updateRole(token, request).enqueue(new Callback<LogoutResponse>() {
            @Override
            public void onResponse(Call<LogoutResponse> call, Response<LogoutResponse> response) {
                android.util.Log.d("UpdateRole", "Response code: " + response.code());
                android.util.Log.d("UpdateRole", "Response body: " + response.body());
                
                // Reset button state
                btnUpdate.setEnabled(true);
                btnUpdate.setText("Update Role");
                
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(UpdateRoleActivity.this, "Role updated successfully!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    String errorMessage = "Update failed: " + response.code();
                    try {
                        if (response.errorBody() != null) {
                            errorMessage += " - " + response.errorBody().string();
                        }
                    } catch (Exception e) {
                        android.util.Log.e("UpdateRole", "Error reading error body", e);
                    }
                    Toast.makeText(UpdateRoleActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<LogoutResponse> call, Throwable t) {
                // Reset button state
                btnUpdate.setEnabled(true);
                btnUpdate.setText("Update Role");
                
                android.util.Log.e("UpdateRole", "Network error", t);
                Toast.makeText(UpdateRoleActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Helper method
    private void addIfChecked(CheckBox checkBox, List<String> permissions, String permissionConstant) {
        if (checkBox.isChecked()) {
            permissions.add(permissionConstant);
        }
    }
} 