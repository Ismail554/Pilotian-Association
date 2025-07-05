package com.innovationIT.fulgazipilotassociation.classess;

// Import all the necessary libraries for UI, networking, and more.
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.RetroficClient;
import com.innovationIT.fulgazipilotassociation.api.ApiService;
import com.innovationIT.fulgazipilotassociation.login.LogoutResponse;
import com.innovationIT.fulgazipilotassociation.user_dropdown.UserDropdownResponse;
import com.innovationIT.fulgazipilotassociation.user_dropdown.Datum;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.util.ArrayList;
import java.util.List;

public class OwnershipTransfer extends AppCompatActivity {

    // Define UI components (input fields and buttons)
    TextInputEditText accountName;                // The existing account holder's name (read-only)
    AutoCompleteTextView newAccount;              // Dropdown for selecting the new account holder
    TextInputLayout textInputLayoutNewAccount;    // Wrapper for the dropdown to manage floating hint properly
    Button transferBtn;                           // Button to confirm transfer

    // API variables
    ApiService apiService;
    List<Datum> userList = new ArrayList<>();     // List to hold all users from API
    Integer selectedUserId = null;                // Store the ID of selected new owner
    Integer exOwnerId = null; // Store the selected account id (exOwnerId)

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ownership_transfer); // Set the XML layout

        // Setup the toolbar (top app bar)
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar); // Make this toolbar behave like the app's title bar
        if (getSupportActionBar() != null) {
            // Add back arrow on toolbar
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        // Initialize all views
        newAccount = findViewById(R.id.NewAccount);
        textInputLayoutNewAccount = findViewById(R.id.textInputLayoutNewAccount);
        accountName = findViewById(R.id.et_name);
        transferBtn = findViewById(R.id.btnTransfer);
        
        transferBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                transferOwnership();
            }
        });

        // Get data from previous activity (sent using Intent)
        String accountHolderName = getIntent().getStringExtra("account_holder_name");
        String memberId = getIntent().getStringExtra("member_id"); // This is accountId for API
        String accountIdStr = getIntent().getStringExtra("account_id"); // This is exOwnerId for API
        if (accountIdStr != null) {
            try {
                exOwnerId = Integer.parseInt(accountIdStr);
            } catch (NumberFormatException e) {
                exOwnerId = null;
            }
        }
        // Show account holder's name in the top input box
        if (accountHolderName != null) {
            accountName.setText(accountHolderName);
        }

        // Fetch all user options for the new owner dropdown
        fetchAllUsers();

        // When a user is selected from dropdown, store their ID
        newAccount.setOnItemClickListener((parent, view, position, id) -> {
            selectedUserId = userList.get(position).getId(); // Get user ID for API call later

            // Fix overlapping hint by resetting it
            textInputLayoutNewAccount.setHint(" ");
            textInputLayoutNewAccount.setHint("Select new Account");
        });
    }

    private void transferOwnership() {
        com.innovationIT.fulgazipilotassociation.utils.SessionManager sessionManager = new com.innovationIT.fulgazipilotassociation.utils.SessionManager(this);
        String token = sessionManager.getToken();
        if (token == null || token.isEmpty()) {
            Toast.makeText(this, "Authorization token missing", Toast.LENGTH_SHORT).show();
            return;
        }
        String accountIdStr = getIntent().getStringExtra("member_id"); // This is accountId for API
        if (accountIdStr == null) {
            Toast.makeText(this, "Account ID missing", Toast.LENGTH_SHORT).show();
            return;
        }
        if (exOwnerId == null) {
            Toast.makeText(this, "Previous owner (account) ID missing", Toast.LENGTH_SHORT).show();
            return;
        }
        if (selectedUserId == null) {
            Toast.makeText(this, "Please select a new owner", Toast.LENGTH_SHORT).show();
            return;
        }
        int accountId = (int) Double.parseDouble(accountIdStr);
        int currentOwnerId = selectedUserId;
        ApiService apiService = RetroficClient.getRetrofit().create(ApiService.class);
        Call<LogoutResponse> call = apiService.transferOwnership(
                "Bearer " + token,
                accountId, // from member_id extra
                exOwnerId,  // from account_id extra
                currentOwnerId // from dropdown
        );
        call.enqueue(new Callback<LogoutResponse>() {
            @Override
            public void onResponse(Call<LogoutResponse> call, Response<LogoutResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(OwnershipTransfer.this, "Ownership transferred successfully", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(OwnershipTransfer.this, "Failed to transfer ownership", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<LogoutResponse> call, Throwable t) {
                Toast.makeText(OwnershipTransfer.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        // Debug: Show all API parameters
        Toast.makeText(this,
            "account_id: " + accountId +
            "\nex_owner: " + exOwnerId +
            "\ncurrent_owner: " + currentOwnerId,
            Toast.LENGTH_LONG
        ).show();

        // Debug: Show selectedUserId and userList
        StringBuilder userListDebug = new StringBuilder();
        for (com.innovationIT.fulgazipilotassociation.user_dropdown.Datum user : userList) {
            userListDebug.append("ID: ").append(user.getId()).append(", Name: ").append(user.getName()).append("\n");
        }
        Toast.makeText(this, "Selected new owner ID: " + selectedUserId + "\nUser list:\n" + userListDebug, Toast.LENGTH_LONG).show();
    }

    // Function to get all users from the API and fill the dropdown
    private void fetchAllUsers() {
        apiService = RetroficClient.getRetrofit().create(ApiService.class); // Create API client
        Call<UserDropdownResponse> call = apiService.UserDropdown(); // Call the user dropdown API

        // Send the API request
        call.enqueue(new Callback<UserDropdownResponse>() {
            @Override
            public void onResponse(Call<UserDropdownResponse> call, Response<UserDropdownResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // Clear old data and add new data from response
                    userList.clear();
                    userList.addAll(response.body().getData());

                    // Create a list of formatted names to show in dropdown
                    List<String> userNames = new ArrayList<>();
                    for (Datum user : userList) {
                        userNames.add(user.getName() + " (" + user.getPhone() + ")");
                    }

                    // Set the dropdown adapter so names show up
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            OwnershipTransfer.this,
                            android.R.layout.simple_dropdown_item_1line,
                            userNames
                    );
                    newAccount.setAdapter(adapter);// Attach adapter to dropdown field
                }
            }

            @Override
            public void onFailure(Call<UserDropdownResponse> call, Throwable t) {
                // Show error if API fails
                Toast.makeText(OwnershipTransfer.this, "Failed to load users", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
