package com.innovationIT.fulgazipilotassociation.activity;


import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.Toast;
import android.app.AlertDialog;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.RetroficClient;
import com.innovationIT.fulgazipilotassociation.api.ApiService;
import com.innovationIT.fulgazipilotassociation.register.RegisterResponse;
import com.innovationIT.fulgazipilotassociation.model.role_assign.membership.Datum;
import com.innovationIT.fulgazipilotassociation.model.role_assign.membership.membershipResponse;
import com.innovationIT.fulgazipilotassociation.utils.SessionManager;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class RegisterActivity extends AppCompatActivity {

    private ApiService apiService;

    private TextInputEditText etNameEnglish, etNameBangla, etFatherName, etMotherName,
            etDateOfBirth, etNationalID, etEducation,
            etMobileNumber, etEmergencyMobile, etEmail,
            etPresentAddress, etPermanentAddress,
            etBusinessName, etBusinessAddress, etDesignation,
            etNomineeNameEnglish, etNomineeNameBangla, etNomineeRelation, etNomineeNID, etNomineePhone,
            membership ;
    private AutoCompleteTextView etGender, spinnerBloodGroup, etIsExpatriate;
    private ImageView ivProfilePhoto;
    private MaterialButton btnSelectPhoto, btnSubmit;
    private Uri selectedImageUri;
    private ActivityResultLauncher<Intent> pickImageLauncher;

    private List<Datum> membershipList = new ArrayList<>();
    private Integer selectedMembershipId = null;
    private List<Integer> selectedMembershipIds = new ArrayList<>();


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        initViews();
        setupListeners();
        setupImagePickerLauncher();
        setupDropdowns();
        fetchAndSetupMembershipSpinner();

        apiService = RetroficClient.getRetrofit().create(ApiService.class);
    }

    private void initViews() {
        // Personal Information
        etNameEnglish = findViewById(R.id.etNameEnglish);
        etNameBangla = findViewById(R.id.etNameBangla);
        etGender = findViewById(R.id.etGender);
        ivProfilePhoto = findViewById(R.id.ivProfilePhoto);
        btnSelectPhoto = findViewById(R.id.btnSelectPhoto);
        etFatherName = findViewById(R.id.etFatherName);
        etMotherName = findViewById(R.id.etMotherName);

        // Contact Information
        etMobileNumber = findViewById(R.id.etMobileNumber);
        etEmergencyMobile = findViewById(R.id.etEmergencyMobile);
        etEmail = findViewById(R.id.etEmail);

        // Address Information
        etPresentAddress = findViewById(R.id.etPresentAddress);
        etPermanentAddress = findViewById(R.id.etPermanentAddress);

        // Additional Information
        etDateOfBirth = findViewById(R.id.etDateOfBirth);
        etNationalID = findViewById(R.id.etNationalID);
        etEducation = findViewById(R.id.etEducation);
        spinnerBloodGroup = findViewById(R.id.spinnerBloodGroup);
        etIsExpatriate = findViewById(R.id.etIsExpatriate);


        // Company/Business Information
        etBusinessName = findViewById(R.id.etBusinessName);
        etBusinessAddress = findViewById(R.id.etBusinessAddress);
        etDesignation = findViewById(R.id.etDesignation);

        // Password field
//        etPassword = findViewById(R.id.etPassword);
        membership = findViewById(R.id.membership_et);

        // Nominee Information
        etNomineeNameEnglish = findViewById(R.id.etNomineeNameEnglish);
        etNomineeNameBangla = findViewById(R.id.etNomineeNameBangla);
        etNomineeRelation = findViewById(R.id.etNomineeRelation);
        etNomineeNID = findViewById(R.id.etNomineeNID);
        etNomineePhone = findViewById(R.id.etNomineePhone);

        // Submit Button and ProgressBar
        btnSubmit = findViewById(R.id.btnSubmit);
    }

    private void setupListeners() {
        etDateOfBirth.setOnClickListener(v -> showDatePickerDialog());
        etDateOfBirth.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                showDatePickerDialog();
            }
        });

        btnSelectPhoto.setOnClickListener(v -> openImageChooser());

        btnSubmit.setOnClickListener(v -> {
            if (validateFields()) {
                registerUser();
            } else {
                showToast("Please fill in all required fields.");
            }
        });
    }

    private void setupDropdowns() {
        ArrayAdapter<CharSequence> bloodGroupAdapter = ArrayAdapter.createFromResource(
                this, R.array.BloodGroup, android.R.layout.simple_dropdown_item_1line);
        spinnerBloodGroup.setAdapter(bloodGroupAdapter);
        spinnerBloodGroup.setOnItemClickListener((parent, view, position, id) -> {
            spinnerBloodGroup.setText(parent.getItemAtPosition(position).toString(), false);
        });

        ArrayAdapter<CharSequence> genderAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.Gender,
                android.R.layout.simple_dropdown_item_1line
        );
        etGender.setAdapter(genderAdapter);

        etGender.setOnItemClickListener((parent, view, position, id) -> {
            String selectedGender = parent.getItemAtPosition(position).toString();
            etGender.setText(selectedGender, false); // Set selected value
        });


        // Declare this variable globally or as needed
        AtomicReference<Integer> is_expatic = new AtomicReference<>();

        ArrayAdapter<CharSequence> expatriateAdapter = ArrayAdapter.createFromResource(
                this, R.array.yes_no_options, android.R.layout.simple_dropdown_item_1line);

        etIsExpatriate.setAdapter(expatriateAdapter);
        etIsExpatriate.setOnItemClickListener((parent, view, position, id) -> {
            String selected = parent.getItemAtPosition(position).toString();
            etIsExpatriate.setText(selected, false);

            if (selected.equalsIgnoreCase("Yes")) {
                is_expatic.set(1);  // Yes => 1
            } else {
                is_expatic.set(null);  // No => nothing (null)
            }
        });

    }

    private void showDatePickerDialog() {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    String date = String.format("%02d-%02d-%02d", selectedYear, selectedMonth+1, selectedDay);
                    etDateOfBirth.setText(date);
                }, year, month, day);
        datePickerDialog.show();
    }

    private void setupImagePickerLauncher() {
        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        selectedImageUri = result.getData().getData();
                        try {
                            Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), selectedImageUri);
                            ivProfilePhoto.setImageBitmap(bitmap);
                        } catch (IOException e) {
                            e.printStackTrace();
                            showToast("Failed to load image.");
                        }
                    }
                }
        );
    }

    private void openImageChooser() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        pickImageLauncher.launch(intent);
    }

    private boolean validateFields() {
        boolean isValid = true;

        // Reset errors for all fields
        resetError(etNameEnglish);
        resetError(etNameBangla);
        resetError(etMobileNumber);
        resetError(etEmergencyMobile);
        resetError(etFatherName);
        resetError(etMotherName);
        resetError(etDateOfBirth);
        resetError(membership);
        resetError(etPresentAddress);
        resetError(etPermanentAddress);
        resetError(etNationalID);
        resetError(etDesignation);
        resetError(etBusinessName);
        resetError(etBusinessAddress);
        resetError(etNomineeNameEnglish);
        resetError(etNomineeNameBangla);
        resetError(etNomineeRelation);
        resetError(etNomineeNID);
        resetError(etNomineePhone);
        resetError(etEmail);
        resetError(etEducation);
        resetError(spinnerBloodGroup); // Using the AutoCompleteTextView overload
        resetError(etIsExpatriate); // Using the AutoCompleteTextView overload


        // --- Validation Logic for REQUIRED fields from your API signature ---
        // (Assuming all fields in your API signature are required)
        if (TextUtils.isEmpty(etNameEnglish.getText())) { setError(etNameEnglish, "Name (English) is required"); isValid = false; }
        if (TextUtils.isEmpty(etMobileNumber.getText())) { setError(etMobileNumber, "Phone number is required"); isValid = false; }
        if (TextUtils.isEmpty(etEmergencyMobile.getText())) { setError(etEmergencyMobile, "Emergency Phone is required"); isValid = false; }
        if (TextUtils.isEmpty(etFatherName.getText())) { setError(etFatherName, "Father's Name is required"); isValid = false; }
        if (TextUtils.isEmpty(etMotherName.getText())) { setError(etMotherName, "Mother's Name is required"); isValid = false; }
//        if (TextUtils.isEmpty(etGender.getText())) { setError(etGender, "Gender is required"); isValid = false; }
        if (TextUtils.isEmpty(etDateOfBirth.getText())) { setError(etDateOfBirth, "Date of Birth is required"); isValid = false; }
        if (TextUtils.isEmpty(membership.getText())) { setError(membership, "Membership is required"); isValid = false; }
        if (TextUtils.isEmpty(etPresentAddress.getText())) { setError(etPresentAddress, "Present Address is required"); isValid = false; }
        if (TextUtils.isEmpty(etPermanentAddress.getText())) { setError(etPermanentAddress, "Permanent Address is required"); isValid = false; }
        if (TextUtils.isEmpty(etNationalID.getText())) { setError(etNationalID, "NID/BIR Certificate Number is required"); isValid = false; }
        if (TextUtils.isEmpty(etBusinessName.getText())) { setError(etBusinessName, "Company Name is required"); isValid = false; }
        if (TextUtils.isEmpty(etBusinessAddress.getText())) { setError(etBusinessAddress, "Company Address is required"); isValid = false; }
        if (TextUtils.isEmpty(etDesignation.getText())) { setError(etDesignation, "Designation is required"); isValid = false; }
//        if (TextUtils.isEmpty(etEmail.getText())) { setError(etEmail, "Email is required"); isValid = false; }
//        if (TextUtils.isEmpty(etEducation.getText())) { setError(etEducation, "Educational Qualification is required"); isValid = false; }
//        if (TextUtils.isEmpty(spinnerBloodGroup.getText())) { setError(spinnerBloodGroup, "Blood Group is required"); isValid = false; }
//        if (TextUtils.isEmpty(etIsExpatriate.getText())) { setError(etIsExpatriate, "Expatriate status is required"); isValid = false; }


        // Image validation
//        if (selectedImageUri == null || ivProfilePhoto.getDrawable() == null ||
//                Objects.requireNonNull(ContextCompat.getDrawable(this, R.drawable.gallery_vec)).getConstantState().equals(ivProfilePhoto.getDrawable().getConstantState())) {
//            showToast("Profile image is required.");
//            isValid = false;
//        }

        // Nominee information validation
        if (TextUtils.isEmpty(etNomineeNameEnglish.getText())) { setError(etNomineeNameEnglish, "Nominee Name is required"); isValid = false; }
        if (TextUtils.isEmpty(etNomineeRelation.getText())) { setError(etNomineeRelation, "Relation with Nominee is required"); isValid = false; }
        if (TextUtils.isEmpty(etNomineeNID.getText())) { setError(etNomineeNID, "Nominee NID is required"); isValid = false; }
        if (TextUtils.isEmpty(etNomineePhone.getText())) { setError(etNomineePhone, "Nominee Phone is required"); isValid = false; }

        return isValid;
    }

    // setError for TextInputEditText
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

    // NEW: setError for AutoCompleteTextView
    private void setError(AutoCompleteTextView autoCompleteTextView, String errorMessage) {
        if (autoCompleteTextView != null) {
            if (autoCompleteTextView.getParent() instanceof TextInputLayout) {
                ((TextInputLayout) autoCompleteTextView.getParent()).setError(errorMessage);
                autoCompleteTextView.requestFocus();
            } else {
                autoCompleteTextView.setError(errorMessage); // Fallback if not inside TextInputLayout
                autoCompleteTextView.requestFocus();
            }
        }
    }


    // resetError for TextInputEditText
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
                autoCompleteTextView.setError(null); // Fallback if not inside TextInputLayout
            }
        }
    }


    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void fetchAndSetupMembershipSpinner() {

        ApiService apiService = RetroficClient.getRetrofit().create(ApiService.class);
        apiService.fetchMembership().enqueue(new Callback<membershipResponse>() {
            @Override
            public void onResponse(Call<membershipResponse> call, Response<membershipResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    membershipList = response.body().getData();
                    membership.setKeyListener(null); // Make it non-editable
                    membership.setOnClickListener(v -> showMembershipMultiSelectDialog());
                    membership.setOnFocusChangeListener((v, hasFocus) -> {
                        if (hasFocus) showMembershipMultiSelectDialog();
                    });
                }
            }
            @Override
            public void onFailure(Call<membershipResponse> call, Throwable t) {
                // Optionally handle error
            }
        });
    }

    private void showMembershipMultiSelectDialog() {
        if (membershipList == null || membershipList.isEmpty()) return;

        String[] names = new String[membershipList.size()];
        boolean[] checkedItems = new boolean[membershipList.size()];
        for (int i = 0; i < membershipList.size(); i++) {
            names[i] = membershipList.get(i).getName();
            checkedItems[i] = selectedMembershipIds.contains(membershipList.get(i).getId());
        }

        new AlertDialog.Builder(this)
            .setTitle("Select Membership(s)")
            .setMultiChoiceItems(names, checkedItems, (dialog, which, isChecked) -> {
                int id = membershipList.get(which).getId();
                if (isChecked) {
                    if (!selectedMembershipIds.contains(id)) selectedMembershipIds.add(id);
                } else {
                    selectedMembershipIds.remove(Integer.valueOf(id));
                }
            })
            .setPositiveButton("OK", (dialog, which) -> {
                // Show selected names in the field
                List<String> selectedNames = new ArrayList<>();
                for (int i = 0; i < membershipList.size(); i++) {
                    if (selectedMembershipIds.contains(membershipList.get(i).getId())) {
                        selectedNames.add(membershipList.get(i).getName());
                    }
                }
                membership.setText(TextUtils.join(", ", selectedNames));
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    // The registerUser() method implementation based on your API signature
    private void registerUser() {
        btnSubmit.setEnabled(false);

        MultipartBody.Part imagePart = null;
        if (selectedImageUri != null) {
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), selectedImageUri);
                File file = new File(getCacheDir(), "profile_image.jpg");
                ByteArrayOutputStream bos = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.JPEG, 80, bos);
                byte[] bitmapdata = bos.toByteArray();

                FileOutputStream fos = new FileOutputStream(file);
                fos.write(bitmapdata);
                fos.flush();
                fos.close();


                RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), file);
                imagePart = MultipartBody.Part.createFormData("image", file.getName(), requestFile);
            } catch (IOException e) {
                e.printStackTrace();
                showToast("Error preparing image for upload.");
                btnSubmit.setEnabled(true);
                return;
            }
        }

        // Create RequestBody for each text field
        // The value passed to createRequestBody should be from your UI elements.
        // The parameter name in createFormData (e.g., "name") must EXACTLY match the @Part("name") in your ApiService.
        RequestBody name = createRequestBody(Objects.requireNonNull(etNameEnglish.getText()).toString());
        RequestBody phone = createRequestBody(Objects.requireNonNull(etMobileNumber.getText()).toString());
        RequestBody emergency_phone = createRequestBody(Objects.requireNonNull(etEmergencyMobile.getText()).toString());
        RequestBody father_name = createRequestBody(Objects.requireNonNull(etFatherName.getText()).toString());
        RequestBody mother_name = createRequestBody(Objects.requireNonNull(etMotherName.getText()).toString());
        RequestBody gender = createRequestBody(Objects.requireNonNull(etGender.getText()).toString());
        RequestBody dob = createRequestBody(Objects.requireNonNull(etDateOfBirth.getText()).toString());
        RequestBody blood_group = createRequestBody(spinnerBloodGroup.getText().toString());
        RequestBody email = createRequestBody(Objects.requireNonNull(etEmail.getText()).toString());
        RequestBody present_address = createRequestBody(Objects.requireNonNull(etPresentAddress.getText()).toString());
        RequestBody permanent_address = createRequestBody(Objects.requireNonNull(etPermanentAddress.getText()).toString());
        RequestBody nid_or_birth_or_pass_no = createRequestBody(Objects.requireNonNull(etNationalID.getText()).toString());
        RequestBody education = createRequestBody(Objects.requireNonNull(etEducation.getText()).toString());
        RequestBody company_or_business_name = createRequestBody(Objects.requireNonNull(etBusinessName.getText()).toString());
        RequestBody company_or_business_address = createRequestBody(Objects.requireNonNull(etBusinessAddress.getText()).toString());
        RequestBody designation = createRequestBody(Objects.requireNonNull(etDesignation.getText()).toString());
        RequestBody nomini_name = createRequestBody(Objects.requireNonNull(etNomineeNameEnglish.getText()).toString());
        String selected = etIsExpatriate.getText().toString().trim();

        RequestBody is_expatic = null;
        if (selected.equalsIgnoreCase("Yes")) {
            is_expatic = createRequestBody("1");  // send "1" if selected Yes
        }
        RequestBody rel_with_nomini = createRequestBody(Objects.requireNonNull(etNomineeRelation.getText()).toString());
        RequestBody nomini_identity_no = createRequestBody(Objects.requireNonNull(etNomineeNID.getText()).toString());
        RequestBody nomini_phone = createRequestBody(Objects.requireNonNull(etNomineePhone.getText()).toString());
        // Memberships array logic for multi-select
        if (selectedMembershipIds.isEmpty()) {
            showToast("Please select at least one membership.");
            btnSubmit.setEnabled(true);
            return;
        }
        RequestBody[] membershipsArray = new RequestBody[selectedMembershipIds.size()];
        for (int i = 0; i < selectedMembershipIds.size(); i++) {
            membershipsArray[i] = createRequestBody(String.valueOf(selectedMembershipIds.get(i)));
        }


        Call<RegisterResponse> call = apiService.registerUser(
                imagePart,
                name,
                emergency_phone,
                phone,
                father_name,
                mother_name,
                gender,
                dob,
                blood_group,
                email,
                present_address,
                permanent_address,
                nid_or_birth_or_pass_no,
                education,
                company_or_business_name,
                company_or_business_address,
                designation,
                nomini_name,
                is_expatic,
                rel_with_nomini,
                nomini_identity_no,
                nomini_phone,
                membershipsArray
        );

        call.enqueue(new Callback<RegisterResponse>() {
            @Override
            public void onResponse(Call<RegisterResponse> call, Response<RegisterResponse> response) {

                btnSubmit.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    RegisterResponse registrationResponse = response.body();
                    if (response.code()==201) {
                        showToast(registrationResponse.getMessage());
                         Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
                         startActivity(intent);
                         finish(); // Example: Close registration activity
                    } else if(response.code()==401){
                        showToast("Duplicate mobile number.");
                    }
                    else {
                        showToast("Registration failed. Please try again.");
                    }
                } else {
                    try {
                        String errorBody = response.errorBody() != null ? response.errorBody().string() : "Unknown error";
                        showToast("API Error: " + response.code() + " - " + errorBody);
                    } catch (IOException e) {
                        e.printStackTrace();
                        showToast("API Error: " + response.code());
                    }
                }
            }

            @Override
            public void onFailure(Call<RegisterResponse> call, Throwable t) {
                btnSubmit.setEnabled(true);
                showToast("Network Error: " + t.getMessage());
                t.printStackTrace();
            }
        });
    }

    private RequestBody createRequestBody(String value) {
        return RequestBody.create(MediaType.parse("text/plain"), value);
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}