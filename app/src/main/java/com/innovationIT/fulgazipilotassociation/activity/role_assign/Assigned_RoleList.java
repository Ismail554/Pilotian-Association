package com.innovationIT.fulgazipilotassociation.activity.role_assign;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.innovationIT.fulgazipilotassociation.R;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.innovationIT.fulgazipilotassociation.RetroficClient;
import com.innovationIT.fulgazipilotassociation.adapter.role_assign.AssignedRole_adapter;
import com.innovationIT.fulgazipilotassociation.model.role_assign.AssigedRoleListResponse;
import com.innovationIT.fulgazipilotassociation.api.ApiService;
import com.innovationIT.fulgazipilotassociation.utils.SessionManager;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import android.view.View;
import com.google.android.material.button.MaterialButton;
import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.widget.ArrayAdapter;

import com.innovationIT.fulgazipilotassociation.model.role_list.RoleListResponse;
import com.innovationIT.fulgazipilotassociation.login.LogoutResponse;
import okhttp3.RequestBody;
import okhttp3.MediaType;
import androidx.constraintlayout.widget.ConstraintLayout;
import com.innovationIT.fulgazipilotassociation.util.DropdownAdapter;
import com.innovationIT.fulgazipilotassociation.util.SimpleDropdownAdapter;
import com.innovationIT.fulgazipilotassociation.user_dropdown.Datum;

public class Assigned_RoleList extends AppCompatActivity {
    private RecyclerView recyclerView;
    private AssignedRole_adapter adapter;
    private List<com.innovationIT.fulgazipilotassociation.model.role_assign.Datum> assignedRoleList = new ArrayList<>();
    private ApiService apiService;
    private SessionManager sessionManager;
    private SwipeRefreshLayout swipeRefreshLayout;
    private EditText editTextSearch;
    private String currentSearchTerm = "";
    private ConstraintLayout searchBarContainer;
    private MaterialButton userInitial;
    
