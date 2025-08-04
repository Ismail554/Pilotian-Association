package com.innovationIT.fulgazipilotassociation.activity;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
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

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Calendar;
import java.util.concurrent.atomic.AtomicReference;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import com.bumptech.glide.Glide;

public class EditMemberProfile extends AppCompatActivity {
    private TextInputEditText serviceIdET, nameET, fatherET, motherET, presentAddressET, permanentAddressET, 
                               phoneET, emergencyPhoneET, emailET, nidET, educationET, companyNameET, 
                               companyAddressET, designationET, nomineeNameET, nomineeRelationET, nomineeNidET, nomineePhoneET;
    private AutoCompleteTextView bloodGroupET, probashiET, genderET;
    private TextInputEditText dobET;
    private ImageView profileIV;
    private MaterialButton saveBtn;
    private com.innovationIT.fulgazipilotassociation.member_model.Datum memberProfile;
    private SharedPreferences sharedPreferences;
    private SessionManager sessionManager;
    private ApiService apiService;
    private ActivityResultLauncher<Intent> imagePickerLauncher;
    private Bitmap selectedImageBitmap;
    private AtomicReference<Integer> is_expatic = new AtomicReference<>();
    private ImageView cameraIcon;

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
        setupSessionManager();
        getProfileData();
        setupDropdowns(); // Move this BEFORE populateFields
        setupImagePicker();
        setupListeners();
        populateFields(); // Move this AFTER setupDropdowns
        
