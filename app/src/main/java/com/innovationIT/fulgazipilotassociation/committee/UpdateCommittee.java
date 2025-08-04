package com.innovationIT.fulgazipilotassociation.committee;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.api.ApiService;
import com.innovationIT.fulgazipilotassociation.RetroficClient;
import com.innovationIT.fulgazipilotassociation.model.role_assign.designation.DesignationResponse;
import com.innovationIT.fulgazipilotassociation.util.SimpleDropdownAdapter;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.util.ArrayList;
import java.util.List;

import java.util.Calendar;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;

public class UpdateCommittee extends AppCompatActivity {
    TextInputEditText name_et, father_et, mother_et, dob_et, emgPhone_et, presentAddress_et, permanetAddress_et, email_et, educaiton_et;
    AutoCompleteTextView gender_et, spinnerBloodGroup, spinnerDesignation;
    ImageView ivProfilePhoto;
    MaterialButton btnSelectPhoto, save_button;
    private ActivityResultLauncher<Intent> pickImageLauncher;
    private Uri selectedImageUri;
    private List<String> designationNames = new ArrayList<>();
    private List<Integer> designationIds = new ArrayList<>();
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_update_committee);

        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setDisplayShowHomeEnabled(true);
                getSupportActionBar().setTitle("Update Committee");
            }
            toolbar.setNavigationOnClickListener(v -> finish());
        }

        initViews();
        setupImagePickerLauncher();
        setupListeners();
        setupSpinners();
        apiService = RetroficClient.getRetrofit().create(ApiService.class);
        fetchDesignations();

        // Read and set all intent extras
        Intent intent = getIntent();
        if (intent != null) {
            name_et.setText(intent.getStringExtra("name"));
            father_et.setText(intent.getStringExtra("fatherName"));
            mother_et.setText(intent.getStringExtra("motherName"));
            dob_et.setText(intent.getStringExtra("dob"));
            emgPhone_et.setText(intent.getStringExtra("phone"));
            presentAddress_et.setText(intent.getStringExtra("presentAddress"));
            permanetAddress_et.setText(intent.getStringExtra("permanetAddress"));
            email_et.setText(intent.getStringExtra("email"));
            educaiton_et.setText(intent.getStringExtra("education"));
            // For image, use Glide if imageUrl is present
            String imageUrl = intent.getStringExtra("imageUrl");
            if (imageUrl != null && !imageUrl.isEmpty()) {
                com.bumptech.glide.Glide.with(this)
                    .load(imageUrl)
                    .placeholder(R.drawable.ic_profile)
                    .into(ivProfilePhoto);
            }
            // Designation is handled in fetchDesignations
        }
    }

    private void initViews() {
        name_et = findViewById(R.id.name_et);
        father_et = findViewById(R.id.father_et);
        mother_et = findViewById(R.id.mother_et);
        dob_et = findViewById(R.id.dob_et);
        emgPhone_et = findViewById(R.id.emgPhone_et);
        presentAddress_et = findViewById(R.id.presentAddress_et);
        permanetAddress_et = findViewById(R.id.permanetAddress_et);
        email_et = findViewById(R.id.email_et);
        educaiton_et = findViewById(R.id.educaiton_et);
        gender_et = findViewById(R.id.gender_et);
        spinnerBloodGroup = findViewById(R.id.spinnerBloodGroup);
        spinnerDesignation = findViewById(R.id.spinnerDesignation);
        ivProfilePhoto = findViewById(R.id.ivProfilePhoto);
        btnSelectPhoto = findViewById(R.id.btnSelectPhoto);
        save_button = findViewById(R.id.save_button);
    }

    private void setupListeners() {
        dob_et.setOnClickListener(v -> showDatePickerDialog());
        dob_et.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) showDatePickerDialog();
        });
        btnSelectPhoto.setOnClickListener(v -> openImageChooser());
        save_button.setOnClickListener(v -> {
            // Collect all fields
            String token = new com.innovationIT.fulgazipilotassociation.utils.SessionManager(this).getToken();
            String authHeader = "Bearer " + token;
            ApiService apiService = RetroficClient.getRetrofit().create(ApiService.class);
            // Prepare RequestBody for all fields
            RequestBody id = RequestBody.create(okhttp3.MultipartBody.FORM, String.valueOf(getIntent().getIntExtra("id", -1)));
            RequestBody name = RequestBody.create(okhttp3.MultipartBody.FORM, name_et.getText().toString().trim());
            RequestBody father_name = RequestBody.create(okhttp3.MultipartBody.FORM, father_et.getText().toString().trim());
            RequestBody mother_name = RequestBody.create(okhttp3.MultipartBody.FORM, mother_et.getText().toString().trim());
            RequestBody gender = RequestBody.create(okhttp3.MultipartBody.FORM, gender_et.getText().toString().trim());
            RequestBody dob = RequestBody.create(okhttp3.MultipartBody.FORM, dob_et.getText().toString().trim());
            RequestBody blood_group = RequestBody.create(okhttp3.MultipartBody.FORM, spinnerBloodGroup.getText().toString().trim());
            RequestBody email = RequestBody.create(okhttp3.MultipartBody.FORM, email_et.getText().toString().trim());
            RequestBody present_address = RequestBody.create(okhttp3.MultipartBody.FORM, presentAddress_et.getText().toString().trim());
            RequestBody permanent_address = RequestBody.create(okhttp3.MultipartBody.FORM, permanetAddress_et.getText().toString().trim());
            RequestBody designation = RequestBody.create(okhttp3.MultipartBody.FORM, spinnerDesignation.getText().toString().trim());
            RequestBody education = RequestBody.create(okhttp3.MultipartBody.FORM, educaiton_et.getText().toString().trim());
            MultipartBody.Part imagePart = null;
            if (selectedImageUri != null) {
                try {
                    Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), selectedImageUri);
                    java.io.File file = new java.io.File(getCacheDir(), "profile_image.jpg");
                    java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 80, bos);
                    byte[] bitmapdata = bos.toByteArray();
                    java.io.FileOutputStream fos = new java.io.FileOutputStream(file);
                    fos.write(bitmapdata);
                    fos.flush();
                    fos.close();
                    RequestBody requestFile = RequestBody.create(okhttp3.MediaType.parse("image/*"), file);
                    imagePart = MultipartBody.Part.createFormData("image", file.getName(), requestFile);
                } catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(this, "Failed to prepare image.", Toast.LENGTH_SHORT).show();
                }
            }
            apiService.updateCommittee(
                authHeader, // Pass the Authorization header
                id, name, father_name, mother_name, gender, dob, blood_group, email, present_address, permanent_address, designation, education, imagePart
            ).enqueue(new Callback<com.innovationIT.fulgazipilotassociation.model.committee.UpdateCommitteeResponse>() {
                @Override
                public void onResponse(Call<com.innovationIT.fulgazipilotassociation.model.committee.UpdateCommitteeResponse> call, Response<com.innovationIT.fulgazipilotassociation.model.committee.UpdateCommitteeResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        Toast.makeText(UpdateCommittee.this, "Committee updated successfully!", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        try {
                            if (response.errorBody() != null) {
                                Log.e("UpdateCommittee", "Raw error: " + response.errorBody().string());
                            }
                        } catch (Exception e) {
                            Log.e("UpdateCommittee", "Error reading errorBody", e);
                        }
                        Toast.makeText(UpdateCommittee.this, "Failed to update committee.", Toast.LENGTH_SHORT).show();
                    }
                }
                @Override
                public void onFailure(Call<com.innovationIT.fulgazipilotassociation.model.committee.UpdateCommitteeResponse> call, Throwable t) {
                    Toast.makeText(UpdateCommittee.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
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
                    dob_et.setText(date);
                }, year, month, day);
        datePickerDialog.show();
    }

    private void openImageChooser() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        pickImageLauncher.launch(intent);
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
                        } catch (Exception e) {
                            e.printStackTrace();
                            Toast.makeText(this, "Failed to load image.", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );
    }

    private void setupSpinners() {
        // Gender spinner
        String[] genders = getResources().getStringArray(R.array.Gender);
        ArrayAdapter<String> genderAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, genders);
        gender_et.setAdapter(genderAdapter);
        gender_et.setOnItemClickListener((parent, view, position, id) -> gender_et.setText(genders[position], false));

        // Blood group spinner
        String[] bloodGroups = getResources().getStringArray(R.array.BloodGroup);
        ArrayAdapter<String> bloodAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, bloodGroups);
        spinnerBloodGroup.setAdapter(bloodAdapter);
        spinnerBloodGroup.setOnItemClickListener((parent, view, position, id) -> spinnerBloodGroup.setText(bloodGroups[position], false));
    }

    private void fetchDesignations() {
        String token = new com.innovationIT.fulgazipilotassociation.utils.SessionManager(this).getToken();
        apiService.fetchDesignations("Bearer " + token).enqueue(new Callback<DesignationResponse>() {
            @Override
            public void onResponse(Call<DesignationResponse> call, Response<DesignationResponse> response) {
                Log.d("UpdateCommittee", "fetchDesignations onResponse: " + response.isSuccessful());
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    designationNames.clear();
                    designationIds.clear();
                    for (com.innovationIT.fulgazipilotassociation.model.role_assign.designation.Datum d : response.body().getData()) {
                        designationNames.add(d.getName());
                        designationIds.add(d.getId());
                    }
                    Log.d("UpdateCommittee", "Designations: " + designationNames);
                    SimpleDropdownAdapter adapter = new SimpleDropdownAdapter(UpdateCommittee.this, R.layout.simple_dropdown_item, designationNames);
                    spinnerDesignation.setAdapter(adapter);
                    // Pre-select if editing
                    Intent intent = getIntent();
                    String currentDesignation = intent.getStringExtra("designation");
                    Log.d("UpdateCommittee", "Current designation from intent: " + currentDesignation);
                    if (currentDesignation != null) {
                        int pos = designationNames.indexOf(currentDesignation);
                        Log.d("UpdateCommittee", "Pre-select pos: " + pos);
                        if (pos >= 0) {
                            spinnerDesignation.setText(designationNames.get(pos), false);
                        }
                    }
                } else {
                    Log.e("UpdateCommittee", "fetchDesignations: No data or unsuccessful");
                }
            }
            @Override
            public void onFailure(Call<DesignationResponse> call, Throwable t) {
                Log.e("UpdateCommittee", "fetchDesignations onFailure: " + t.getMessage());
                Toast.makeText(UpdateCommittee.this, "Failed to load designations", Toast.LENGTH_SHORT).show();
            }
        });
    }
}