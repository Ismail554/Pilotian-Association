package com.innovationIT.fulgazipilotassociation.activity;

import android.animation.LayoutTransition;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.transition.AutoTransition;
import android.transition.TransitionManager;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.RetroficClient;
import com.innovationIT.fulgazipilotassociation.adapter.WaitMem_Adapter;
import com.innovationIT.fulgazipilotassociation.api.ApiService;
import com.innovationIT.fulgazipilotassociation.member_model.Datum;
import com.innovationIT.fulgazipilotassociation.member_model.MemberResponse;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Waiting_memberList extends AppCompatActivity {
    private RecyclerView recyclerView;
    private WaitMem_Adapter adapter;
    private List<Datum> waitMemberList = new ArrayList<>();
    EditText etSearchMember;
    TextWatcher textWatcher;
    FloatingActionButton fabadd;
    ApiService apiService;


    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_waiting_member_list);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

//        we need a new item card for the design

        etSearchMember = findViewById(R.id.etSearchMember);
        fabadd = findViewById(R.id.fabAdd);
        fabadd.setOnClickListener(v -> {
            Intent intent = new Intent(Waiting_memberList.this, RegisterActivity.class);
            startActivity(intent);
        });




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
        fetchMembarList("");
    }
    public void expand(View view){
        LinearLayout middleLayout = view.findViewById(R.id.middle);
        LinearLayout full_card = view.findViewById(R.id.fullCard_ll);
        if (middleLayout != null) {
            int v = (middleLayout.getVisibility() == View.GONE) ? View.VISIBLE : View.GONE;
            TransitionManager.beginDelayedTransition((ViewGroup) view, new AutoTransition());
            middleLayout.getLayoutTransition().enableTransitionType(LayoutTransition.CHANGING);
            middleLayout.setVisibility(v);
        }
    }
    public void fetchMembarList(String search){

        apiService = RetroficClient.getRetrofit().create(ApiService.class);
        apiService.fetchMembers(0,search).enqueue(new Callback<MemberResponse>() {
            @Override
            public void onResponse(Call<MemberResponse> call, Response<MemberResponse> response) {
                if(response.code()==200){
                    MemberResponse memberResponse = response.body();
                    waitMemberList = memberResponse.getData().getData();
//                    Toast.makeText(Waiting_memberList.this, memberResponse.getStatus(), Toast.LENGTH_SHORT).show();
                    setRecycler();
                }
                else {
                    Toast.makeText(Waiting_memberList.this, "Failed!", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<MemberResponse> call, Throwable t) {
                Toast.makeText(Waiting_memberList.this, "Something went wrong", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setRecycler() {
        recyclerView = findViewById(R.id.waitingMem_rv);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new WaitMem_Adapter(waitMemberList,Waiting_memberList.this);
        recyclerView.setAdapter(adapter);

    }


    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}