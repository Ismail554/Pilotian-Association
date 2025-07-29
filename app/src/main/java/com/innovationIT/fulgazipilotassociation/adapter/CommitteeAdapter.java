package com.innovationIT.fulgazipilotassociation.adapter;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.RetroficClient;
import com.innovationIT.fulgazipilotassociation.api.ApiService;
import com.innovationIT.fulgazipilotassociation.committee.UpdateCommittee;
import com.innovationIT.fulgazipilotassociation.login.LogoutResponse;
import com.innovationIT.fulgazipilotassociation.model.committee.Datum;
import com.innovationIT.fulgazipilotassociation.utils.SessionManager;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CommitteeAdapter extends RecyclerView.Adapter<CommitteeAdapter.CommitteeViewHolder> {
    Context context;
    List<Datum> committees;
    SessionManager sessionManager;
    public CommitteeAdapter(Context context, List<Datum> committees) {
        this.context = context;
        this.committees = committees;
    }

    @NonNull
    @Override
    public CommitteeAdapter.CommitteeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater
                .from(parent.getContext())
                .inflate(R.layout.item_committee, parent,false);
        return new CommitteeViewHolder(view);

    }

    @Override
    public void onBindViewHolder(@NonNull CommitteeAdapter.CommitteeViewHolder holder, int position) {
        Datum committee = committees.get(position);
        holder.committeName.setText(committee.getName());
        holder.committeeFather.setText(committee.getDesignation());
        holder.committeePhone.setText(committee.getPhone());

        if (committee.getImage() != null) {
            Glide.with(context)
                    .load(committee.getImage().getUrl())
                    .placeholder(R.drawable.ic_profile)
                    .error(R.drawable.ic_profile)
                    .into(holder.ivProfile);
        } else {
            holder.ivProfile.setImageResource(R.drawable.ic_profile);
        }

        holder.btnEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, UpdateCommittee.class);
                intent.putExtra("id", committee.getId());
                intent.putExtra("name", committee.getName());
                intent.putExtra("phone", committee.getPhone());
                intent.putExtra("email", committee.getEmail());
                intent.putExtra("fatherName", committee.getFatherName());
                intent.putExtra("motherName", committee.getMotherName());
                intent.putExtra("designation", committee.getDesignation());
                intent.putExtra("year", committee.getYear());
                intent.putExtra("facebookUrl", committee.getFacebookUrl());
                intent.putExtra("instagramUrl", committee.getInstagramUrl());
                intent.putExtra("twitterUrl", committee.getTwitterUrl());
                intent.putExtra("createdAt", committee.getCreatedAt());
                intent.putExtra("createdAtFormatted", committee.getCreatedAtFormatted());
                // If you want to pass the image URL:
                if (committee.getImage() != null && committee.getImage().getUrl() != null) {
                    intent.putExtra("imageUrl", String.valueOf(committee.getImage().getUrl()));
                }
                context.startActivity(intent);
            }
        });
        holder.btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new AlertDialog.Builder(context)
                        .setTitle("Confirmation")
                        .setMessage("Are you sure you want to delete this committee member?")
                        .setPositiveButton("YES", (dialog, which) -> {
                            deleteCommittee(committee.getId());
                        })
                        .setNegativeButton("NO", (dialog, which) -> dialog.dismiss())
                        .setCancelable(false)
                        .show();

            }
        });
    }

    private void deleteCommittee(Integer id) {
            sessionManager = new SessionManager(context);
            String savedToken = sessionManager.getToken();
            ApiService apiService = RetroficClient.getRetrofit().create(ApiService.class);
            apiService.deleteCommittee("Bearer " +savedToken,id).enqueue(new Callback<LogoutResponse>() {
                @Override
                public void onResponse(Call<LogoutResponse> call, Response<LogoutResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        LogoutResponse eventResponse = response.body();
                        if (eventResponse.getStatus().equals("success")) {
                            Toast.makeText(context, "Deleted successfully", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(context, "Failed: " + eventResponse.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(context, "Failed to Delete", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<LogoutResponse> call, Throwable t) {
                    Toast.makeText(context, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        }


    @Override
    public int getItemCount() {
        return committees.size();
    }

    public static class CommitteeViewHolder extends RecyclerView.ViewHolder {
        ImageView ivProfile;
        TextView committeName, committeeFather, committeePhone, committeeId;
        ImageView btnEdit, btnDelete;
        public CommitteeViewHolder(@NonNull View itemView) {
            super(itemView);

            ivProfile = itemView.findViewById(R.id.committeProfile);
            committeeFather = itemView.findViewById(R.id.committeFather);
            committeName = itemView.findViewById(R.id.committeeName);
            committeePhone = itemView.findViewById(R.id.committePhone);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
