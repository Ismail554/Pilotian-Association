package com.innovationIT.fulgazipilotassociation.adapter;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Switch;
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
import com.innovationIT.fulgazipilotassociation.utils.PermissionHelper;
import com.innovationIT.fulgazipilotassociation.utils.PermissionConstants;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CommitteeAdapter extends RecyclerView.Adapter<CommitteeAdapter.CommitteeViewHolder> {
    Context context;
    List<Datum> committees;
    SessionManager sessionManager;
    PermissionHelper permissionHelper;
    
    public CommitteeAdapter(Context context, List<Datum> committees) {
        this.context = context;
        this.committees = committees;
        this.sessionManager = new SessionManager(context);
        this.permissionHelper = new PermissionHelper(context);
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
        
        // Setup button visibility based on permissions
        setupButtonVisibility(holder);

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
                // User Type 1 (Admin) can always edit
                if (sessionManager.getUserType() != 1) {
                    // For User Type 2 & 3, check specific permission
                    if (!permissionHelper.hasPermission(PermissionConstants.COMMITTEE_EDIT)) {
                        permissionHelper.showPermissionDeniedMessage("edit committees");
                        return;
                    }
                }
                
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
                //pass the image URL:
                if (committee.getImage() != null && committee.getImage().getUrl() != null) {
                    intent.putExtra("imageUrl", String.valueOf(committee.getImage().getUrl()));
                }
                context.startActivity(intent);
            }
        });
        holder.btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // User Type 1 (Admin) can always delete
                if (sessionManager.getUserType() != 1) {
                    // For User Type 2 & 3, check specific permission
                    if (!permissionHelper.hasPermission(PermissionConstants.COMMITTEE_DELETE)) {
                        permissionHelper.showPermissionDeniedMessage("delete committees");
                        return;
                    }
                }
                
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
        
        // Setup badge button click listener for users without edit/delete permissions
        holder.btnBadge.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Show committee member details or profile
                Toast.makeText(context, "Viewing " + committee.getName() + "'s profile", Toast.LENGTH_SHORT).show();
                // You can add navigation to a detail view here if needed
            }
        });
    }
    
    /**
     * Setup button visibility based on user permissions
     */
    private void setupButtonVisibility(CommitteeViewHolder holder) {
        // User Type 1 (Admin) gets all permissions automatically
        if (sessionManager.getUserType() == 1) {
            holder.btnEdit.setVisibility(View.VISIBLE);
            holder.btnDelete.setVisibility(View.VISIBLE);
            holder.btnBadge.setVisibility(View.GONE);
            return;
        }
        
        // For User Type 2 & 3, check specific permissions
        boolean canEditCommittee = permissionHelper.hasPermission(PermissionConstants.COMMITTEE_EDIT);
        boolean canDeleteCommittee = permissionHelper.hasPermission(PermissionConstants.COMMITTEE_DELETE);
        
        if (canEditCommittee || canDeleteCommittee) {
            // User has edit or delete permissions, show action buttons
            holder.btnEdit.setVisibility(canEditCommittee ? View.VISIBLE : View.GONE);
            holder.btnDelete.setVisibility(canDeleteCommittee ? View.VISIBLE : View.GONE);
            holder.btnBadge.setVisibility(View.GONE);
        } else {
            // User has no edit/delete permissions, show badge button only
            holder.btnEdit.setVisibility(View.GONE);
            holder.btnDelete.setVisibility(View.GONE);
            holder.btnBadge.setVisibility(View.VISIBLE);
        }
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
        ImageView btnEdit, btnDelete, btnBadge;
        public CommitteeViewHolder(@NonNull View itemView) {
            super(itemView);

            ivProfile = itemView.findViewById(R.id.committeProfile);
            committeeFather = itemView.findViewById(R.id.committeFather);
            committeName = itemView.findViewById(R.id.committeeName);
            committeePhone = itemView.findViewById(R.id.committePhone);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnBadge = itemView.findViewById(R.id.btnBadge);
        }
    }
}
