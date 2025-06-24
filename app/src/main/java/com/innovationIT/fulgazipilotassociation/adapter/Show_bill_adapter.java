package com.innovationIT.fulgazipilotassociation.adapter;

import android.app.AlertDialog;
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
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_paid_bills, parent, false);
        return new Bill_ShowViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Show_bill_adapter.Bill_ShowViewHolder holder, int position) {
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
        holder.itemView.setOnClickListener(v -> showBillDialog(data));

    }

    private void showBillDialog(Datum data) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        View dialogView = LayoutInflater.from(context).inflate(R.layout.item_allbills, null);
        builder.setView(dialogView);

        TextView name = dialogView.findViewById(R.id.id_name_tv);
        TextView phone = dialogView.findViewById(R.id.phone_tv);
        TextView lastDate = dialogView.findViewById(R.id.lastDate_tv);
        TextView month = dialogView.findViewById(R.id.month_tv);
        TextView year = dialogView.findViewById(R.id.year_tv);
        TextView amount = dialogView.findViewById(R.id.amount_tv);
        TextView remark = dialogView.findViewById(R.id.remark_tv);
        TextView createdAt = dialogView.findViewById(R.id.createdAtTV);

        name.setText("Name: " + data.getName());
        phone.setText("Phone: " + data.getPhone());
        amount.setText("Amount: " + data.getAmount());
        month.setText("Month: " + data.getMonth());
        year.setText("Year: " + data.getYear());
        lastDate.setText("Last Date: " + data.getLastDate());
        remark.setText("" + data.getMark());
        createdAt.setText("Created " + data.getCreatedAt());

        builder.setPositiveButton("OK", (dialog, which) -> dialog.dismiss());

        AlertDialog dialog = builder.create();
        dialog.show();
    }


    @Override
    public int getItemCount() {
        return billData.size();
    }

    public class Bill_ShowViewHolder extends RecyclerView.ViewHolder {
        TextView id_name_tv, amount_tv, lastDate_tv, month_tv, year_tv, phone_tv, payDate_tv;
        ImageView member_IV, print;
        public Bill_ShowViewHolder(@NonNull View itemView) {
            super(itemView);
            id_name_tv = itemView.findViewById(R.id.id_name_tv);
            amount_tv = itemView.findViewById(R.id.amount_tv);
            lastDate_tv = itemView.findViewById(R.id.lastDate_tv);
            month_tv = itemView.findViewById(R.id.month_tv);
            year_tv = itemView.findViewById(R.id.year_tv);
            member_IV = itemView.findViewById(R.id.member_iv);
            phone_tv = itemView.findViewById(R.id.phone_tv);
            payDate_tv = itemView.findViewById(R.id.payDate_tv);
            print = itemView.findViewById(R.id.billPrint);
        }
    }
}
