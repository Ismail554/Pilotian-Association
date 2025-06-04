package com.ismail.fulgazipilotassociation;

import static com.ismail.fulgazipilotassociation.activity.LoginActivity.deviceToken;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.session.MediaSession;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.common.internal.service.Common;
import com.ismail.fulgazipilotassociation.api.ApiService;
import com.ismail.fulgazipilotassociation.memberProfile.Datum;
import com.ismail.fulgazipilotassociation.memberProfile.MemberProfileResponse;
import com.ismail.fulgazipilotassociation.member_model.MemberResponse;
import com.squareup.picasso.Picasso;

import java.util.List;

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
    private ImageView profileIV;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_member_profile);

        // Initialize SharedPreferences
        sharedPreferences = getSharedPreferences("FulgaziPilot", MODE_PRIVATE);

        // Initialize API service
        apiService = RetroficClient.getRetrofit().create(ApiService.class);

        // Initialize views
        initializeViews();
        
        // Load member profile data
        loadProfile();
    }

    private void loadProfile() {
        apiService = RetroficClient.getRetrofit().create(ApiService.class);

        String token = sharedPreferences.getString("token", null);

        if (token != null) {
            Call<MemberProfileResponse> call = apiService.getMemberProfile("Bearer " + token); // ✅ Use 'token', not 'deviceToken'

            call.enqueue(new Callback<MemberProfileResponse>() {
                @Override
                public void onResponse(Call<MemberProfileResponse> call, Response<MemberProfileResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        List<Datum> members = response.body().getData();

                        if (members != null && !members.isEmpty()) {
                            Datum member = members.get(0); // assuming only one profile

                            // Set values to TextViews
                            serviceIdTV.setText(member.getId());
                            nameTV.setText(member.getName());
                            phoneTV.setText(member.getPhone());
                            fatherTV.setText(member.getFatherName());
                            motherTV.setText(member.getMotherName());
                            dobTV.setText(member.getDob());
                            genderTV.setText(member.getGender());
                            presentAddressTV.setText(member.getPresentAddress());
                            permanentAddressTV.setText(member.getPermanentAddress());
                            emergencyPhoneTV.setText(member.getEmergencyPhone());
                            emailTV.setText(member.getEmail());
                            nidTV.setText(member.getNidOrBirthOrPassNo());
                            bloodGroupTV.setText(member.getBloodGroup());
                            educationTV.setText(member.getEducation());
                            companyNameTV.setText(member.getCompanyOrBusinessName());
                            companyAddressTV.setText(member.getCompanyOrBusinessAddress());
                            designationTV.setText(member.getDesignation());
                            probashiTV.setText(member.getIsExpatic());
                            nominiTV.setText(member.getNominiName());
                            relWithNominiTV.setText(member.getRelWithNomini());
                            nominiNID.setText(member.getNominiIdentityNo());
                            nominiPhoneTV.setText(member.getNominiPhone());

                            // ✅ Handle image safely
                            if (member.getImage() != null && !member.getImage().isEmpty()) {
                                String imageUrl = (String) member.getImage().get(0); // No cast needed
                                Picasso.get()
                                        .load(imageUrl)
                                        .placeholder(R.drawable.ic_profile)
                                        .error(R.drawable.ic_profile) // ✅ fallback if load fails
                                        .into(profileIV);
                            } else {
                                profileIV.setImageResource(R.drawable.ic_profile);
                            }

                        } else {
                            Toast.makeText(getApplicationContext(), "No profile data found", Toast.LENGTH_SHORT).show();
                        }

                    } else {
                        Toast.makeText(getApplicationContext(), "Failed: " + response.code(), Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<MemberProfileResponse> call, Throwable t) {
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
        profileIV = findViewById(R.id.profileIV);
        nominiTV = findViewById(R.id.nomineeNameTV);
        relWithNominiTV = findViewById(R.id.nomineeRelationTV);
        nominiNID = findViewById(R.id.nomineeNidTV);
        nominiPhoneTV = findViewById(R.id.nomineePhoneTV);
        profileIV = findViewById(R.id.profileIV);

    }


}