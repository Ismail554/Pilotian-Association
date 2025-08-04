package com.innovationIT.fulgazipilotassociation.committee;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;
import android.widget.AutoCompleteTextView;
import android.widget.ArrayAdapter;
import java.util.ArrayList;
import java.util.List;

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
import com.innovationIT.fulgazipilotassociation.util.SimpleDropdownAdapter;

public class StoreCommittee extends AppCompatActivity {
    private EditText etName, etPhone, etDesignationId, etYear, etFacebookUrl, etInstagramUrl, etTwitterUrl;
    private ApiService apiService;
    private AutoCompleteTextView spinnerDesignation, spinnerYear;
    private List<Integer> designationIds = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_make_committee);

        etName = findViewById(R.id.name_et);
        etPhone = findViewById(R.id.phone);
        etFacebookUrl = findViewById(R.id.etFacebookUrl);
        etInstagramUrl = findViewById(R.id.etInstagramUrl);
        etTwitterUrl = findViewById(R.id.etTwitterUrl);
        spinnerDesignation = findViewById(R.id.spinnerDesignation);
        spinnerYear = findViewById(R.id.etYear);
        setupYearSpinner();

        apiService = RetroficClient.getRetrofit().create(ApiService.class);
        fetchDesignations();

        // Get data from intent
        String name = getIntent().getStringExtra("name");
        String phone = getIntent().getStringExtra("phone");
        int memberId = getIntent().getIntExtra("member_id", -1);
        if (name != null) etName.setText(name);
        if (phone != null) etPhone.setText(phone);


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
                    SimpleDropdownAdapter adapter = new SimpleDropdownAdapter(StoreCommittee.this, R.layout.simple_dropdown_item, names);
                    spinnerDesignation.setAdapter(adapter);
                }
            }
            @Override
            public void onFailure(Call<com.innovationIT.fulgazipilotassociation.model.role_assign.designation.DesignationResponse> call, Throwable t) {
                Toast.makeText(StoreCommittee.this, "Failed to load designations", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupYearSpinner() {
        List<String> years = new ArrayList<>();
        for (int y = 2025; y <= 2035; y++) {
            years.add(String.valueOf(y));
        }
        SimpleDropdownAdapter adapter = new SimpleDropdownAdapter(this, R.layout.simple_dropdown_item, years);
        spinnerYear.setAdapter(adapter);
    }

    private void storeCommittee(int memberId) {
        // Collect all required fields
        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        // ... collect other fields as needed ...

        String selectedDesignationName = spinnerDesignation.getText().toString();
        int designationPosition = ((ArrayAdapter<String>) spinnerDesignation.getAdapter()).getPosition(selectedDesignationName);
        int selectedDesignationId = designationPosition >= 0 ? designationIds.get(designationPosition) : -1;
        RequestBody designationId = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(selectedDesignationId));
        String selectedYear = spinnerYear.getText().toString();
        RequestBody year = RequestBody.create(MediaType.parse("text/plain"), selectedYear);
        RequestBody facebookUrl = RequestBody.create(MediaType.parse("text/plain"), "");
        RequestBody instagramUrl = RequestBody.create(MediaType.parse("text/plain"), "");
        RequestBody twitterUrl = RequestBody.create(MediaType.parse("text/plain"), "");

        SessionManager sessionManager = new SessionManager(this);
        String token = sessionManager.getToken();

        RequestBody memberID = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(memberId));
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