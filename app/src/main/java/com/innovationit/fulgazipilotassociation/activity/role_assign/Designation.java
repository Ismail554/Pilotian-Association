package com.innovationit.fulgazipilotassociation.activity.role_assign;

import android.os.Bundle;
import android.text.Html;
import android.util.Log;
import android.view.View;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.innovationit.fulgazipilotassociation.R;
import com.innovationit.fulgazipilotassociation.RetroficClient;
import com.innovationit.fulgazipilotassociation.login.LogoutResponse;
import com.innovationit.fulgazipilotassociation.utils.SessionManager;
import com.innovationit.fulgazipilotassociation.adapter.role_assign.Designation_adapter;
import com.innovationit.fulgazipilotassociation.api.ApiService;
import com.innovationit.fulgazipilotassociation.model.role_assign.designation.Datum;
import com.innovationit.fulgazipilotassociation.model.role_assign.designation.DesignationResponse;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Designation extends AppCompatActivity {
    private ApiService apiService;
    private List<Datum> designationList = new ArrayList<>();
    private Designation_adapter adapter;
    private SessionManager sessionManager;
    private ExtendedFloatingActionButton fabAdd;
    private LinearLayout filterPanel, filterBtn;
    private AutoCompleteTextView yearPeriod;
    private RecyclerView recyclerView;
    private Button applyBtn;
    private List<com.innovationit.fulgazipilotassociation.model.desig_period.Datum> periods = new ArrayList<>();
    private int selectedfromYear;
    private int selectedtoYear;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_designation);

        // Initialize session and views
        sessionManager = new SessionManager(this);
        recyclerView = findViewById(R.id.recyclerView);
        filterPanel = findViewById(R.id.filterPanel);
        filterBtn = findViewById(R.id.filterButton);
        yearPeriod = findViewById(R.id.yearPeriod);
        applyBtn = findViewById(R.id.applyFilterBtn);
        fabAdd = findViewById(R.id.fabAdd);
        
        // Verify that yearPeriod view was found
        if (yearPeriod == null) {
            Log.e("Designation", "yearPeriod view not found in layout");
            Toast.makeText(this, "Error: Filter view not found", Toast.LENGTH_SHORT).show();
        }

        // Setup RecyclerView
        adapter = new Designation_adapter(this, designationList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // Initialize API service
        apiService = RetroficClient.getRetrofit().create(ApiService.class);
        
        // Setup period spinner after views are initialized
        setupPeriodSpinner();



        // Filter panel toggle
        filterBtn.setOnClickListener(v -> {
            if (filterPanel.getVisibility() == View.GONE) {
                filterPanel.setVisibility(View.VISIBLE);
                filterPanel.setTranslationY(-filterPanel.getHeight());
                filterPanel.animate().translationY(0).alpha(1).setDuration(250);
            } else {
                filterPanel.animate().alpha(0).setDuration(250).withEndAction(() ->
                        filterPanel.setVisibility(View.GONE));
            }
        });

        // Apply filter
        applyBtn.setOnClickListener(v -> {
            String fromStr = String.valueOf(selectedfromYear);
            String toStr = String.valueOf(selectedtoYear);

            if (fromStr.isEmpty() || toStr.isEmpty()) {
                Toast.makeText(this, "Please select a period", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                int start = Integer.parseInt(fromStr);
                int end = Integer.parseInt(toStr);
                fetchDesignation(start, end);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Invalid year format", Toast.LENGTH_SHORT).show();
            }
        });

        // Add new designation
        fabAdd.setOnClickListener(v -> showAddDesignationDialog());

        // Fetch all designations on start
        fetchDesignation(null, null);
    }

    private void setupPeriodSpinner() {
        fetchPeriods();
    }

    private void fetchPeriods() {
        String token = sessionManager.getToken();
        if (token == null || token.trim().isEmpty()) {
            Toast.makeText(this, "Token missing. Please log in again.", Toast.LENGTH_LONG).show();
            return;
        }
        String authToken = token.startsWith("Bearer ") ? token : "Bearer " + token;

        apiService.getPeriods(authToken).enqueue(new Callback<com.innovationit.fulgazipilotassociation.model.desig_period.DesignationResponse>() {
            @Override
            public void onResponse(Call<com.innovationit.fulgazipilotassociation.model.desig_period.DesignationResponse> call,
                                   Response<com.innovationit.fulgazipilotassociation.model.desig_period.DesignationResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    List<String> years = new ArrayList<>();
                    periods.clear();

                    for (com.innovationit.fulgazipilotassociation.model.desig_period.Datum period : response.body().getData()) {
                        years.add(period.getFromYear() + " - " + period.getToYear());
                        periods.add(period);
                    }

                    android.widget.ArrayAdapter<String> yearAdapter = new android.widget.ArrayAdapter<>(Designation.this,
                            android.R.layout.simple_dropdown_item_1line, years);
                    
                    // Check if yearPeriod is not null before setting adapter
                    if (yearPeriod != null) {
                        yearPeriod.setAdapter(yearAdapter);

                        // Capture user selection
                        yearPeriod.setOnItemClickListener((parent, view, position, id) -> {
                            com.innovationit.fulgazipilotassociation.model.desig_period.Datum selectedPeriod = periods.get(position);
                            selectedfromYear = Integer.parseInt(selectedPeriod.getFromYear());
                            selectedtoYear = Integer.parseInt(selectedPeriod.getToYear());
                        });
                    } else {
                        Log.e("Designation", "yearPeriod is null - view not found in layout");
                    }
                } else {
                    Toast.makeText(Designation.this, "Failed to load periods", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<com.innovationit.fulgazipilotassociation.model.desig_period.DesignationResponse> call, Throwable t) {
                Toast.makeText(Designation.this, "Failed to load periods: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showAddDesignationDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.item_new_designation, null);
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(this, R.style.CustomMaterialDialog)
                .setTitle(Html.fromHtml("<b>নতুন পদবী যুক্ত করুন।</b>"))
                .setView(dialogView);

        AlertDialog dialog = builder.create();

        android.widget.EditText designationEt = dialogView.findViewById(R.id.designation_et);
        AutoCompleteTextView from_yearET = dialogView.findViewById(R.id.from_year);
        AutoCompleteTextView to_yearET = dialogView.findViewById(R.id.to_year);
        com.google.android.material.button.MaterialButton btnSubmit = dialogView.findViewById(R.id.btnSubmit);

        // Populate year dropdown
        ArrayList<String> years = new ArrayList<>();
        int startYear = 2025;
        int endYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR) + 10;
        for (int y = startYear; y <= endYear; y++) {
            years.add(String.valueOf(y));
        }
        android.widget.ArrayAdapter<String> yearAdapter = new android.widget.ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, years);
        to_yearET.setAdapter(yearAdapter);
        from_yearET.setAdapter(yearAdapter);

        btnSubmit.setOnClickListener(view -> {
            String name = designationEt.getText().toString().trim();
            String fromYearStr = from_yearET.getText().toString().trim();
            String toYearStr = to_yearET.getText().toString().trim();

            if (name.isEmpty() || fromYearStr.isEmpty() || toYearStr.isEmpty()) {
                Toast.makeText(this, "নাম ও বছর নির্বাচন করুন", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                int fromYear = Integer.parseInt(fromYearStr);
                int toYear = Integer.parseInt(toYearStr);

                if (fromYear >= toYear) {
                    Toast.makeText(this, "শুরুর সাল শেষ সাল থেকে কম হবে।", Toast.LENGTH_SHORT).show();
                    return;
                }

                String rawToken = sessionManager.getToken();
                String token = (rawToken != null && !rawToken.isEmpty())
                        ? (rawToken.startsWith("Bearer ") ? rawToken : "Bearer " + rawToken)
                        : "";

                ApiService apiService = RetroficClient.getRetrofit().create(ApiService.class);
                apiService.newDesignation(token, name, fromYear, toYear)
                        .enqueue(new Callback<LogoutResponse>() {
                            @Override
                            public void onResponse(Call<LogoutResponse> call, Response<LogoutResponse> response) {
                                if (response.isSuccessful() && response.body() != null
                                        && "success".equalsIgnoreCase(response.body().getStatus())) {
                                    Toast.makeText(Designation.this, "নতুন পদবী যুক্ত হয়েছে।", Toast.LENGTH_SHORT).show();
                                    dialog.dismiss();
                                    fetchDesignation(null, null);
                                } else if (response.body() != null) {
                                    Toast.makeText(Designation.this, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                                } else if (response.code() == 409) {
                                    Toast.makeText(Designation.this, "ভিন্ন সাল নির্বাচন করুন", Toast.LENGTH_SHORT).show();
                                } else {
                                    Toast.makeText(Designation.this, "পদবী যুক্তিকরণ ব্যর্থ হয়েছে।", Toast.LENGTH_SHORT).show();
                                }
                            }

                            @Override
                            public void onFailure(Call<LogoutResponse> call, Throwable t) {
                                Toast.makeText(Designation.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        });

            } catch (NumberFormatException e) {
                Toast.makeText(this, "Invalid year format", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
    }

    private void fetchDesignation(Integer startYear, Integer endYear) {
        String rawToken = sessionManager.getToken();
        if (rawToken == null || rawToken.trim().isEmpty()) {
            Toast.makeText(this, "Token missing. Please log in again.", Toast.LENGTH_LONG).show();
            return;
        }
        String token = rawToken.startsWith("Bearer ") ? rawToken : "Bearer " + rawToken;

        apiService = RetroficClient.getRetrofit().create(ApiService.class);
        apiService.fetchDesignations(token, startYear, endYear).enqueue(new Callback<DesignationResponse>() {
            @Override
            public void onResponse(Call<DesignationResponse> call, Response<DesignationResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    designationList.clear();
                    designationList.addAll(response.body().getData());
                    adapter.notifyDataSetChanged();
                } else {
                    Log.e("API_ERROR", "API Error: " + response.code());
                    Toast.makeText(Designation.this, "API Error: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<DesignationResponse> call, Throwable t) {
                Log.e("API_ERROR", "Error: " + t.getMessage(), t);
                Toast.makeText(Designation.this, "No designation avaiable", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
