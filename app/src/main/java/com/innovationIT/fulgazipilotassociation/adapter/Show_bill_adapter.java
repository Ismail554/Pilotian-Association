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
import com.innovationIT.fulgazipilotassociation.showbill.Data;
import com.innovationIT.fulgazipilotassociation.showbill.Datum;

import java.util.List;

public class Show_bill_adapter extends RecyclerView.Adapter<Show_bill_adapter.Bill_ShowViewHolder> {
    Context context;
    List<Datum> billData;

    public Show_bill_adapter(Context context, List<Datum> billData) {
        this.context = context;
        this.billData = billData;
    }

    @NonNull
    @Override
    public Show_bill_adapter.Bill_ShowViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.showbills, parent, false);
        return null;
    }

    @Override
    public void onBindViewHolder(@NonNull Show_bill_adapter.Bill_ShowViewHolder holder, int position) {
        Datum data = billData.get(position);

        holder.id_name_tv.setText(String.valueOf(data.getName()));
        holder.phone_tv.setText(String.valueOf(data.getPhone()));
        holder.lastDate_tv.setText(String.valueOf(data.getLastDate()));
        holder.month_tv.setText(String.valueOf(data.getMonth()));
        holder.year_tv.setText(String.valueOf(data.getYear()));

        // Load image using Glide
        if (data.getImage() != null) {
            Glide.with(context)
                    .load(data.getImage())
                    .placeholder(R.drawable.ic_profile)
                    .error(R.drawable.ic_profile)
                    .into(holder.member_IV);
        }
        else {
            holder.member_IV.setImageResource(R.drawable.ic_profile);
        }



    }

    @Override
    public int getItemCount() {
        return billData.size();
    }

    public class Bill_ShowViewHolder extends RecyclerView.ViewHolder {
        TextView id_name_tv, phone_tv, lastDate_tv, month_tv, year_tv;
        ImageView member_IV;
        public Bill_ShowViewHolder(@NonNull View itemView) {
            super(itemView);
            id_name_tv = itemView.findViewById(R.id.id_name_tv);
            phone_tv = itemView.findViewById(R.id.phone_tv);
            lastDate_tv = itemView.findViewById(R.id.lastDate_tv);
            month_tv = itemView.findViewById(R.id.month_tv);
            year_tv = itemView.findViewById(R.id.year_tv);
            member_IV = itemView.findViewById(R.id.member_iv);
        }
    }
}
