package com.innovationit.fulgazipilotassociation.role_assign;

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
import com.innovationit.fulgazipilotassociation.R;
import com.innovationit.fulgazipilotassociation.RetroficClient;
import com.innovationit.fulgazipilotassociation.adapter.Role_list_adapter;
import com.innovationit.fulgazipilotassociation.api.ApiService;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import android.util.Log;
import com.google.gson.Gson;
import com.innovationit.fulgazipilotassociation.model.role_list.Datum;
import com.innovationit.fulgazipilotassociation.model.role_list.RoleListResponse;
import com.innovationit.fulgazipilotassociation.utils.SessionManager;

public class RoleList extends AppCompatActivity {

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
        fetchRoles("");

        fabAddRole = findViewById(R.id.fabAddRole);
        fabAddRole.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(RoleList.this, AddNew_Role.class);
                startActivity(intent);
            }
        });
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
                    fetchRoles("");
                } else {
                    fetchRoles(query);
                }
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh the role list when returning from update activity
        if (search != null) {
            String currentSearch = search.getText().toString().trim();
            fetchRoles(currentSearch);
        }
    }

    private void initializeRecyclerView() {
        recyclerView = findViewById(R.id.roleList_rv);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        // Initialize adapter with empty list
        adapter = new Role_list_adapter(this, Role_List);
        recyclerView.setAdapter(adapter);
    }

    private void fetchRoles(String search) {
        apiService = RetroficClient.getRetrofit().create(ApiService.class);
        String token = new SessionManager(this).getToken();
        if (token != null && !token.isEmpty() && !token.startsWith("Bearer ")) {
            token = "Bearer " + token;
        }
        apiService.fetchRoles(token, search).enqueue(new Callback<RoleListResponse>() {
            @Override
            public void onResponse(Call<RoleListResponse> call, Response<RoleListResponse> response) {
                Log.d("RoleListDebug", "API called, response code: " + response.code());
                if(response.isSuccessful() && response.code() == 200){
                    RoleListResponse RoleListResponse = response.body();
                    Log.d("RoleListDebug", "Response body: " + new Gson().toJson(RoleListResponse));
                    if (RoleListResponse != null && RoleListResponse.getData() != null) {
                        Role_List.clear();
                        if (RoleListResponse.getData().getData() != null) {
                            for (Datum d : RoleListResponse.getData().getData()) {
                                Role_List.add(d);
                            }
                        }
                        adapter.updateData(Role_List);
                        Toast.makeText(RoleList.this, RoleListResponse.getStatus(), Toast.LENGTH_SHORT).show();
                    } else {
                        Log.d("RoleListDebug", "No data in response");
                        Toast.makeText(RoleList.this, "No data available", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Log.d("RoleListDebug", "Error: " + response.code());
                    Toast.makeText(RoleList.this, "Error: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<RoleListResponse> call, Throwable t) {
                Log.d("RoleListDebug", "Network error: " + t.getMessage());
                Toast.makeText(RoleList.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}