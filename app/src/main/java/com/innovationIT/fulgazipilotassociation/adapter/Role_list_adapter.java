package com.innovationIT.fulgazipilotassociation.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.app.AlertDialog;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.RetroficClient;
import com.innovationIT.fulgazipilotassociation.api.ApiService;
import com.innovationIT.fulgazipilotassociation.login.LogoutResponse;
import com.innovationIT.fulgazipilotassociation.model.role_list.Datum;
import com.innovationIT.fulgazipilotassociation.model.role_list.Permission;

import java.util.List;
import android.util.Log;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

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
        Datum role = roleListResponse.get(position);
        holder.role_name.setText(role.getName());
        
        // Build permissions string
        StringBuilder permissionsText = new StringBuilder("Permissions: ");
        if (role.getPermissions() != null && !role.getPermissions().isEmpty()) {
            for (int i = 0; i < role.getPermissions().size(); i++) {
                if (i > 0) {
                    permissionsText.append(", ");
                }
                permissionsText.append(role.getPermissions().get(i).getName());
            }
        } else {
            permissionsText.append("No permissions assigned");
        }
        holder.permissions.setText(permissionsText.toString());
        
        holder.delete_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int currentPosition = holder.getAdapterPosition();
                if (currentPosition == RecyclerView.NO_POSITION) return;
                // Show confirmation dialog
                new AlertDialog.Builder(context)
                    .setTitle("Delete Role")
                    .setMessage("Are you sure you want to delete this role?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        // Get token
                        String token = new com.innovationIT.fulgazipilotassociation.utils.SessionManager(context).getToken();
                        if (token != null && !token.startsWith("Bearer ")) {
                            token = "Bearer " + token;
                        }
                        int roleId = roleListResponse.get(currentPosition).getId();
                        // Call API
                        ApiService apiService = RetroficClient.getRetrofit().create(ApiService.class);

                        apiService.deleteRole(token, roleId).enqueue(new Callback<LogoutResponse>() {
                            @Override
                            public void onResponse(Call<LogoutResponse> call, Response<LogoutResponse> response) {
                                if (response.isSuccessful() && response.body() != null) {
                                    // Remove from list and notify adapter
                                    roleListResponse.remove(currentPosition);
                                    notifyItemRemoved(currentPosition);
                                    Toast.makeText(context, "Role deleted successfully!", Toast.LENGTH_SHORT).show();
                                } else {
                                    String errorMsg = "Delete failed: " + response.code();
                                    try {
                                        if (response.errorBody() != null) {
                                            String errorBody = response.errorBody().string();
                                            org.json.JSONObject obj = new org.json.JSONObject(errorBody);
                                            if (obj.has("message")) {
                                                errorMsg = obj.getString("message");
                                            }
                                        }
                                    } catch (Exception e) {
                                        // Ignore parsing errors, fallback to default errorMsg
                                    }
                                    Toast.makeText(context, errorMsg, Toast.LENGTH_LONG).show();
                                }
                            }

                            @Override
                            public void onFailure(Call<LogoutResponse> call, Throwable t) {
                                Toast.makeText(context, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        });
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
            }
        });
        holder.edit_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int currentPosition = holder.getAdapterPosition();
                if (currentPosition == RecyclerView.NO_POSITION) return;
                
                Datum role = roleListResponse.get(currentPosition);
                Intent intent = new Intent(context, com.innovationIT.fulgazipilotassociation.activity.UpdateRoleActivity.class);
                intent.putExtra("role_id", role.getId());
                intent.putExtra("role_name", role.getName());
                
                // Extract permission names and create comma-separated string
                StringBuilder permissionsString = new StringBuilder();
                if (role.getPermissions() != null && !role.getPermissions().isEmpty()) {
                    for (int i = 0; i < role.getPermissions().size(); i++) {
                        if (i > 0) {
                            permissionsString.append(", ");
                        }
                        permissionsString.append(role.getPermissions().get(i).getName());
                    }
                }
                String finalPermissionsString = permissionsString.toString();
                intent.putExtra("role_permissions", finalPermissionsString);
                
                // Debug logging
                android.util.Log.d("RoleAdapter", "Role: " + role.getName());
                android.util.Log.d("RoleAdapter", "Permissions count: " + (role.getPermissions() != null ? role.getPermissions().size() : 0));
                android.util.Log.d("RoleAdapter", "Permissions string: " + finalPermissionsString);
                
                context.startActivity(intent);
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
        ExtendedFloatingActionButton addRole;
        public RoleListViewHolder(@NonNull View itemView) {
            super(itemView);
            role_name = itemView.findViewById(R.id.tvRoleTitle);
            permissions = itemView.findViewById(R.id.tvRolePermissions);
            edit_button = itemView.findViewById(R.id.editButton);
            delete_button = itemView.findViewById(R.id.deleteButton);
            addRole = itemView.findViewById(R.id.fabAddRole);
        }
    }
}
