package com.innovationIT.fulgazipilotassociation.adapter.role_assign;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;
import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.RetroficClient;
import com.innovationIT.fulgazipilotassociation.model.role_assign.membership.Datum;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.ConcatAdapter;
import androidx.recyclerview.widget.RecyclerView;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import android.graphics.Color;
import androidx.core.content.ContextCompat;
import com.innovationIT.fulgazipilotassociation.api.ApiService;
import com.innovationIT.fulgazipilotassociation.login.LogoutResponse;
import com.innovationIT.fulgazipilotassociation.utils.SessionManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import android.widget.Toast;
import android.widget.CompoundButton;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;


public class Membership_adapter extends RecyclerView.Adapter<Membership_adapter.MembershipViewHolder> {
    Context context;
    List<Datum> membershipList;

    public Membership_adapter(List<Datum> membershipList, Context context) {
        this.context = context;
        this.membershipList = membershipList;
    }

    @NonNull
    @Override
    public Membership_adapter.MembershipViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_membership_card, parent, false);
        return new MembershipViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Membership_adapter.MembershipViewHolder holder, int position) {
        Datum membership = membershipList.get(position);
        holder.membershipType.setText(membership.getName());
        holder.period.setText("Period : "+membership.getExpiryTime() + " years");
        holder.billAmount.setText("৳" + membership.getBillAmount() + "/month");
        String createdAt = membership.getCreatedAt();
        String updatedAt = membership.getUpdatedAt();
        String formattedCreated = formatDate(createdAt);
        String formattedUpdated = formatDate(updatedAt);
        holder.createdAT.setText("Created: " + formattedCreated);
        if (createdAt != null && updatedAt != null && createdAt.equals(updatedAt)) {
            holder.updatedAt.setVisibility(View.GONE);
        } else {
            holder.updatedAt.setVisibility(View.VISIBLE);
            holder.updatedAt.setText("Updated: " + formattedUpdated);
        }
        boolean isActive = membership.getIsActive() != null && membership.getIsActive() == 1;
        // Remove listener before setting checked state
        holder.status.setOnCheckedChangeListener(null);
        holder.status.setChecked(isActive);
        // Set color based on status
        if (isActive) {
            holder.status.getThumbDrawable().setTint(ContextCompat.getColor(context, R.color.green));
            holder.status.getTrackDrawable().setTint(ContextCompat.getColor(context, R.color.green));
        } else {
            holder.status.getThumbDrawable().setTint(ContextCompat.getColor(context, R.color.light_green));
            holder.status.getTrackDrawable().setTint(ContextCompat.getColor(context, R.color.light_green));
        }
        // Attach listener for user interaction only
        holder.status.setOnCheckedChangeListener((buttonView, checked) -> {
            // Show confirmation dialog only on user toggle
            new android.app.AlertDialog.Builder(context)
                .setTitle(checked ? "Activate Membership" : "Deactivate Membership")
                .setMessage(checked ? "Are you sure you want to activate this membership?" : "Are you sure you want to deactivate this membership?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    SessionManager sessionManager = new SessionManager(context);
                    String token = sessionManager.getToken();
                    ApiService apiService = RetroficClient.getRetrofit().create(ApiService.class);
                    // Only send id as per API doc
                    Call<LogoutResponse> call = apiService.updateMembershipStatus("Bearer " + token, membership.getId());
                    call.enqueue(new Callback<LogoutResponse>() {
                        @Override
                        public void onResponse(Call<LogoutResponse> call, Response<LogoutResponse> response) {
                            if (response.isSuccessful() && response.body() != null && "success".equalsIgnoreCase(response.body().getStatus())) {
                                Toast.makeText(context, "Membership status updated", Toast.LENGTH_SHORT).show();
                                // Toggle local status
                                membership.setIsActive(checked ? 1 : 0);
                                notifyItemChanged(holder.getAdapterPosition());
                            } else {
                                Toast.makeText(context, "Failed to update status", Toast.LENGTH_SHORT).show();
                                // Revert switch
                                holder.status.setOnCheckedChangeListener(null);
                                holder.status.setChecked(!checked);
                                holder.status.setOnCheckedChangeListener(null);
                            }
                        }
                        @Override
                        public void onFailure(Call<LogoutResponse> call, Throwable t) {
                            Toast.makeText(context, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                            // Revert switch
                            holder.status.setOnCheckedChangeListener(null);
                            holder.status.setChecked(!checked);
                            holder.status.setOnCheckedChangeListener(null);
                        }
                    });
                })
                .setNegativeButton("No", (dialog, which) -> {
                    // Revert switch
                    holder.status.setOnCheckedChangeListener(null);
                    holder.status.setChecked(!checked);
                    holder.status.setOnCheckedChangeListener((buttonView1, checked1) -> {
                        // No-op, will be reset on next bind
                    });
                })
                .setCancelable(false)
                .show();
        });
        holder.editMembership.setOnClickListener(v -> {
            new android.app.AlertDialog.Builder(context)
                .setTitle("Edit Membership")
                .setMessage("Are you sure about to edit membership?")
                .setPositiveButton("Yes", (dialogInterface, which) -> {
                    FragmentActivity activity = (FragmentActivity) context;
                    FragmentManager fm = activity.getSupportFragmentManager();
                    UpdateMembershipDialogFragment dialog = UpdateMembershipDialogFragment.newInstance(
                        membership.getName(),
                        membership.getExpiryTime() != null ? membership.getExpiryTime() : 1
                    );
                    dialog.show(fm, "UpdateMembershipDialogFragment");
                    // Do NOT set dialog.setCancelable(false); Allow default behavior (dismiss on outside touch/back button)
                    dialog.setTargetFragment(null, 0); // Not using deprecated setTargetFragment
                    dialog.setOnMembershipUpdateListener((newName, expiryTime) -> {
                        SessionManager sessionManager = new SessionManager(context);
                        String token = sessionManager.getToken();
                        ApiService apiService = RetroficClient.getRetrofit().create(ApiService.class);
                        Call<LogoutResponse> call = apiService.membershipUpdate("Bearer " + token, membership.getId(), newName, expiryTime);
                        call.enqueue(new Callback<LogoutResponse>() {
                            @Override
                            public void onResponse(Call<LogoutResponse> call, Response<LogoutResponse> response) {
                                if (response.isSuccessful() && response.body() != null && "success".equalsIgnoreCase(response.body().getStatus())) {
                                    Toast.makeText(context, "Membership updated", Toast.LENGTH_SHORT).show();
                                    membership.setName(newName);
                                    membership.setExpiryTime(expiryTime);
                                    notifyItemChanged(holder.getAdapterPosition());
                                } else {
                                    Toast.makeText(context, "Failed to update membership", Toast.LENGTH_SHORT).show();
                                }
                            }
                            @Override
                            public void onFailure(Call<LogoutResponse> call, Throwable t) {
                                Toast.makeText(context, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        });
                    });
                })
                .setNegativeButton("No", null)
                .show();
        });
    }

    private String formatDate(String input) {
        if (input == null) return "";
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date date = inputFormat.parse(input.substring(0, 10));
            SimpleDateFormat outputFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
            return outputFormat.format(date);
        } catch (Exception e) {
            return input;
        }
    }

    @Override
    public int getItemCount() {
        return membershipList.size();
    }

    public class MembershipViewHolder extends RecyclerView.ViewHolder {
        TextView membershipType, billAmount, createdAT, updatedAt, period;
        ImageView editMembership;
        Switch status;
        public MembershipViewHolder(@NonNull View itemView) {
            super(itemView);
            membershipType = itemView.findViewById(R.id.membershipName);
            billAmount = itemView.findViewById(R.id.amount_tv);
            createdAT = itemView.findViewById(R.id.CreatedAt);
            updatedAt = itemView.findViewById(R.id.UpdatedAt);
            status = itemView.findViewById(R.id.switchActive);
            period = itemView.findViewById(R.id.expiry_tv);
            editMembership = itemView.findViewById(R.id.edit_membership);
        }
    }
}
