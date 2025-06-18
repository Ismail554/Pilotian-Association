package com.innovationIT.fulgazipilotassociation.activity;

import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

<<<<<<< HEAD
import com.innovationIT.fulgazipilotassociation.account.AccountResponse;
import com.innovationIT.fulgazipilotassociation.account.Datum;
=======

import com.innovationIT.fulgazipilotassociation.Account.AccountResponse;
import com.innovationIT.fulgazipilotassociation.Account.Datum;
>>>>>>> 888ff4f360962b4c9784b38fdb94a7a06586b372
import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.RetroficClient;
import com.innovationIT.fulgazipilotassociation.account.Datum;
import com.innovationIT.fulgazipilotassociation.adapter.AccountsAdapter;
import com.innovationIT.fulgazipilotassociation.api.ApiService;
import com.innovationIT.fulgazipilotassociation.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AccountActivity extends AppCompatActivity {

    private static RecyclerView recyclerView;
    private static ApiService apiService;
    private static AccountsAdapter accountAdapter;
    private static List<Datum> accountList = new ArrayList<>();
    private SessionManager sessionManager;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_account);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        // Initialize SessionManager
        sessionManager = new SessionManager(this);
        String savedToken = sessionManager.getToken();
        apiService = RetroficClient.getRetrofit().create(ApiService.class);
        apiService.getAccount("Bearer " +savedToken).enqueue(new Callback<AccountResponse>() {
            @Override
            public void onResponse(Call<AccountResponse> call, Response<AccountResponse> response) {
                if(response.isSuccessful()){
                    AccountResponse accountResponse = response.body();
                    accountList = accountResponse.getData().getData();
                    setRecycler();
                }else {
                    Toast.makeText(AccountActivity.this, "Failed to load the data.", Toast.LENGTH_SHORT).show();
                }

            }

            @Override
            public void onFailure(Call<AccountResponse> call, Throwable t) {
                Toast.makeText(AccountActivity.this, "Failed!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setRecycler() {
        recyclerView = findViewById(R.id.rvAccountList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        accountAdapter = new AccountsAdapter(AccountActivity.this,accountList);
        recyclerView.setAdapter(accountAdapter);
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}