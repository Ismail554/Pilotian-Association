package com.innovationIT.fulgazipilotassociation.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.showbill.Data;

import java.util.List;

public class Show_bill_adapter extends RecyclerView.Adapter<Show_bill_adapter.Bill_ShowViewHolder> {
    Context context;
    List<Data> billData;

    public Show_bill_adapter(Context context, List<Data> billData) {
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



    }

    @Override
    public int getItemCount() {
        return billData.size();
    }

    public class Bill_ShowViewHolder extends RecyclerView.ViewHolder {
        TextView id_name_tv, phone_tv, lastDate_tv, month_tv, year_tv;
        public Bill_ShowViewHolder(@NonNull View itemView) {
            super(itemView);
            id_name_tv = itemView.findViewById(R.id.id_name_tv);
            phone_tv = itemView.findViewById(R.id.phone_tv);
            lastDate_tv = itemView.findViewById(R.id.lastDate_tv);
            month_tv = itemView.findViewById(R.id.month_tv);
            year_tv = itemView.findViewById(R.id.year_tv);
        }
    }
}
