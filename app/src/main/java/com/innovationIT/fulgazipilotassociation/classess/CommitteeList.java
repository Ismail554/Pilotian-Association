package com.innovationIT.fulgazipilotassociation.classess;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.Toolbar;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.RetroficClient;
import com.innovationIT.fulgazipilotassociation.adapter.CommitteeAdapter;
import com.innovationIT.fulgazipilotassociation.api.ApiService;
import com.innovationIT.fulgazipilotassociation.committee.CommitteeResponse;
import com.innovationIT.fulgazipilotassociation.committee.Datum;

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
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        commiteeFather = findViewById(R.id.committeFather);
        committeeName = findViewById(R.id.committeeName);
        committeePhone = findViewById(R.id.committePhone);
        profile_iv = findViewById(R.id.committeProfile);

        apiService = RetroficClient.getRetrofit().create(ApiService.class);
        apiService.fetchCommitee().enqueue(new Callback<CommitteeResponse>() {
            @Override
            public void onResponse(Call<CommitteeResponse> call, Response<CommitteeResponse> response) {
                if(response.isSuccessful()){
                    CommitteeResponse committeeResponse = response.body();
                    committeeList = committeeResponse.getData().getData();
                    setRecycler();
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