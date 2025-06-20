package com.innovationIT.fulgazipilotassociation.classess;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.widget.Toolbar;


import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.RetroficClient;
import com.innovationIT.fulgazipilotassociation.adapter.MemberAdapter;
import com.innovationIT.fulgazipilotassociation.api.ApiService;
import com.innovationIT.fulgazipilotassociation.member_model.Datum;
import com.innovationIT.fulgazipilotassociation.member_model.MemberResponse;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class member_list extends AppCompatActivity {
    private RecyclerView recyclerView;
    private MemberAdapter adapter;
    private List<Datum> memberList = new ArrayList<>();
    TextView mem_name_tv, memberUserID, mem_mobile_tv;
    ImageView profile_iv;
    EditText etSearchMember;
    TextWatcher textWatcher;
    ApiService apiService;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_member_list);
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
//            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
//            return insets;
//        });

        mem_name_tv = findViewById(R.id.mem_name_tv);
        memberUserID = findViewById(R.id.memberUserId);
        mem_mobile_tv = findViewById(R.id.mem_mobile_tv);
        profile_iv = findViewById(R.id.mem_profile_iv);
        etSearchMember = findViewById(R.id.etSearchMember);


etSearchMember.addTextChangedListener(new TextWatcher() {
    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {

    }

    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) {

    }

    @Override
    public void afterTextChanged(Editable s) {
        String queary = s.toString().trim();
        if (queary.isEmpty()){
            fetchMembarList("");
        }else {
            fetchMembarList(queary);
        }
    }
});


        // Setup toolbar
//        Toolbar toolbar = findViewById(R.id.toolbar);
//        setSupportActionBar(toolbar);
//        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
//        getSupportActionBar().setTitle("Member List");

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

// Enable back button
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // show arrow
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }



        fetchMembarList("");

    }



    public void fetchMembarList(String search){

        apiService = RetroficClient.getRetrofit().create(ApiService.class);
        apiService.fetchMembers(0,search).enqueue(new Callback<MemberResponse>() {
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
        adapter = new MemberAdapter(memberList,member_list.this);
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