    // Variables for user dropdown
    private List<com.innovationIT.fulgazipilotassociation.user_dropdown.Datum> userDataList = new ArrayList<>();
    private Integer selectedUserId = null;
    private String selectedUserName = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_assigned_role_list);

        recyclerView = findViewById(R.id.recyclerViewAssignedRoles);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AssignedRole_adapter(this, assignedRoleList);
        recyclerView.setAdapter(adapter);

        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        editTextSearch = findViewById(R.id.editTextSearch);
        searchBarContainer = findViewById(R.id.searchBarContainer);
        userInitial = findViewById(R.id.userInitial);

        sessionManager = new SessionManager(this);
        // Use the shared Retrofit client
        apiService = RetroficClient.getRetrofit().create(ApiService.class);

        // Initial load
        fetchAssignedRoles("");

        // Live search with TextWatcher
        editTextSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentSearchTerm = s.toString();
                fetchAssignedRoles(currentSearchTerm);
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Refresh functionality
        swipeRefreshLayout.setOnRefreshListener(() -> fetchAssignedRoles(currentSearchTerm));

        // Assign button click (now userInitial)
        userInitial.setOnClickListener(v -> {
            View dialogView = LayoutInflater.from(this).inflate(R.layout.item_assign_to_user, null);
            AutoCompleteTextView userSpinner = dialogView.findViewById(R.id.user_tv);
            AutoCompleteTextView roleSpinner = dialogView.findViewById(R.id.role_tv);
            MaterialButton assignBtn = dialogView.findViewById(R.id.make_committee);

            AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Assign Role to User")
                .setView(dialogView)
                .setNegativeButton("Cancel", null)
                .create();

            // Reset selection when dialog opens
            selectedUserId = null;
            selectedUserName = null;

            // Prepare lists to map names to IDs
            List<String> roleNames = new ArrayList<>();
            String token = "Bearer " + sessionManager.getToken();

            // Configure AutoCompleteTextView for dropdown functionality
            roleSpinner.setFocusable(false);
            roleSpinner.setFocusableInTouchMode(false);
            roleSpinner.setInputType(android.text.InputType.TYPE_NULL);
            userSpinner.setFocusable(false);
            userSpinner.setFocusableInTouchMode(false);
            userSpinner.setInputType(android.text.InputType.TYPE_NULL);

            // Fetch roles
            apiService.fetchRoles(token, "").enqueue(new Callback<RoleListResponse>() {
                @Override
                public void onResponse(Call<RoleListResponse> call, Response<RoleListResponse> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                        for (com.innovationIT.fulgazipilotassociation.model.role_list.Datum d : response.body().getData().getData()) {
                            roleNames.add(d.getName());
                        }
                        // Use custom DropdownAdapter for simple styling (roles don't have images)
                        SimpleDropdownAdapter roleAdapter = new SimpleDropdownAdapter(Assigned_RoleList.this, R.layout.simple_dropdown_item, roleNames);
                        roleSpinner.setAdapter(roleAdapter);
                        
                        android.util.Log.d("Assigned_RoleList", "Role dropdown setup with " + roleNames.size() + " roles");
                        
                        // Set threshold to show dropdown on any character
                        roleSpinner.setThreshold(1);
                        
                        // Add click listener to show dropdown
                        roleSpinner.setOnClickListener(v -> {
                            roleSpinner.showDropDown();
                            roleSpinner.requestFocus();
                        });
                        
                        // Add text change listener for better dropdown behavior
                        roleSpinner.addTextChangedListener(new TextWatcher() {
                            @Override
                            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                            @Override
                            public void onTextChanged(CharSequence s, int start, int before, int count) {
                                if (s.length() > 0) {
                                    roleSpinner.showDropDown();
                                }
                            }
                            @Override
                            public void afterTextChanged(Editable s) {}
                        });
                    }
                }
                @Override public void onFailure(Call<RoleListResponse> call, Throwable t) {
                    Toast.makeText(Assigned_RoleList.this, "Failed to load roles: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });

            // Fetch users
            apiService.UserDropdown().enqueue(new Callback<com.innovationIT.fulgazipilotassociation.user_dropdown.UserDropdownResponse>() {
                @Override
                public void onResponse(Call<com.innovationIT.fulgazipilotassociation.user_dropdown.UserDropdownResponse> call, Response<com.innovationIT.fulgazipilotassociation.user_dropdown.UserDropdownResponse> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                        List<com.innovationIT.fulgazipilotassociation.user_dropdown.Datum> userData = response.body().getData();
                        
                        // Store the user data for later use
                        userDataList.clear();
                        userDataList.addAll(userData);
                        
                        // Use custom DropdownAdapter with detailed layout
                        DropdownAdapter userAdapter = new DropdownAdapter(Assigned_RoleList.this, R.layout.dropdown_item, userData);
                        userSpinner.setAdapter(userAdapter);
                        
                        android.util.Log.d("Assigned_RoleList", "User dropdown setup with " + userData.size() + " users");
                        
                        // Configure dropdown behavior
                        userSpinner.setThreshold(1);
                        userSpinner.setDropDownHeight(400); // Set dropdown height
                        
                        // Add item click listener to handle selection properly
                        userSpinner.setOnItemClickListener((parent, view, position, id) -> {
                            com.innovationIT.fulgazipilotassociation.user_dropdown.Datum selectedUser = userData.get(position);
                            userSpinner.setText(selectedUser.getName(), false);
                            selectedUserId = selectedUser.getId();
                            selectedUserName = selectedUser.getName();
                            android.util.Log.d("Assigned_RoleList", "Selected user: " + selectedUserName + " (ID: " + selectedUserId + ")");
                            
                            // Show a brief toast to confirm selection
                            Toast.makeText(Assigned_RoleList.this, "Selected: " + selectedUserName, Toast.LENGTH_SHORT).show();
                        });
                        
                        // Add click listener to show dropdown
                        userSpinner.setOnClickListener(v -> {
                            userSpinner.showDropDown();
                            userSpinner.requestFocus();
                        });
                        
                        // Add focus change listener to show dropdown when focused
                        userSpinner.setOnFocusChangeListener((v, hasFocus) -> {
                            if (hasFocus) {
                                userSpinner.showDropDown();
                            }
                        });
                        
                        // Add text change listener for better dropdown behavior
                        userSpinner.addTextChangedListener(new TextWatcher() {
                            @Override
                            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                            @Override
                            public void onTextChanged(CharSequence s, int start, int before, int count) {
                                if (s.length() > 0) {
                                    userSpinner.showDropDown();
                                }
                            }
                            @Override
                            public void afterTextChanged(Editable s) {}
                        });
                    }
                }
                @Override public void onFailure(Call<com.innovationIT.fulgazipilotassociation.user_dropdown.UserDropdownResponse> call, Throwable t) {
                    Toast.makeText(Assigned_RoleList.this, "Failed to load users: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });

            assignBtn.setOnClickListener(btn -> {
                // Check if a user is selected
                if (selectedUserId == null || selectedUserName == null) {
                    Toast.makeText(this, "Please select a user", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                // Check if role is selected (optional)
                String selectedRoleText = roleSpinner.getText().toString();
                int rolePosition = roleNames.indexOf(selectedRoleText);
                
                if (rolePosition >= 0) {
                    // Role is selected, send role name
                    String roleName = roleNames.get(rolePosition);
                    new AlertDialog.Builder(this)
                        .setTitle("Confirm Assignment")
                        .setMessage("Assign role '" + roleName + "' to user '" + selectedUserName + "'?")
                        .setPositiveButton("Yes", (d, w) -> {
                            List<String> roles = new ArrayList<>();
                            roles.add(roleName); // send role name, not ID
                            apiService.assignToUser(token, selectedUserId, roles).enqueue(new Callback<LogoutResponse>() {
                                @Override
                                public void onResponse(Call<LogoutResponse> call, Response<LogoutResponse> response) {
                                    if (response.isSuccessful()) {
                                        Toast.makeText(Assigned_RoleList.this, "Role assigned successfully", Toast.LENGTH_SHORT).show();
                                        dialog.dismiss();
                                        fetchAssignedRoles(currentSearchTerm); // Refresh the list
                                    } else {
                                        Toast.makeText(Assigned_RoleList.this, "Failed to assign role", Toast.LENGTH_SHORT).show();
                                    }
                                }
                                @Override public void onFailure(Call<LogoutResponse> call, Throwable t) {
                                    Toast.makeText(Assigned_RoleList.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                                }
                            });
                        })
                        .setNegativeButton("No", null)
                        .show();
                } else {
                    // No role selected - just assign user without role
                    new AlertDialog.Builder(this)
                        .setTitle("Confirm Assignment")
                        .setMessage("Assign user '" + selectedUserName + "' without any role?")
                        .setPositiveButton("Yes", (d, w) -> {
                            List<String> roles = new ArrayList<>();
                            apiService.assignToUser(token, selectedUserId, roles).enqueue(new Callback<LogoutResponse>() {
                                @Override
                                public void onResponse(Call<LogoutResponse> call, Response<LogoutResponse> response) {
                                    if (response.isSuccessful()) {
                                        Toast.makeText(Assigned_RoleList.this, "User assigned successfully", Toast.LENGTH_SHORT).show();
                                        dialog.dismiss();
                                        fetchAssignedRoles(currentSearchTerm); // Refresh the list
                                    } else {
                                        Toast.makeText(Assigned_RoleList.this, "Failed to assign user", Toast.LENGTH_SHORT).show();
                                    }
                                }
                                @Override public void onFailure(Call<LogoutResponse> call, Throwable t) {
                                    Toast.makeText(Assigned_RoleList.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                                }
                            });
                        })
                        .setNegativeButton("No", null)
                        .show();
                }
            });

            dialog.show();
        });
    }

    private void fetchAssignedRoles(String search) {
        swipeRefreshLayout.setRefreshing(true);
        String token = "Bearer " + sessionManager.getToken();
        apiService = RetroficClient.getRetrofit().create(ApiService.class);
        Call<AssigedRoleListResponse> call = apiService.fetchAssignedRole(token, search);
        call.enqueue(new Callback<AssigedRoleListResponse>() {
            @Override
            public void onResponse(Call<AssigedRoleListResponse> call, Response<AssigedRoleListResponse> response) {
                swipeRefreshLayout.setRefreshing(false);
                assignedRoleList.clear();
                if (response.isSuccessful() && response.body() != null &&
                        response.body().getData() != null &&
                        response.body().getData().getData() != null) {
                    assignedRoleList.addAll(response.body().getData().getData());
                    adapter.notifyDataSetChanged();
                } else {
                    Toast.makeText(Assigned_RoleList.this, "Failed to fetch assigned roles", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<AssigedRoleListResponse> call, Throwable t) {
                swipeRefreshLayout.setRefreshing(false);
                Toast.makeText(Assigned_RoleList.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
