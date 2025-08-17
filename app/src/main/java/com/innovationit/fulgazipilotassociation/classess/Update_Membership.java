package com.innovationit.fulgazipilotassociation.classess;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.innovationit.fulgazipilotassociation.R;

public class Update_Membership extends AppCompatActivity {
    private TextInputEditText membershipName, expiryDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_update_membership);

    }
}