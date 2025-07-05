package com.innovationIT.fulgazipilotassociation.role_assign;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.RetroficClient;
import com.innovationIT.fulgazipilotassociation.activity.Make_Committee;
import com.innovationIT.fulgazipilotassociation.adapter.MemberAdapter;
import com.innovationIT.fulgazipilotassociation.adapter.Role_list_adapter;
import com.innovationIT.fulgazipilotassociation.api.ApiService;
import com.innovationIT.fulgazipilotassociation.classess.member_list;
import com.innovationIT.fulgazipilotassociation.model.role_list.Datum;
import com.innovationIT.fulgazipilotassociation.model.role_list.RoleListResponse;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Role_List extends AppCompatActivity {

    ApiService apiService;
    TextInputEditText search;
    private List<Datum> Role_List = new ArrayList<>();
    RecyclerView recyclerView;
    Role_list_adapter adapter;
    ExtendedFloatingActionButton fabAddRole;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_role_list);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        // Initialize RecyclerView first
        initializeRecyclerView();
        
        // Fetch initial data
        fetchAssignedRoleList("");
        
        // Setup search functionality
        search = findViewById(R.id.etSearchMember);
        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // Not needed
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Not needed
            }

            @Override
            public void afterTextChanged(Editable s) {
                String query = s.toString().trim();
                if(query.isEmpty()){
                    fetchAssignedRoleList("");
                } else {
                    fetchAssignedRoleList(query);
                }
            }
        });
        
        // Setup FAB
        fabAddRole = findViewById(R.id.fabAddRole);
        fabAddRole.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // TODO: Navigate to add role activity
                Toast.makeText(Role_List.this, "Add new role", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void initializeRecyclerView() {
        recyclerView = findViewById(R.id.roleList_rv);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        // Initialize adapter with empty list
        adapter = new Role_list_adapter(this, Role_List);
        recyclerView.setAdapter(adapter);
    }

    private void fetchAssignedRoleList(String search) {
        apiService = RetroficClient.getRetrofit().create(ApiService.class);
        apiService.fetchAssignedRole(search).enqueue(new Callback<RoleListResponse>() {
            @Override
            public void onResponse(Call<RoleListResponse> call, Response<RoleListResponse> response) {
                if(response.isSuccessful() && response.code() == 200){
                    RoleListResponse roleListResponse = response.body();
                    if (roleListResponse != null && roleListResponse.getData() != null) {
                        Role_List.clear();
                        Role_List.addAll(roleListResponse.getData().getData());
                        
                        // Update adapter with new data
                        adapter.updateData(Role_List);
                        
                        Toast.makeText(Role_List.this, roleListResponse.getStatus(), Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(Role_List.this, "No data available", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(Role_List.this, "Error: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<RoleListResponse> call, Throwable t) {
                Toast.makeText(Role_List.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}