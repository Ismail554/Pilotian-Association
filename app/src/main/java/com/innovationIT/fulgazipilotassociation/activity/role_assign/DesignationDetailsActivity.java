package com.innovationIT.fulgazipilotassociation.activity.role_assign;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.innovationIT.fulgazipilotassociation.R;

public class DesignationDetailsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_designation_details);

        int id = getIntent().getIntExtra("id", -1);
        String name = getIntent().getStringExtra("name");
        String year = getIntent().getStringExtra("year");

        TextView idTv = findViewById(R.id.details_id_tv);
        TextView nameTv = findViewById(R.id.details_name_tv);
        TextView yearTv = findViewById(R.id.details_year_tv);

        idTv.setText("ID: " + id);
        nameTv.setText("Name: " + name);
        yearTv.setText("Year: " + year);
    }
} 