package com.innovationIT.fulgazipilotassociation.role_assign;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.activity.EdgeToEdge;

import com.google.android.material.textfield.TextInputEditText;
import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.utils.PermissionConstants;
import com.innovationIT.fulgazipilotassociation.utils.SessionManager;
import com.innovationIT.fulgazipilotassociation.api.ApiService;
import com.innovationIT.fulgazipilotassociation.RetroficClient;
import com.innovationIT.fulgazipilotassociation.login.LogoutResponse;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.util.ArrayList;
import java.util.List;

import android.util.Log;

public class AddNew_Role extends AppCompatActivity {

    // Declare views
    TextInputEditText etRoleName;
    Button btnCreateRole;
    
    // Bill Permissions
    CheckBox cbBillGenerate, cbBillPaidList, cbBillPrint, cbBillUnpaidList, cbBillEdit, cbBillCollection;
    TextView tvBillMarkAll;
    
    // Role Permissions
    CheckBox cbRoleAssign, cbRoleRevoke, cbRoleCreate, cbRoleDelete, cbRoleEdit, cbRoleList, cbRoleAssignList;
    TextView tvRoleMarkAll;
    
    // Member Permissions
    CheckBox cbMemberStore, cbMemberEdit, cbMemberDelete, cbMemberStatusUpdate, cbMemberApplicantList, cbMemberList, cbMemberLink;
    TextView tvMemberMarkAll;
    
    // Report Permissions
    CheckBox cbReportAdd, cbReportList, cbReportPrint;
    TextView tvReportMarkAll;
    
    // Committee Permissions
    CheckBox cbCommitteeList, cbCommitteeEdit, cbCommitteeStore, cbCommitteeDelete;
    TextView tvCommitteeMarkAll;
    
    // Account Permissions
    CheckBox cbAccountList, cbAccountStore;
    TextView tvAccountMarkAll;
    
    // Notice Permissions
    CheckBox cbNoticeList, cbNoticeEdit, cbNoticeDelete, cbNoticeStore, cbNoticeDeleteImage;
    TextView tvNoticeMarkAll;
    
    // Event Permissions
    CheckBox cbEventStore, cbEventList, cbEventEdit, cbEventDelete, cbEventDeleteImage;
    TextView tvEventMarkAll;
    
    // Membership Permissions
    CheckBox cdMembershipAdd;
    TextView tvMembershipMarkAll;

