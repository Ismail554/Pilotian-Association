package com.innovationIT.fulgazipilotassociation.bill;

import android.os.Bundle;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.innovationIT.fulgazipilotassociation.R;

public class GenerateBillls extends AppCompatActivity {
    private AutoCompleteTextView memberAutoComplete;
    private EditText lastDateET, amountET, remarkET;
    private Spinner monthSpinner, yearSpinner;
    private Button generateBillBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_generate_billls);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        memberAutoComplete = findViewById(R.id.memberAutoComplete);
        lastDateET = findViewById(R.id.lastDateET);
        amountET = findViewById(R.id.amountET);
        remarkET = findViewById(R.id.remarkET);
        monthSpinner = findViewById(R.id.monthSpinner);
        yearSpinner = findViewById(R.id.yearSpinner);
        generateBillBtn = findViewById(R.id.generateBill_btn);

        setupMemberList();
        setupDatePicker();
        setupMonthSpinner();
        setupYearSpinner();

        generateBillBtn.setOnClickListener(v -> {
            //API call here
            Toast.makeText(this, "Api ekhono call kori nai", Toast.LENGTH_SHORT).show();
        });
    }

    private void setupYearSpinner() {
    }

    private void setupMonthSpinner() {
        
    }

    private void setupDatePicker() {
        
    }

    private void setupMemberList() {
        
        
    }
}