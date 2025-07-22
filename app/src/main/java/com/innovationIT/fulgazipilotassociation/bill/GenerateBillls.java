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

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class GenerateBillls extends AppCompatActivity implements DatePickerDialog.OnDateSetListener{
    private AutoCompleteTextView memberAutoComplete;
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

        memberAutoComplete = findViewById(R.id.memberSearch);
        // Make AutoCompleteTextView behave like a spinner
        memberAutoComplete.setInputType(InputType.TYPE_NULL);
        memberAutoComplete.setKeyListener(null);
        memberAutoComplete.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                memberAutoComplete.showDropDown();
            }
            return false;
        });
        memberAutoComplete.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                memberAutoComplete.showDropDown();
            }
        });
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
        //==============MONTH SPINNER END================

        //==============YEAR SPINNER END================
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
        //=============YEAR SPINNER END================
        generateBillBtn.setOnClickListener(v -> {
             remark = remarkET.getText().toString().trim();
            if (selectedAccount == null) {
                memberAutoComplete.setError("Please Select Account");
                memberAutoComplete.requestFocus();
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

    // Add custom adapter for accounts
    class AccountDropdownAdapter extends ArrayAdapter<Datum> {
        private final LayoutInflater inflater;
        private final int resource;
        private final List<Datum> items;

        public AccountDropdownAdapter(Context context, int resource, List<Datum> items) {
            super(context, resource, items);
            this.inflater = LayoutInflater.from(context);
            this.resource = resource;
            this.items = items;
        }

        @Override
        public View getDropDownView(int position, View convertView, ViewGroup parent) {
            View view = inflater.inflate(resource, parent, false);
            TextView text = view.findViewById(R.id.dropdownText);
            TextView subText = view.findViewById(R.id.dropdownSubText);
            ImageView image = view.findViewById(R.id.accountImage);
            View divider = view.findViewById(R.id.dropdownDivider);
            Datum account = items.get(position);
            text.setText(account.getName());
            subText.setText(account.getPhone() != null ? account.getPhone() : "");
            // Load image if available, else use default
            if (account.getImage() != null && !account.getImage().isEmpty()) {
                Glide.with(getContext())
                        .load(account.getImage())
                        .placeholder(R.drawable.ic_profile)
                        .error(R.drawable.ic_profile)
                        .into(image);
            } else {
                image.setImageResource(R.drawable.ic_profile);
            }
            // Hide divider for last item
            if (position == items.size() - 1 && divider != null) {
                divider.setVisibility(View.GONE);
            }
            return view;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            // For the selected item (not dropdown), just show the name
            TextView textView = new TextView(getContext());
            textView.setText(items.get(position).getName());
            textView.setTextSize(18);
            textView.setPadding(20, 14, 20, 14);
            textView.setTextColor(getContext().getResources().getColor(R.color.black));
            return textView;
        }
    }

    private void setupAccountList() {
        ApiService apiService = RetroficClient.getRetrofit().create(ApiService.class);
        apiService.AccountDropDown().enqueue(new Callback<AccountDropDownResponse>() {
            @Override
            public void onResponse(Call<AccountDropDownResponse> call, Response<AccountDropDownResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    accountList.clear();
                    accountList.addAll(response.body().getData());
                    accountAdapter = new AccountDropdownAdapter(GenerateBillls.this, R.layout.dropdown_item, accountList);
                    memberAutoComplete.setAdapter(accountAdapter);
                    memberAutoComplete.setThreshold(0);
                    memberAutoComplete.setDropDownWidth(ViewGroup.LayoutParams.MATCH_PARENT);
                    memberAutoComplete.setDropDownHeight(400); // Set a fixed height for dropdown
                    memberAutoComplete.setEnabled(accountAdapter.getCount() > 0);

                    memberAutoComplete.setOnTouchListener((v, event) -> {
                        if (event.getAction() == MotionEvent.ACTION_UP) {
                            if (accountAdapter != null && accountAdapter.getCount() > 0) {
                                memberAutoComplete.post(() -> memberAutoComplete.showDropDown());
                            }
                        }
                        return false;
                    });
                    memberAutoComplete.setOnFocusChangeListener((v, hasFocus) -> {
                        if (hasFocus && accountAdapter != null && accountAdapter.getCount() > 0) {
                            memberAutoComplete.post(() -> memberAutoComplete.showDropDown());
                        }
                    });
                    memberAutoComplete.setOnItemClickListener((parent, view, position, id) -> {
                        Datum selected = accountList.get(position);
                        selectedAccount = selected;
                        selectedID = selected.getId();
                        memberAutoComplete.setText(selected.getName(), false);
                        Toast.makeText(GenerateBillls.this, "Selected: " + selected.getName(), Toast.LENGTH_SHORT).show();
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
    }

    private void setupMonthSpinner() {
        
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

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus && memberAutoComplete != null && accountAdapter != null && accountAdapter.getCount() > 0) {
            memberAutoComplete.post(() -> memberAutoComplete.showDropDown());
        }
    }
}