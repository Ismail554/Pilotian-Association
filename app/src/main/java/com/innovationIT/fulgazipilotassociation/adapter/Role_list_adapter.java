package com.innovationIT.fulgazipilotassociation.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.model.role_list.Datum;

import java.util.List;

public class Role_list_adapter extends RecyclerView.Adapter<Role_list_adapter.RoleListViewHolder>{

    public Role_list_adapter(Context context, List<Datum> roleListResponse) {
        this.context = context;
        this.roleListResponse = roleListResponse;
    }

    Context context;
    List<Datum> roleListResponse;
    
    // Method to update data
    public void updateData(List<Datum> newData) {
        this.roleListResponse = newData;
        notifyDataSetChanged();
    }
    
    @NonNull
    @Override
    public RoleListViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_role_list, parent, false);
        RoleListViewHolder holder = new RoleListViewHolder(view);
        return holder;
    }

    @Override
    public void onBindViewHolder(@NonNull RoleListViewHolder holder, int position) {
        holder.role_name.setText(roleListResponse.get(position).getName());
        holder.permissions.setText("Permissions: "+roleListResponse.get(position).getPermissions());
        holder.delete_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(context, "delete function.", Toast.LENGTH_SHORT).show();
            }
        });
        holder.edit_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(context, "edit function.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return roleListResponse.size();
    }

    public class RoleListViewHolder extends RecyclerView.ViewHolder {
        TextView role_name, permissions;
        ImageButton edit_button, delete_button;
        public RoleListViewHolder(@NonNull View itemView) {
            super(itemView);
            role_name = itemView.findViewById(R.id.tvRoleTitle);
            permissions = itemView.findViewById(R.id.tvRolePermissions);
            edit_button = itemView.findViewById(R.id.editButton);
            delete_button = itemView.findViewById(R.id.deleteButton);
        }
    }
}
