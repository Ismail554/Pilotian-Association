package com.innovationIT.fulgazipilotassociation.committee;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Bitmap;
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
import com.innovationIT.fulgazipilotassociation.activity.RegisterActivity;
import com.innovationIT.fulgazipilotassociation.api.ApiService;
import com.innovationIT.fulgazipilotassociation.model.committee.Datum;
import com.innovationIT.fulgazipilotassociation.model.committee.UpdateCommitteeResponse;
import com.innovationIT.fulgazipilotassociation.register.RegisterResponse;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Calendar;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UpdateCommittee extends AppCompatActivity {
    TextInputEditText name_et, father_et, mother_et, emgPhone_et,presentAddress_et, permananetAddress_et, designationn_et, education_et, dateOfBirth, email_et;
    AutoCompleteTextView gender_et, bloodgroup;
    ImageView profile_iv;
    MaterialButton selectPhoto_btn, savebtn;
    private ActivityResultLauncher<Intent> pickImageLauncher;
    private Uri selectedImageUri;
    ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_update_committee);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);

            initViews();
            setupListeners();
            setupImagePickerLauncher();
            setupDropdowns();
            apiService = RetroficClient.getRetrofit().create(ApiService.class);

            Intent intent = getIntent();
            Datum committee = (Datum) intent.getSerializableExtra("committee");


            assert committee != null;
            int id = committee.getId();
            String name = committee.getName();
            String father = committee.getFatherName();
            String mother = committee.getMotherName();

            String email = (String) committee.getEmail();
            String designation = committee.getDesignation();

            name_et.setText(committee.getName());
            father_et.setText(committee.getFatherName());
            mother_et.setText(committee.getMotherName());
            email_et.setText(committee.getEmail().toString());
            designationn_et.setText((committee.getDesignation()));


        }

    }

    private void setupDropdowns() {
        ArrayAdapter<CharSequence> bloodGroupAdapter = ArrayAdapter.createFromResource(
                this, R.array.BloodGroup, android.R.layout.simple_dropdown_item_1line);
        bloodgroup.setAdapter(bloodGroupAdapter);
        bloodgroup.setOnItemClickListener((parent, view, position, id) -> {
            bloodgroup.setText(parent.getItemAtPosition(position).toString(), false);
        });

        ArrayAdapter<CharSequence> genderAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.Gender,
                android.R.layout.simple_dropdown_item_1line
        );
        gender_et.setAdapter(genderAdapter);

        gender_et.setOnItemClickListener((parent, view, position, id) -> {
            String selectedGender = parent.getItemAtPosition(position).toString();
            gender_et.setText(selectedGender, false); // Set selected value
        });




    }

    private void setupImagePickerLauncher() {
        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        selectedImageUri = result.getData().getData();
                        try {
                            Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), selectedImageUri);
                            profile_iv.setImageBitmap(bitmap);
                        } catch (IOException e) {
                            e.printStackTrace();
                            showToast("Failed to load image.");
                        }
                    }
                }
        );
    }

    private void setupListeners() {
        dateOfBirth.setOnClickListener(v -> showDatePickerDialog());
        dateOfBirth.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                showDatePickerDialog();
            }
        });

        selectPhoto_btn.setOnClickListener(v -> openImageChooser());

        savebtn.setOnClickListener(v -> {
            if (validateFields()) {
                registerUser();
            } else {
                showToast("Please fill in all required fields.");
            }
        });
    }

    private void registerUser() {
        savebtn.setEnabled(false);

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
                savebtn.setEnabled(true);
                return;
            }
        } else {
            showToast("Profile image is missing.");
            savebtn.setEnabled(true);
            return;
        }

        // Create RequestBody for each text field
        // The value passed to createRequestBody should be from your UI elements.
        // The parameter name in createFormData (e.g., "name") must EXACTLY match the @Part("name") in your ApiService.
        RequestBody name = createRequestBody(Objects.requireNonNull(name_et.getText()).toString());
        RequestBody id = createRequestBody(Objects.requireNonNull(name_et.getText()).toString());

        RequestBody emergency_phone = createRequestBody(Objects.requireNonNull(emgPhone_et.getText()).toString());
        RequestBody father_name = createRequestBody(Objects.requireNonNull(father_et.getText()).toString());
        RequestBody mother_name = createRequestBody(Objects.requireNonNull(mother_et.getText()).toString());
        RequestBody gender = createRequestBody(Objects.requireNonNull(gender_et.getText()).toString());
        RequestBody dob = createRequestBody(Objects.requireNonNull(dateOfBirth.getText()).toString());
        RequestBody blood_group = createRequestBody(bloodgroup.getText().toString());

        RequestBody present_address = createRequestBody(Objects.requireNonNull(presentAddress_et.getText()).toString());
        RequestBody permanent_address = createRequestBody(Objects.requireNonNull(permananetAddress_et.getText()).toString());

        RequestBody education = createRequestBody(Objects.requireNonNull(education_et.getText()).toString());
        RequestBody designation = createRequestBody(Objects.requireNonNull(designationn_et.getText()).toString());
        RequestBody email = createRequestBody(Objects.requireNonNull(email_et.getText()).toString());


        Call<UpdateCommitteeResponse> call = apiService.updateCommittee(
                id,
                imagePart,
                name,
                emergency_phone,

                father_name,
                mother_name,
                gender,
                dob,
                blood_group,

                present_address,
                permanent_address,

                education,
                email,

                MultipartBody.Part.create(designation)
        );

        call.enqueue(new Callback<UpdateCommitteeResponse>() {
            @Override
            public void onResponse(Call<UpdateCommitteeResponse> call, Response<UpdateCommitteeResponse> response) {

                savebtn.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    UpdateCommitteeResponse updateCommitteeResponse = response.body();
                    if (response.code()==200) {
                        showToast(updateCommitteeResponse.getMessage());
                        Intent intent = new Intent(UpdateCommittee.this, MainActivity.class);
                        startActivity(intent);
                        finish();
                    } else if(response.code()==404){
                        showToast("Committee Member not found");
                    } else if (response.code()==422) {
                        showToast(updateCommitteeResponse.getMessage());
                        
                    } else {
                        showToast("Update failed. Please try again.");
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
            public void onFailure(Call<UpdateCommitteeResponse> call, Throwable t) {
                savebtn.setEnabled(true);
                showToast("Network Error: " + t.getMessage());
                t.printStackTrace();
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

        resetError(name_et);
        resetError(emgPhone_et);
        resetError(father_et);
        resetError(mother_et);
        resetError(dateOfBirth);
        resetError(presentAddress_et);
        resetError(permananetAddress_et);
        resetError(designationn_et);

        if (TextUtils.isEmpty(name_et.getText())) { setError(name_et, "Name is required"); isValid = false; }
        if (TextUtils.isEmpty(father_et.getText())) { setError(father_et, "Father name is required"); isValid = false; }
        if (TextUtils.isEmpty(mother_et.getText())) { setError(mother_et, "Mother name is required"); isValid = false; }
//        if (TextUtils.isEmpty(gender_et.getText())) { setError(gender_et, "Select your gender."); isValid = false; }
        if (TextUtils.isEmpty(dateOfBirth.getText())) { setError(dateOfBirth, "Select Date of birth"); isValid = false; }
        if (TextUtils.isEmpty(presentAddress_et.getText())) { setError(presentAddress_et, "Set your Present Address"); isValid = false; }
        if (TextUtils.isEmpty(permananetAddress_et.getText())) { setError(permananetAddress_et, "Set your Permanent Address"); isValid = false; }
        if (TextUtils.isEmpty(designationn_et.getText())) { setError(designationn_et, "Designation is required"); isValid = false; }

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

    private void openImageChooser() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        pickImageLauncher.launch(intent);
    }

    private void showDatePickerDialog() {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    String date = String.format("%02d-%02d-%02d", selectedYear, selectedMonth+1, selectedDay);
                    dateOfBirth.setText(date);
                }, year, month, day);
        datePickerDialog.show();
    }

    private void initViews() {
        name_et = findViewById(R.id.name_et);
        father_et = findViewById(R.id.father_et);
        mother_et = findViewById(R.id.mother_et);
        emgPhone_et = findViewById(R.id.emgPhone_et);
        presentAddress_et = findViewById(R.id.presentAddress_et);
        permananetAddress_et = findViewById(R.id.permanetAddress_et);
        designationn_et = findViewById(R.id.designation_et);
        education_et = findViewById(R.id.educaiton_et);
        dateOfBirth = findViewById(R.id.etDateOfBirth);
        email_et = findViewById(R.id.email_et);

        profile_iv = findViewById(R.id.profileIV);

        gender_et = findViewById(R.id.gender_et);
        bloodgroup = findViewById(R.id.spinnerBloodGroup);

        savebtn = findViewById(R.id.save_button);
        selectPhoto_btn = findViewById(R.id.btnSelectPhoto);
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