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
import androidx.fragment.app.DialogFragment;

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
import android.view.LayoutInflater;
import android.view.ViewGroup;

public class OwnershipTransfer extends DialogFragment {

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

    // Callback interface for notifying parent
    public interface OnOwnershipTransferredListener {
        void onOwnershipTransferred();
    }
    private OnOwnershipTransferredListener listener;
    public void setOnOwnershipTransferredListener(OnOwnershipTransferredListener listener) {
        this.listener = listener;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.activity_ownershiip_transfer, container, false);

        // Initialize all views
        newAccount = view.findViewById(R.id.NewAccount);
        textInputLayoutNewAccount = view.findViewById(R.id.textInputLayoutNewAccount);
        accountName = view.findViewById(R.id.et_name);
        transferBtn = view.findViewById(R.id.btnTransfer);

        transferBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                transferOwnership();
            }
        });

        // Get data from arguments (sent using Bundle)
        Bundle args = getArguments();
        String accountHolderName = args != null ? args.getString("account_holder_name") : null;
        String memberId = args != null ? args.getString("member_id") : null; // This is memberId for API
        String accountIdStr = args != null ? args.getString("account_id") : null; // This is accountId for API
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
        newAccount.setOnItemClickListener((parent, view1, position, id) -> {
            selectedUserId = userList.get(position).getId(); // Get user ID for API call later
            // Fix overlapping hint by resetting it
            textInputLayoutNewAccount.setHint(" ");
            textInputLayoutNewAccount.setHint("Select new Account");
        });

        return view;
    }

    private void transferOwnership() {
        com.innovationIT.fulgazipilotassociation.utils.SessionManager sessionManager = new com.innovationIT.fulgazipilotassociation.utils.SessionManager(getContext());
        String token = sessionManager.getToken();
        if (token == null || token.isEmpty()) {
            Toast.makeText(getContext(), "Authorization token missing", Toast.LENGTH_SHORT).show();
            return;
        }
        Bundle args = getArguments();
        String accountIdStr = args != null ? args.getString("account_id") : null; // id for API
        String memberIdStr = args != null ? args.getString("member_id") : null;   // ex_owner for API
        if (accountIdStr == null || memberIdStr == null) {
            Toast.makeText(getContext(), "Account or member ID missing", Toast.LENGTH_SHORT).show();
            return;
        }
        if (selectedUserId == null) {
            Toast.makeText(getContext(), "Please select a new owner", Toast.LENGTH_SHORT).show();
            return;
        }
        int id, exOwner, currentOwner;
        try {
            id = Integer.parseInt(accountIdStr);
            exOwner = Integer.parseInt(memberIdStr);
            currentOwner = selectedUserId;
        } catch (NumberFormatException e) {
            Toast.makeText(getContext(), "Invalid ID format", Toast.LENGTH_SHORT).show();
            return;
        }
        ApiService apiService = RetroficClient.getRetrofit().create(ApiService.class);
        Call<LogoutResponse> call = apiService.transferOwnership(
                "Bearer " + token,
                id,         // id: account_id from getAccount()
                exOwner,    // ex_owner: member_id from getAccount()
                currentOwner // current_owner: selected from dropdown
        );
        call.enqueue(new Callback<LogoutResponse>() {
            @Override
            public void onResponse(Call<LogoutResponse> call, Response<LogoutResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(getContext(), "Ownership transferred successfully", Toast.LENGTH_SHORT).show();
                    if (listener != null) listener.onOwnershipTransferred();
                    dismiss();
                } else {
                    Toast.makeText(getContext(), "Failed to transfer ownership", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<LogoutResponse> call, Throwable t) {
                Toast.makeText(getContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Function to get all users from the API and fill the dropdown
    private void fetchAllUsers() {
        apiService = RetroficClient.getRetrofit().create(ApiService.class); // Create API client
        Call<UserDropdownResponse> call = apiService.UserDropdown(); // Call the user dropdown API
        call.enqueue(new Callback<UserDropdownResponse>() {
            @Override
            public void onResponse(Call<UserDropdownResponse> call, Response<UserDropdownResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    userList.clear();
                    userList.addAll(response.body().getData());
                    List<String> userNames = new ArrayList<>();
                    for (Datum user : userList) {
                        userNames.add(user.getName() + " (" + user.getPhone() + ")");
                    }
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            getContext(),
                            android.R.layout.simple_dropdown_item_1line,
                            userNames
                    );
                    newAccount.setAdapter(adapter);
                }
            }
            @Override
            public void onFailure(Call<UserDropdownResponse> call, Throwable t) {
                Toast.makeText(getContext(), "Failed to load users", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
