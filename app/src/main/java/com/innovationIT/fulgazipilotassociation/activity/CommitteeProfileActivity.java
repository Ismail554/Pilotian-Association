package com.innovationIT.fulgazipilotassociation.activity;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.RetroficClient;
import com.innovationIT.fulgazipilotassociation.api.ApiService;
import com.innovationIT.fulgazipilotassociation.model.committeeprofile.CommitteeProfileResponse;
import com.innovationIT.fulgazipilotassociation.model.committeeprofile.Datum;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CommitteeProfileActivity extends AppCompatActivity {
    TextView name, id, fatherName, motherName, dob, gender,designation, presentAddress, permanetAddress, phone, email, nid, bloodGroup, education;
    CircleImageView profile;
    ApiService apiService;
    List<Datum> profileData = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_committee_profile);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(false);
        }

        initializeViews();
        loadProfie();


    }

    private void loadProfie() {
        apiService = RetroficClient.getRetrofit().create(ApiService.class);
        Call<CommitteeProfileResponse> call = apiService.getCommitteeProfile();
        call.enqueue(new Callback<CommitteeProfileResponse>() {
            @Override
            public void onResponse(Call<CommitteeProfileResponse> call, Response<CommitteeProfileResponse> response) {
                if (response.isSuccessful() && response.body() !=null) {
                    CommitteeProfileResponse committeeProfileResponse = response.body();
                    if (response.code() == 200) {
                        profileData = committeeProfileResponse.getData();
                        for (Datum committee : profileData) {
                            id.setText(String.valueOf(committee.getId()));
                            name.setText(committee.getName());
                            fatherName.setText(committee.getFatherName());
                            motherName.setText(committee.getMotherName());
                            dob.setText(committee.getDob());
                            gender.setText(committee.getGender());
                            designation.setText(committee.getDesignation());
                            presentAddress.setText(committee.getPresentAddress());
                            permanetAddress.setText(committee.getPermanentAddress());
                            phone.setText(committee.getPhone());
                            email.setText(String.valueOf(committee.getEmail()));
                            education.setText(String.valueOf(committee.getEducation()));

                            // Handle image safely
                            if (committee.getImage() != null) {
                                Object imageObj = committee.getImage();
                                if (imageObj instanceof String) {
                                    String imageUrl = (String) imageObj;
                                    Picasso.get()
                                            .load(imageUrl)
                                            .placeholder(R.drawable.ic_profile)
                                            .error(R.drawable.ic_profile)
                                            .into(profile);
                                }
                            } else {
                                profile.setImageResource(R.drawable.ic_profile);
                            }
                        }
                    }
                } else {
                    String erroMessage = "Failed to load profile";
                    if(response.code() == 400)
                        erroMessage = "Not for admin";
                }
                }

            @Override
            public void onFailure(Call<CommitteeProfileResponse> call, Throwable t) {
                        Toast.makeText(CommitteeProfileActivity.this, "Check your internet", Toast.LENGTH_SHORT).show();
                    }
        });


    }

    private void initializeViews() {
        name = findViewById(R.id.name_et);
        id = findViewById(R.id.id_tv);
        fatherName = findViewById(R.id.father_tv);
        motherName= findViewById(R.id.mother_tv);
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


    }
}