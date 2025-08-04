package com.innovationIT.fulgazipilotassociation.fragments;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.RetroficClient;
import com.innovationIT.fulgazipilotassociation.activity.AccountActivity;
import com.innovationIT.fulgazipilotassociation.adapter.AccountsAdapter;
import com.innovationIT.fulgazipilotassociation.adapter.Show_bill_adapter;
import com.innovationIT.fulgazipilotassociation.api.ApiService;
import com.innovationIT.fulgazipilotassociation.showbill.Datum;
import com.innovationIT.fulgazipilotassociation.showbill.ShowBillResponse;
import com.innovationIT.fulgazipilotassociation.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class PaidFragment extends Fragment {

    private RecyclerView recyclerView;
    private Show_bill_adapter adapter;
    private List<Datum> billList = new ArrayList<>();
    private SessionManager sessionManager;
    SwipeRefreshLayout swipeRefreshLayout;


    public PaidFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_paid, container, false);

        recyclerView = view.findViewById(R.id.paidRV);
        sessionManager = new SessionManager(requireContext());
        setRecycler();
        loadPaidBill();
        swipeRefreshLayout = view.findViewById(R.id.swipeRefreshLayout);
        swipeRefreshLayout.setOnRefreshListener(() -> {
            loadPaidBill();
            swipeRefreshLayout.setRefreshing(false);
        });

        return view;
    }


    private void loadPaidBill() {
        sessionManager = new SessionManager(requireContext());
        String savedToken = sessionManager.getToken();
        ApiService apiService = RetroficClient.getRetrofit().create(ApiService.class);

        apiService.fetchAllBill("Bearer " + savedToken, 1, "").enqueue(new Callback<ShowBillResponse>() {
            @Override
            public void onResponse(Call<ShowBillResponse> call, Response<ShowBillResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Datum> responseList = response.body().getData().getData();
                    if (responseList != null && !responseList.isEmpty()) {
                        billList.clear();
                        billList.addAll(responseList);
                        adapter.notifyDataSetChanged();
                    } else {
                        Toast.makeText(requireContext(), "No data found", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(requireContext(), "Failed to load data", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ShowBillResponse> call, Throwable t) {
                Toast.makeText(requireContext(), "You don't have permission", Toast.LENGTH_SHORT).show();
            }
        });
    }


    private void setRecycler() {
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new Show_bill_adapter(requireContext(), billList);
        recyclerView.setAdapter(adapter);
    }
}