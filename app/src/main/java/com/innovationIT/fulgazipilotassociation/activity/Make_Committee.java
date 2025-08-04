package com.innovationIT.fulgazipilotassociation.activity;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;
import android.widget.AutoCompleteTextView;
import android.widget.ArrayAdapter;
import java.util.ArrayList;
import java.util.List;
import com.innovationIT.fulgazipilotassociation.util.SimpleDropdownAdapter;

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

public class Make_Committee extends AppCompatActivity {
    private EditText etNameEnglish, etMobileNumber;
    private ApiService apiService;
    private AutoCompleteTextView spinnerDesignation;
    private List<Integer> designationIds = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_make_committee);

        etNameEnglish = findViewById(R.id.name_et);
        etMobileNumber = findViewById(R.id.phone);
        spinnerDesignation = findViewById(R.id.spinnerDesignation);
        // ... initialize other fields as needed ...

        // Get data from intent
        String name = getIntent().getStringExtra("name");
        String phone = getIntent().getStringExtra("phone");
        int memberId = getIntent().getIntExtra("member_id", -1);
        if (name != null) etNameEnglish.setText(name);
        if (phone != null) etMobileNumber.setText(phone);

        apiService = RetroficClient.getRetrofit().create(ApiService.class);
        fetchDesignations();

        findViewById(R.id.btnSubmit).setOnClickListener(v -> storeCommittee(memberId));
    }

    private void fetchDesignations() {
        String token = new SessionManager(this).getToken();
        apiService.fetchDesignations("Bearer " + token).enqueue(new Callback<com.innovationIT.fulgazipilotassociation.model.role_assign.designation.DesignationResponse>() {
            @Override
            public void onResponse(Call<com.innovationIT.fulgazipilotassociation.model.role_assign.designation.DesignationResponse> call, Response<com.innovationIT.fulgazipilotassociation.model.role_assign.designation.DesignationResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    List<String> names = new ArrayList<>();
                    designationIds.clear();
                    for (com.innovationIT.fulgazipilotassociation.model.role_assign.designation.Datum d : response.body().getData()) {
                        names.add(d.getName());
                        designationIds.add(d.getId());
                    }
                    SimpleDropdownAdapter adapter = new SimpleDropdownAdapter(Make_Committee.this, R.layout.simple_dropdown_item, names);
                    spinnerDesignation.setAdapter(adapter);
                }
            }
            @Override
            public void onFailure(Call<com.innovationIT.fulgazipilotassociation.model.role_assign.designation.DesignationResponse> call, Throwable t) {
                Toast.makeText(Make_Committee.this, "Failed to load designations", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void storeCommittee(int memberId) {
        // Collect all required fields
        String name = etNameEnglish.getText().toString().trim();
        String phone = etMobileNumber.getText().toString().trim();
        // ... collect other fields as needed ...

        // Use the memberId from the intent
        RequestBody memberID = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(memberId));
        // Get selected designation ID from spinner
        String selectedDesignationName = spinnerDesignation.getText().toString();
        int designationPosition = ((ArrayAdapter<String>) spinnerDesignation.getAdapter()).getPosition(selectedDesignationName);
        int selectedDesignationId = designationPosition >= 0 && designationPosition < designationIds.size() ? designationIds.get(designationPosition) : -1;
        RequestBody designationId = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(selectedDesignationId));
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
                    Toast.makeText(Make_Committee.this, "Committee stored successfully", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(Make_Committee.this, "Failed: " + (response.body() != null ? response.body().getMessage() : "Unknown error"), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<LogoutResponse> call, Throwable t) {
                Toast.makeText(Make_Committee.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}