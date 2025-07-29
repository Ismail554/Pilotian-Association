package com.innovationIT.fulgazipilotassociation.activity;

import android.app.ProgressDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.RetroficClient;
import com.innovationIT.fulgazipilotassociation.adapter.CustomAccountDropdownAdapter;
import com.innovationIT.fulgazipilotassociation.account_dropdown.AccountDropDownResponse;
import com.innovationIT.fulgazipilotassociation.api.ApiService;
import com.innovationIT.fulgazipilotassociation.login.LogoutResponse;
import com.innovationIT.fulgazipilotassociation.payment_method.Datum;
import com.innovationIT.fulgazipilotassociation.payment_method.PaymentMethodResponse;
import com.innovationIT.fulgazipilotassociation.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddTransactionActivity extends AppCompatActivity {

    private EditText etTitle, etAmount;
    private Spinner spMethod, spDrCr;
    private Spinner accountSpinner;
    private Button btnSubmit;
    private ProgressDialog progressDialog;
    private SessionManager sessionManager;
    private CustomAccountDropdownAdapter accountAdapter;

    private List<Datum> paymentMethods = new ArrayList<>();
    private List<com.innovationIT.fulgazipilotassociation.account_dropdown.Datum> accountList = new ArrayList<>();

    private com.innovationIT.fulgazipilotassociation.account_dropdown.Datum selectedUser;
    private int selectedID;
    private int selectedMethodId = 0;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_transaction);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        etTitle = findViewById(R.id.etTitle);
        etAmount = findViewById(R.id.etAmount);
        spMethod = findViewById(R.id.etMethod);
        spDrCr = findViewById(R.id.DrOrCr);
        accountSpinner = findViewById(R.id.accountSpinner);
        btnSubmit = findViewById(R.id.btnSubmit);

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Creating transaction...");
        progressDialog.setCancelable(false);

        loadPaymentMethods();
        setupDrCrSpinner();
        setupAccountSpinner();

        btnSubmit.setOnClickListener(v -> createTransaction());
    }

    private void loadPaymentMethods() {
        ApiService apiService = RetroficClient.getRetrofit().create(ApiService.class);
        Call<PaymentMethodResponse> call = apiService.PaymentMethod();

        call.enqueue(new Callback<PaymentMethodResponse>() {
            @Override
            public void onResponse(Call<PaymentMethodResponse> call, Response<PaymentMethodResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    paymentMethods = response.body().getData(); // save full list here

                    List<String> methodNames = new ArrayList<>();
                    for (Datum m : paymentMethods) methodNames.add(m.getName());

                    ArrayAdapter<String> adapter = new ArrayAdapter<>(AddTransactionActivity.this, android.R.layout.simple_spinner_item, methodNames);
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spMethod.setAdapter(adapter);

                    spMethod.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                        @Override
                        public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                            selectedMethodId = paymentMethods.get(position).getId();
                        }

                        @Override
                        public void onNothingSelected(AdapterView<?> parent) {
                            selectedMethodId = 0;
                        }
                    });
                }
            }

            @Override
            public void onFailure(Call<PaymentMethodResponse> call, Throwable t) {
                Toast.makeText(AddTransactionActivity.this, "Failed to load payment methods", Toast.LENGTH_SHORT).show();
            }
        });
    }


    private void setupDrCrSpinner() {
        String[] drCrOptions = {"Debit", "Credit"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                drCrOptions);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spDrCr.setAdapter(adapter);
    }

    private void setupAccountSpinner() {
        ApiService apiService = RetroficClient.getRetrofit().create(ApiService.class);
        Call<AccountDropDownResponse> call = apiService.AccountDropDown();

        call.enqueue(new Callback<AccountDropDownResponse>() {
            @Override
            public void onResponse(Call<AccountDropDownResponse> call, Response<AccountDropDownResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    accountList.clear();
                    accountList.addAll(response.body().getData());
                    accountAdapter = new CustomAccountDropdownAdapter(AddTransactionActivity.this, R.layout.item_account_spinner, accountList);
                    accountSpinner.setAdapter(accountAdapter);
                    accountSpinner.setEnabled(accountAdapter.getCount() > 0);
                    accountSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                        @Override
                        public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                            selectedUser = accountAdapter.getItem(position);
                            selectedID = selectedUser != null ? selectedUser.getId() : 0;
                        }
                        @Override
                        public void onNothingSelected(AdapterView<?> parent) {
                            selectedUser = null;
                            selectedID = 0;
                        }
                    });
                }
            }
            @Override
            public void onFailure(Call<AccountDropDownResponse> call, Throwable t) {
                Toast.makeText(AddTransactionActivity.this, "Failed to load accounts", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void createTransaction() {
        String title = etTitle.getText().toString().trim();
        String amountStr = etAmount.getText().toString().trim();

        if (title.isEmpty()) {
            etTitle.setError("Title is required");
            return;
        }
        if (amountStr.isEmpty()) {
            etAmount.setError("Amount is required");
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException e) {
            etAmount.setError("Invalid amount");
            return;
        }

        int drOrCr = spDrCr.getSelectedItemPosition();
        // Use selectedUser from Spinner
        if (selectedUser == null) {
            Toast.makeText(this, "Please select a valid account", Toast.LENGTH_SHORT).show();
            return;
        }
        int accountId = selectedUser.getId();
        progressDialog.show();

        sessionManager = new SessionManager(this);
        String savedToken = sessionManager.getToken();
        ApiService apiService = RetroficClient.getRetrofit().create(ApiService.class);
        Call<LogoutResponse> call = apiService.createTransaction(
                "Bearer " + savedToken,
                title,
                selectedMethodId,
                amount,
                drOrCr,
                accountId);

        call.enqueue(new Callback<LogoutResponse>() {
            @Override
            public void onResponse(Call<LogoutResponse> call, Response<LogoutResponse> response) {
                progressDialog.dismiss();
                if (response.isSuccessful() && response.body() != null) {
                    LogoutResponse transactionResponse = response.body();
                    if ("success".equals(transactionResponse.getStatus())) {
                        Toast.makeText(AddTransactionActivity.this,
                                "Transaction created successfully", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(AddTransactionActivity.this,
                                transactionResponse.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(AddTransactionActivity.this,
                            "Failed to create transaction", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<LogoutResponse> call, Throwable t) {
                progressDialog.dismiss();
                Toast.makeText(AddTransactionActivity.this,
                        "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
