package com.innovationIT.fulgazipilotassociation.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.memberProfile.Datum;

public class EditMemberProfile extends AppCompatActivity {
    private EditText serviceIdET,nameET,fatherET,motherET,genderET,presentAddressET,permanentAddressET,phoneET,emergencyPhoneET,emailET,nidET,bloodGroupET,educationET,
            companyNameET,companyAddressET,designationET,probashiET,nomineeNameET,nomineeRelationET,nomineeNidET,nomineePhoneET;
    private TextView dobTV;
    private String userNameTV;
    private ImageView profileIV;
    private Datum memberProfile;
    private SharedPreferences sharedPreferences;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit_member_profile);
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        initializeViews();
        getProfileData();
        populateFields();

    }

    private void getProfileData() {
        Intent intent = getIntent();
        memberProfile = (Datum) intent.getSerializableExtra("profile");
        if (memberProfile == null) {
            // Handle case where no profile data is passed
            finish();
        }
    }

    private void populateFields() {
        if (memberProfile != null) {
            // Personal Info
            serviceIdET.setText(String.valueOf(memberProfile.getId()));
            nameET.setText(memberProfile.getName());
            fatherET.setText(memberProfile.getFatherName());
            motherET.setText(memberProfile.getMotherName());
            genderET.setText(memberProfile.getGender());
            dobTV.setText(memberProfile.getDob());
            bloodGroupET.setText(memberProfile.getBloodGroup() != null ? memberProfile.getBloodGroup().toString() : "");
            emailET.setText(memberProfile.getEmail() != null ? memberProfile.getEmail().toString() : "");
            phoneET.setText(memberProfile.getPhone());
            emergencyPhoneET.setText(memberProfile.getEmergencyPhone());

            // Address
            presentAddressET.setText(memberProfile.getPresentAddress());
            permanentAddressET.setText(memberProfile.getPermanentAddress());

            // Education and Job
            educationET.setText(memberProfile.getEducation() != null ? memberProfile.getEducation().toString() : "");
            companyNameET.setText(memberProfile.getCompanyOrBusinessName());
            companyAddressET.setText(memberProfile.getCompanyOrBusinessAddress());
            designationET.setText(memberProfile.getDesignation());
            probashiET.setText(memberProfile.getIsExpatic() != null ? (memberProfile.getIsExpatic() == 1 ? "Yes" : "No") : "");

            // Nominee Info
            nomineeNameET.setText(memberProfile.getNominiName());
            nomineeRelationET.setText(memberProfile.getRelWithNomini());
            nomineeNidET.setText(memberProfile.getNominiIdentityNo());
            nomineePhoneET.setText(memberProfile.getNominiPhone());

            // NID
            nidET.setText(memberProfile.getNidOrBirthOrPassNo());
        }
    }

    private void initializeViews() {
        // Personal Info
        serviceIdET = findViewById(R.id.serviceIdET);
        nameET = findViewById(R.id.nameET);
        fatherET = findViewById(R.id.fatherET);
        motherET = findViewById(R.id.motherET);
        genderET = findViewById(R.id.genderET);
        dobTV = findViewById(R.id.dobTV);
        bloodGroupET = findViewById(R.id.bloodGroupET);
        emailET = findViewById(R.id.emailET);
        phoneET = findViewById(R.id.phoneET);
        emergencyPhoneET =findViewById(R.id.emergencyPhoneET);

        // Address
        presentAddressET = findViewById(R.id.presentAddressET);
        permanentAddressET = findViewById(R.id.permanentAddressET);

        // Education and Job
        educationET =findViewById(R.id.educationET);
        companyNameET = findViewById(R.id.companyNameET);
        companyAddressET = findViewById(R.id.companyAddressET);
        designationET = findViewById(R.id.designationET);
        probashiET = findViewById(R.id.probashiET);

        // Nominee Info
        nomineeNameET = findViewById(R.id.nomineeNameET);
        nomineeRelationET = findViewById(R.id.nomineeRelationET);
        nomineeNidET = findViewById(R.id.nomineeNidET);
        nomineePhoneET = findViewById(R.id.nomineePhoneET);

        // NID
        nidET = findViewById(R.id.nidET);

        // Profile Image
        profileIV = findViewById(R.id.profileIV);
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}