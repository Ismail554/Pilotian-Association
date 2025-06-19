package com.innovationIT.fulgazipilotassociation.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.bill.GenerateBillls;
import com.innovationIT.fulgazipilotassociation.showallbill.Show_All_bills;

public class BillFragment extends Fragment {

    CardView generateBillCard, showAllBillsCard, updateBillCard, payBillCard, myBillCard;

    public BillFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_bill, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize CardViews
        generateBillCard = view.findViewById(R.id.generateBillCard);
        showAllBillsCard = view.findViewById(R.id.showAllBillsCard);


        // Click listeners
        generateBillCard.setOnClickListener(v -> {
            Toast.makeText(getActivity(), "Generate Bill clicked", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(requireContext(), GenerateBillls.class);
            startActivity(intent);
        });

        showAllBillsCard.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), Show_All_bills.class);
            startActivity(intent);
            Toast.makeText(getActivity(), "Show All Bills clicked", Toast.LENGTH_SHORT).show();
        });


    }
}
