package com.innovationIT.fulgazipilotassociation.activity;

import static com.innovationIT.fulgazipilotassociation.activity.MainActivity.sessionManager;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.RetroficClient;
import com.innovationIT.fulgazipilotassociation.api.ApiService;
import com.innovationIT.fulgazipilotassociation.committee.UpdateCommittee;
import com.innovationIT.fulgazipilotassociation.model.committeeprofile.CommitteeProfileResponse;
import com.innovationIT.fulgazipilotassociation.model.committeeprofile.Datum;
import com.innovationIT.fulgazipilotassociation.model.committeeprofile.Image;
import com.squareup.picasso.Picasso;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CommitteeProfileActivity extends AppCompatActivity {

    TextView name, id, fatherName, motherName, dob, gender, designation,
            presentAddress, permanetAddress, phone, email, nid,
            bloodGroup, education, userName, topDesignation;
    CircleImageView profile;
    ApiService apiService;
    Button editProfile;
    List<Datum> profileData = new ArrayList<>();
    private Datum committeeProfile; //full profile in this variable

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_committee_profile);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        int userType = sessionManager.getUserType();
        if (userType != 2) {
            Toast.makeText(this, "Only committee members can access this profile", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        initializeViews();
        loadProfile();
        
        editProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(CommitteeProfileActivity.this, "developer test", Toast.LENGTH_SHORT).show();
                if (committeeProfile != null) {
                    Intent intent = new Intent(CommitteeProfileActivity.this, UpdateCommittee.class);
                    intent.putExtra("profile", committeeProfile);
                    startActivity(intent);
                } else {
                    Toast.makeText(CommitteeProfileActivity.this, "Profile data not available", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void loadProfile() {
        String token = sessionManager.getToken();

        if (token == null || token.isEmpty()) {
            Toast.makeText(this, "No valid session found", Toast.LENGTH_SHORT).show();
            return;
        }

        apiService = RetroficClient.getRetrofit().create(ApiService.class);
        Call<CommitteeProfileResponse> call = apiService.getCommitteeProfile("Bearer " + token);
        call.enqueue(new Callback<CommitteeProfileResponse>() {
            @Override
            public void onResponse(Call<CommitteeProfileResponse> call, Response<CommitteeProfileResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    profileData = response.body().getData();
                    if (!profileData.isEmpty()) {
                        populateProfileData(profileData.get(0));
                    } else {
                        Toast.makeText(CommitteeProfileActivity.this, "No profile data found", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(CommitteeProfileActivity.this, "Failed to load profile", Toast.LENGTH_LONG).show();
                    Log.e("CommitteeProfile", "Response Error: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<CommitteeProfileResponse> call, Throwable t) {
                Toast.makeText(CommitteeProfileActivity.this, "Check your internet connection", Toast.LENGTH_SHORT).show();
                t.printStackTrace();
            }
        });
    }

    private void populateProfileData(Datum committee) {
        try {
            // Store the committee profile data
            this.committeeProfile = committee;
            
            userName.setText(safeString(committee.getName()));
            topDesignation.setText(safeString(committee.getDesignation()));
            id.setText(safeString(committee.getId()));
            name.setText(safeString(committee.getName()));
            fatherName.setText(safeString(committee.getFatherName()));
            motherName.setText(safeString(committee.getMotherName()));
            dob.setText(safeString(committee.getDob()));
            gender.setText(safeString(committee.getGender()));
            designation.setText(safeString(committee.getDesignation()));
            presentAddress.setText(safeString(committee.getPresentAddress()));
            permanetAddress.setText(safeString(committee.getPermanentAddress()));
            phone.setText(safeString(committee.getPhone()));
            email.setText(committee.getEmail() != null ? committee.getEmail().toString() : "N/A");
            nid.setText(safeString(committee.getNidOrBirthOrPassNo()));
            bloodGroup.setText(committee.getBloodGroup() != null ? committee.getBloodGroup().toString() : "N/A");
            education.setText(committee.getEducation() != null ? committee.getEducation().toString() : "N/A");

            // Handle profile image
            List<Image> imageList = committee.getImage();
            if (imageList != null && !imageList.isEmpty() && imageList.get(0).getUrl() != null) {
                Picasso.get()
                        .load(imageList.get(0).getUrl())
                        .placeholder(R.drawable.ic_profile)
                        .error(R.drawable.ic_profile)
                        .into(profile);
            } else {
                profile.setImageResource(R.drawable.ic_profile);
            }

            Toast.makeText(this, "Profile loaded successfully", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error loading profile data", Toast.LENGTH_SHORT).show();
        }
    }

    private String safeString(Object value) {
        return value != null ? value.toString() : "N/A";
    }

    private void initializeViews() {
        name = findViewById(R.id.name_tv);
        id = findViewById(R.id.id_tv);
        fatherName = findViewById(R.id.father_tv);
        motherName = findViewById(R.id.mother_tv);
        dob = findViewById(R.id.dateOfBirth_tv);
        gender = findViewById(R.id.gender_tv);
        designation = findViewById(R.id.designation_tv);
        presentAddress = findViewById(R.id.presentAddress_tv);
        permanetAddress = findViewById(R.id.permanentAddress_tv);
        phone = findViewById(R.id.phone_tv);
        email = findViewById(R.id.email_tv);
        nid = findViewById(R.id.nid_tv);
        bloodGroup = findViewById(R.id.bloodGroup_tv);
        education = findViewById(R.id.education_tv);
        profile = findViewById(R.id.profile_iv);
        userName = findViewById(R.id.userName_tv);
        topDesignation = findViewById(R.id.designation_tv);
        editProfile = findViewById(R.id.editCommittee);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh profile data when returning from edit activity
        if (committeeProfile != null) {
            loadProfile();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
