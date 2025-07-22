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
import com.innovationIT.fulgazipilotassociation.activity.role_assign.Assigned_RoleList;
import com.innovationIT.fulgazipilotassociation.activity.role_assign.Designation;
import com.innovationIT.fulgazipilotassociation.activity.role_assign.Membership;
import com.innovationIT.fulgazipilotassociation.role_assign.RoleList;


public class RoleAssign_fragment extends Fragment {
    CardView cardDesignation, cardMembership, cardRoleList, cardAssignRole;
    
    public RoleAssign_fragment() {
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
        cardRoleList = view.findViewById(R.id.cardRoleList);
        cardAssignRole = view.findViewById(R.id.cardRoleAssign);
    }
    
    private void setupClickListeners() {
        cardDesignation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Handle designation card click
                Intent intent = new Intent(requireContext(), Designation.class);
                startActivity(intent);
            }
        });
        
        cardMembership.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(requireContext(), Membership.class);
                startActivity(intent);
            }
        });
        
        cardRoleList.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(requireContext(), RoleList.class);
                startActivity(intent);

            }
        });
        cardAssignRole.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(requireContext(), Assigned_RoleList.class);
                startActivity(intent);
            }
        });
    }
}