package com.innovationIT.fulgazipilotassociation.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.google.android.material.imageview.ShapeableImageView;
import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.activity.EditMemberProfile;
import com.innovationIT.fulgazipilotassociation.member_model.Datum;

import java.util.List;

public class MemberAdapter extends RecyclerView.Adapter<MemberAdapter.MemberViewHolder> {
    private List<Datum> memberList;
    private Context context;
    public interface OnMemberActionListener {
        void onMakeCommittee(Datum member);
        void onUpdate(Datum member);
        void onDelete(Datum member);
    }

    private OnMemberActionListener actionListener;
    private boolean isCommitteeMode;

    public MemberAdapter(List<Datum> memberList, Context context, boolean isCommitteeMode, OnMemberActionListener listener) {
        this.memberList = memberList;
        this.context = context;
        this.isCommitteeMode = isCommitteeMode;
        this.actionListener = listener;
    }

    @NonNull
    @Override
    public MemberViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        View view = LayoutInflater.from(context).inflate(R.layout.item_member, parent, false);
        return new MemberViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MemberViewHolder holder, int position) {
        Datum member = memberList.get(position);

        holder.fatherName.setText(String.valueOf("Father Name: "+member.getFatherName()));
        holder.nomineeName.setText(String.valueOf("Nominee Name: "+member.getNominiName()));
        holder.issueDate.setText("Issue Date: " + formatIssueDate(member.getCreatedAt()));
        holder.memberName.setText(String.valueOf(member.getName()));
        holder.memberPhone.setText(String.valueOf(member.getPhone()));

        // Show/hide buttons based on mode
        if (isCommitteeMode) {
            holder.btnDelete.setVisibility(View.GONE);
            holder.btnUpdate.setVisibility(View.GONE);
            holder.btnMakeCommittee.setVisibility(View.VISIBLE);
        } else {
            holder.btnDelete.setVisibility(View.VISIBLE);
            holder.btnUpdate.setVisibility(View.VISIBLE);
            holder.btnMakeCommittee.setVisibility(View.GONE);
        }

        holder.btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (actionListener != null) actionListener.onDelete(member);
            }
        });
        holder.btnUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (actionListener != null) actionListener.onUpdate(member);
            }
        });
        holder.btnMakeCommittee.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (actionListener != null) actionListener.onMakeCommittee(member);
            }
        });

        // Load image using Glide
        String imageUrl = null;
        if (member.getImage() != null && member.getImage().getUrl() != null) {
            imageUrl = member.getImage().getUrl();
            // Handle relative URLs
            if (!imageUrl.startsWith("http")) {
                imageUrl = "https://pilotian2007.digiins.net" + imageUrl;
            }
            android.util.Log.d("MemberAdapter", "Profile image URL: " + imageUrl);
            Glide.with(context)
                .load(imageUrl)
                .placeholder(R.drawable.ic_profile)
                .error(R.drawable.ic_profile)
                .into(holder.memberProfileImage);
        } else {
            android.util.Log.d("MemberAdapter", "No profile image for member: " + member.getName());
            holder.memberProfileImage.setImageResource(R.drawable.ic_profile);
        }

        holder.itemView.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                Intent intent = new Intent(context, EditMemberProfile.class);
                intent.putExtra("data",member);
                context.startActivity(intent);
                return true;
            }
        });
    }

    @Override
    public int getItemCount() {

        return memberList.size();
    }

    private void deleteMember(int position) {
        Datum member = memberList.get(position);
        new android.app.AlertDialog.Builder(context)
            .setTitle("Delete Member")
            .setMessage("Are you sure you want to delete this member?")
            .setPositiveButton("Yes", (dialog, which) -> {
                com.innovationIT.fulgazipilotassociation.utils.SessionManager sessionManager = new com.innovationIT.fulgazipilotassociation.utils.SessionManager(context);
                String token = sessionManager.getToken();
                com.innovationIT.fulgazipilotassociation.api.ApiService apiService =
                    com.innovationIT.fulgazipilotassociation.RetroficClient.getRetrofit().create(com.innovationIT.fulgazipilotassociation.api.ApiService.class);

                retrofit2.Call<com.innovationIT.fulgazipilotassociation.login.LogoutResponse> call =
                    apiService.deleteMember("Bearer " + token, member.getId());

                call.enqueue(new retrofit2.Callback<com.innovationIT.fulgazipilotassociation.login.LogoutResponse>() {
                    @Override
                    public void onResponse(retrofit2.Call<com.innovationIT.fulgazipilotassociation.login.LogoutResponse> call,
                                           retrofit2.Response<com.innovationIT.fulgazipilotassociation.login.LogoutResponse> response) {
                        if (response.isSuccessful() && response.body() != null && "success".equals(response.body().getStatus())) {
                            memberList.remove(position);
                            notifyItemRemoved(position);
                            android.widget.Toast.makeText(context, "Member deleted successfully", android.widget.Toast.LENGTH_SHORT).show();
                        } else if (response.body() != null && response.body().getMessage() != null) {
                            android.widget.Toast.makeText(context, response.body().getMessage(), android.widget.Toast.LENGTH_SHORT).show();
                        } else {
                            android.widget.Toast.makeText(context, "Failed to delete member", android.widget.Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(retrofit2.Call<com.innovationIT.fulgazipilotassociation.login.LogoutResponse> call, Throwable t) {
                        android.widget.Toast.makeText(context, "Error: " + t.getMessage(), android.widget.Toast.LENGTH_SHORT).show();
                    }
                });
            })
            .setNegativeButton("No", null)
            .show();
    }

    private String formatIssueDate(String rawDate) {
        if (rawDate == null || rawDate.isEmpty()) return "";
        try {
            java.text.SimpleDateFormat inputFormat;
            if (rawDate.contains("T")) {
                inputFormat = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
            } else {
                inputFormat = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            }
            java.util.Date date = inputFormat.parse(rawDate.replace("Z", ""));
            java.text.SimpleDateFormat outputFormat = new java.text.SimpleDateFormat("dd MMM yyyy");
            return outputFormat.format(date);
        } catch (Exception e) {
            return rawDate;
        }
    }

    static class MemberViewHolder extends RecyclerView.ViewHolder {
        ShapeableImageView memberProfileImage;
        TextView memberName, memberPhone, fatherName, nomineeName, issueDate;
        Button btnDelete, btnUpdate, btnMakeCommittee;

        public MemberViewHolder(@NonNull View itemView) {
            super(itemView);
            memberProfileImage = itemView.findViewById(R.id.memberProfileImage);
            memberName = itemView.findViewById(R.id.memberName);
            memberPhone = itemView.findViewById(R.id.memberPhone);
            fatherName = itemView.findViewById(R.id.father_name);
            nomineeName = itemView.findViewById(R.id.nominee_name);
            issueDate = itemView.findViewById(R.id.issue_date);
            btnDelete = itemView.findViewById(R.id.btn_delete);
            btnUpdate = itemView.findViewById(R.id.btn_update);
            btnMakeCommittee = itemView.findViewById(R.id.btn_make_committee);
        }
    }
} 