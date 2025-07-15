package com.innovationIT.fulgazipilotassociation.classess;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.widget.Toolbar;


import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.RetroficClient;
import com.innovationIT.fulgazipilotassociation.activity.Make_Committee;
import com.innovationIT.fulgazipilotassociation.activity.RegisterActivity;
import com.innovationIT.fulgazipilotassociation.activity.Waiting_memberList;
import com.innovationIT.fulgazipilotassociation.adapter.MemberAdapter;
import com.innovationIT.fulgazipilotassociation.api.ApiService;
import com.innovationIT.fulgazipilotassociation.member_model.Datum;
import com.innovationIT.fulgazipilotassociation.member_model.MemberResponse;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class member_list extends AppCompatActivity {
    private RecyclerView recyclerView;
    private MemberAdapter adapter;
    private List<Datum> memberList = new ArrayList<>();
    TextView mem_name_tv, memberUserID, mem_mobile_tv;
    ImageView profile_iv;
    EditText etSearchMember;
    TextWatcher textWatcher;
    ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_member_list);

        etSearchMember = findViewById(R.id.etSearchMember);

        // Add FAB click listener for registration
        FloatingActionButton fabAdd = findViewById(R.id.fabAdd);
        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(member_list.this, RegisterActivity.class);
            startActivity(intent);
        });

// Add a TextWatcher to the EditText (etSearchMember)
// This will monitor changes as the user types
        etSearchMember.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // This method is called just BEFORE the text is changed.

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // This method is called AS the text is changing (during typing).
                // ✅ Useful for real-time UI updates like character count or suggestions.

            }

            @Override
            public void afterTextChanged(Editable s) {
                // This method is called AFTER the text has been changed by the user.
                // It's the best place to act on final input (search/filter/etc.)

                // 1️⃣ Convert the input Editable to a normal trimmed String
                String queary = s.toString().trim();

                // 2️⃣ If the query is empty (nothing typed), show the full member list
                if (queary.isEmpty()) {
                    fetchMembarList(""); // Show all members when search box is empty
                } else {
                    // 3️⃣ If query is not empty, filter or search using the input
                    fetchMembarList(queary); // Show filtered list
                }

                // ✅ Why it's done here:
                // - Ensures search only triggers after typing finishes (or pauses)
                // - Allows real-time search while typing
            }
        });



        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Enable back button
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // show arrow
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }



        fetchMembarList("");

    }

    public void newRegistration(View view) {
        Intent intent;
        intent = new Intent(member_list.this, RegisterActivity.class);
        startActivity(intent);
    }

    public void fetchMembarList(String search){

        apiService = RetroficClient.getRetrofit().create(ApiService.class);
        apiService.fetchMembers(1,search).enqueue(new Callback<MemberResponse>() {
            @Override
            public void onResponse(Call<MemberResponse> call, Response<MemberResponse> response) {
                if(response.code()==200){
                    MemberResponse memberResponse = response.body();
                    memberList = memberResponse.getData().getData();
                    Toast.makeText(member_list.this, memberResponse.getStatus(), Toast.LENGTH_SHORT).show();
                    setRecycler();
                }
                else {
                    Toast.makeText(member_list.this, "Failed!", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<MemberResponse> call, Throwable t) {
                Toast.makeText(member_list.this, "Somethings went wrong.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setRecycler() {
        recyclerView = findViewById(R.id.rvMemberList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MemberAdapter(memberList, member_list.this, false, new MemberAdapter.OnMemberActionListener() {
            @Override
            public void onMakeCommittee(Datum member) {
                Intent intent = new Intent(member_list.this, Make_Committee.class);
                intent.putExtra("data", member);
                startActivity(intent);
            }
            @Override
            public void onUpdate(Datum member) {
                Intent intent = new Intent(member_list.this, com.innovationIT.fulgazipilotassociation.activity.EditMemberProfile.class);
                intent.putExtra("data", member);
                startActivity(intent);
            }
            @Override
            public void onDelete(Datum member) {
                // Use the delete logic from MemberAdapter
                new android.app.AlertDialog.Builder(member_list.this)
                    .setTitle("Delete Member")
                    .setMessage("Are you sure you want to delete this member?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        com.innovationIT.fulgazipilotassociation.utils.SessionManager sessionManager = new com.innovationIT.fulgazipilotassociation.utils.SessionManager(member_list.this);
                        String token = sessionManager.getToken();
                        com.innovationIT.fulgazipilotassociation.api.ApiService apiService =
                            com.innovationIT.fulgazipilotassociation.RetroficClient.getRetrofit().create(com.innovationIT.fulgazipilotassociation.api.ApiService.class);
                        apiService.deleteMember("Bearer " + token, member.getId())
                            .enqueue(new retrofit2.Callback<com.innovationIT.fulgazipilotassociation.login.LogoutResponse>() {
                                @Override
                                public void onResponse(retrofit2.Call<com.innovationIT.fulgazipilotassociation.login.LogoutResponse> call,
                                                       retrofit2.Response<com.innovationIT.fulgazipilotassociation.login.LogoutResponse> response) {
                                    if (response.isSuccessful() && response.body() != null && "success".equals(response.body().getStatus())) {
                                        memberList.remove(member);
                                        adapter.notifyDataSetChanged();
                                        android.widget.Toast.makeText(member_list.this, "Member deleted successfully", android.widget.Toast.LENGTH_SHORT).show();
                                    } else if (response.body() != null && response.body().getMessage() != null) {
                                        android.widget.Toast.makeText(member_list.this, response.body().getMessage(), android.widget.Toast.LENGTH_SHORT).show();
                                    } else {
                                        android.widget.Toast.makeText(member_list.this, "Failed to delete member", android.widget.Toast.LENGTH_SHORT).show();
                                    }
                                }
                                @Override
                                public void onFailure(retrofit2.Call<com.innovationIT.fulgazipilotassociation.login.LogoutResponse> call, Throwable t) {
                                    android.widget.Toast.makeText(member_list.this, "Error: " + t.getMessage(), android.widget.Toast.LENGTH_SHORT).show();
                                }
                            });
                    })
                    .setNegativeButton("No", null)
                    .show();
            }
        });
        recyclerView.setAdapter(adapter);
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed(); // or finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}