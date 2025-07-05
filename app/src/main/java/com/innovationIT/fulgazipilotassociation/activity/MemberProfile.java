package com.innovationIT.fulgazipilotassociation.activity;

import static android.content.ContentValues.TAG;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.RetroficClient;
import com.innovationIT.fulgazipilotassociation.activity.EditMemberProfile;
import com.innovationIT.fulgazipilotassociation.api.ApiService;
import com.innovationIT.fulgazipilotassociation.member_model.Datum;
import com.innovationIT.fulgazipilotassociation.memberProfile.MemberProfileResponse;
import com.innovationIT.fulgazipilotassociation.utils.SessionManager;
import com.squareup.picasso.Picasso;
import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MemberProfile extends AppCompatActivity {
    private ApiService apiService;
    public static final String MyPREFERENCES = "MyPrefs";
    private TextView serviceIdTV, nameTV, fatherTV, motherTV, dobTV, genderTV, 
                     presentAddressTV, permanentAddressTV, phoneTV, emergencyPhoneTV, 
                     emailTV, nidTV, bloodGroupTV, educationTV, companyNameTV, probashiTV,
                     companyAddressTV, designationTV, nominiTV, relWithNominiTV, nominiNID,nominiPhoneTV;
    private TextView userNameTV;
    private CircleImageView profileIV;
    private ImageView editBtn;
    private SharedPreferences sharedPreferences;
    private List<Datum> profileData= new ArrayList<>();
    private SessionManager sessionManager;
    private Datum currentMemberProfile; // Store the current member profile

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_member_profile);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        // Initialize views
        initializeViews();

        editBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (currentMemberProfile != null) {
                    Intent intent = new Intent(MemberProfile.this, EditMemberProfile.class);
                    intent.putExtra("profile", currentMemberProfile);
                    startActivity(intent);
                } else {
                    Toast.makeText(MemberProfile.this, "Profile data not loaded yet", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Initialize SharedPreferences
        sharedPreferences = getSharedPreferences("Pilotian 2007 Association", MODE_PRIVATE);
        // Initialize SessionManager
        sessionManager = new SessionManager(this);
        // Load member profile data
        loadProfile();

        //loadProfileFromApi("13|s3f0JVjt0DopC3khoQWIP8wPkTfuK58GWmvGb2JFcb080251");


    }

//    private void loadProfileFromApi(String s) {
//        apiService = RetroficClient.getRetrofit().create(ApiService.class);
//        apiService.getMemberProfile("Bearer "+s).enqueue(new Callback<MemberProfileResponse>() {
//            @Override
//            public void onResponse(Call<MemberProfileResponse> call, Response<MemberProfileResponse> response) {
//                if (response.isSuccessful() && response.body() != null) {
//                    Toast.makeText(MemberProfile.this, "Success!", Toast.LENGTH_SHORT).show();
//                }else {
//                    Toast.makeText(MemberProfile.this, "Failed to load!", Toast.LENGTH_SHORT).show();
//                }
//            }
//
//            @Override
//            public void onFailure(Call<MemberProfileResponse> call, Throwable t) {
//                Toast.makeText(MemberProfile.this, "Server Error!", Toast.LENGTH_SHORT).show();
//            }
//        });
//    }

    private void loadProfile() {
        apiService = RetroficClient.getRetrofit().create(ApiService.class);
        String savedToken = sessionManager.getToken();

        if (savedToken != null && !savedToken.isEmpty()) {
            Call<MemberProfileResponse> call = apiService.getMemberProfile("Bearer " + savedToken);
            call.enqueue(new Callback<MemberProfileResponse>() {
                @Override
                public void onResponse(Call<MemberProfileResponse> call, Response<MemberProfileResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        MemberProfileResponse profileResponse = response.body();

                        Log.d(TAG, "onResponse: "+response.body());
                        if (response.code() == 200) {
                           profileData = profileResponse.getData();


                            for (Datum member: profileData) {
                                // Store the first member profile for editing
                                if (currentMemberProfile == null) {
                                    currentMemberProfile = member;
                                }
                                
                                // Set values to TextViews
                                serviceIdTV.setText(String.valueOf(member.getId()));
                                nameTV.setText(member.getName());
                                phoneTV.setText(member.getPhone());
                                fatherTV.setText(member.getFatherName());
                                motherTV.setText(member.getMotherName());
                                dobTV.setText(member.getDob());
                                genderTV.setText(member.getGender());
                                presentAddressTV.setText(member.getPresentAddress());
                                permanentAddressTV.setText(member.getPermanentAddress());
                                emergencyPhoneTV.setText(member.getEmergencyPhone());
                                emailTV.setText(member.getEmail() != null ? member.getEmail().toString() : "");
                                nidTV.setText(member.getNidOrBirthOrPassNo());
                                bloodGroupTV.setText(member.getBloodGroup() != null ? member.getBloodGroup().toString() : "");
                                educationTV.setText(member.getEducation() != null ? member.getEducation().toString() : "");
                                companyNameTV.setText(member.getCompanyOrBusinessName());
                                companyAddressTV.setText(member.getCompanyOrBusinessAddress());
                                designationTV.setText(member.getDesignation());
                                probashiTV.setText(member.getIsExpatic() != null ? (member.getIsExpatic() == 1 ? "Yes" : "No") : "");
                                nominiTV.setText(member.getNominiName());
                                relWithNominiTV.setText(member.getRelWithNomini());
                                nominiNID.setText(member.getNominiIdentityNo());
                                nominiPhoneTV.setText(member.getNominiPhone());

                                userNameTV.setText(member.getName());

                                // Robust image loading with Picasso and logging
                                if (profileIV != null) {
                                    String imageUrl = null;
                                    if (member.getImage() != null && member.getImage().getUrl() != null) {
                                        imageUrl = member.getImage().getUrl();
                                        Log.d("MemberProfile", "Trying member image URL: " + imageUrl);
                                        // Add this check for relative URLs
                                        if (!imageUrl.startsWith("http")) {
                                            imageUrl = "https://pilotian2007.digiins.net" + imageUrl;
                                        }
                                    }
                                    // Fallback to a public image if member image is null or fails
                                    if (imageUrl == null || imageUrl.isEmpty()) {
                                        imageUrl = "https://www.google.com/images/branding/googlelogo/2x/googlelogo_color_272x92dp.png";
                                        Log.d("MemberProfile", "Using fallback public image URL: " + imageUrl);
                                    }
                                    Picasso.get()
                                        .load(imageUrl)
                                        .placeholder(R.drawable.ic_profile)
                                        .error(R.drawable.ic_profile)
                                        .into(profileIV, new com.squareup.picasso.Callback() {
                                            @Override
                                            public void onSuccess() {
                                                Log.d("Picasso", "Image loaded successfully");
                                            }
                                            @Override
                                            public void onError(Exception e) {
                                                Log.e("Picasso", "Image load failed", e);
                                            }
                                        });
                                }
                            }
                        } else {
                            Toast.makeText(getApplicationContext(), "No profile data found", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        String errorMessage = "Failed to load profile";
                        if (response.code() == 400) {
                            errorMessage = "Unauthorized access";
                        } else if (response.code() == 404) {
                            errorMessage = "Profile not found";
                        }
                        Toast.makeText(getApplicationContext(), errorMessage, Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<MemberProfileResponse> call, Throwable t) {
                    Log.d(TAG, "onFailure: "+t.getMessage());
                    Toast.makeText(getApplicationContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            Toast.makeText(this, "Token not found. Please login again.", Toast.LENGTH_SHORT).show();
        }
    }

    private void initializeViews() {
        serviceIdTV = findViewById(R.id.serviceIdTV);
        nameTV = findViewById(R.id.nameTV);
        fatherTV = findViewById(R.id.fatherTV);
        motherTV = findViewById(R.id.motherTV);
        dobTV = findViewById(R.id.dobTV);
        genderTV = findViewById(R.id.genderTV);
        presentAddressTV = findViewById(R.id.presentAddressTV);
        permanentAddressTV = findViewById(R.id.permanentAddressTV);
        phoneTV = findViewById(R.id.phoneTV);
        emergencyPhoneTV = findViewById(R.id.emergencyPhoneTV);
        emailTV = findViewById(R.id.emailTV);
        nidTV = findViewById(R.id.nidTV);
        bloodGroupTV = findViewById(R.id.bloodGroupTV);
        educationTV = findViewById(R.id.educationTV);
        companyNameTV = findViewById(R.id.companyNameTV);
        companyAddressTV = findViewById(R.id.companyAddressTV);
        designationTV = findViewById(R.id.designationTV);
        probashiTV = findViewById(R.id.probashiTV);
        profileIV = findViewById(R.id.profile_IV);
        nominiTV = findViewById(R.id.nomineeNameTV);
        relWithNominiTV = findViewById(R.id.nomineeRelationTV);
        nominiNID = findViewById(R.id.nomineeNidTV);
        nominiPhoneTV = findViewById(R.id.nomineePhoneTV);

        userNameTV = findViewById(R.id.userNameTV);
        editBtn = findViewById(R.id.editBTN);

    }
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}