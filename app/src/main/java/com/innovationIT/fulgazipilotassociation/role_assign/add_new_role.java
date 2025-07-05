package com.innovationIT.fulgazipilotassociation.role_assign;

import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.textfield.TextInputEditText;
import com.innovationIT.fulgazipilotassociation.R;

public class add_new_role extends AppCompatActivity {

    // Declare views
    Toolbar toolbar;
    TextInputEditText etRoleName;
    Button btnCreateRole;
    CheckBox cbBillGenerate, cbBillPaidList, cbBillPrint, cbBillUnpaidList, cbBillEdit, cbBillCollection;
    CheckBox cbRoleAssign, cbRoleRevoke, cbRoleCreate, cbRoleDelete, cbRoleEdit, cbRoleList, cbRoleAssignList;
    CheckBox cbMemberStore, cbMemberEdit, cbMemberDelete, cbMemberStatusUpdate, cbMemberApplicantList, cbMemberList, cbMemberLink;
    CheckBox cbReportAdd, cbReportList, cbReportPrint;
    CheckBox cbCommitteeList, cbCommitteeEdit, cbCommitteeStore, cbCommitteeDelete;
    CheckBox cbAccountList, cbAccountStore;
    CheckBox cbNoticeList, cbNoticeEdit, cbNoticeDelete, cbNoticeStore, cbNoticeDeleteImage;
    CheckBox cbEventStore, cbEventList, cbEventEdit, cbEventDelete, cbEventDeleteImage;
    CheckBox cdMembershipAdd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_new_role);

        initializeviews();

    }

    private void initializeviews() {
        // Initialize views
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar); // Set Toolbar if you're using it

        etRoleName = findViewById(R.id.etRoleName);
        btnCreateRole = findViewById(R.id.btnCreateRole);
        // Bill Permissions
        cbBillGenerate = findViewById(R.id.cbBillGenerate);
        cbBillPaidList = findViewById(R.id.cbBillPaidList);
        cbBillPrint = findViewById(R.id.cbBillPrint);
        cbBillUnpaidList = findViewById(R.id.cbBillUnpaidList);
        cbBillEdit = findViewById(R.id.cbBillEdit);
        cbBillCollection = findViewById(R.id.cbBillCollection);
        // Role Permissions
        cbRoleAssign = findViewById(R.id.cbRoleAssign);
        cbRoleRevoke = findViewById(R.id.cbRoleRevoke);
        cbRoleCreate = findViewById(R.id.cbRoleCreate);
        cbRoleDelete = findViewById(R.id.cbRoleDelete);
        cbRoleEdit = findViewById(R.id.cbRoleEdit);
        cbRoleList = findViewById(R.id.cbRoleList);
        cbRoleAssignList = findViewById(R.id.cbRoleAssignList);
        // Member Permissions
        cbMemberStore = findViewById(R.id.cbMemberStore);
        cbMemberEdit = findViewById(R.id.cbMemberEdit);
        cbMemberDelete = findViewById(R.id.cbMemberDelete);
        cbMemberStatusUpdate = findViewById(R.id.cbMemberStatusUpdate);
        cbMemberApplicantList = findViewById(R.id.cbMemberApplicantList);
        cbMemberList = findViewById(R.id.cbMemberList);
        cbMemberLink = findViewById(R.id.cbMemberLink);
        // Report Permissions
        cbReportAdd = findViewById(R.id.cbReportAdd);
        cbReportList = findViewById(R.id.cbReportList);
        cbReportPrint = findViewById(R.id.cbReportPrint);
        // Committee Permissions
        cbCommitteeList = findViewById(R.id.cbCommitteeList);
        cbCommitteeEdit = findViewById(R.id.cbCommitteeEdit);
        cbCommitteeStore = findViewById(R.id.cbCommitteeStore);
        cbCommitteeDelete = findViewById(R.id.cbCommitteeDelete);
        // Account Permissions
        cbAccountList = findViewById(R.id.cbAccountList);
        cbAccountStore = findViewById(R.id.cbAccountStore);
        // Notice Permissions
        cbNoticeList = findViewById(R.id.cbNoticeList);
        cbNoticeEdit = findViewById(R.id.cbNoticeEdit);
        cbNoticeDelete = findViewById(R.id.cbNoticeDelete);
        cbNoticeStore = findViewById(R.id.cbNoticeStore);
        cbNoticeDeleteImage = findViewById(R.id.cbNoticeDeleteImage);
        // Event Permissions
        cbEventStore = findViewById(R.id.cbEventStore);
        cbEventList = findViewById(R.id.cbEventList);
        cbEventEdit = findViewById(R.id.cbEventEdit);
        cbEventDelete = findViewById(R.id.cbEventDelete);
        cbEventDeleteImage = findViewById(R.id.cbEventDeleteImage);
        // Membership Permissions
        cdMembershipAdd = findViewById(R.id.cdMembershipAdd);

        btnCreateRole.setOnClickListener(v -> {
            // Collect data and process
            String roleName = etRoleName.getText().toString().trim();
            // Check selected permissions...
        });
    }
}
