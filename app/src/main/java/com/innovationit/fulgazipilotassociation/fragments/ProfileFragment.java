package com.innovationit.fulgazipilotassociation.fragments;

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
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.innovationit.fulgazipilotassociation.R;
import com.innovationit.fulgazipilotassociation.RetroficClient;
import com.innovationit.fulgazipilotassociation.activity.EditMemberProfile;
import com.innovationit.fulgazipilotassociation.activity.LoginActivity;
import com.innovationit.fulgazipilotassociation.activity.TransactionActivity;
import com.innovationit.fulgazipilotassociation.api.ApiService;
import com.innovationit.fulgazipilotassociation.login.LogoutResponse;
import com.innovationit.fulgazipilotassociation.member_model.Datum;
import com.innovationit.fulgazipilotassociation.utils.SessionManager;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileFragment extends Fragment {
    private ImageView ivProfile;
    private TextView tvName, tvEmail, tvBalance, tvDue;
    private Button btnPaymentHistory, btnChangePass, btnLogout, btnEditProfile, myPermissions;
    private ActivityResultLauncher<Intent> imagePickerLauncher;
    private ActivityResultLauncher<Intent> editProfileLauncher;
    private Bitmap currentBitmap;
    private View homeContent;
    private ApiService apiService;
    private SessionManager sessionManager;
    private MaterialButton btnTransactionsHistory;
    private Datum currentMemberProfile; // Store the current member profile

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
        btnChangePass = view.findViewById(R.id.btnChangePass);
        btnLogout = view.findViewById(R.id.btnLogout);
        btnTransactionsHistory = view.findViewById(R.id.btnTransactionsHistory);
        myPermissions = view.findViewById(R.id.myPermissions);
        homeContent = view.findViewById(R.id.profileFragment);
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
        Call<com.innovationit.fulgazipilotassociation.memberProfile.MemberProfileResponse> call = apiService.getMemberProfile(bearerToken);
        call.enqueue(new Callback<com.innovationit.fulgazipilotassociation.memberProfile.MemberProfileResponse>() {
            @Override
            public void onResponse(Call<com.innovationit.fulgazipilotassociation.memberProfile.MemberProfileResponse> call, Response<com.innovationit.fulgazipilotassociation.memberProfile.MemberProfileResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null && !response.body().getData().isEmpty()) {
                    com.innovationit.fulgazipilotassociation.member_model.Datum member = response.body().getData().get(0);
                    
                    // Store the member profile for editing - THIS WAS MISSING!
                    currentMemberProfile = member;
                    android.util.Log.d("ProfileFragment", "Member profile loaded successfully: " + member.getName());
                    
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
            public void onFailure(Call<com.innovationit.fulgazipilotassociation.memberProfile.MemberProfileResponse> call, Throwable t) {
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
            int isAdmin = sessionManager.getUserType();
            if(isAdmin == 1){
                Toast.makeText(getContext(), "Admin has no profile", Toast.LENGTH_SHORT).show();
            }else {
                android.util.Log.d("ProfileFragment", "Edit profile clicked. currentMemberProfile: " + (currentMemberProfile != null ? "NOT NULL" : "NULL"));
                if (currentMemberProfile != null) {
                    Intent intent = new Intent(getActivity(), EditMemberProfile.class);
                    intent.putExtra("data", currentMemberProfile); // Use 'data' as key
                    startActivity(intent);
                } else {
                    Toast.makeText(getActivity(), "Profile data not loaded yet", Toast.LENGTH_SHORT).show();
                }
            }

        });

        btnPaymentHistory.setOnClickListener(v -> {

            FragmentManager fragmentManager = getParentFragmentManager(); // or getSupportFragmentManager() in Activity
            fragmentManager.beginTransaction()
                    .replace(R.id.profileFragment, new PaidFragment())
                    .addToBackStack(null)
                    .commit();
        });

        btnChangePass.setOnClickListener(v -> {
            showChangePasswordDialog();
        });

        btnLogout.setOnClickListener(v -> {
            performLogout();
        });

        btnTransactionsHistory.setOnClickListener(v ->{
            startActivity(new Intent(requireContext(), TransactionActivity.class));
        });
        myPermissions.setOnClickListener(v -> {
            showUserPermissions();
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

    private void showChangePasswordDialog() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(requireContext());
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_change_password, null);
        builder.setView(dialogView);
        android.app.AlertDialog dialog = builder.create();
        dialog.setCancelable(false);
        dialog.getWindow().setBackgroundDrawable(ContextCompat.getDrawable(requireContext(), R.drawable.rounded_dialog_bg));
        // Apply rounded corners background
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(ContextCompat.getDrawable(requireContext(), R.drawable.rounded_dialog_bg));
        }
        dialog.show();

        // Get views
        com.google.android.material.textfield.TextInputEditText currentPassMet = dialogView.findViewById(R.id.currentPass_met);
        com.google.android.material.textfield.TextInputEditText newPasswordMet = dialogView.findViewById(R.id.newPassword_met);
        com.google.android.material.textfield.TextInputEditText confirmPassMet = dialogView.findViewById(R.id.confirmPass_met);
        Button confirmBtn = dialogView.findViewById(R.id.confirmBtn);
        Button cancelBtn = dialogView.findViewById(R.id.cancelBtn);

        confirmBtn.setOnClickListener(v -> {
            String currentPass = currentPassMet.getText() != null ? currentPassMet.getText().toString().trim() : "";
            String newPass = newPasswordMet.getText() != null ? newPasswordMet.getText().toString().trim() : "";
            String confirmPass = confirmPassMet.getText() != null ? confirmPassMet.getText().toString().trim() : "";

            if (currentPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
                Toast.makeText(requireContext(), "All fields are required", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!newPass.equals(confirmPass)) {
                Toast.makeText(requireContext(), "New passwords do not match", Toast.LENGTH_SHORT).show();
                return;
            }
            if (newPass.length() < 6) {
                Toast.makeText(requireContext(), "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
                return;
            }
            // Call API
            String token = sessionManager.getToken();
            if (token == null || token.isEmpty()) {
                Toast.makeText(requireContext(), "Session expired. Please login again.", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
                clearLocalDataAndRedirect();
                return;
            }
            String bearerToken = "Bearer " + token;
            Call<LogoutResponse> call = apiService.changePassword(bearerToken, currentPass, newPass);
            confirmBtn.setEnabled(false);
            call.enqueue(new Callback<LogoutResponse>() {
                @Override
                public void onResponse(Call<LogoutResponse> call, Response<LogoutResponse> response) {
                    confirmBtn.setEnabled(true);
                    if (response.isSuccessful() && response.body() != null) {
                        LogoutResponse resp = response.body();
                        if (resp.getStatus() != null && resp.getStatus().equalsIgnoreCase("success")) {
                            Toast.makeText(requireContext(), "Password changed successfully. Please login again.", Toast.LENGTH_LONG).show();
                            dialog.dismiss();
                            clearLocalDataAndRedirect();
                        } else {
                            Toast.makeText(requireContext(), resp.getMessage() != null ? resp.getMessage() : "Failed to change password", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(requireContext(), "Failed to change password. Please try again.", Toast.LENGTH_SHORT).show();
                    }
                }
                @Override
                public void onFailure(Call<LogoutResponse> call, Throwable t) {
                    confirmBtn.setEnabled(true);
                    Toast.makeText(requireContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        cancelBtn.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void showUserPermissions() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_user_permissions, null);
        builder.setView(dialogView);
        AlertDialog dialog = builder.create();
        dialog.setCancelable(true);
        dialog.getWindow().setBackgroundDrawable(ContextCompat.getDrawable(requireContext(), R.drawable.rounded_dialog_bg));
        // Apply rounded corners background
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(ContextCompat.getDrawable(requireContext(), R.drawable.rounded_dialog_bg));
        }
        dialog.show();

        // Get views
        TextView permissionsText = dialogView.findViewById(R.id.permissionsText);
        Button closeBtn = dialogView.findViewById(R.id.closeBtn);

        // Get user type and permissions
        String userType = sessionManager.getUserTypeString();
        Set<String> permissions = sessionManager.getAllPermissions();
        
        // Direct check of SharedPreferences to bypass developer mode
        Set<String> directPermissions = requireActivity()
                .getSharedPreferences("FulgaziPilotPrefs", 0)
                .getStringSet("user_permissions", new HashSet<>());
        
        android.util.Log.d("ProfileFragment", "User type: " + userType);
        android.util.Log.d("ProfileFragment", "User permissions count: " + (permissions != null ? permissions.size() : 0));
        android.util.Log.d("ProfileFragment", "Direct permissions count: " + (directPermissions != null ? directPermissions.size() : 0));
        android.util.Log.d("ProfileFragment", "Session persistence enabled: " + sessionManager.isSessionPersistenceEnabled());
        android.util.Log.d("ProfileFragment", "Developer mode: " + (sessionManager.getAllPermissions().contains("*") ? "true" : "false"));
        
        if (permissions != null) {
            for (String permission : permissions) {
                android.util.Log.d("ProfileFragment", "Permission: " + permission);
            }
        } else {
            android.util.Log.d("ProfileFragment", "Permissions is null");
        }
        
        if (directPermissions != null) {
            for (String permission : directPermissions) {
                android.util.Log.d("ProfileFragment", "Direct Permission: " + permission);
            }
        } else {
            android.util.Log.d("ProfileFragment", "Direct permissions is null");
        }
        
        // Build the display text
        StringBuilder displayText = new StringBuilder();
        displayText.append("User Type: ").append(userType).append("\n\n");
        
        // Always use direct permissions to show actual stored permissions
        if (directPermissions != null && !directPermissions.isEmpty()) {
            displayText.append("Your Permissions:\n");
            for (String permission : directPermissions) {
                displayText.append("• ").append(permission).append("\n");
            }
        } else if (permissions != null && !permissions.isEmpty() && !permissions.contains("*")) {
            displayText.append("Your Permissions:\n");
            for (String permission : permissions) {
                displayText.append("• ").append(permission).append("\n");
            }
        } else {
            displayText.append("Permissions: All permissions (Admin mode or no specific permissions assigned)");
        }
        
        permissionsText.setText(displayText.toString());

        closeBtn.setOnClickListener(v -> dialog.dismiss());
    }
}
