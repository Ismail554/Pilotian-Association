package com.innovationIT.fulgazipilotassociation.activity;

import static android.content.ContentValues.TAG;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.widget.Toolbar;

import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.RetroficClient;
import com.innovationIT.fulgazipilotassociation.adapter.EventAdapter;
import com.innovationIT.fulgazipilotassociation.api.ApiService;
import com.innovationIT.fulgazipilotassociation.events.Datum;
import com.innovationIT.fulgazipilotassociation.events.EventsResponse;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EventActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private EventAdapter adapter;
    private List<Datum> eventList = new ArrayList<>();
    private ProgressBar progressBar;

    TextView eventID_tv, evTitle_tv, evDes_tv;
    ImageView evImg_iv;
    ApiService apiService;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_event);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        apiService = RetroficClient.getRetrofit().create(ApiService.class);

        eventID_tv = findViewById(R.id.eventsID_tv);
        evTitle_tv = findViewById(R.id.eventTitle_tv);
        evDes_tv = findViewById(R.id.eventDescription_tv);
        evImg_iv = findViewById(R.id.eventImg_IV);
        progressBar = findViewById(R.id.progressBar);

        loadEvents();

        //loadDataFromApi();
    }

    private void loadDataFromApi() {
        ApiService apiService = RetroficClient.getRetrofit().create(ApiService.class);
        apiService.fetchEvents().enqueue(new Callback<EventsResponse>() {
            @Override
            public void onResponse(Call<EventsResponse> call, Response<EventsResponse> response) {
                if (response.isSuccessful()){
                    Toast.makeText(EventActivity.this, "Success", Toast.LENGTH_SHORT).show();
                }else {
                    Toast.makeText(EventActivity.this, "Response Error", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<EventsResponse> call, Throwable t) {
                Log.d(TAG, "onFailure: "+t.getMessage());
                Toast.makeText(EventActivity.this, "Server Error!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadEvents() {
        showLoading(true);
        Call<EventsResponse> call = apiService.fetchEvents();
        call.enqueue(new Callback<EventsResponse>() {
            @Override
            public void onResponse(Call<EventsResponse> call, Response<EventsResponse> response) {
                showLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    EventsResponse eventsResponse = response.body();
                    if (response.code() == 200) {
                        eventList = eventsResponse.getData();
                        setRecycler();
                        Toast.makeText(EventActivity.this, "Success", Toast.LENGTH_SHORT).show();

                        if (eventList != null && !eventList.isEmpty()) {
                        } else {
                            showError("No events found");
                        }


                    } else {
                        showError("Server returned code: " + response.code());
                    }
                } else {
                    showError("Failed to get response from server");
                }
            }

            @Override
            public void onFailure(Call<EventsResponse> call, Throwable t) {
                showLoading(false);
                String errorMessage = t.getMessage();
                if (errorMessage != null && !errorMessage.isEmpty()) {
                    showError("Error: ");
                } else {
                    showError("Network error occurred. Please check your connection.");
                }
            }
        });
    }

    private void showLoading(boolean isLoading) {
        if (progressBar != null) {
            progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        }
    }

    private void showError(String message) {
        Toast.makeText(EventActivity.this, message, Toast.LENGTH_LONG).show();
    }

    private void setRecycler() {
        recyclerView = findViewById(R.id.eventsRV);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new EventAdapter(EventActivity.this, eventList);
        recyclerView.setAdapter(adapter);
    }

    @Override
    public void onBackPressed() {
        Intent intent = new Intent(EventActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}