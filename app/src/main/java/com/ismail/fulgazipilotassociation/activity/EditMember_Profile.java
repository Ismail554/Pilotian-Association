package com.ismail.fulgazipilotassociation.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.ismail.fulgazipilotassociation.R;
import com.ismail.fulgazipilotassociation.api.ApiService;
import com.ismail.fulgazipilotassociation.member_model.Datum;
import com.ismail.fulgazipilotassociation.member_model.MemberResponse;
import com.ismail.fulgazipilotassociation.model.Member;

public class EditMember_Profile extends AppCompatActivity {
    private ApiService apiService;
    private Datum datum;
    EditMember_Profile binding;
    public static final String MyPREFERENCES = "MyPrefs";
    private String serviceIdTV, nameTV, fatherTV, motherTV, genderTV,
            presentAddressTV, permanentAddressTV, phoneTV, emergencyPhoneTV,
            emailTV, nidTV, bloodGroupTV, educationTV, companyNameTV, probashiTV,
            companyAddressTV, designationTV, nominiTV, relWithNominiTV, nominiNID,nominiPhoneTV;
    private String userNameTV;
    private ImageView profileIV;
    private String dobTV;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit_member_profile);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        getProfileData();
        loadProfile();
        initializeEditText();

    }

    private void initializeEditText() {
        // Personal Info
        nameTV = ((EditText) findViewById(R.id.nameET)).getText().toString();
        fatherTV = ((EditText) findViewById(R.id.fatherET)).getText().toString();
        motherTV = ((EditText) findViewById(R.id.motherET)).getText().toString();
        genderTV = ((EditText) findViewById(R.id.genderET)).getText().toString();
        dobTV = ((android.widget.TextView) findViewById(R.id.dobET)).getText().toString();
        bloodGroupTV = ((EditText) findViewById(R.id.bloodGroupET)).getText().toString();
        emailTV = ((EditText) findViewById(R.id.emailET)).getText().toString();
        phoneTV = ((EditText) findViewById(R.id.phoneET)).getText().toString();
        emergencyPhoneTV = ((EditText) findViewById(R.id.emergencyPhoneET)).getText().toString();

        // Address
        presentAddressTV = ((EditText) findViewById(R.id.presentAddressET)).getText().toString();
        permanentAddressTV = ((EditText) findViewById(R.id.permanentAddressET)).getText().toString();

        // Education and Job
        educationTV = ((EditText) findViewById(R.id.educationET)).getText().toString();
        companyNameTV = ((EditText) findViewById(R.id.companyNameET)).getText().toString();
        companyAddressTV = ((EditText) findViewById(R.id.companyAddressET)).getText().toString();
        designationTV = ((EditText) findViewById(R.id.designationET)).getText().toString();
        probashiTV = ((EditText) findViewById(R.id.probashiET)).getText().toString();

        // Nominee Info
        nominiTV = ((EditText) findViewById(R.id.nomineeNameET)).getText().toString();


        // ID Field
        serviceIdTV = ((EditText) findViewById(R.id.serviceIdET)).getText().toString();
    }

    private void loadProfile() {
    }

    private void getProfileData() {




    }
}