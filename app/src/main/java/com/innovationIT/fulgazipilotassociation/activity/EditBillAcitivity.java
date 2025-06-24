package com.innovationIT.fulgazipilotassociation.activity;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.RetroficClient;
import com.innovationIT.fulgazipilotassociation.api.ApiService;
import com.innovationIT.fulgazipilotassociation.login.LogoutResponse;
import com.innovationIT.fulgazipilotassociation.showallbill.Show_All_bills;
import com.innovationIT.fulgazipilotassociation.showbill.Datum;
import com.innovationIT.fulgazipilotassociation.utils.SessionManager;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditBillAcitivity extends AppCompatActivity implements DatePickerDialog.OnDateSetListener {

    private EditText lastDateET, remarkET;
    private Spinner monthSpinner, yearSpinner;
    private Button updateBillBtn;
    private TextView lastDateTV;

    SessionManager sessionManager;
    private int id, selectedID;
    private String date, selectedMonth, selectedYear, amount, remark;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit_bill_acitivity);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        lastDateTV = findViewById(R.id.lastDateTV);
        remarkET = findViewById(R.id.remarkETV);
        monthSpinner = findViewById(R.id.monthSpinner);
        yearSpinner = findViewById(R.id.yearSpinner);
        updateBillBtn = findViewById(R.id.generateBill_btn);

        // Initialize spinners first
        initializeMonthSpinner();
        initializeYearSpinner();

        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("bill")) {
            Datum bill = (Datum) intent.getSerializableExtra("bill");
            if (bill != null) {
                id = bill.getId();
                lastDateTV.setText(bill.getLastDate());
                remarkET.setText(String.valueOf(bill.getMark()));
                String billMonth = bill.getMonth();
                if (billMonth != null) {
                    setSpinnerSelection(monthSpinner, billMonth);
                }

                String billYear = String.valueOf(bill.getYear());
                if (billYear != null) {
                    setSpinnerSelection(yearSpinner, billYear);
                }


            }
        }

        lastDateTV.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePickerDialog();
            }
        });

        updateBillBtn.setOnClickListener(v -> {
            remark = remarkET.getText().toString().trim();

            if (date == null) {
                Toast.makeText(this, "Please Select Date", Toast.LENGTH_SHORT).show();
            } else if (selectedMonth == null) {
                Toast.makeText(this, "Please Select Month", Toast.LENGTH_SHORT).show();
            } else if (selectedYear == null) {
                Toast.makeText(this, "Please Select Year", Toast.LENGTH_SHORT).show();
            } else {
                updateBill(remark);
            }
        });
    }

    private void initializeMonthSpinner() {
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
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void initializeYearSpinner() {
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
        yearSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedYear = parent.getItemAtPosition(position).toString();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void setSpinnerSelection(Spinner spinner, String value) {
        if (spinner != null && value != null) {
            ArrayAdapter adapter = (ArrayAdapter) spinner.getAdapter();
            if (adapter != null) {
                int position = adapter.getPosition(value);
                if (position >= 0) {
                    spinner.setSelection(position);
                } else {
                    Log.w("EditBillActivity", "Value not found in spinner: " + value);
                }
            }
        }
    }

    private void updateBill(String remark) {
        sessionManager = new SessionManager(this);
        String savedToken = sessionManager.getToken();
        ApiService apiService = RetroficClient.getRetrofit().create(ApiService.class);
        apiService.updateBill("Bearer "+savedToken,id,lastDateTV.getText().toString(),selectedMonth,selectedYear,remark).enqueue(new Callback<LogoutResponse>() {
            @Override
            public void onResponse(Call<LogoutResponse> call, Response<LogoutResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    LogoutResponse transactionResponse = response.body();
                    if ("success".equals(transactionResponse.getStatus())) {
                        Toast.makeText(EditBillAcitivity.this,
                                "Bill Update Successfull!", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(EditBillAcitivity.this, Show_All_bills.class));
                        finish();
                    } else {
                        Toast.makeText(EditBillAcitivity.this,
                                transactionResponse.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(EditBillAcitivity.this,
                            "Failed to Bill Update", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<LogoutResponse> call, Throwable t) {
                Toast.makeText(EditBillAcitivity.this,
                        "Error!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showDatePickerDialog() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(this, this,
                Calendar.getInstance().get(Calendar.YEAR),
                Calendar.getInstance().get(Calendar.MONTH),
                Calendar.getInstance().get(Calendar.DAY_OF_MONTH));
        datePickerDialog.show();
    }

    @Override
    public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
        date = String.format(Locale.US, "%04d-%02d-%02d",
                year,
                month + 1,
                dayOfMonth);
        lastDateTV.setText(date);
    }
}