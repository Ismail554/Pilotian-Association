package com.innovationIT.fulgazipilotassociation.bill;

import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ImageView;
import android.text.InputType;
import android.view.MotionEvent;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.RetroficClient;
import com.innovationIT.fulgazipilotassociation.api.ApiService;
import com.innovationIT.fulgazipilotassociation.login.LogoutResponse;
import com.innovationIT.fulgazipilotassociation.account_dropdown.Datum;
import com.innovationIT.fulgazipilotassociation.account_dropdown.AccountDropDownResponse;
import com.innovationIT.fulgazipilotassociation.utils.SessionManager;
import com.innovationIT.fulgazipilotassociation.util.DropdownAdapter;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import com.bumptech.glide.Glide;
import de.hdodenhof.circleimageview.CircleImageView;
import com.innovationIT.fulgazipilotassociation.adapter.CustomAccountDropdownAdapter;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class GenerateBillls extends AppCompatActivity implements DatePickerDialog.OnDateSetListener{
    private Spinner memberSpinner;
    private EditText lastDateET, amountET, remarkET,memberSearch;
    private Spinner monthSpinner, yearSpinner;
    private Button generateBillBtn;
    private TextView lastDateTV;
    private AutoCompleteTextView autoCompleteSearch;

    SessionManager sessionManager;
    // Account dropdown variables
    List<Datum> accountList = new ArrayList<>();
    ArrayAdapter<Datum> accountAdapter;
    Datum selectedAccount;
    private int selectedID;
    private String date, selectedMonth,selectedYear,amount,remark;
    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_generate_billl);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        memberSpinner = findViewById(R.id.memberSpinner); // Spinner instead of AutoCompleteTextView
        lastDateTV = findViewById(R.id.lastDateTV);
        remarkET = findViewById(R.id.remarkETV);
        monthSpinner = findViewById(R.id.monthSpinner);
        yearSpinner = findViewById(R.id.yearSpinner);
        generateBillBtn = findViewById(R.id.generateBill_btn);

        setupAccountList();
        setupDatePicker();
        setupMonthSpinner();
        setupYearSpinner();

        lastDateTV.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePickerDialog();
            }
        });

        //==============MONTH SPINNER START================
        setupMonthSpinner();
        //==============MONTH SPINNER END================

        //==============YEAR SPINNER START================
        setupYearSpinner();
        //=============YEAR SPINNER END================
        generateBillBtn.setOnClickListener(v -> {
             remark = remarkET.getText().toString().trim();
            if (selectedAccount == null) {
                // Show error for spinner
                Toast.makeText(this, "Please Select Account", Toast.LENGTH_SHORT).show();
            } else if (date==null) {
                Toast.makeText(this, "Please Select Date", Toast.LENGTH_SHORT).show();
            } else if (selectedMonth==null) {
                Toast.makeText(this, "Please Select Month", Toast.LENGTH_SHORT).show();
            }else if (selectedYear==null) {
                Toast.makeText(this, "Please Select Year", Toast.LENGTH_SHORT).show();
            }else {
                generateBill();
            }
        });
    }





    private void setupAccountList() {
        ApiService apiService = RetroficClient.getRetrofit().create(ApiService.class);
        apiService.AccountDropDown().enqueue(new Callback<AccountDropDownResponse>() {
            @Override
            public void onResponse(Call<AccountDropDownResponse> call, Response<AccountDropDownResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    accountList.clear();
                    accountList.addAll(response.body().getData());
                    accountAdapter = new CustomAccountDropdownAdapter(GenerateBillls.this, R.layout.item_account_spinner, accountList);
                    memberSpinner.setAdapter(accountAdapter);
                    memberSpinner.setEnabled(accountAdapter.getCount() > 0);
                    memberSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                        @Override
                        public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                            selectedAccount = accountAdapter.getItem(position);
                            selectedID = selectedAccount != null ? selectedAccount.getId() : 0;
                        }
                        @Override
                        public void onNothingSelected(AdapterView<?> parent) {
                            selectedAccount = null;
                            selectedID = 0;
                        }
                    });
                }
            }
            @Override
            public void onFailure(Call<AccountDropDownResponse> call, Throwable t) {
                Toast.makeText(GenerateBillls.this, "Failed to load accounts", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void generateBill() {
        sessionManager = new SessionManager(this);
        String savedToken = sessionManager.getToken();
        ApiService apiService = RetroficClient.getRetrofit().create(ApiService.class);
        // selectedID is the account_id from the account dropdown
        apiService.generateBill("Bearer " +savedToken, selectedID, date, selectedMonth, selectedYear, remark).enqueue(new Callback<LogoutResponse>() {
            @Override
            public void onResponse(Call<LogoutResponse> call, Response<LogoutResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(GenerateBillls.this, ""+response.body().getMessage(), Toast.LENGTH_SHORT).show();
                }else {
                    Toast.makeText(GenerateBillls.this, "Something Went Wrong!", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<LogoutResponse> call, Throwable t) {
                Toast.makeText(GenerateBillls.this, "Failed!", Toast.LENGTH_SHORT).show();
            }
        });
    }


    //==============DATE PICKER START===============
    private void showDatePickerDialog() {
            DatePickerDialog datePickerDialog = new DatePickerDialog(this, (DatePickerDialog.OnDateSetListener) this,
                    Calendar.getInstance().get(Calendar.YEAR),
                    Calendar.getInstance().get(Calendar.MONTH),
                    Calendar.getInstance().get(Calendar.DAY_OF_MONTH));
            datePickerDialog.show();

    }
    @Override 
    public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
            date = String.format(Locale.US, "%04d-%02d-%02d",
                    year,
                    month + 1,  // Fixes 0-11 → 1-12
                    dayOfMonth);
            //date = year + "-" + month + "-" + dayOfMonth;
            lastDateTV.setText(date);
        }
    //==============DATE PICKER END================



    private void setupYearSpinner() {
        List<String> years = new ArrayList<>();
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        for (int year = 2000; year <= currentYear; year++) {
            years.add(String.valueOf(year));
        }

        ArrayAdapter<String> yearAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                years
        );
        yearAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        yearSpinner.setAdapter(yearAdapter);
        int defaultPosition = years.indexOf(String.valueOf(currentYear));
        yearSpinner.setSelection(defaultPosition);
        yearSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedYear = parent.getItemAtPosition(position).toString();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });
    }

    private void setupMonthSpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.months_array,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        monthSpinner.setAdapter(adapter);
        monthSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedMonth = parent.getItemAtPosition(position).toString();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });
    }

    private void setupDatePicker() {
        
    }

    private void setupMemberList() {
        
        
    }
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}