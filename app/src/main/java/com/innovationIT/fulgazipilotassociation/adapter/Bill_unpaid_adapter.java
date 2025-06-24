package com.innovationIT.fulgazipilotassociation.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.showbill.Datum;

import java.util.List;

public class Bill_unpaid_adapter extends RecyclerView.Adapter<Bill_unpaid_adapter.UnpaidViewHolder> {
    Context context;
    List<Datum> billData;
    public Bill_unpaid_adapter(Context context, List<Datum> billData) {
        this.context = context;
        this.billData = billData;
    }


    @NonNull
    @Override
    public Bill_unpaid_adapter.UnpaidViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_unpaid_bills, parent, false);

        return new UnpaidViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Bill_unpaid_adapter.UnpaidViewHolder holder, int position) {
        Datum data = billData.get(position);
        holder.id_name_tv.setText(String.valueOf(data.getName()));
        holder.amount_tv.setText("Amount: "+data.getAmount());
        holder.lastDate_tv.setText(String.valueOf("Last Date: "+data.getLastDate()));
        holder.month_tv.setText(String.valueOf("Month: "+data.getMonth()));
        holder.year_tv.setText(String.valueOf("Year: "+data.getYear()));
        holder.phone_tv.setText(String.valueOf("Phone: "+data.getPhone()));
        holder.payDate_tv.setText(String.valueOf("Payment at:  "+data.getPaymentDate()));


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

        holder.update.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

            }
        });
        holder.update.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

            }
        });



    }



    @Override
    public int getItemCount() {
        return 0;
    }

    public class UnpaidViewHolder extends RecyclerView.ViewHolder {
        TextView id_name_tv, amount_tv, lastDate_tv, month_tv, year_tv, phone_tv, payDate_tv;
        ImageView member_IV;
        MaterialButton update, collectin;
        public UnpaidViewHolder(@NonNull View itemView) {
            super(itemView);
            id_name_tv = itemView.findViewById(R.id.id_name_tv);
            amount_tv = itemView.findViewById(R.id.amount_tv);
            lastDate_tv = itemView.findViewById(R.id.lastDate_tv);
            month_tv = itemView.findViewById(R.id.month_tv);
            year_tv = itemView.findViewById(R.id.year_tv);
            member_IV = itemView.findViewById(R.id.member_iv);
            phone_tv = itemView.findViewById(R.id.phone_tv);
            payDate_tv = itemView.findViewById(R.id.payDate_tv);

            update = itemView.findViewById(R.id.btnUpdate);
            collectin = itemView.findViewById(R.id.btnCollection);
        }
    }
}
