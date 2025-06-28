package com.innovationIT.fulgazipilotassociation.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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

    public MemberAdapter(List<Datum> memberList,Context context) {
        this.memberList = memberList;
        this.context = context;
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
        
        holder.memberName.setText(String.valueOf(member.getName()));
        holder.memUserID.setText(String.valueOf(member.getUserId()));
        holder.memberPhone.setText(String.valueOf(member.getPhone()));

        // Load image using Glide
        if (member.getImage() != null) {
            Glide.with(context)
                .load(member.getImage())
                .placeholder(R.drawable.ic_profile)
                .error(R.drawable.ic_profile)
                .into(holder.memberProfileImage);
        }
        else {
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

    static class MemberViewHolder extends RecyclerView.ViewHolder {
        ShapeableImageView memberProfileImage;
        TextView memberName, memUserID, memberPhone;

        public MemberViewHolder(@NonNull View itemView) {
            super(itemView);
            memberProfileImage = itemView.findViewById(R.id.memberProfileImage);
            memberName = itemView.findViewById(R.id.memberName);
            memUserID = itemView.findViewById(R.id.memberUserId);
            memberPhone = itemView.findViewById(R.id.memberPhone);
        }
    }
} 