    // Session Manager for permission checking
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_new_role);

        // Initialize SessionManager
        sessionManager = new SessionManager(this);

        // Check if user has permission to create roles
        if (!sessionManager.hasPermission(PermissionConstants.ROLE_CREATE)) {
            Toast.makeText(this, "You don't have permission to create roles", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        initializeviews();
        setupMarkAllListeners();
        setupPermissionBasedUI();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void setupMarkAllListeners() {
        // Bill Permissions Mark All
        tvBillMarkAll.setOnClickListener(v -> {
            boolean isChecked = !cbBillGenerate.isChecked();
            cbBillGenerate.setChecked(isChecked);
            cbBillPaidList.setChecked(isChecked);
            cbBillPrint.setChecked(isChecked);
            cbBillUnpaidList.setChecked(isChecked);
            cbBillEdit.setChecked(isChecked);
            cbBillCollection.setChecked(isChecked);
        });

        // Role Permissions Mark All
        tvRoleMarkAll.setOnClickListener(v -> {
            boolean isChecked = !cbRoleAssign.isChecked();
            cbRoleAssign.setChecked(isChecked);
            cbRoleRevoke.setChecked(isChecked);
            cbRoleCreate.setChecked(isChecked);
            cbRoleDelete.setChecked(isChecked);
            cbRoleEdit.setChecked(isChecked);
            cbRoleList.setChecked(isChecked);
            cbRoleAssignList.setChecked(isChecked);
        });

        // Member Permissions Mark All
        tvMemberMarkAll.setOnClickListener(v -> {
            boolean isChecked = !cbMemberStore.isChecked();
            cbMemberStore.setChecked(isChecked);
            cbMemberEdit.setChecked(isChecked);
            cbMemberDelete.setChecked(isChecked);
            cbMemberStatusUpdate.setChecked(isChecked);
            cbMemberApplicantList.setChecked(isChecked);
            cbMemberList.setChecked(isChecked);
            cbMemberLink.setChecked(isChecked);
        });

        // Report Permissions Mark All
        tvReportMarkAll.setOnClickListener(v -> {
            boolean isChecked = !cbReportAdd.isChecked();
            cbReportAdd.setChecked(isChecked);
            cbReportList.setChecked(isChecked);
            cbReportPrint.setChecked(isChecked);
        });

        // Committee Permissions Mark All
        tvCommitteeMarkAll.setOnClickListener(v -> {
            boolean isChecked = !cbCommitteeList.isChecked();
            cbCommitteeList.setChecked(isChecked);
            cbCommitteeEdit.setChecked(isChecked);
            cbCommitteeStore.setChecked(isChecked);
            cbCommitteeDelete.setChecked(isChecked);
        });

        // Account Permissions Mark All
        tvAccountMarkAll.setOnClickListener(v -> {
            boolean isChecked = !cbAccountList.isChecked();
            cbAccountList.setChecked(isChecked);
            cbAccountStore.setChecked(isChecked);
        });

        // Notice Permissions Mark All
        tvNoticeMarkAll.setOnClickListener(v -> {
            boolean isChecked = !cbNoticeList.isChecked();
            cbNoticeList.setChecked(isChecked);
            cbNoticeEdit.setChecked(isChecked);
            cbNoticeDelete.setChecked(isChecked);
            cbNoticeStore.setChecked(isChecked);
            cbNoticeDeleteImage.setChecked(isChecked);
        });

        // Event Permissions Mark All
        tvEventMarkAll.setOnClickListener(v -> {
            boolean isChecked = !cbEventStore.isChecked();
            cbEventStore.setChecked(isChecked);
            cbEventList.setChecked(isChecked);
            cbEventEdit.setChecked(isChecked);
            cbEventDelete.setChecked(isChecked);
            cbEventDeleteImage.setChecked(isChecked);
        });

        // Membership Permissions Mark All
        tvMembershipMarkAll.setOnClickListener(v -> {
            boolean isChecked = !cdMembershipAdd.isChecked();
            cdMembershipAdd.setChecked(isChecked);
        });
    }

    private void initializeviews() {
        // Initialize views

        etRoleName = findViewById(R.id.etRoleName);
        btnCreateRole = findViewById(R.id.btnCreateRole);
        
        // Bill Permissions
        cbBillGenerate = findViewById(R.id.cbBillGenerate);
        cbBillPaidList = findViewById(R.id.cbBillPaidList);
        cbBillPrint = findViewById(R.id.cbBillPrint);
        cbBillUnpaidList = findViewById(R.id.cbBillUnpaidList);
        cbBillEdit = findViewById(R.id.cbBillEdit);
        cbBillCollection = findViewById(R.id.cbBillCollection);
        tvBillMarkAll = findViewById(R.id.tvBillMarkAll);
        
        // Role Permissions
        cbRoleAssign = findViewById(R.id.cbRoleAssign);
        cbRoleRevoke = findViewById(R.id.cbRoleRevoke);
        cbRoleCreate = findViewById(R.id.cbRoleCreate);
        cbRoleDelete = findViewById(R.id.cbRoleDelete);
        cbRoleEdit = findViewById(R.id.cbRoleEdit);
        cbRoleList = findViewById(R.id.cbRoleList);
        cbRoleAssignList = findViewById(R.id.cbRoleAssignList);
        tvRoleMarkAll = findViewById(R.id.tvRoleMarkAll);
        
        // Member Permissions
        cbMemberStore = findViewById(R.id.cbMemberStore);
        cbMemberEdit = findViewById(R.id.cbMemberEdit);
        cbMemberDelete = findViewById(R.id.cbMemberDelete);
        cbMemberStatusUpdate = findViewById(R.id.cbMemberStatusUpdate);
        cbMemberApplicantList = findViewById(R.id.cbMemberApplicantList);
        cbMemberList = findViewById(R.id.cbMemberList);
        cbMemberLink = findViewById(R.id.cbMemberLink);
        tvMemberMarkAll = findViewById(R.id.tvMemberMarkAll);
        
        // Report Permissions
        cbReportAdd = findViewById(R.id.cbReportAdd);
        cbReportList = findViewById(R.id.cbReportList);
        cbReportPrint = findViewById(R.id.cbReportPrint);
        tvReportMarkAll = findViewById(R.id.tvReportMarkAll);
        
        // Committee Permissions
        cbCommitteeList = findViewById(R.id.cbCommitteeList);
        cbCommitteeEdit = findViewById(R.id.cbCommitteeEdit);
        cbCommitteeStore = findViewById(R.id.cbCommitteeStore);
        cbCommitteeDelete = findViewById(R.id.cbCommitteeDelete);
        tvCommitteeMarkAll = findViewById(R.id.tvCommitteeMarkAll);
        
        // Account Permissions
        cbAccountList = findViewById(R.id.cbAccountList);
        cbAccountStore = findViewById(R.id.cbAccountStore);
        tvAccountMarkAll = findViewById(R.id.tvAccountMarkAll);
        
        // Notice Permissions
        cbNoticeList = findViewById(R.id.cbNoticeList);
        cbNoticeEdit = findViewById(R.id.cbNoticeEdit);
        cbNoticeDelete = findViewById(R.id.cbNoticeDelete);
        cbNoticeStore = findViewById(R.id.cbNoticeStore);
        cbNoticeDeleteImage = findViewById(R.id.cbNoticeDeleteImage);
        tvNoticeMarkAll = findViewById(R.id.tvNoticeMarkAll);
        
        // Event Permissions
        cbEventStore = findViewById(R.id.cbEventStore);
        cbEventList = findViewById(R.id.cbEventList);
        cbEventEdit = findViewById(R.id.cbEventEdit);
        cbEventDelete = findViewById(R.id.cbEventDelete);
        cbEventDeleteImage = findViewById(R.id.cbEventDeleteImage);
        tvEventMarkAll = findViewById(R.id.tvEventMarkAll);
        
        // Membership Permissions
        cdMembershipAdd = findViewById(R.id.cdMembershipAdd);
        tvMembershipMarkAll = findViewById(R.id.tvMembershipMarkAll);

        btnCreateRole.setOnClickListener(v -> {
            String roleName = etRoleName.getText().toString().trim();
            List<String> permissions = new ArrayList<>();
            addIfChecked(cbBillGenerate, permissions, PermissionConstants.BILL_GENERATE);
            addIfChecked(cbBillPaidList, permissions, PermissionConstants.BILL_PAID_LIST);
            addIfChecked(cbBillPrint, permissions, PermissionConstants.BILL_PRINT);
            addIfChecked(cbBillUnpaidList, permissions, PermissionConstants.BILL_UNPAID_LIST);
            addIfChecked(cbBillEdit, permissions, PermissionConstants.BILL_EDIT);
            addIfChecked(cbBillCollection, permissions, PermissionConstants.BILL_COLLECTION);
            addIfChecked(cbRoleAssign, permissions, PermissionConstants.ROLE_ASSIGN);
            addIfChecked(cbRoleRevoke, permissions, PermissionConstants.ROLE_REVOKE);
            addIfChecked(cbRoleCreate, permissions, PermissionConstants.ROLE_CREATE);
            addIfChecked(cbRoleDelete, permissions, PermissionConstants.ROLE_DELETE);
            addIfChecked(cbRoleEdit, permissions, PermissionConstants.ROLE_EDIT);
            addIfChecked(cbRoleList, permissions, PermissionConstants.ROLE_LIST);
            addIfChecked(cbRoleAssignList, permissions, PermissionConstants.ROLE_ASSIGN_LIST);
            addIfChecked(cbMemberStore, permissions, PermissionConstants.MEMBER_STORE);
            addIfChecked(cbMemberEdit, permissions, PermissionConstants.MEMBER_EDIT);
            addIfChecked(cbMemberDelete, permissions, PermissionConstants.MEMBER_DELETE);
            addIfChecked(cbMemberStatusUpdate, permissions, PermissionConstants.MEMBER_STATUS_UPDATE);
            addIfChecked(cbMemberApplicantList, permissions, PermissionConstants.MEMBER_APPLICANT_LIST);
            addIfChecked(cbMemberList, permissions, PermissionConstants.MEMBER_LIST);
            addIfChecked(cbMemberLink, permissions, PermissionConstants.MEMBER_LINK);
            addIfChecked(cbReportAdd, permissions, PermissionConstants.REPORT_ADD);
            addIfChecked(cbReportList, permissions, PermissionConstants.REPORT_LIST);
            addIfChecked(cbReportPrint, permissions, PermissionConstants.REPORT_PRINT);
            addIfChecked(cbCommitteeList, permissions, PermissionConstants.COMMITTEE_LIST);
            addIfChecked(cbCommitteeEdit, permissions, PermissionConstants.COMMITTEE_EDIT);
            addIfChecked(cbCommitteeStore, permissions, PermissionConstants.COMMITTEE_STORE);
            addIfChecked(cbCommitteeDelete, permissions, PermissionConstants.COMMITTEE_DELETE);
            addIfChecked(cbAccountList, permissions, PermissionConstants.ACCOUNT_LIST);
            addIfChecked(cbAccountStore, permissions, PermissionConstants.ACCOUNT_STORE);
            addIfChecked(cbNoticeList, permissions, PermissionConstants.NOTICE_LIST);
            addIfChecked(cbNoticeEdit, permissions, PermissionConstants.NOTICE_EDIT);
            addIfChecked(cbNoticeDelete, permissions, PermissionConstants.NOTICE_DELETE);
            addIfChecked(cbNoticeStore, permissions, PermissionConstants.NOTICE_STORE);
            addIfChecked(cbNoticeDeleteImage, permissions, PermissionConstants.NOTICE_DELETE_IMAGE);
            addIfChecked(cbEventStore, permissions, PermissionConstants.EVENT_STORE);
            addIfChecked(cbEventList, permissions, PermissionConstants.EVENT_LIST);
            addIfChecked(cbEventEdit, permissions, PermissionConstants.EVENT_EDIT);
            addIfChecked(cbEventDelete, permissions, PermissionConstants.EVENT_DELETE);
            addIfChecked(cbEventDeleteImage, permissions, PermissionConstants.EVENT_DELETE_IMAGE);
            addIfChecked(cdMembershipAdd, permissions, PermissionConstants.MEMBERSHIP_ADD);

            if (roleName.length() < 3) {
                Toast.makeText(this, "Role name must be at least 3 characters", Toast.LENGTH_SHORT).show();
                return;
            }

            if (permissions.isEmpty()) {
                Toast.makeText(this, "Please select at least one permission", Toast.LENGTH_SHORT).show();
                return;
            }

            // Debug logging
            Log.d("AddNew_Role", "Role name: " + roleName);
            Log.d("AddNew_Role", "Final permissions list: " + permissions.toString());
            for (int i = 0; i < permissions.size(); i++) {
                Log.d("AddNew_Role", "Permission " + i + ": '" + permissions.get(i) + "'");
            }

            String token = sessionManager.getToken();
            if (token != null && !token.startsWith("Bearer ")) {
                token = "Bearer " + token;
            }

            ApiService apiService = RetroficClient.getRetrofit().create(ApiService.class);
            apiService.createRole(token, roleName, permissions).enqueue(new Callback<LogoutResponse>() {
                @Override
                public void onResponse(Call<LogoutResponse> call, Response<LogoutResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        Toast.makeText(AddNew_Role.this, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        String errorMsg = "Failed: " + response.code();
                        try {
                            if (response.errorBody() != null) {
                                String errorBody = response.errorBody().string();
                                org.json.JSONObject obj = new org.json.JSONObject(errorBody);
                                if (obj.has("message")) {
                                    errorMsg = obj.getString("message");
                                } else if (obj.has("error")) {
                                    errorMsg = obj.getString("error");
                                }
                            }
                        } catch (Exception e) {
                            // Ignore parsing errors, fallback to default errorMsg
                        }
                        Toast.makeText(AddNew_Role.this, errorMsg, Toast.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onFailure(Call<LogoutResponse> call, Throwable t) {
                    Toast.makeText(AddNew_Role.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void setupPermissionBasedUI() {
        // Bill Permissions
        setupPermissionCheckbox(cbBillGenerate, PermissionConstants.BILL_GENERATE);
        setupPermissionCheckbox(cbBillPaidList, PermissionConstants.BILL_PAID_LIST);
        setupPermissionCheckbox(cbBillPrint, PermissionConstants.BILL_PRINT);
        setupPermissionCheckbox(cbBillUnpaidList, PermissionConstants.BILL_UNPAID_LIST);
        setupPermissionCheckbox(cbBillEdit, PermissionConstants.BILL_EDIT);
        setupPermissionCheckbox(cbBillCollection, PermissionConstants.BILL_COLLECTION);

        // Role Permissions
        setupPermissionCheckbox(cbRoleAssign, PermissionConstants.ROLE_ASSIGN);
        setupPermissionCheckbox(cbRoleRevoke, PermissionConstants.ROLE_REVOKE);
        setupPermissionCheckbox(cbRoleCreate, PermissionConstants.ROLE_CREATE);
        setupPermissionCheckbox(cbRoleDelete, PermissionConstants.ROLE_DELETE);
        setupPermissionCheckbox(cbRoleEdit, PermissionConstants.ROLE_EDIT);
        setupPermissionCheckbox(cbRoleList, PermissionConstants.ROLE_LIST);
        setupPermissionCheckbox(cbRoleAssignList, PermissionConstants.ROLE_ASSIGN_LIST);

        // Member Permissions
        setupPermissionCheckbox(cbMemberStore, PermissionConstants.MEMBER_STORE);
        setupPermissionCheckbox(cbMemberEdit, PermissionConstants.MEMBER_EDIT);
        setupPermissionCheckbox(cbMemberDelete, PermissionConstants.MEMBER_DELETE);
        setupPermissionCheckbox(cbMemberStatusUpdate, PermissionConstants.MEMBER_STATUS_UPDATE);
        setupPermissionCheckbox(cbMemberApplicantList, PermissionConstants.MEMBER_APPLICANT_LIST);
        setupPermissionCheckbox(cbMemberList, PermissionConstants.MEMBER_LIST);
        setupPermissionCheckbox(cbMemberLink, PermissionConstants.MEMBER_LINK);

        // Report Permissions
        setupPermissionCheckbox(cbReportAdd, PermissionConstants.REPORT_ADD);
        setupPermissionCheckbox(cbReportList, PermissionConstants.REPORT_LIST);
        setupPermissionCheckbox(cbReportPrint, PermissionConstants.REPORT_PRINT);

        // Committee Permissions
        setupPermissionCheckbox(cbCommitteeList, PermissionConstants.COMMITTEE_LIST);
        setupPermissionCheckbox(cbCommitteeEdit, PermissionConstants.COMMITTEE_EDIT);
        setupPermissionCheckbox(cbCommitteeStore, PermissionConstants.COMMITTEE_STORE);
        setupPermissionCheckbox(cbCommitteeDelete, PermissionConstants.COMMITTEE_DELETE);

        // Account Permissions
        setupPermissionCheckbox(cbAccountList, PermissionConstants.ACCOUNT_LIST);
        setupPermissionCheckbox(cbAccountStore, PermissionConstants.ACCOUNT_STORE);

        // Notice Permissions
        setupPermissionCheckbox(cbNoticeList, PermissionConstants.NOTICE_LIST);
        setupPermissionCheckbox(cbNoticeEdit, PermissionConstants.NOTICE_EDIT);
        setupPermissionCheckbox(cbNoticeDelete, PermissionConstants.NOTICE_DELETE);
        setupPermissionCheckbox(cbNoticeStore, PermissionConstants.NOTICE_STORE);
        setupPermissionCheckbox(cbNoticeDeleteImage, PermissionConstants.NOTICE_DELETE_IMAGE);

        // Event Permissions
        setupPermissionCheckbox(cbEventStore, PermissionConstants.EVENT_STORE);
        setupPermissionCheckbox(cbEventList, PermissionConstants.EVENT_LIST);
        setupPermissionCheckbox(cbEventEdit, PermissionConstants.EVENT_EDIT);
        setupPermissionCheckbox(cbEventDelete, PermissionConstants.EVENT_DELETE);
        setupPermissionCheckbox(cbEventDeleteImage, PermissionConstants.EVENT_DELETE_IMAGE);

        // Membership Permissions
        setupPermissionCheckbox(cdMembershipAdd, PermissionConstants.MEMBERSHIP_ADD);
    }

    private void setupPermissionCheckbox(CheckBox checkBox, String permission) {
        if (sessionManager.hasPermission(permission)) {
            checkBox.setEnabled(true);
            checkBox.setChecked(false); // Default unchecked
        } else {
            checkBox.setEnabled(false);
            checkBox.setChecked(false);
            checkBox.setAlpha(0.5f); // Make it look disabled
        }
    }

    // Helper method
    private void addIfChecked(CheckBox checkBox, List<String> permissions, String permissionConstant) {
        if (checkBox.isChecked()) {
            Log.d("AddNew_Role", "Adding permission: " + permissionConstant + " for checkbox: " + checkBox.getText().toString());
            permissions.add(permissionConstant);
        }
    }


}
