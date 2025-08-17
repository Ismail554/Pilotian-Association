package com.innovationit.fulgazipilotassociation.adapter.role_assign;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.innovationit.fulgazipilotassociation.R;

import java.util.ArrayList;
import java.util.List;

public class UpdateMembershipDialogFragment extends DialogFragment {

    public interface OnMembershipUpdateListener {
        void onMembershipUpdate(String newName, int expiryTime);
    }

    private static final String ARG_NAME = "arg_name";
    private static final String ARG_EXPIRY = "arg_expiry";

    private OnMembershipUpdateListener listener;
    private String membershipName;
    private int expiryTime;

    public static UpdateMembershipDialogFragment newInstance(String name, int expiryTime) {
        UpdateMembershipDialogFragment fragment = new UpdateMembershipDialogFragment();
        Bundle args = new Bundle();
        args.putString(ARG_NAME, name);
        args.putInt(ARG_EXPIRY, expiryTime);
        fragment.setArguments(args);
        return fragment;
    }

    public void setOnMembershipUpdateListener(OnMembershipUpdateListener listener) {
        this.listener = listener;
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        // Only try to cast if no listener has been manually set
        if (listener == null) {
            if (getParentFragment() instanceof OnMembershipUpdateListener) {
                listener = (OnMembershipUpdateListener) getParentFragment();
            } else if (context instanceof OnMembershipUpdateListener) {
                listener = (OnMembershipUpdateListener) context;
            } else {
                throw new ClassCastException("Host must implement OnMembershipUpdateListener");
            }
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.activity_update_membership, container, false);

        TextInputEditText nameEditText = view.findViewById(R.id.membership_name);
        Spinner expirySpinner = view.findViewById(R.id.spinner_expiry_years);
        MaterialButton btnUpdate = view.findViewById(R.id.btnTransfer);

        // Retrieve arguments
        if (getArguments() != null) {
            membershipName = getArguments().getString(ARG_NAME, "");
            expiryTime = getArguments().getInt(ARG_EXPIRY, 1);
        }

        nameEditText.setText(membershipName);

        // Populate expiry spinner (1 to 10 years)
        List<String> years = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            years.add(i + " year" + (i > 1 ? "s" : ""));
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, years);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        expirySpinner.setAdapter(adapter);
        expirySpinner.setSelection(Math.max(0, expiryTime - 1));

        btnUpdate.setOnClickListener(v -> {
            String newName = nameEditText.getText() != null ? nameEditText.getText().toString().trim() : "";
            int newExpiry = expirySpinner.getSelectedItemPosition() + 1;

            if (newName.isEmpty()) {
                Toast.makeText(getContext(), "মেম্বারশীপ নাম প্রদান করুন।", Toast.LENGTH_SHORT).show();
                return;
            }

            new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                    .setTitle("মেম্বারশীপ এডিট করতে চান?")
                    .setMessage("আপনি কি নিশ্চিত যে মেম্বারশীপ এডিট করতে চান?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        if (listener != null) {
                            listener.onMembershipUpdate(newName, newExpiry);
                        }
                        dismiss();
                    })
                    .setNegativeButton("No", null)
                    .show();
        });

        return view;
    }

    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        dialog.setCanceledOnTouchOutside(true);
        return dialog;
    }
}
