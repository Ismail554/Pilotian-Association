package com.innovationit.fulgazipilotassociation.activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;


import com.google.firebase.messaging.FirebaseMessaging;
import com.innovationit.fulgazipilotassociation.R;
import com.innovationit.fulgazipilotassociation.RetroficClient;
import com.innovationit.fulgazipilotassociation.utils.SessionManager;
import com.innovationit.fulgazipilotassociation.api.ApiService;
import com.innovationit.fulgazipilotassociation.login.LoginResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    EditText mobile_et, password_et;
    TextView sign_up_tv, forgot_password_tv;
    Button login_btn;

    ApiService apiService;
    public static String deviceToken = "";
    boolean isApiVerificationEnabled = true;

    SessionManager sessionManager;
    private static final boolean ENABLE_SESSION_PERSISTENCE = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);


        // Initialize SessionManager
        sessionManager = new SessionManager(this);

        // Initialize API
        apiService = RetroficClient.getRetrofit().create(ApiService.class);

        // Initialize Views
        mobile_et = findViewById(R.id.mobile_et);
        password_et = findViewById(R.id.password_et);
        sign_up_tv = findViewById(R.id.sign_up_tv);
        forgot_password_tv = findViewById(R.id.forgot_password_tv);
        login_btn = findViewById(R.id.login_btn);

        sign_up_tv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                startActivity(intent);
            }
        });

        // Get FCM Token
        FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(task -> {
                    if (!task.isSuccessful()) {
                        Log.w("FCM", "Fetching FCM registration token failed", task.getException());
                        return;
                    }
                    deviceToken = task.getResult();
                    Log.d("FCM Token", deviceToken);
                });

        // Login Button Click
        login_btn.setOnClickListener(v -> {
            String phone = mobile_et.getText().toString().trim();
            String password = password_et.getText().toString().trim();

            if (phone.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Phone or password is empty", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!isApiVerificationEnabled) {
                Toast.makeText(this, "Login skipped (dev mode)", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
                return;
            }

            if (deviceToken.isEmpty()) {
                Toast.makeText(this, "Device token not available yet. Try again.", Toast.LENGTH_SHORT).show();
                return;
            }

            loginUser(phone, password, deviceToken);
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    public void loginUser(String phone, String password, String deviceToken) {
        Call<LoginResponse> call = apiService.loginUser(phone, password, deviceToken);
        call.enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    LoginResponse loginResponse = response.body();
                    if (response.code() == 200) {
                        // Save login session with only mobile and password
                        sessionManager.setLogin(true);
                        sessionManager.saveLoginCredentials(phone, password);
                        sessionManager.saveToken(loginResponse.getAccessToken());

                        // Save user type
                        int userType = loginResponse.getUserType();
                        String userTypeMessage = "Login Success!"; // Default message

                        if (userType >= 1 && userType <= 3) {
                            sessionManager.saveUserType(userType);

                            // Show user type specific message
                            switch (userType) {
                                case 1:
                                    userTypeMessage = "Welcome Admin!";
                                    break;
                                case 2:
                                    userTypeMessage = "Welcome Committee Member!";
                                    break;
                                case 3:
                                    userTypeMessage = "Welcome Member!";
                                    break;
                            }
                        }

                        // Save user permissions
                        if (loginResponse.getPermissions() != null) {
                            sessionManager.savePermissions(loginResponse.getPermissions());
                            Log.d("Permissions", "Saved " + loginResponse.getPermissions().size() + " permissions");
                        } else {
                            Log.w("Permissions", "No permissions received from server");
                        }

                        Toast.makeText(LoginActivity.this, userTypeMessage, Toast.LENGTH_SHORT).show();

                        // Go to Dashboard
                        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    } else if (response.code() == 401 || response.code() == 422) {
                        Toast.makeText(LoginActivity.this, "Invalid credentials " + loginResponse.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(LoginActivity.this, "Please try again", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                Toast.makeText(LoginActivity.this, "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                Log.e("LoginError", t.toString());
            }
        });
    }
}
