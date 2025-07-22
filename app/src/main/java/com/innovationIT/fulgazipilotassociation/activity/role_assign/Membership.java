package com.innovationIT.fulgazipilotassociation.activity.role_assign;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.innovationIT.fulgazipilotassociation.model.role_assign.membership.Datum;
import com.innovationIT.fulgazipilotassociation.model.role_assign.membership.membershipResponse;
import com.innovationIT.fulgazipilotassociation.adapter.role_assign.Membership_adapter;
import com.innovationIT.fulgazipilotassociation.utils.SessionManager;

import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.api.ApiService;
import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.button.MaterialButton;

public class Membership extends AppCompatActivity {
    RecyclerView membership_rv;
    ApiService apiService;
    ExtendedFloatingActionButton addNew;
    Membership_adapter adapter;
    List<Datum> membershipList = new ArrayList<>();
    SwipeRefreshLayout swipeRefreshLayout;
    SessionManager sessionManager;
    

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_membership);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
        membership_rv = findViewById(R.id.membership_rv);
        swipeRefreshLayout = findViewById(R.id.swipeToRefresh);
        membership_rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new Membership_adapter(membershipList, this);
        membership_rv.setAdapter(adapter);
        sessionManager = new SessionManager(this);
        apiService = com.innovationIT.fulgazipilotassociation.RetroficClient.getRetrofit().create(ApiService.class);
        fetchMemberships();
        swipeRefreshLayout.setOnRefreshListener(() -> fetchMemberships());

        // FAB for adding membership
        findViewById(R.id.fabAddMembership).setOnClickListener(v -> showAddMembershipDialog());
    }

    private void fetchMemberships() {
        String token = sessionManager.getToken();
        apiService.fetchMembership("Bearer " + token).enqueue(new Callback<membershipResponse>() {
            @Override
            public void onResponse(Call<membershipResponse> call, Response<membershipResponse> response) {
                swipeRefreshLayout.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null) {
                    membershipList.clear();
                    membershipList.addAll(response.body().getData());
                    adapter.notifyDataSetChanged();
                } else {
                    Toast.makeText(Membership.this, "Failed to load memberships", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<membershipResponse> call, Throwable t) {
                swipeRefreshLayout.setRefreshing(false);
                Toast.makeText(Membership.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showAddMembershipDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(""); // Title is now in the layout
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_membership, null);
        builder.setView(dialogView);

        TextInputEditText etName = dialogView.findViewById(R.id.etMembershipName);
        TextInputEditText etBillAmount = dialogView.findViewById(R.id.etBillAmount);
        Spinner spinnerExpiry = dialogView.findViewById(R.id.spinnerExpiry);
        MaterialButton btnSubmit = dialogView.findViewById(R.id.btnSubmit);
        View closeButton = dialogView.findViewById(R.id.closeButton);

        // Populate spinner (1-10 years)
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item);
        for (int i = 1; i <= 10; i++) adapter.add(i + " year" + (i > 1 ? "s" : ""));
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerExpiry.setAdapter(adapter);

        AlertDialog dialog = builder.create();
        closeButton.setOnClickListener(v -> dialog.dismiss());

        btnSubmit.setOnClickListener(v -> {
            String name = etName.getText() != null ? etName.getText().toString().trim() : "";
            String billStr = etBillAmount.getText() != null ? etBillAmount.getText().toString().trim() : "";
            int expiry = spinnerExpiry.getSelectedItemPosition() + 1;
            if (name.isEmpty() || billStr.isEmpty()) {
                Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show();
                return;
            }
            int billAmount;
            try { billAmount = Integer.parseInt(billStr); } catch (NumberFormatException e) {
                Toast.makeText(this, "Bill amount must be a number", Toast.LENGTH_SHORT).show();
                return;
            }
            // Confirmation dialog
            new AlertDialog.Builder(this)
                .setTitle("Confirmation")
                .setMessage("Are you sure to Add new membership?")
                .setPositiveButton("Yes", (d, which) -> {
                    String token = sessionManager.getToken();
                    apiService.addMembership("Bearer " + token, name, billAmount, expiry).enqueue(new Callback<com.innovationIT.fulgazipilotassociation.login.LogoutResponse>() {
                        @Override
                        public void onResponse(Call<com.innovationIT.fulgazipilotassociation.login.LogoutResponse> call, Response<com.innovationIT.fulgazipilotassociation.login.LogoutResponse> response) {
                            if (response.isSuccessful() && response.body() != null && "success".equalsIgnoreCase(response.body().getStatus())) {
                                Toast.makeText(Membership.this, "Membership added", Toast.LENGTH_SHORT).show();
                                fetchMemberships();
                                dialog.dismiss();
                            } else {
                                Toast.makeText(Membership.this, "Failed to add membership", Toast.LENGTH_SHORT).show();
                            }
                        }
                        @Override
                        public void onFailure(Call<com.innovationIT.fulgazipilotassociation.login.LogoutResponse> call, Throwable t) {
                            Toast.makeText(Membership.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("No", (d, which) -> {/* do nothing, just dismiss */})
                .show();
        });
        dialog.show();
    }
}