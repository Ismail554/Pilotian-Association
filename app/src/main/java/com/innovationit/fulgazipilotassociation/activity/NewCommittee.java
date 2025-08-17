package com.innovationit.fulgazipilotassociation.activity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.innovationit.fulgazipilotassociation.R;
import com.innovationit.fulgazipilotassociation.RetroficClient;
import com.innovationit.fulgazipilotassociation.api.ApiService;
import com.innovationit.fulgazipilotassociation.committee.StoreCommittee;

import android.widget.EditText;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.innovationit.fulgazipilotassociation.adapter.MemberAdapter;
import com.innovationit.fulgazipilotassociation.member_model.Datum;
import com.innovationit.fulgazipilotassociation.member_model.MemberResponse;
import java.util.ArrayList;
import java.util.List;

public class NewCommittee extends AppCompatActivity {
    TextInputEditText name, phone, father, mother,email, presentAddress, permanetAddress, nid,dob, designation, education, fb, insta, twitter, password;
    ImageView profile;
    MaterialButton btnSelectPhoto, btnSubmit;
    AutoCompleteTextView gender, blood;
    // For image selection
    ActivityResultLauncher<Intent> pickImageLauncher;
    Uri selectedImageUri;
    private RecyclerView recyclerView;
    private MemberAdapter adapter;
    private List<Datum> memberList = new ArrayList<>();
    private EditText etSearchMember;
    ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_new_committee);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        recyclerView = findViewById(R.id.rvMemberList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        etSearchMember = findViewById(R.id.etSearchMember);
        apiService = RetroficClient.getRetrofit().create(ApiService.class);

        etSearchMember.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(android.text.Editable s) {
                fetchMemberList(s.toString().trim());
            }
        });

        fetchMemberList("");
    }

    private void fetchMemberList(String search) {
        apiService.fetchMembers(1, search).enqueue(new retrofit2.Callback<MemberResponse>() {
            @Override
            public void onResponse(retrofit2.Call<MemberResponse> call, retrofit2.Response<MemberResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    memberList = response.body().getData().getData();
                    setRecycler();
                } else {
                    Toast.makeText(NewCommittee.this, "Failed to load members", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(retrofit2.Call<MemberResponse> call, Throwable t) {
                Toast.makeText(NewCommittee.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setRecycler() {
        adapter = new MemberAdapter(memberList, this, true, new MemberAdapter.OnMemberActionListener() {
            @Override
            public void onMakeCommittee(Datum member) {
                Toast.makeText(NewCommittee.this, "Selected for committee: " + member.getName(), Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(NewCommittee.this, StoreCommittee.class);
                intent.putExtra("name", member.getName());
                intent.putExtra("phone", member.getPhone());
                intent.putExtra("member_id", member.getId());
                startActivity(intent);
            }
            @Override
            public void onUpdate(Datum member) {}
            @Override
            public void onDelete(Datum member) {}
        });
        recyclerView.setAdapter(adapter);
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}