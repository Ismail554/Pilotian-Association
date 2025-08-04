package com.innovationIT.fulgazipilotassociation.activity;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageButton;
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
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;


import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.innovationIT.fulgazipilotassociation.accounts.AccountResponse;
import com.innovationIT.fulgazipilotassociation.accounts.Datum;
import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.RetroficClient;
import com.innovationIT.fulgazipilotassociation.adapter.AccountsAdapter;
import com.innovationIT.fulgazipilotassociation.api.ApiService;
import com.innovationIT.fulgazipilotassociation.login.LogoutResponse;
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
    private ExtendedFloatingActionButton addAccountFab;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_account);

        Toolbar toolbar = findViewById(R.id.toolbar);
        addAccountFab = findViewById(R.id.addAccountFab);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        // Setup SwipeRefreshLayout
        SwipeRefreshLayout swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        swipeRefreshLayout.setOnRefreshListener(() -> {
            refreshAccounts();
            swipeRefreshLayout.setRefreshing(false);
        });

        addAccountFab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Dialog dialog = new Dialog(AccountActivity.this);
                dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                dialog.setContentView(R.layout.add_account_dialog_layout);
                TextInputEditText accountNameEditText;
                MaterialButton submitButton;
                ImageButton closeButton;
                accountNameEditText = dialog.findViewById(R.id.accountNameEditText);
                submitButton = dialog.findViewById(R.id.submitButton);
                closeButton = dialog.findViewById(R.id.closeButton);

                Window window = dialog.getWindow();
                if (window != null) {
                    window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

                    WindowManager.LayoutParams layoutParams = window.getAttributes();
                    layoutParams.gravity = Gravity.TOP;
                    layoutParams.y = 0; // Exactly from top
                    window.setAttributes(layoutParams);

                }
                dialog.show();

                closeButton.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        dialog.dismiss();
                    }
                });

                submitButton.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        createNewAccount(accountNameEditText.getText().toString().trim());
                    }
                });

            }
        });

        // Initialize SessionManager
        sessionManager = new SessionManager(this);
        refreshAccounts();
    }

    private void createNewAccount(String account) {
        sessionManager = new SessionManager(this);
        String savedToken = sessionManager.getToken();
        apiService = RetroficClient.getRetrofit().create(ApiService.class);
        apiService.createAccount("Bearer "+savedToken,account).enqueue(new Callback<LogoutResponse>() {
            @Override
            public void onResponse(Call<LogoutResponse> call, Response<LogoutResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    LogoutResponse eventResponse = response.body();
                    if (eventResponse.getStatus().equals("success")) {
                        Toast.makeText(AccountActivity.this, "Account created successfully", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(AccountActivity.this,
                                "Failed: " + eventResponse.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(AccountActivity.this, "Failed to create account", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<LogoutResponse> call, Throwable t) {
                Toast.makeText(AccountActivity.this, "Error!", Toast.LENGTH_SHORT).show();
            }
        });

    }

    public void refreshAccounts() {
        String savedToken = sessionManager.getToken();
        apiService = RetroficClient.getRetrofit().create(ApiService.class);
        apiService.getAccount("Bearer " + savedToken).enqueue(new Callback<AccountResponse>() {
            @Override
            public void onResponse(Call<AccountResponse> call, Response<AccountResponse> response) {
                switch (response.code()){
                    case 200:
                        if (response.isSuccessful()) {
                            AccountResponse accountResponse = response.body();
                            accountList = accountResponse.getData().getData();
                            setRecycler();

                        } else {
                            Toast.makeText(AccountActivity.this, "Failed to load the data.", Toast.LENGTH_SHORT).show();
                        }
                        break;
                    case 204:
                        Toast.makeText(AccountActivity.this, "No content (no accounts).", Toast.LENGTH_SHORT).show();
                        break;
                    case 403:
                        Toast.makeText(AccountActivity.this, "You don't have permission.", Toast.LENGTH_SHORT).show();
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