        // Test dropdown setup
        android.util.Log.d("EditMemberProfile", "Testing dropdown setup...");
        android.util.Log.d("EditMemberProfile", "Gender field: " + (genderET != null ? "OK" : "NULL"));
        android.util.Log.d("EditMemberProfile", "Blood group field: " + (bloodGroupET != null ? "OK" : "NULL"));
        android.util.Log.d("EditMemberProfile", "Probashi field: " + (probashiET != null ? "OK" : "NULL"));
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Ensure dropdowns are properly configured
        ensureDropdownsConfigured();
    }

    private void ensureDropdownsConfigured() {
        // This method ensures that the dropdowns are properly configured
        // even if there were any timing issues during onCreate
        if (genderET != null && genderET.getAdapter() == null) {
            android.util.Log.d("EditMemberProfile", "Reconfiguring gender dropdown");
            ArrayAdapter<CharSequence> genderAdapter = ArrayAdapter.createFromResource(
                    this, R.array.Gender, android.R.layout.simple_dropdown_item_1line);
            genderET.setAdapter(genderAdapter);
        }
        
        if (bloodGroupET != null && bloodGroupET.getAdapter() == null) {
            android.util.Log.d("EditMemberProfile", "Reconfiguring blood group dropdown");
            ArrayAdapter<CharSequence> bloodGroupAdapter = ArrayAdapter.createFromResource(
                    this, R.array.BloodGroup, android.R.layout.simple_dropdown_item_1line);
            bloodGroupET.setAdapter(bloodGroupAdapter);
        }
        
        if (probashiET != null && probashiET.getAdapter() == null) {
            android.util.Log.d("EditMemberProfile", "Reconfiguring probashi dropdown");
            ArrayAdapter<CharSequence> expatriateAdapter = ArrayAdapter.createFromResource(
                    this, R.array.yes_no_options, android.R.layout.simple_dropdown_item_1line);
            probashiET.setAdapter(expatriateAdapter);
        }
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
            
            // Gender field - set after adapter is configured
            String genderValue = memberProfile.getGender() != null ? memberProfile.getGender() : "";
            genderET.setText(genderValue, false); // Use false to avoid filtering
            android.util.Log.d("EditMemberProfile", "Populating gender: " + genderValue);
            
            dobET.setText(memberProfile.getDob() != null ? memberProfile.getDob() : "");
            
            // Blood group field - set after adapter is configured
            String bloodGroupValue = memberProfile.getBloodGroup() != null ? memberProfile.getBloodGroup().toString() : "";
            bloodGroupET.setText(bloodGroupValue, false); // Use false to avoid filtering
            android.util.Log.d("EditMemberProfile", "Populating blood group: " + bloodGroupValue);
            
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
            
            // Expatriate field - set after adapter is configured
            String expatriateValue = memberProfile.getIsExpatic() != null ? (memberProfile.getIsExpatic() == 1 ? "Yes" : "No") : "";
            probashiET.setText(expatriateValue, false); // Use false to avoid filtering
            android.util.Log.d("EditMemberProfile", "Populating expatriate: " + expatriateValue);

            // Nominee Info
            nomineeNameET.setText(memberProfile.getNominiName() != null ? memberProfile.getNominiName() : "");
            nomineeRelationET.setText(memberProfile.getRelWithNomini() != null ? memberProfile.getRelWithNomini() : "");
            nomineeNidET.setText(memberProfile.getNominiIdentityNo() != null ? memberProfile.getNominiIdentityNo() : "");
            nomineePhoneET.setText(memberProfile.getNominiPhone() != null ? memberProfile.getNominiPhone() : "");

            // NID
            nidET.setText(memberProfile.getNidOrBirthOrPassNo() != null ? memberProfile.getNidOrBirthOrPassNo() : "");

            // Profile Image
            String imageUrl = String.valueOf(memberProfile.getImage().getUrl()); // Adjust this getter as per your model
            if (memberProfile.getImage() != null) {
                Glide.with(this)
                    .load(imageUrl)
                    .placeholder(R.drawable.ic_profile)
                    .error(R.drawable.ic_profile)
                    .into(profileIV);
            } else {
                profileIV.setImageResource(R.drawable.ic_profile);
            }
        }
    }

    private void setupImagePicker() {
        imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri selectedImageUri = result.getData().getData();
                    if (selectedImageUri != null) {
                        try {
                            selectedImageBitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), selectedImageUri);
                            profileIV.setImageBitmap(selectedImageBitmap);
                        } catch (IOException e) {
                            e.printStackTrace();
                            showToast("Error loading image");
                        }
                    }
                }
            }
        );
    }

    private void setupListeners() {
        profileIV.setOnClickListener(v -> openImagePicker());
        cameraIcon.setOnClickListener(v -> openImagePicker());

        // Setup date picker for DOB
        dobET.setOnClickListener(v -> showDatePickerDialog());
        dobET.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                showDatePickerDialog();
            }
        });

        // Setup dropdown click listeners
        genderET.setOnClickListener(v -> genderET.showDropDown());
        bloodGroupET.setOnClickListener(v -> bloodGroupET.showDropDown());
        probashiET.setOnClickListener(v -> probashiET.showDropDown());

        saveBtn.setOnClickListener(v -> {
            if (validateFields()) {
                updateProfile();
            } else {
                showToast("Please fill in all required fields.");
            }
        });
    }

    private void setupDropdowns() {
        android.util.Log.d("EditMemberProfile", "Setting up dropdowns...");
        
        // Ensure fields are not null
        if (genderET == null) {
            android.util.Log.e("EditMemberProfile", "Gender field is null!");
            return;
        }
        if (bloodGroupET == null) {
            android.util.Log.e("EditMemberProfile", "Blood group field is null!");
            return;
        }
        if (probashiET == null) {
            android.util.Log.e("EditMemberProfile", "Probashi field is null!");
            return;
        }
        
        // Setup gender dropdown - exactly like RegisterActivity
        ArrayAdapter<CharSequence> genderAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.Gender,
                android.R.layout.simple_dropdown_item_1line
        );
        genderET.setAdapter(genderAdapter);
        genderET.setOnItemClickListener((parent, view, position, id) -> {
            String selectedGender = parent.getItemAtPosition(position).toString();
            genderET.setText(selectedGender, false); // Set selected value
            android.util.Log.d("EditMemberProfile", "Gender selected: " + selectedGender);
        });

        // Setup blood group dropdown - exactly like RegisterActivity
        ArrayAdapter<CharSequence> bloodGroupAdapter = ArrayAdapter.createFromResource(
                this, R.array.BloodGroup, android.R.layout.simple_dropdown_item_1line);
        bloodGroupET.setAdapter(bloodGroupAdapter);
        bloodGroupET.setOnItemClickListener((parent, view, position, id) -> {
            String selectedBloodGroup = parent.getItemAtPosition(position).toString();
            bloodGroupET.setText(selectedBloodGroup, false);
            android.util.Log.d("EditMemberProfile", "Blood group selected: " + selectedBloodGroup);
        });

        // Setup expatriate dropdown - exactly like RegisterActivity
        ArrayAdapter<CharSequence> expatriateAdapter = ArrayAdapter.createFromResource(
                this, R.array.yes_no_options, android.R.layout.simple_dropdown_item_1line);
        probashiET.setAdapter(expatriateAdapter);
        probashiET.setOnItemClickListener((parent, view, position, id) -> {
            String selected = parent.getItemAtPosition(position).toString();
            probashiET.setText(selected, false);

            if (selected.equalsIgnoreCase("Yes")) {
                is_expatic.set(1);  // Yes => 1
            } else {
                is_expatic.set(null);  // No => nothing (null)
            }
            android.util.Log.d("EditMemberProfile", "Expatriate selected: " + selected);
        });
        
        android.util.Log.d("EditMemberProfile", "All dropdowns setup completed");
    }

    private void showDatePickerDialog() {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    String date = String.format("%02d-%02d-%02d", selectedYear, selectedMonth+1, selectedDay);
                    dobET.setText(date);
                }, year, month, day);
        datePickerDialog.show();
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
        RequestBody father_name = createRequestBody(fatherET.getText().toString().trim());
        RequestBody mother_name = createRequestBody(motherET.getText().toString().trim());
        RequestBody gender = createRequestBody(genderET.getText().toString().trim());
        // Convert date format from MM/dd/yyyy to yyyy-MM-dd
        String dobText = dobET.getText().toString().trim();
        String formattedDob = convertDateFormat(dobText);
        RequestBody dob = createRequestBody(formattedDob);
        RequestBody present_address = createRequestBody(presentAddressET.getText().toString().trim());
        RequestBody permanent_address = createRequestBody(permanentAddressET.getText().toString().trim());
        RequestBody emergency_phone = createRequestBody(emergencyPhoneET.getText().toString().trim());
        RequestBody company_or_business_name = createRequestBody(companyNameET.getText().toString().trim());
        RequestBody company_or_business_address = createRequestBody(companyAddressET.getText().toString().trim());
        RequestBody designation = createRequestBody(designationET.getText().toString().trim());

        // Optional fields
        RequestBody email = null;
        if (!TextUtils.isEmpty(emailET.getText())) {
            email = createRequestBody(emailET.getText().toString().trim());
        } else {
            // If email is empty, send null or empty string
            email = createRequestBody("");
        }

        // Blood group field - make it required if it's empty
        RequestBody blood_group = null;
        if (!TextUtils.isEmpty(bloodGroupET.getText())) {
            blood_group = createRequestBody(bloodGroupET.getText().toString().trim());
        } else {
            // If blood group is empty, send a default value
            blood_group = createRequestBody("Not specified");
        }

        // Education field - make it required if it's empty
        RequestBody education = null;
        if (!TextUtils.isEmpty(educationET.getText())) {
            education = createRequestBody(educationET.getText().toString().trim());
        } else {
            // If education is empty, send a default value
            education = createRequestBody("Not specified");
        }

        // Is expatic field - make it required if it's empty
        RequestBody is_expatic = null;
        if (this.is_expatic.get() != null) {
            is_expatic = createRequestBody(this.is_expatic.get().toString());
        } else {
            // If is_expatic is empty, send default value "0" (No)
            is_expatic = createRequestBody("0");
        }

        // Handle image upload
        MultipartBody.Part imagePart = null;
        if (selectedImageBitmap != null) {
            // Convert bitmap to file
            File imageFile = bitmapToFile(selectedImageBitmap, "profile_image.jpg");
            RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), imageFile);
            imagePart = MultipartBody.Part.createFormData("image", imageFile.getName(), requestFile);
        }

        // Get the authentication token
        String token = "Bearer " + sessionManager.getToken();
        
        // Debug logging for request data
        android.util.Log.d("EditMemberProfile", "Sending update request with data:");
        android.util.Log.d("EditMemberProfile", "ID: " + memberProfile.getId());
        android.util.Log.d("EditMemberProfile", "Name: " + nameET.getText().toString().trim());
        android.util.Log.d("EditMemberProfile", "Father: " + fatherET.getText().toString().trim());
        android.util.Log.d("EditMemberProfile", "Mother: " + motherET.getText().toString().trim());
        android.util.Log.d("EditMemberProfile", "Gender: " + genderET.getText().toString().trim());
        android.util.Log.d("EditMemberProfile", "DOB (original): " + dobET.getText().toString().trim());
        android.util.Log.d("EditMemberProfile", "DOB (formatted): " + formattedDob);
        android.util.Log.d("EditMemberProfile", "Present Address: " + presentAddressET.getText().toString().trim());
        android.util.Log.d("EditMemberProfile", "Permanent Address: " + permanentAddressET.getText().toString().trim());
        android.util.Log.d("EditMemberProfile", "Emergency Phone: " + emergencyPhoneET.getText().toString().trim());
        android.util.Log.d("EditMemberProfile", "Company Name: " + companyNameET.getText().toString().trim());
        android.util.Log.d("EditMemberProfile", "Company Address: " + companyAddressET.getText().toString().trim());
        android.util.Log.d("EditMemberProfile", "Designation: " + designationET.getText().toString().trim());
        
        Call<UpdateProfileResponse> call = apiService.updateProfile(
                token,
                id,
                name,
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
                        String errorMessage;
                        
                        switch (response.code()) {
                            case 403:
                                errorMessage = "Permission denied: You don't have the required permissions to update member profiles. Please contact an administrator.";
                                break;
                            case 401:
                                errorMessage = "Authentication failed: Please log in again.";
                                break;
                            case 422:
                                errorMessage = "Validation error: " + error;
                                break;
                            default:
                                errorMessage = "Error " + response.code() + ": " + error;
                                break;
                        }
                        
                        android.util.Log.e("EditMemberProfile", "API Error: " + response.code() + " - " + error);
                        showToast(errorMessage);
                    } catch (IOException e) {
                        e.printStackTrace();
                        showToast("API Error: Unable to read error response");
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
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    private String convertDateFormat(String dateText) {
        try {
            // Handle different date formats
            if (dateText.contains("/")) {
                // Convert from MM/dd/yyyy to yyyy-MM-dd
                String[] parts = dateText.split("/");
                if (parts.length == 3) {
                    String month = parts[0];
                    String day = parts[1];
                    String year = parts[2];
                    return year + "-" + month + "-" + day;
                }
            } else if (dateText.contains("-")) {
                // Already in yyyy-MM-dd format
                return dateText;
            }
        } catch (Exception e) {
            android.util.Log.e("EditMemberProfile", "Error converting date format: " + dateText, e);
        }
        // Return original if conversion fails
        return dateText;
    }

    private RequestBody createRequestBody(String value) {
        return RequestBody.create(MediaType.parse("text/plain"), value);
    }

    private File bitmapToFile(Bitmap bitmap, String fileName) {
        File file = new File(getCacheDir(), fileName);
        try {
            FileOutputStream fos = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, fos);
            fos.flush();
            fos.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return file;
    }

    private boolean validateFields() {
        boolean isValid = true;

        resetError(nameET);
        resetError(fatherET);
        resetError(motherET);
        resetError(genderET);
        resetError(dobET);
        resetError(emergencyPhoneET);
        resetError(presentAddressET);
        resetError(permanentAddressET);
        resetError(companyNameET);
        resetError(companyAddressET);
        resetError(designationET);
        resetError(bloodGroupET);
        resetError(probashiET);

        if (TextUtils.isEmpty(nameET.getText())) { setError(nameET, "Name is required"); isValid = false; }
        if (TextUtils.isEmpty(fatherET.getText())) { setError(fatherET, "Father name is required"); isValid = false; }
        if (TextUtils.isEmpty(motherET.getText())) { setError(motherET, "Mother name is required"); isValid = false; }
        if (TextUtils.isEmpty(genderET.getText())) { setError(genderET, "Gender is required"); isValid = false; }
        if (TextUtils.isEmpty(dobET.getText())) { setError(dobET, "Date of birth is required"); isValid = false; }
        if (TextUtils.isEmpty(emergencyPhoneET.getText())) { setError(emergencyPhoneET, "Emergency phone is required"); isValid = false; }
        if (TextUtils.isEmpty(presentAddressET.getText())) { setError(presentAddressET, "Present address is required"); isValid = false; }
        if (TextUtils.isEmpty(permanentAddressET.getText())) { setError(permanentAddressET, "Permanent address is required"); isValid = false; }
        if (TextUtils.isEmpty(companyNameET.getText())) { setError(companyNameET, "Company/Business name is required"); isValid = false; }
        if (TextUtils.isEmpty(companyAddressET.getText())) { setError(companyAddressET, "Company/Business address is required"); isValid = false; }
        if (TextUtils.isEmpty(designationET.getText())) { setError(designationET, "Designation is required"); isValid = false; }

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

    private void setError(TextView textView, String errorMessage) {
        if (textView != null) {
            textView.setError(errorMessage);
            textView.requestFocus();
        }
    }

    // setError for AutoCompleteTextView
    private void setError(AutoCompleteTextView autoCompleteTextView, String errorMessage) {
        if (autoCompleteTextView != null) {
            if (autoCompleteTextView.getParent() instanceof TextInputLayout) {
                ((TextInputLayout) autoCompleteTextView.getParent()).setError(errorMessage);
                autoCompleteTextView.requestFocus();
            } else {
                autoCompleteTextView.setError(errorMessage);
                autoCompleteTextView.requestFocus();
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

    // resetError for AutoCompleteTextView
    private void resetError(AutoCompleteTextView autoCompleteTextView) {
        if (autoCompleteTextView != null) {
            if (autoCompleteTextView.getParent() instanceof TextInputLayout) {
                ((TextInputLayout) autoCompleteTextView.getParent()).setError(null);
            } else {
                autoCompleteTextView.setError(null);
            }
        }
    }

    private void resetError(TextView textView) {
        if (textView != null) {
            textView.setError(null);
        }
    }

    private void initializeViews() {
        // Personal Info
        serviceIdET = findViewById(R.id.serviceIdET);
        nameET = findViewById(R.id.nameET);
        fatherET = findViewById(R.id.fatherET);
        motherET = findViewById(R.id.motherET);
        genderET = findViewById(R.id.etGender);
        dobET = findViewById(R.id.dobET);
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
        cameraIcon = findViewById(R.id.cameraIcon);

        // Buttons
        saveBtn = findViewById(R.id.save_button);
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        imagePickerLauncher.launch(intent);
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (selectedImageBitmap != null && !selectedImageBitmap.isRecycled()) {
            selectedImageBitmap.recycle();
            selectedImageBitmap = null;
        }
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