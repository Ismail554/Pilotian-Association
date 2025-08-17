package com.innovationit.fulgazipilotassociation.adapter;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.imageview.ShapeableImageView;
import com.innovationit.fulgazipilotassociation.R;
import com.innovationit.fulgazipilotassociation.activity.EditMemberProfile;
import com.innovationit.fulgazipilotassociation.member_model.Datum;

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

        // Long press to show options dialog
        holder.itemView.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                showModernOptionsDialog(member, position);
                return true;
            }
        });
    }

    private void showModernOptionsDialog(Datum member, int position) {
        Dialog dialog = new Dialog(context);
        dialog.setContentView(R.layout.dialog_member_options);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        dialog.setCancelable(true);

        // Get dialog views
        TextView actionText = dialog.findViewById(R.id.actionText);
        MaterialButton editButton = dialog.findViewById(R.id.editButton);
        MaterialButton deleteButton = dialog.findViewById(R.id.deleteButton);

        // Set text based on mode
        if (isCommitteeMode) {
            actionText.setText("Make Committee Member");
            deleteButton.setText("কমিটি সদস্য যুক্ত করুন");
        } else {
            actionText.setText("Delete Member");
            deleteButton.setText("Delete");
        }

        // Set click listeners for option rows
        dialog.findViewById(R.id.editOption).setOnClickListener(v -> {
            Intent intent = new Intent(context, EditMemberProfile.class);
            intent.putExtra("data", member);
            context.startActivity(intent);
            dialog.dismiss();
        });

        dialog.findViewById(R.id.actionOption).setOnClickListener(v -> {
            if (isCommitteeMode) {
                if (actionListener != null) {
                    actionListener.onMakeCommittee(member);
                }
            } else {
                showModernDeleteDialog(member, position);
            }
            dialog.dismiss();
        });

        // Set click listeners for buttons
        editButton.setOnClickListener(v -> {
            Intent intent = new Intent(context, EditMemberProfile.class);
            intent.putExtra("data", member);
            context.startActivity(intent);
            dialog.dismiss();
        });

        deleteButton.setOnClickListener(v -> {
            if (isCommitteeMode) {
                if (actionListener != null) {
                    actionListener.onMakeCommittee(member);
                }
            } else {
                showModernDeleteDialog(member, position);
            }
            dialog.dismiss();
        });

        dialog.show();
    }

    private void showModernDeleteDialog(Datum member, int position) {
        Dialog dialog = new Dialog(context);
        dialog.setContentView(R.layout.dialog_delete_confirmation);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        dialog.setCancelable(true);

        MaterialButton deleteButton = dialog.findViewById(R.id.deleteButton);
        MaterialButton cancelButton = dialog.findViewById(R.id.cancelButton);

        deleteButton.setOnClickListener(v -> {
            deleteMember(position);
            dialog.dismiss();
        });

        cancelButton.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    @Override
    public int getItemCount() {
        return memberList.size();
    }

    private void deleteMember(int position) {
        Datum member = memberList.get(position);
        com.innovationit.fulgazipilotassociation.utils.SessionManager sessionManager = new com.innovationit.fulgazipilotassociation.utils.SessionManager(context);
        String token = sessionManager.getToken();
        com.innovationit.fulgazipilotassociation.api.ApiService apiService =
            com.innovationit.fulgazipilotassociation.RetroficClient.getRetrofit().create(com.innovationit.fulgazipilotassociation.api.ApiService.class);

        retrofit2.Call<com.innovationit.fulgazipilotassociation.login.LogoutResponse> call =
            apiService.deleteMember("Bearer " + token, member.getId());

        call.enqueue(new retrofit2.Callback<com.innovationit.fulgazipilotassociation.login.LogoutResponse>() {
            @Override
            public void onResponse(retrofit2.Call<com.innovationit.fulgazipilotassociation.login.LogoutResponse> call,
                                   retrofit2.Response<com.innovationit.fulgazipilotassociation.login.LogoutResponse> response) {
                if (response.isSuccessful() && response.body() != null && "success".equals(response.body().getStatus())) {
                    memberList.remove(position);
                    notifyItemRemoved(position);
                    android.widget.Toast.makeText(context, "সফলভাবে মেম্বার ডিলিট করা হয়েছে", android.widget.Toast.LENGTH_SHORT).show();
                } else if (response.body() != null && response.body().getMessage() != null) {
                    android.widget.Toast.makeText(context, response.body().getMessage(), android.widget.Toast.LENGTH_SHORT).show();
                } else {
                    android.widget.Toast.makeText(context, "মেম্বার ডিলিট করা যায়নি।", android.widget.Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(retrofit2.Call<com.innovationit.fulgazipilotassociation.login.LogoutResponse> call, Throwable t) {
                android.widget.Toast.makeText(context, "Error: " + t.getMessage(), android.widget.Toast.LENGTH_SHORT).show();
            }
        });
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

        public MemberViewHolder(@NonNull View itemView) {
            super(itemView);
            memberProfileImage = itemView.findViewById(R.id.memberProfileImage);
            memberName = itemView.findViewById(R.id.memberName);
            memberPhone = itemView.findViewById(R.id.memberPhone);
            fatherName = itemView.findViewById(R.id.father_name);
            nomineeName = itemView.findViewById(R.id.nominee_name);
            issueDate = itemView.findViewById(R.id.issue_date);
        }
    }
} 