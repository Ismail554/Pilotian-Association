package com.innovationIT.fulgazipilotassociation.activity;

import android.content.Intent;
import android.os.Bundle;

import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.RetroficClient;
import com.innovationIT.fulgazipilotassociation.adapter.TransactionAdapter;
import com.innovationIT.fulgazipilotassociation.api.ApiService;
import com.innovationIT.fulgazipilotassociation.transaction.Datum;
import com.innovationIT.fulgazipilotassociation.transaction.TransactionResponse;
import com.innovationIT.fulgazipilotassociation.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TransactionActivity extends AppCompatActivity {

    private static RecyclerView recyclerView;
    private static ApiService apiService;
    private static TransactionAdapter invoiceAdapter;
    private static List<Datum> invoiceList = new ArrayList<>();
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_envoices);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        sessionManager = new SessionManager(this);
        String savedToken = sessionManager.getToken();
        apiService = RetroficClient.getRetrofit().create(ApiService.class);
        apiService.getTransactions("Bearer " +savedToken,"","").enqueue(new Callback<TransactionResponse>() {
            @Override
            public void onResponse(Call<TransactionResponse> call, Response<TransactionResponse> response) {
                if(response.isSuccessful()){
                    TransactionResponse resp = response.body();
                    invoiceList = resp.getData().getData();
                    setRecycler();
                }else{
                    Toast.makeText(TransactionActivity.this, "Failed to load the data.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<TransactionResponse> call, Throwable t) {
                Toast.makeText(TransactionActivity.this, "Failed!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setRecycler() {
        recyclerView = findViewById(R.id.envoice_rv);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        invoiceAdapter = new TransactionAdapter(TransactionActivity.this,invoiceList);
        recyclerView.setAdapter(invoiceAdapter);
    }


    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public void addTransaction(View view) {
        startActivity(new Intent(TransactionActivity.this,AddTransactionActivity.class));
    }
}