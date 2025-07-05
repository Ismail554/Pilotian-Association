package com.innovationIT.fulgazipilotassociation.classess;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.RetroficClient;
import com.innovationIT.fulgazipilotassociation.activity.AddTransactionActivity;
import com.innovationIT.fulgazipilotassociation.activity.TransactionActivity;
import com.innovationIT.fulgazipilotassociation.adapter.CommitteeAdapter;
import com.innovationIT.fulgazipilotassociation.api.ApiService;
import com.innovationIT.fulgazipilotassociation.committee.UpdateCommittee;
import com.innovationIT.fulgazipilotassociation.model.committee.CommitteeResponse;
import com.innovationIT.fulgazipilotassociation.model.committee.Datum;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CommitteeList extends AppCompatActivity {

    private static RecyclerView recyclerView;
    private static ApiService apiService;
    private static CommitteeAdapter committeeAdapter;
    private static List<Datum> committeeList = new ArrayList<>();
    TextView committeeName, commiteeFather, committeePhone;
    Toolbar toolbar;
    ImageView profile_iv;


    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_committee_list);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }


        commiteeFather = findViewById(R.id.committeFather);
        committeeName = findViewById(R.id.committeeName);
        committeePhone = findViewById(R.id.committePhone);
        profile_iv = findViewById(R.id.committeProfile);

        apiService = RetroficClient.getRetrofit().create(ApiService.class);
        apiService.fetchCommitee().enqueue(new Callback<CommitteeResponse>() {
            @Override
            public void onResponse(Call<CommitteeResponse> call, Response<CommitteeResponse> response) {
                if(response.isSuccessful()){

                    if(response.code()==200){
                        CommitteeResponse committeeResponse = response.body();
                        committeeList = committeeResponse.getData().getData();
                        setRecycler();
                        Toast.makeText(CommitteeList.this, "success", Toast.LENGTH_SHORT).show();
                    } else if (response.code()==204) {
                        Toast.makeText(CommitteeList.this, "No Content", Toast.LENGTH_SHORT).show();
                        
                    }
                }
                else{
                    Toast.makeText(CommitteeList.this, "Failed to load the data.", Toast.LENGTH_SHORT).show();
                }
            }



            @Override
            public void onFailure(Call<CommitteeResponse> call, Throwable t) {

                Toast.makeText(CommitteeList.this, "Server error.", Toast.LENGTH_SHORT).show();
            }
        });
    }
    public void addCommittee(View view) {
        startActivity(new Intent(CommitteeList.this, UpdateCommittee.class));
    }

    private void setRecycler() {
        recyclerView = findViewById(R.id.rvCommitteeList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        committeeAdapter = new CommitteeAdapter(CommitteeList.this,committeeList);
        recyclerView.setAdapter(committeeAdapter);
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}