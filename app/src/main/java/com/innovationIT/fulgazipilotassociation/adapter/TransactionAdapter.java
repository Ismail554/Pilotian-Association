package com.innovationIT.fulgazipilotassociation.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.transaction.Datum;

import java.util.List;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.EnvoiceViewHolder> {
    Context context;
    List<Datum> datum;

    public TransactionAdapter(Context context, List<Datum> datum) {
        this.context = context;
        this.datum = datum;
    }

    @NonNull
    @Override
    public TransactionAdapter.EnvoiceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_invoices, parent, false);

        return new EnvoiceViewHolder(view);
    }

    @Override
<<<<<<< HEAD:app/src/main/java/com/innovationIT/fulgazipilotassociation/adapter/EnvoiceAdapter.java
    public void onBindViewHolder(@NonNull EnvoiceAdapter.EnvoiceViewHolder holder, int position) {

=======
    public void onBindViewHolder(@NonNull TransactionAdapter.EnvoiceViewHolder holder, int position) {
        Datum invoices = datum.get(position);
        holder.ammount_tv.setText(String.valueOf(invoices.getAmount()));
        holder.method_tv.setText("Method: "+invoices.getMethod());
        holder.note_tv.setText("Note: "+invoices.getNote());
        holder.date_tv.setText(String.valueOf(invoices.getCreatedAtFormatted()));
        if (invoices.getDrOrCr()==1){
            holder.type_tv.setText("Paid");
        }else {
            holder.type_tv.setText("Unpaid");
        }
>>>>>>> 888ff4f360962b4c9784b38fdb94a7a06586b372:app/src/main/java/com/innovationIT/fulgazipilotassociation/adapter/TransactionAdapter.java
    }

    @Override
    public int getItemCount() {
        return datum.size();
    }

    public class EnvoiceViewHolder extends RecyclerView.ViewHolder {
        TextView ammount_tv, method_tv, type_tv, note_tv, date_tv;
        public EnvoiceViewHolder(@NonNull View itemView) {
            super(itemView);
            ammount_tv = itemView.findViewById(R.id.amountTV);
            method_tv = itemView.findViewById(R.id.method_tv);
            type_tv = itemView.findViewById(R.id.type_tv);
            note_tv = itemView.findViewById(R.id.note_tv);
            date_tv = itemView.findViewById(R.id.date_tv);
        }
    }
}
