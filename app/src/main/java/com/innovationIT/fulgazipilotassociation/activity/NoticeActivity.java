package com.innovationIT.fulgazipilotassociation.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;

import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.RetroficClient;
import com.innovationIT.fulgazipilotassociation.adapter.NoticeAdapter;
import com.innovationIT.fulgazipilotassociation.adapter.NoticeGetAdapter;
import com.innovationIT.fulgazipilotassociation.api.ApiService;
import com.innovationIT.fulgazipilotassociation.notice.Datum;
import com.innovationIT.fulgazipilotassociation.notice.NoticeResponse;
import com.innovationIT.fulgazipilotassociation.notice.NoticeResponseSimple;
import com.innovationIT.fulgazipilotassociation.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NoticeActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private NoticeAdapter noticeAdapter;
    private NoticeGetAdapter noticeGetAdapter;
    private List<Datum> noticeList = new ArrayList<>();
    private SessionManager sessionManager;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_notice);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        recyclerView = findViewById(R.id.noticRV);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        noticeAdapter = new NoticeAdapter(this, noticeList);
        noticeGetAdapter = new NoticeGetAdapter(this, noticeList, sessionManager);
        recyclerView.setAdapter(noticeAdapter);

        SessionManager sessionManager = new SessionManager(this);
        int isAdmin = sessionManager.getUserType();

        switch (isAdmin) {
            case 1:
                recyclerView.setAdapter(noticeAdapter);
                fetchNotices();
                break;
            case 2:
            case 3:
                recyclerView.setAdapter(noticeGetAdapter);
                fetchMemNotices();
                break;
            default: 
                recyclerView.setAdapter(noticeAdapter);
                fetchNotices();
                break;
        }


    }

    private void fetchMemNotices() {
        sessionManager = new SessionManager(this);
        String savedToken = sessionManager.getToken();
        ApiService apiService =  RetroficClient.getRetrofit().create(ApiService.class);
        Call<NoticeResponseSimple> call = apiService.fetchNotices("Bearer " +savedToken);
        call.enqueue(new Callback<NoticeResponseSimple>() {
            @Override
            public void onResponse(Call<NoticeResponseSimple> call, Response<NoticeResponseSimple> response) {
                if (response.isSuccessful() && response.body() != null) {
                    NoticeResponseSimple noticeResponse = response.body();
                    android.util.Log.d("NoticeActivity", "fetchMemNotices - Status: " + noticeResponse.getStatus());
                    android.util.Log.d("NoticeActivity", "fetchMemNotices - Response: " + response.body().toString());
                    
                    if (noticeResponse.getStatus().equals("success")) {
                        if (noticeResponse.getData() != null && !noticeResponse.getData().isEmpty()) {
                            noticeList.clear();
                            noticeList.addAll(noticeResponse.getData());
                            android.util.Log.d("NoticeActivity", "fetchMemNotices - Added " + noticeResponse.getData().size() + " notices");
                            noticeGetAdapter.notifyDataSetChanged();
                        } else {
                            android.util.Log.e("NoticeActivity", "fetchMemNotices - Data is null or empty");
                            Toast.makeText(NoticeActivity.this, "No notices found", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        android.util.Log.e("NoticeActivity", "fetchMemNotices - Failed: " + noticeResponse.getStatus());
                        Toast.makeText(NoticeActivity.this, "Failed to fetch notices: " + noticeResponse.getStatus(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    android.util.Log.e("NoticeActivity", "fetchMemNotices - Response not successful: " + response.code());
                    Toast.makeText(NoticeActivity.this, "Failed to get response: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<NoticeResponseSimple> call, Throwable t) {
                android.util.Log.e("NoticeActivity", "fetchMemNotices - Network error: " + t.getMessage());
                Toast.makeText(NoticeActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void fetchNotices() {
        sessionManager = new SessionManager(this);
        String savedToken = sessionManager.getToken();
        ApiService apiService = RetroficClient.getRetrofit().create(ApiService.class);
        Call<NoticeResponse> call = apiService.getNotices("Bearer " +savedToken,"","","");

        call.enqueue(new Callback<NoticeResponse>() {
            @Override
            public void onResponse(Call<NoticeResponse> call, Response<NoticeResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    NoticeResponse noticeResponse = response.body();
                    android.util.Log.d("NoticeActivity", "fetchNotices - Status: " + noticeResponse.getStatus());
                    android.util.Log.d("NoticeActivity", "fetchNotices - Response: " + response.body().toString());
                    
                    if (noticeResponse.getStatus().equals("success")) {
                        if (noticeResponse.getData() != null && noticeResponse.getData().getData() != null) {
                            noticeList.clear();
                            noticeList.addAll(noticeResponse.getData().getData());
                            android.util.Log.d("NoticeActivity", "fetchNotices - Added " + noticeResponse.getData().getData().size() + " notices");
                            
                            // Debug: Check image data for each notice
                            for (Datum notice : noticeResponse.getData().getData()) {
                                android.util.Log.d("NoticeActivity", "Notice: " + notice.getTitle() + 
                                    ", Image: " + (notice.getImage() != null ? notice.getImage().size() : "null") + 
                                    " images");
                                if (notice.getImage() != null && !notice.getImage().isEmpty()) {
                                    android.util.Log.d("NoticeActivity", "First image URL: " + notice.getImage().get(0).getUrl());
                                }
                            }
                            
                            noticeAdapter.notifyDataSetChanged();
                        } else {
                            android.util.Log.e("NoticeActivity", "fetchNotices - Data is null or empty");
                            Toast.makeText(NoticeActivity.this, "No notices found", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        android.util.Log.e("NoticeActivity", "fetchNotices - Failed: " + noticeResponse.getStatus());
                        Toast.makeText(NoticeActivity.this, "Failed to fetch notices: " + noticeResponse.getStatus(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    android.util.Log.e("NoticeActivity", "fetchNotices - Response not successful: " + response.code());
                    Toast.makeText(NoticeActivity.this, "Failed to get response: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<NoticeResponse> call, Throwable t) {
                android.util.Log.e("NoticeActivity", "fetchNotices - Network error: " + t.getMessage());
                Toast.makeText(NoticeActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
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

    public void addNotice(View view) {
        startActivity(new Intent(NoticeActivity.this,AddNoticeActivity.class));
    }
}