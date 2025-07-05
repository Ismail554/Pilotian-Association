package com.innovationIT.fulgazipilotassociation.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.snackbar.Snackbar;
import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.RetroficClient;
import com.innovationIT.fulgazipilotassociation.api.ApiService;
import com.innovationIT.fulgazipilotassociation.member_model.Datum;
import com.innovationIT.fulgazipilotassociation.member_model.WaitingMemResponse;
import com.innovationIT.fulgazipilotassociation.utils.SessionManager;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class WaitMem_Adapter extends RecyclerView.Adapter<WaitMem_Adapter.waitViewHolder> {
    private List<Datum> memberList;
    private Context context;
    private SessionManager sessionManager;

    public WaitMem_Adapter(List<Datum> memberList, Context context) {
        this.memberList = memberList;
        this.context = context;
        this.sessionManager = new SessionManager(context);
    }

    @NonNull
    @Override
    public waitViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        View view = LayoutInflater.from(context).inflate(R.layout.item_full_member, parent, false);
        return new waitViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull waitViewHolder holder, int position) {
        Datum member = memberList.get(position);

        holder.tvName.setText(member.getName());
        holder.tvPhone.setText(member.getPhone());
        holder.tvFather.setText("Father: " + member.getFatherName());
        holder.tvMother.setText("Mother: " + member.getMotherName());
        holder.tvEmergency.setText("Emergency: " + member.getEmergencyPhone());
        holder.tvNominee.setText("Nominee: " + member.getNominiName());

        if (member.getImage() != null && member.getImage().getUrl() != null) {
            Glide.with(context)
                    .load(member.getImage().getUrl())
                    .placeholder(R.drawable.ic_profile)
                    .into(holder.imgMember);
        } else {
            holder.imgMember.setImageResource(R.drawable.ic_profile);
        }

        // Accept
        holder.btnAccept.setOnClickListener(v -> {
            holder.btnAccept.setEnabled(false);
            holder.btnDecline.setEnabled(false);
            updateMemberStatus(member.getId(), position, "accepted", holder);
        });

        // Decline
        holder.btnDecline.setOnClickListener(v -> {
            holder.btnAccept.setEnabled(false);
            holder.btnDecline.setEnabled(false);
            updateMemberStatus(member.getId(), position, "declined", holder);
        });
    }

    private void updateMemberStatus(int memberId, int position, String action, waitViewHolder holder) {
        String token = sessionManager.getToken();

        if (token == null || token.isEmpty()) {
            Snackbar.make(holder.itemView, "Please login again.", Snackbar.LENGTH_LONG).show();
            return;
        }

        holder.progressBar.setVisibility(View.VISIBLE);
        holder.btnAccept.setVisibility(View.GONE);
        holder.btnDecline.setVisibility(View.GONE);

        ApiService apiService = RetroficClient.getRetrofit().create(ApiService.class);
        Call<WaitingMemResponse> call = apiService.updateMemberStatus("Bearer " + token, memberId);

        call.enqueue(new Callback<WaitingMemResponse>() {
            @Override
            public void onResponse(Call<WaitingMemResponse> call, Response<WaitingMemResponse> response) {
                holder.progressBar.setVisibility(View.GONE);
                holder.btnAccept.setVisibility(View.VISIBLE);
                holder.btnDecline.setVisibility(View.VISIBLE);

                if (response.isSuccessful() && response.body() != null) {
                    WaitingMemResponse res = response.body();

                    if ("success".equals(res.getStatus())) {
                        Datum removed = memberList.get(position);
                        memberList.remove(position);
                        notifyItemRemoved(position);

                        if (action.equals("declined")) {
                            Snackbar.make(holder.itemView, "Member declined", Snackbar.LENGTH_LONG)
                                    .setAction("Undo", v -> {
                                        memberList.add(position, removed);
                                        notifyItemInserted(position);
                                    }).show();
                        } else {
                            Snackbar.make(holder.itemView, "Member accepted", Snackbar.LENGTH_SHORT).show();
                        }
                    } else {
                        String msg = res.getMessage() != null ? res.getMessage() : "Unknown error";
                        Snackbar.make(holder.itemView, msg, Snackbar.LENGTH_LONG).show();
                    }
                } else {
                    // Replace inside onResponse error handler:
                    String errorMessage;
                    switch (response.code()) {
                        case 400:
                            errorMessage = "Admin privileges required";
                            break;
                        case 401:
                            errorMessage = "Unauthorized - login again";
                            break;
                        case 403:
                            errorMessage = "Access denied";
                            break;
                        case 422:
                            errorMessage = "Invalid parameters";
                            break;
                        default:
                            errorMessage = "Server error";
                            break;
                    }
                    Snackbar.make(holder.itemView, errorMessage + " (" + response.code() + ")", Snackbar.LENGTH_LONG).show();

                }
            }

            @Override
            public void onFailure(Call<WaitingMemResponse> call, Throwable t) {
                holder.progressBar.setVisibility(View.GONE);
                holder.btnAccept.setVisibility(View.VISIBLE);
                holder.btnDecline.setVisibility(View.VISIBLE);
                Snackbar.make(holder.itemView, "Network error: " + t.getMessage(), Snackbar.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return memberList.size();
    }

    public class waitViewHolder extends RecyclerView.ViewHolder {
        ImageView imgMember;
        TextView tvName, tvPhone, tvFather, tvMother, tvEmergency, tvNominee;
        Button btnAccept, btnDecline;
        ProgressBar progressBar;

        public waitViewHolder(@NonNull View itemView) {
            super(itemView);
            imgMember = itemView.findViewById(R.id.img_member);
            tvName = itemView.findViewById(R.id.tv_name);
            tvPhone = itemView.findViewById(R.id.tv_phone);
            tvFather = itemView.findViewById(R.id.tv_father);
            tvMother = itemView.findViewById(R.id.tv_mother);
            tvEmergency = itemView.findViewById(R.id.tv_emergency);
            tvNominee = itemView.findViewById(R.id.tv_nominee);
            btnAccept = itemView.findViewById(R.id.btn_accept);
            btnDecline = itemView.findViewById(R.id.btn_decline);
            progressBar = itemView.findViewById(R.id.progressBar);
        }
    }
}
