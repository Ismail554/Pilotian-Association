package com.innovationIT.fulgazipilotassociation.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.accounts.Datum;
import com.innovationIT.fulgazipilotassociation.activity.AccountActivity;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AccountsAdapter extends RecyclerView.Adapter<AccountsAdapter.AccountsViewHolder> {
    Context context;
    List<Datum> account;
    private Set<Integer> expandedPositions = new HashSet<>();

    public AccountsAdapter(Context context, List<Datum> account) {
        this.context = context;
        this.account = account;
    }

    @NonNull
    @Override
    public AccountsAdapter.AccountsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater
                .from(parent.getContext())
                .inflate(R.layout.item_account_card, parent,false);
        return new AccountsViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AccountsAdapter.AccountsViewHolder holder, int position) {
        Datum accounts = account.get(position);
        holder.accountType_tv.setText(String.valueOf(accounts.getAccountName()));
        holder.accountNum_tv.setText("Phone: +88" +String.valueOf(accounts.getPhone()));
        holder.amount_tv.setText("Amount: " + String.valueOf(accounts.getAmount()));
        holder.createdAt_tv.setText("Generated at: "+ String.valueOf(accounts.getCreatedAt()));
        holder.accountHolder.setText("Name: "+ String.valueOf(accounts.getName()));

        boolean isExpanded = expandedPositions.contains(position);
        holder.transferOwnership_btn.setVisibility(isExpanded ? View.VISIBLE : View.GONE);
        holder.transferOwnership_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, com.innovationIT.fulgazipilotassociation.classess.OwnershipTransfer.class);
                intent.putExtra("account_holder_name", accounts.getName());
                // memberId may be Object, convert to String or int as needed
                Object memberIdObj = accounts.getMemberId();
                if (memberIdObj != null) {
                    if (memberIdObj instanceof Number) {
                        intent.putExtra("member_id", String.valueOf(((Number) memberIdObj).intValue()));
                    } else {
                        intent.putExtra("member_id", memberIdObj.toString());
                    }
                }
                if (accounts.getId() != null) {
                    intent.putExtra("account_id", String.valueOf(((Number) accounts.getId()).intValue()));
                }
                context.startActivity(intent);
            }
        });

        holder.itemView.setOnClickListener(v -> {
            if (isExpanded) {
                expandedPositions.remove(position);
            } else {
                expandedPositions.add(position);
            }
            notifyItemChanged(position);
        });
    }

    @Override
    public int getItemCount() {
        return account.size();
    }

    public class AccountsViewHolder extends RecyclerView.ViewHolder {
        private TextView account_type_badge, accountType_tv, accountNum_tv,amount_tv,createdAt_tv, accountHolder;
        Button transferOwnership_btn;
        public AccountsViewHolder(@NonNull View itemView) {
            super(itemView);
            account_type_badge = itemView.findViewById(R.id.account_type_badge);
            accountType_tv = itemView.findViewById(R.id.accountType_tv);
            accountNum_tv = itemView.findViewById(R.id.accountNum_tv);
            amount_tv = itemView.findViewById(R.id.amount_tv);
            createdAt_tv = itemView.findViewById(R.id.createdAt_tv);
            accountHolder = itemView.findViewById(R.id.accountHolder_tv);
            transferOwnership_btn = itemView.findViewById(R.id.transferOwnership_btn);
        }
    }
}
