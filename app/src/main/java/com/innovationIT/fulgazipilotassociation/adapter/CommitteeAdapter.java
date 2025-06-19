package com.innovationIT.fulgazipilotassociation.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.committee.Datum;
import com.innovationIT.fulgazipilotassociation.committee.Image;
import com.innovationIT.fulgazipilotassociation.model.Committee;

import java.util.List;

public class CommitteeAdapter extends RecyclerView.Adapter<CommitteeAdapter.CommitteeViewHolder> {
    Context context;
    List<Datum> committees;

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
        CommitteeViewHolder.committeName.setText(committee.getName());
        CommitteeViewHolder.committeeFather.setText(committee.getDesignation());
        CommitteeViewHolder.committeePhone.setText(committee.getPhone());
        CommitteeViewHolder.committeeId.setText(committee.getId());

        if (committee.getImage() != null) {
            Glide.with(context)
                    .load(committee.getImage())
                    .placeholder(R.drawable.ic_profile)
                    .error(R.drawable.ic_profile)
                    .into(CommitteeViewHolder.ivProfile);
        } else {
            CommitteeViewHolder.ivProfile.setImageResource(R.drawable.ic_profile);
        }
    }


    @Override
    public int getItemCount() {
        return committees.size();
    }

    public static class CommitteeViewHolder extends RecyclerView.ViewHolder {
        private static ImageView ivProfile;
        private static TextView committeName, committeeFather, committeePhone, committeeId;
        public CommitteeViewHolder(@NonNull View itemView) {
            super(itemView);

            ivProfile = itemView.findViewById(R.id.committeProfile);
            committeeFather = itemView.findViewById(R.id.committeFather);
            committeName = itemView.findViewById(R.id.committeeName);
            committeePhone = itemView.findViewById(R.id.committePhone);
            committeeId = itemView.findViewById(R.id.com_id_tv);
        }
    }
}
