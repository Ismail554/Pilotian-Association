package com.innovationIT.fulgazipilotassociation.committee;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.api.ApiService;
import com.innovationIT.fulgazipilotassociation.RetroficClient;
import com.innovationIT.fulgazipilotassociation.login.LogoutResponse;
import com.innovationIT.fulgazipilotassociation.utils.SessionManager;
import okhttp3.MediaType;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StoreCommittee extends AppCompatActivity {
    private EditText etName, etPhone, etDesignationId, etYear, etFacebookUrl, etInstagramUrl, etTwitterUrl;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_make_committee);

        etName = findViewById(R.id.name_et);
        etPhone = findViewById(R.id.phone);
        etDesignationId = findViewById(R.id.etDesignationId);
        etYear = findViewById(R.id.etYear);
        etFacebookUrl = findViewById(R.id.etFacebookUrl);
        etInstagramUrl = findViewById(R.id.etInstagramUrl);
        etTwitterUrl = findViewById(R.id.etTwitterUrl);


        // Get data from intent
        String name = getIntent().getStringExtra("name");
        String phone = getIntent().getStringExtra("phone");
        int memberId = getIntent().getIntExtra("member_id", -1);
        if (name != null) etName.setText(name);
        if (phone != null) etPhone.setText(phone);

        apiService = RetroficClient.getRetrofit().create(ApiService.class);

        findViewById(R.id.btnSubmit).setOnClickListener(v -> storeCommittee(memberId));
    }

    private void storeCommittee(int memberId) {
        // Collect all required fields
        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        // ... collect other fields as needed ...

        // Example: Only required fields for demonstration
        RequestBody memberID = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(memberId));
        RequestBody designationId = RequestBody.create(MediaType.parse("text/plain"), "1"); // Replace with actual designation id
        RequestBody year = RequestBody.create(MediaType.parse("text/plain"), "2024");
        RequestBody facebookUrl = RequestBody.create(MediaType.parse("text/plain"), "");
        RequestBody instagramUrl = RequestBody.create(MediaType.parse("text/plain"), "");
        RequestBody twitterUrl = RequestBody.create(MediaType.parse("text/plain"), "");

        SessionManager sessionManager = new SessionManager(this);
        String token = sessionManager.getToken();

        apiService.storeCommittee(
            "Bearer " + token,
            memberID,
            designationId,
            year,
            facebookUrl,
            instagramUrl,
            twitterUrl
        ).enqueue(new Callback<LogoutResponse>() {
            @Override
            public void onResponse(Call<LogoutResponse> call, Response<LogoutResponse> response) {
                if (response.isSuccessful() && response.body() != null && "success".equals(response.body().getStatus())) {
                    Toast.makeText(StoreCommittee.this, "Committee stored successfully", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(StoreCommittee.this, "Failed: " + (response.body() != null ? response.body().getMessage() : "Unknown error"), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<LogoutResponse> call, Throwable t) {
                Toast.makeText(StoreCommittee.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}