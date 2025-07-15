package com.innovationIT.fulgazipilotassociation.activity;

import static android.content.ContentValues.TAG;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;


import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.RetroficClient;
import com.innovationIT.fulgazipilotassociation.adapter.EventAdapter;
import com.innovationIT.fulgazipilotassociation.api.ApiService;
import com.innovationIT.fulgazipilotassociation.events.Datum;
import com.innovationIT.fulgazipilotassociation.events.EventsResponse;
import com.innovationIT.fulgazipilotassociation.utils.SessionManager;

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
    SessionManager sessionManager;
    ApiService apiService;

    private ExtendedFloatingActionButton addEventFab;
    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_event);

        addEventFab = findViewById(R.id.addEventFab);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        apiService = RetroficClient.getRetrofit().create(ApiService.class);
        progressBar = findViewById(R.id.progressBar);

        addEventFab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(EventActivity.this, AddEventActivity.class);
                startActivity(intent);
            }
        });

        loadEvents();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh events when returning from add/edit activities
        loadEvents();
    }

    public void loadEvents() {
        showLoading(true);
        Log.d("EventActivity", "Loading events from API...");
        
        // Get the authentication token
        sessionManager = new SessionManager(this);
        String token = "Bearer " + sessionManager.getToken();
        
        Call<EventsResponse> call = apiService.fetchEvents(token);
        call.enqueue(new Callback<EventsResponse>() {
            @Override
            public void onResponse(Call<EventsResponse> call, Response<EventsResponse> response) {
                showLoading(false);
                Log.d("EventActivity", "Response received - Code: " + response.code() + ", Success: " + response.isSuccessful());
                
                if (response.isSuccessful() && response.body() != null) {
                    EventsResponse eventsResponse = response.body();
                    Log.d("EventActivity", "Response body received - Status: " + eventsResponse.getStatus());
                    
                    if (response.code() == 200) {
                        eventList = eventsResponse.getData();
                        Log.d("EventActivity", "Events loaded: " + (eventList != null ? eventList.size() : 0) + " events");
                        
                        if (eventList != null && !eventList.isEmpty()) {
                            setRecycler();
                            Toast.makeText(EventActivity.this, "Events loaded successfully", Toast.LENGTH_SHORT).show();
                            
                            // Log event details for debugging
                            for (int i = 0; i < Math.min(eventList.size(), 3); i++) {
                                Datum event = eventList.get(i);
                                int imageCount = event.getImage() != null ? event.getImage().size() : 0;
                                Log.d("EventActivity", "Event " + (i + 1) + ": " + event.getEventName() + 
                                      " - Images: " + imageCount);
                                
                                // Log first image URL for debugging
                                if (imageCount > 0 && event.getImage().get(0).getUrl() != null) {
                                    Log.d("EventActivity", "  First image URL: " + event.getImage().get(0).getUrl());
                                }
                            }
                        } else {
                            Log.w("EventActivity", "No events found in response");
                            showError("No events found");
                        }
                    } else {
                        Log.e("EventActivity", "Server returned error code: " + response.code());
                        showError("Server returned code: " + response.code());
                    }
                } else {
                    Log.e("EventActivity", "Failed to get response from server - Code: " + response.code());
                    showError("Failed to get response from server");
                }
            }

            @Override
            public void onFailure(Call<EventsResponse> call, Throwable t) {
                showLoading(false);
                Log.e("EventActivity", "Network error: " + t.getMessage());
                t.printStackTrace();
                
                String errorMessage = t.getMessage();
                if (errorMessage != null && !errorMessage.isEmpty()) {
                    showError("Network error: " + errorMessage);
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
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}