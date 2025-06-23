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
import com.innovationIT.fulgazipilotassociation.api.ApiService;
import com.innovationIT.fulgazipilotassociation.member_model.Datum;

public class EditMember_List extends AppCompatActivity {
    private ApiService apiService;
    private Datum datum;
    EditMember_List binding;
    public static final String MyPREFERENCES = "MyPrefs";
    private String serviceIdTV, nameTV, fatherTV, motherTV, genderTV,
            presentAddressTV, permanentAddressTV, phoneTV, emergencyPhoneTV,
            emailTV, nidTV, bloodGroupTV, educationTV, companyNameTV, probashiTV,
            companyAddressTV, designationTV, nominiTV, relWithNominiTV, nominiNID,nominiPhoneTV;

    private EditText serviceIdET,nameET,fatherET,motherET,genderET,presentAddressET,permanentAddressET,phoneET,emergencyPhoneET,emailET,nidET,bloodGroupET,educationET,
            companyNameET,companyAddressET,designationET,probashiET,nomineeNameET,nomineeRelationET,nomineeNidET,nomineePhoneET;
    private TextView dobTV;
    private String userNameTV;
    private ImageView profileIV;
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

        // Setup toolbar
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        getProfileData();
        loadProfile();
        initializeEditText();

        Intent intent = getIntent();

        if (intent != null && intent.hasExtra("data")) {
            Datum member = (Datum) intent.getSerializableExtra("data");
            serviceIdET.setText(member.getUserId());
            nameET.setText(member.getName());
            fatherET.setText(member.getFatherName());
            motherET.setText(member.getMotherName());


        }




    }

    private void initializeEditText() {
        // Personal Info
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


        // ID Field
        serviceIdET = findViewById(R.id.serviceIdET);
    }

    private void loadProfile() {
    }

    private void getProfileData() {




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