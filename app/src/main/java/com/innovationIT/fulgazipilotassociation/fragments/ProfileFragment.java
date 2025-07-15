package com.innovationIT.fulgazipilotassociation.fragments;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.RetroficClient;
import com.innovationIT.fulgazipilotassociation.activity.LoginActivity;
import com.innovationIT.fulgazipilotassociation.activity.TransactionActivity;
import com.innovationIT.fulgazipilotassociation.api.ApiService;
import com.innovationIT.fulgazipilotassociation.committee.UpdateCommittee;
import com.innovationIT.fulgazipilotassociation.login.LogoutResponse;
import com.innovationIT.fulgazipilotassociation.utils.SessionManager;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileFragment extends Fragment {
    private ImageView ivProfile;
    private TextView tvName, tvEmail, tvBalance, tvDue;
    private Button btnEditProfile;
    private Button btnPaymentHistory;
    private Button btnSettings;
    private Button btnLogout;
    private ActivityResultLauncher<Intent> imagePickerLauncher;
    private ActivityResultLauncher<Intent> editProfileLauncher;
    private Bitmap currentBitmap;
    private ApiService apiService;
    private SessionManager sessionManager;
    private MaterialButton btnTransactionsHistory;
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setupImagePicker();
        setupEditProfileLauncher();
        
        // Initialize API and SessionManager
        apiService = RetroficClient.getRetrofit().create(ApiService.class);
        sessionManager = new SessionManager(requireContext());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);
        initializeViews(view);
        loadUserData();
        setupClickListeners();
        return view;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (currentBitmap != null && !currentBitmap.isRecycled()) {
            currentBitmap.recycle();
            currentBitmap = null;
        }
    }

    private void setupImagePicker() {
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == getActivity().RESULT_OK && result.getData() != null) {
                        Uri selectedImage = result.getData().getData();
                        try {
                            if (currentBitmap != null && !currentBitmap.isRecycled()) {
                                currentBitmap.recycle();
                            }
                            
                            currentBitmap = MediaStore.Images.Media.getBitmap(
                                    requireActivity().getContentResolver(),
                                    selectedImage
                            );
                            saveProfilePicture(currentBitmap);
                            ivProfile.setImageBitmap(currentBitmap);
                        } catch (IOException e) {
                            e.printStackTrace();
                            Toast.makeText(getContext(), "Failed to load image: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );
    }

    private void setupEditProfileLauncher() {
        editProfileLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == getActivity().RESULT_OK) {
                        loadUserData();
                    }
                }
        );
    }

    private void initializeViews(View view) {
        ivProfile = view.findViewById(R.id.ivProfile);
        tvName = view.findViewById(R.id.tvName);
        tvEmail = view.findViewById(R.id.tvEmail);
        tvBalance = view.findViewById(R.id.tvBalance);
        tvDue = view.findViewById(R.id.tvDue);
        btnEditProfile = view.findViewById(R.id.btnEditProfile);
        btnPaymentHistory = view.findViewById(R.id.btnPaymentHistory);
        btnSettings = view.findViewById(R.id.btnSettings);
        btnLogout = view.findViewById(R.id.btnLogout);
        btnTransactionsHistory = view.findViewById(R.id.btnTransactionsHistory);
    }

    private void loadUserData() {
        // Load user data from SharedPreferences
        String name = requireActivity()
                .getSharedPreferences("UserPrefs", 0)
                .getString("user_name", null);
        String email = requireActivity()
                .getSharedPreferences("UserPrefs", 0)
                .getString("user_email", null);
        String profilePicturePath = requireActivity()
                .getSharedPreferences("UserPrefs", 0)
                .getString("profile_picture_path", null);

        boolean needApi = (name == null || email == null || profilePicturePath == null);

        if (!needApi) {
            // Set UI from SharedPreferences
            tvName.setText(name);
            tvEmail.setText(email);
            if (profilePicturePath != null) {
                File file = new File(profilePicturePath);
                if (file.exists()) {
                    currentBitmap = BitmapFactory.decodeFile(file.getAbsolutePath());
                    if (currentBitmap != null) {
                        ivProfile.setImageBitmap(currentBitmap);
                    } else {
                        ivProfile.setImageResource(R.drawable.ic_man);
                    }
                }
            }
        } else {
            // Fetch from memberProfile API
            fetchMemberProfileFromApi();
        }
    }

    private void fetchMemberProfileFromApi() {
        String token = sessionManager.getToken();
        if (token == null) return;
        String bearerToken = "Bearer " + token;
        Call<com.innovationIT.fulgazipilotassociation.memberProfile.MemberProfileResponse> call = apiService.getMemberProfile(bearerToken);
        call.enqueue(new Callback<com.innovationIT.fulgazipilotassociation.memberProfile.MemberProfileResponse>() {
            @Override
            public void onResponse(Call<com.innovationIT.fulgazipilotassociation.memberProfile.MemberProfileResponse> call, Response<com.innovationIT.fulgazipilotassociation.memberProfile.MemberProfileResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null && !response.body().getData().isEmpty()) {
                    com.innovationIT.fulgazipilotassociation.member_model.Datum member = response.body().getData().get(0);
                    String name = member.getName();
                    String designation = member.getDesignation();
                    String email = member.getEmail() != null ? member.getEmail().toString() : null;
                    String imageUrl = null;
                    if (member.getImage() != null && member.getImage().getUrl() != null) {
                        imageUrl = member.getImage().getUrl();
                        if (!imageUrl.startsWith("http")) {
                            imageUrl = "https://pilotian2007.digiins.net" + imageUrl;
                        }
                    }
                    // Set username
                    tvName.setText(name != null ? name : "User Name");
                    // Set email or designation
                    if (email != null && !email.isEmpty() && !email.equals("null")) {
                        tvEmail.setText(email);
                    } else {
                        tvEmail.setText(designation != null ? designation : "N/A");
                    }
                    // Set profile image
                    if (imageUrl != null && !imageUrl.isEmpty()) {
                        Glide.with(requireContext())
                                .load(imageUrl)
                                .placeholder(R.drawable.ic_man)
                                .error(R.drawable.ic_man)
                                .into(ivProfile);
                    } else {
                        ivProfile.setImageResource(R.drawable.ic_man);
                    }
                    // Save to SharedPreferences for next time
                    requireActivity().getSharedPreferences("UserPrefs", 0).edit()
                            .putString("user_name", name)
                            .putString("user_email", email)
                            .putString("user_designation", designation)
                            .apply();
                } else {
                    tvName.setText("User Name");
                    tvEmail.setText("N/A");
                    ivProfile.setImageResource(R.drawable.ic_man);
                }
            }
            @Override
            public void onFailure(Call<com.innovationIT.fulgazipilotassociation.memberProfile.MemberProfileResponse> call, Throwable t) {
                tvName.setText("User Name");
                tvEmail.setText("N/A");
                ivProfile.setImageResource(R.drawable.ic_man);
            }
        });
    }

    private void setupClickListeners() {
        ivProfile.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            imagePickerLauncher.launch(intent);
        });

        btnEditProfile.setOnClickListener(v -> {
          int userType = sessionManager.getUserType();
          if(userType == 2 && userType == 1){
              Intent intent = new Intent(getActivity(), UpdateCommittee.class);
              startActivity(intent);
          }else {
              Intent intent = new Intent(getActivity(), UpdateCommittee.class);
              startActivity(intent);
          }

        });

        btnPaymentHistory.setOnClickListener(v -> {
            // TODO: Implement PaymentHistoryActivity
            Toast.makeText(getContext(), "Payment History clicked", Toast.LENGTH_SHORT).show();
        });

        btnSettings.setOnClickListener(v -> {
            // TODO: Implement SettingsActivity
            Toast.makeText(getContext(), "Settings clicked", Toast.LENGTH_SHORT).show();
        });

        btnLogout.setOnClickListener(v -> {
            performLogout();
        });

        btnTransactionsHistory.setOnClickListener(v ->{
            startActivity(new Intent(requireContext(), TransactionActivity.class));
        });
    }


    private void performLogout() {
        String token = sessionManager.getToken();
        
        // Check if token exists
        if (token == null || token.isEmpty()) {
            Toast.makeText(getContext(), "No valid session found", Toast.LENGTH_SHORT).show();
            // Still clear local data and redirect to login
            clearLocalDataAndRedirect();
            return;
        }
        
        // Add Bearer prefix to token
        String bearerToken = "Bearer " + token;
        
        apiService = RetroficClient.getRetrofit().create(ApiService.class);
        Call<LogoutResponse> call = apiService.logout(bearerToken);
        
        call.enqueue(new Callback<LogoutResponse>() {
            @Override
            public void onResponse(Call<LogoutResponse> call, Response<LogoutResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    LogoutResponse logoutResponse = response.body();
                    Toast.makeText(getContext(), "Logged out successfully", Toast.LENGTH_SHORT).show();
                } else {
                    // Even if API call fails, we should still logout locally
                    Toast.makeText(getContext(), "Logout completed", Toast.LENGTH_SHORT).show();
                }
                
                // Always clear local data and redirect regardless of API response
                clearLocalDataAndRedirect();
            }

            @Override
            public void onFailure(Call<LogoutResponse> call, Throwable t) {
                // Log the error for debugging
                Log.e("LogoutError", "Logout failed: " + t.getMessage());
                
                // Even if API call fails, we should still logout locally
                Toast.makeText(getContext(), "Logout completed", Toast.LENGTH_SHORT).show();
                clearLocalDataAndRedirect();
            }
        });
    }
    
    private void clearLocalDataAndRedirect() {
        // Clear session
        sessionManager.clearSession();
        
        // Clear user preferences
        requireActivity().getSharedPreferences("UserPrefs", 0).edit().clear().apply();
        
        // Navigate to login screen
        Intent intent = new Intent(getActivity(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        requireActivity().finish();
    }

    private void saveProfilePicture(Bitmap bitmap) {
        try {
            File file = new File(requireActivity().getFilesDir(), "profile_picture.jpg");
            FileOutputStream fos = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos);
            fos.close();

            requireActivity()
                    .getSharedPreferences("UserPrefs", 0)
                    .edit()
                    .putString("profile_picture_path", file.getAbsolutePath())
                    .apply();
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(getContext(), "Failed to save image: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
