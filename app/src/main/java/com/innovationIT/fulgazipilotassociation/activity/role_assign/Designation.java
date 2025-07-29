package com.innovationIT.fulgazipilotassociation.activity.role_assign;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.RetroficClient;
import com.innovationIT.fulgazipilotassociation.login.LogoutResponse;
import com.innovationIT.fulgazipilotassociation.utils.SessionManager;
import com.innovationIT.fulgazipilotassociation.adapter.role_assign.Designation_adapter;
import com.innovationIT.fulgazipilotassociation.api.ApiService;
import com.innovationIT.fulgazipilotassociation.model.role_assign.designation.Datum;
import com.innovationIT.fulgazipilotassociation.model.role_assign.designation.DesignationResponse;

import java.util.ArrayList;
import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Designation extends AppCompatActivity {
    private ApiService apiService;
    private List<Datum> designationList = new ArrayList<>();
    private Designation_adapter adapter;
    private SessionManager sessionManager;
    private ExtendedFloatingActionButton fabAdd;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_designation);

        sessionManager = new SessionManager(this);
        fabAdd = findViewById(R.id.fabAdd);
        fabAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Show popup dialog for new designation
                android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(Designation.this);
                builder.setTitle("Add New Designation");
                View dialogView = getLayoutInflater().inflate(R.layout.item_new_designation, null);
                builder.setView(dialogView);

                android.widget.EditText designationEt = dialogView.findViewById(R.id.designation_et);
                android.widget.AutoCompleteTextView yearEt = dialogView.findViewById(R.id.year_et);
                com.google.android.material.button.MaterialButton btnSubmit = dialogView.findViewById(R.id.btnSubmit);

                // Populate year dropdown (2025 to current year + 10)
                java.util.ArrayList<String> years = new java.util.ArrayList<>();
                int startYear = 2025;
                int endYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR) + 10;
                for (int y = startYear; y <= endYear; y++) {
                    years.add(String.valueOf(y));
                }
                android.widget.ArrayAdapter<String> yearAdapter = new android.widget.ArrayAdapter<>(Designation.this, android.R.layout.simple_dropdown_item_1line, years);
                yearEt.setAdapter(yearAdapter);

                android.app.AlertDialog dialog = builder.create();

                btnSubmit.setOnClickListener(view -> {
                    String name = designationEt.getText().toString().trim();
                    String yearStr = yearEt.getText().toString().trim();
                    int year = 0;
                    try { year = Integer.parseInt(yearStr); } catch (Exception e) {}
                    if (name.isEmpty() || year == 0) {
                        Toast.makeText(Designation.this, "Name and year required", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    // Call API to create new designation
                    String rawToken = sessionManager.getToken();
                    String token = rawToken != null && !rawToken.isEmpty() ? (rawToken.startsWith("Bearer ") ? rawToken : "Bearer " + rawToken) : "";
                    ApiService apiService = RetroficClient.getRetrofit().create(ApiService.class);
                    apiService.newDesignation(token, name, year)
                        .enqueue(new retrofit2.Callback<LogoutResponse>() {
                            @Override
                            public void onResponse(retrofit2.Call<LogoutResponse> call, retrofit2.Response<LogoutResponse> response) {
                                if (response.isSuccessful() && response.body() != null && "success".equalsIgnoreCase(response.body().getStatus())) {
                                    Toast.makeText(Designation.this, "Designation created", Toast.LENGTH_SHORT).show();
                                    dialog.dismiss();
                                    fetchDesignation();
                                } else if (response.body() != null) {
                                    Toast.makeText(Designation.this, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                                } else {
                                    Toast.makeText(Designation.this, "Failed to create designation", Toast.LENGTH_SHORT).show();
                                }
                            }
                            @Override
                            public void onFailure(retrofit2.Call<LogoutResponse> call, Throwable t) {
                                Toast.makeText(Designation.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        });
                });
                dialog.show();
            }
        });

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());


        fetchDesignation();
        setRecycler();
    }

    private void fetchDesignation() {
        String rawToken = sessionManager.getToken();
        String token;

        if (rawToken != null && !rawToken.trim().isEmpty()) {
            token = rawToken.startsWith("Bearer ") ? rawToken : "Bearer " + rawToken;
            Log.d("TOKEN", "Token passed: " + token);
        } else {
            Toast.makeText(this, "Token is missing. Please log in again.", Toast.LENGTH_LONG).show();
            Log.e("TOKEN", "Token is null or empty");
            return;
        }

        apiService = RetroficClient.getRetrofit().create(ApiService.class);
        apiService.fetchDesignations(token).enqueue(new Callback<DesignationResponse>() {
            @Override
            public void onResponse(Call<DesignationResponse> call, Response<DesignationResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    designationList.clear();
                    designationList.addAll(response.body().getData());
                    if (adapter != null) adapter.notifyDataSetChanged();
                    Toast.makeText(Designation.this, "Success", Toast.LENGTH_SHORT).show();
                } else {
                    Log.e("API_ERROR", "API Error: " + response.code());
                    Toast.makeText(Designation.this, "You don't have permission" + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<DesignationResponse> call, Throwable t) {
                Log.e("API_ERROR", "Error: " + t.getMessage(), t);
                Toast.makeText(Designation.this, "Unwanted Error occurred.", Toast.LENGTH_SHORT).show();
            }
        });
    }


    private void setRecycler() {
        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new Designation_adapter(this, designationList);
        recyclerView.setAdapter(adapter);
    }

}