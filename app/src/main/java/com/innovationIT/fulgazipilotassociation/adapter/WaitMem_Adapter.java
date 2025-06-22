package com.innovationIT.fulgazipilotassociation.adapter;

import android.content.Context;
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
import com.innovationIT.fulgazipilotassociation.member_model.Datum;
import com.innovationIT.fulgazipilotassociation.member_model.WaitingMemResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class WaitMem_Adapter extends RecyclerView.Adapter<WaitMem_Adapter.waitViewHolder> {
    private List<Datum> memberList;
    private Context context;

    public WaitMem_Adapter(List<Datum> memberList,Context context) {
        this.memberList = memberList;
        this.context = context;
    }


    @NonNull
    @Override
    public WaitMem_Adapter.waitViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        View view = LayoutInflater.from(context).inflate(R.layout.item_full_member, parent, false);
        return new waitViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull WaitMem_Adapter.waitViewHolder holder, int position) {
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

        // Accept button click
        holder.btnAccept.setOnClickListener(v ->
                updateMemberStatus(member.getId(), position, "accepted"));

        // Decline button click
        holder.btnDecline.setOnClickListener(v ->
                updateMemberStatus(member.getId(),  position, "declined"));
    }
    // Update Member Status
    private void updateMemberStatus(int memberId, int position, String action) {
        ApiService apiService = RetroficClient.getRetrofit().create(ApiService.class);
        Call<WaitingMemResponse> call = apiService.updateMemberStatus(memberId);

        call.enqueue(new Callback<WaitingMemResponse>() {
            @Override
            public void onResponse(Call<WaitingMemResponse> call, Response<WaitingMemResponse> response) {
                if(response.isSuccessful()) {
                    WaitingMemResponse waitingMemResponse = response.body();
                    if (response.code() == 200) {
                        Toast.makeText(context, "Member" + action + " successfully.", Toast.LENGTH_SHORT).show();
                        memberList.remove(position);
                        notifyItemRemoved(position);
                    } else if (response.code() == 400 ) {
                        Toast.makeText(context, "Admin required", Toast.LENGTH_SHORT).show();
                        
                    }else if(response.code() == 422){
                        Toast.makeText(context, "Invalid parameter.", Toast.LENGTH_SHORT).show();

                    }

                }
                else {
                    Toast.makeText(context, +response.code() +":Failed to update", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<WaitingMemResponse> call, Throwable t) {
                Toast.makeText(context, "Error: "+ t.getMessage(), Toast.LENGTH_SHORT).show();
            }

        });
        }



    @Override
    public int getItemCount() {
        return memberList.size();
    }

    public class waitViewHolder extends RecyclerView.ViewHolder {
        ImageView imgMember;
        TextView tvName, tvPhone, tvFather, tvMother, tvEmergency, tvNominee, tvJoined;
        Button btnAccept, btnDecline;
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
        }
    }
}
