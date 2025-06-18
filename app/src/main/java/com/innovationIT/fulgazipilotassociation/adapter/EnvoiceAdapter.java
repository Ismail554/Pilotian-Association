package com.innovationIT.fulgazipilotassociation.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.envoices.Datum;
import com.innovationIT.fulgazipilotassociation.envoices.EnvoiceResponse;

import java.util.List;

public class EnvoiceAdapter extends RecyclerView.Adapter<EnvoiceAdapter.EnvoiceViewHolder> {
    Context context;
    List<Datum> datum;

    public EnvoiceAdapter(Context context, List<Datum> datum) {
        this.context = context;
        this.datum = datum;
    }

    @NonNull
    @Override
    public EnvoiceAdapter.EnvoiceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_invoices, parent, false);

        return new EnvoiceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EnvoiceAdapter.EnvoiceViewHolder holder, int position) {
        Datum
        holder.ammount_tv.setText(String.valueOf(datum.().));

    }

    @Override
    public int getItemCount() {
        return datum.size();
    }

    public class EnvoiceViewHolder extends RecyclerView.ViewHolder {
        TextView ammount_tv, method_tv, type_tv, note_tv, date_tv;
        public EnvoiceViewHolder(@NonNull View itemView) {
            super(itemView);
            ammount_tv = itemView.findViewById(R.id.amount_tv);
            method_tv = itemView.findViewById(R.id.method_tv);
            type_tv = itemView.findViewById(R.id.type_tv);
            note_tv = itemView.findViewById(R.id.note_tv);
            date_tv = itemView.findViewById(R.id.date_tv);
        }
    }
}
