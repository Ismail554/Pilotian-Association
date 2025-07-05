package com.innovationIT.fulgazipilotassociation.fragments;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.role_assign.Role_List;


public class Role_assign extends Fragment {
    CardView cardDesignation, cardMembership, cardRole;
    
    public Role_assign() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_role_assign, container, false);
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        // Initialize views
        initializeViews(view);
        
        // Set up click listeners
        setupClickListeners();
    }
    
    private void initializeViews(View view) {
        cardDesignation = view.findViewById(R.id.cardDesignation);
        cardMembership = view.findViewById(R.id.cardMembership);
        cardRole = view.findViewById(R.id.cardRole);
    }
    
    private void setupClickListeners() {
        cardDesignation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Handle designation card click
                Toast.makeText(getContext(), "Designation clicked", Toast.LENGTH_SHORT).show();
                // TODO: Navigate to designation activity or fragment
            }
        });
        
        cardMembership.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Handle membership card click
                Toast.makeText(getContext(), "Membership clicked", Toast.LENGTH_SHORT).show();
                // TODO: Navigate to membership activity or fragment
            }
        });
        
        cardRole.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(requireContext(), Role_List.class);
                startActivity(intent);

            }
        });
    }
}