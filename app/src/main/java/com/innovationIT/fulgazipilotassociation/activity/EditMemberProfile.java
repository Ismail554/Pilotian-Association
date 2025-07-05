package com.innovationIT.fulgazipilotassociation.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.RetroficClient;
import com.innovationIT.fulgazipilotassociation.activity.MainActivity;
import com.innovationIT.fulgazipilotassociation.api.ApiService;
import com.innovationIT.fulgazipilotassociation.updateProfile.UpdateProfileResponse;
import com.innovationIT.fulgazipilotassociation.utils.SessionManager;

import java.io.IOException;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditMemberProfile extends AppCompatActivity {
    private TextInputEditText serviceIdET, nameET, fatherET, motherET, presentAddressET, permanentAddressET, 
                               phoneET, emergencyPhoneET, emailET, nidET, educationET, companyNameET, 
                               companyAddressET, designationET, nomineeNameET, nomineeRelationET, nomineeNidET, nomineePhoneET,
                               genderET, bloodGroupET, probashiET;
    private TextView dobTV;
    private ImageView profileIV;
    private MaterialButton saveBtn;
    private com.innovationIT.fulgazipilotassociation.member_model.Datum memberProfile;
    private SharedPreferences sharedPreferences;
    private SessionManager sessionManager;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit_member_profile);
        
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        initializeViews();
        setupListeners();
        setupSessionManager();
        getProfileData();
        populateFields();
    }

    private void setupSessionManager() {
        sessionManager = new SessionManager(this);
        apiService = RetroficClient.getRetrofit().create(ApiService.class);
    }

    private void getProfileData() {
        Intent intent = getIntent();
        memberProfile = (com.innovationIT.fulgazipilotassociation.member_model.Datum) intent.getSerializableExtra("data");
        if (memberProfile == null) {
            Toast.makeText(this, "No profile data received", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
    }

    private void populateFields() {
        if (memberProfile != null) {
            // Personal Info
            serviceIdET.setText(String.valueOf(memberProfile.getId()));
            nameET.setText(memberProfile.getName() != null ? memberProfile.getName() : "");
            fatherET.setText(memberProfile.getFatherName() != null ? memberProfile.getFatherName() : "");
            motherET.setText(memberProfile.getMotherName() != null ? memberProfile.getMotherName() : "");
            genderET.setText(memberProfile.getGender() != null ? memberProfile.getGender() : "");
            dobTV.setText(memberProfile.getDob() != null ? memberProfile.getDob() : "");
            bloodGroupET.setText(memberProfile.getBloodGroup() != null ? memberProfile.getBloodGroup().toString() : "");
            emailET.setText(memberProfile.getEmail() != null ? memberProfile.getEmail().toString() : "");
            phoneET.setText(memberProfile.getPhone() != null ? memberProfile.getPhone() : "");
            emergencyPhoneET.setText(memberProfile.getEmergencyPhone() != null ? memberProfile.getEmergencyPhone() : "");

            // Address
            presentAddressET.setText(memberProfile.getPresentAddress() != null ? memberProfile.getPresentAddress() : "");
            permanentAddressET.setText(memberProfile.getPermanentAddress() != null ? memberProfile.getPermanentAddress() : "");

            // Education and Job
            educationET.setText(memberProfile.getEducation() != null ? memberProfile.getEducation().toString() : "");
            companyNameET.setText(memberProfile.getCompanyOrBusinessName() != null ? memberProfile.getCompanyOrBusinessName() : "");
            companyAddressET.setText(memberProfile.getCompanyOrBusinessAddress() != null ? memberProfile.getCompanyOrBusinessAddress() : "");
            designationET.setText(memberProfile.getDesignation() != null ? memberProfile.getDesignation() : "");
            probashiET.setText(memberProfile.getIsExpatic() != null ? (memberProfile.getIsExpatic() == 1 ? "Yes" : "No") : "");

            // Nominee Info
            nomineeNameET.setText(memberProfile.getNominiName() != null ? memberProfile.getNominiName() : "");
            nomineeRelationET.setText(memberProfile.getRelWithNomini() != null ? memberProfile.getRelWithNomini() : "");
            nomineeNidET.setText(memberProfile.getNominiIdentityNo() != null ? memberProfile.getNominiIdentityNo() : "");
            nomineePhoneET.setText(memberProfile.getNominiPhone() != null ? memberProfile.getNominiPhone() : "");

            // NID
            nidET.setText(memberProfile.getNidOrBirthOrPassNo() != null ? memberProfile.getNidOrBirthOrPassNo() : "");
        }
    }

    private void setupListeners() {
        saveBtn.setOnClickListener(v -> {
            if (validateFields()) {
                updateProfile();
            } else {
                showToast("Please fill in all required fields.");
            }
        });
    }

    private void updateProfile() {
        saveBtn.setEnabled(false);

        if (memberProfile == null) {
            showToast("Profile data not available");
            saveBtn.setEnabled(true);
            return;
        }

        // Required fields
        RequestBody id = createRequestBody(String.valueOf(memberProfile.getId()));
        RequestBody name = createRequestBody(nameET.getText().toString().trim());
        RequestBody phone = createRequestBody(phoneET.getText().toString().trim());
        RequestBody father_name = createRequestBody(fatherET.getText().toString().trim());
        RequestBody mother_name = createRequestBody(motherET.getText().toString().trim());
        RequestBody gender = createRequestBody(genderET.getText().toString().trim());
        RequestBody dob = createRequestBody(dobTV.getText().toString().trim());
        RequestBody present_address = createRequestBody(presentAddressET.getText().toString().trim());
        RequestBody permanent_address = createRequestBody(permanentAddressET.getText().toString().trim());
        RequestBody emergency_phone = createRequestBody(emergencyPhoneET.getText().toString().trim());
        RequestBody education = createRequestBody(educationET.getText().toString().trim());
        RequestBody company_or_business_name = createRequestBody(companyNameET.getText().toString().trim());
        RequestBody company_or_business_address = createRequestBody(companyAddressET.getText().toString().trim());
        RequestBody designation = createRequestBody(designationET.getText().toString().trim());
        RequestBody nomini_name = createRequestBody(nomineeNameET.getText().toString().trim());

        // Optional fields
        RequestBody email = null;
        if (!TextUtils.isEmpty(emailET.getText())) {
            email = createRequestBody(emailET.getText().toString().trim());
        }

        RequestBody blood_group = null;
        if (!TextUtils.isEmpty(bloodGroupET.getText())) {
            blood_group = createRequestBody(bloodGroupET.getText().toString().trim());
        }

        RequestBody is_expatic = null;
        if (!TextUtils.isEmpty(probashiET.getText())) {
            is_expatic = createRequestBody(probashiET.getText().toString().equals("Yes") ? "1" : "0");
        }

        // No image part since there's no image picker
        MultipartBody.Part imagePart = null;

        Call<UpdateProfileResponse> call = apiService.updateProfile(
                id,
                name,
                phone,
                father_name,
                mother_name,
                gender,
                dob,
                blood_group,
                email,
                present_address,
                permanent_address,
                emergency_phone,
                education,
                company_or_business_name,
                company_or_business_address,
                designation,
                nomini_name,
                is_expatic,
                imagePart
        );

        call.enqueue(new Callback<UpdateProfileResponse>() {
            @Override
            public void onResponse(Call<UpdateProfileResponse> call, Response<UpdateProfileResponse> response) {
                saveBtn.setEnabled(true);
                if (response.isSuccessful() && response.body() != null) {
                    showToast(response.body().getMessage());
                    startActivity(new Intent(EditMemberProfile.this, MainActivity.class));
                    finish();
                } else {
                    try {
                        String error = response.errorBody() != null ? response.errorBody().string() : "Unknown error";
                        showToast("Error: " + response.code() + " - " + error);
                    } catch (IOException e) {
                        e.printStackTrace();
                        showToast("API Error");
                    }
                }
            }

            @Override
            public void onFailure(Call<UpdateProfileResponse> call, Throwable t) {
                saveBtn.setEnabled(true);
                showToast("Network error: " + t.getMessage());
            }
        });
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private RequestBody createRequestBody(String value) {
        return RequestBody.create(MediaType.parse("text/plain"), value);
    }

    private boolean validateFields() {
        boolean isValid = true;

        resetError(nameET);
        resetError(fatherET);
        resetError(motherET);
        resetError(phoneET);
        resetError(emergencyPhoneET);
        resetError(presentAddressET);
        resetError(permanentAddressET);
        resetError(designationET);
        resetError(nomineeNameET);

        if (TextUtils.isEmpty(nameET.getText())) { setError(nameET, "Name is required"); isValid = false; }
        if (TextUtils.isEmpty(fatherET.getText())) { setError(fatherET, "Father name is required"); isValid = false; }
        if (TextUtils.isEmpty(motherET.getText())) { setError(motherET, "Mother name is required"); isValid = false; }
        if (TextUtils.isEmpty(phoneET.getText())) { setError(phoneET, "Phone is required"); isValid = false; }
        if (TextUtils.isEmpty(emergencyPhoneET.getText())) { setError(emergencyPhoneET, "Emergency phone is required"); isValid = false; }
        if (TextUtils.isEmpty(presentAddressET.getText())) { setError(presentAddressET, "Present address is required"); isValid = false; }
        if (TextUtils.isEmpty(permanentAddressET.getText())) { setError(permanentAddressET, "Permanent address is required"); isValid = false; }
        if (TextUtils.isEmpty(designationET.getText())) { setError(designationET, "Designation is required"); isValid = false; }
        if (TextUtils.isEmpty(nomineeNameET.getText())) { setError(nomineeNameET, "Nominee name is required"); isValid = false; }

        return isValid;
    }

    private void setError(TextInputEditText editText, String errorMessage) {
        if (editText != null) {
            if (editText.getParent() instanceof TextInputLayout) {
                ((TextInputLayout) editText.getParent()).setError(errorMessage);
                editText.requestFocus();
            } else {
                editText.setError(errorMessage);
                editText.requestFocus();
            }
        }
    }

    private void resetError(TextInputEditText editText) {
        if (editText != null) {
            if (editText.getParent() instanceof TextInputLayout) {
                ((TextInputLayout) editText.getParent()).setError(null);
            } else {
                editText.setError(null);
            }
        }
    }

    private void initializeViews() {
        // Personal Info
        serviceIdET = findViewById(R.id.serviceIdET);
        nameET = findViewById(R.id.nameET);
        fatherET = findViewById(R.id.fatherET);
        motherET = findViewById(R.id.motherET);
        genderET = findViewById(R.id.genderET);
        dobTV = findViewById(R.id.dobET);
        bloodGroupET = findViewById(R.id.bloodGroupET);
        emailET = findViewById(R.id.emailET);
        phoneET = findViewById(R.id.phoneET);
        emergencyPhoneET = findViewById(R.id.emergencyPhoneET);

        // Address
        presentAddressET = findViewById(R.id.presentAddressET);
        permanentAddressET = findViewById(R.id.permanentAddressET);

        // Education and Job
        educationET = findViewById(R.id.educationET);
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

        // Buttons
        saveBtn = findViewById(R.id.save_button);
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