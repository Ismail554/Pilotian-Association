package com.innovationIT.fulgazipilotassociation.adapter.role_assign;

import android.content.Context;
import android.content.pm.LabeledIntent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import com.google.android.material.button.MaterialButton;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.model.role_assign.Datum;

import org.w3c.dom.Text;

import java.util.List;
import android.app.AlertDialog;
import android.widget.AutoCompleteTextView;
import android.widget.ArrayAdapter;
import java.util.ArrayList;
import android.widget.LinearLayout;
import android.widget.Button;

public class AssignedRole_adapter extends RecyclerView.Adapter<AssignedRole_adapter.ViewHolder> {
    Context context;
    List<Datum> assigedRoleList;

    public AssignedRole_adapter(Context context, List<Datum> assigedRoleList) {
        this.context = context;
        this.assigedRoleList = assigedRoleList;
    }

    @NonNull
    @Override
    public AssignedRole_adapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_assigned_role_list, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AssignedRole_adapter.ViewHolder holder, int position) {
        holder.memberName_tv.setText(assigedRoleList.get(position).getName());
        holder.memberPhone_tv.setText("Phone: "+assigedRoleList.get(position).getPhone());
        holder.role_name_tv.setText("Role: "+assigedRoleList.get(position).getRoleName());
        holder.permissions_tv.setText("Permissions: "+assigedRoleList.get(position).getPermissions());

        // Hide actions by default (optional, can be removed if not used)
        holder.expandableActionsLayout.setVisibility(View.GONE);

        // Modern popup dialog on long press
        holder.itemView.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_action_menu, null);
                final AlertDialog dialog = new AlertDialog.Builder(context, R.style.MyAlertDialogTheme)
                    .setView(dialogView)
                    .create();
                dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

                Button modifyBtn = dialogView.findViewById(R.id.modifyBtn);
                Button revokeBtn = dialogView.findViewById(R.id.revokeBtn);
                Button cancelBtn = dialogView.findViewById(R.id.cancelBtn);

                modifyBtn.setOnClickListener(view -> {
                    holder.assignBtn.performClick();
                    dialog.dismiss();
                });
                revokeBtn.setOnClickListener(view -> {
                    holder.revokeBtn.performClick();
                    dialog.dismiss();
                });
                cancelBtn.setOnClickListener(view -> dialog.dismiss());

                dialog.show();
                android.view.Window window = dialog.getWindow();
                if (window != null) {
                    window.setLayout(android.view.ViewGroup.LayoutParams.MATCH_PARENT, android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
                }
                return true;
            }
        });

        holder.assignBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Reuse the dialog logic from Assigned_RoleList
                View dialogView = LayoutInflater.from(context).inflate(R.layout.item_assign_to_user, null);
                AutoCompleteTextView userSpinner = dialogView.findViewById(R.id.user_tv);
                AutoCompleteTextView roleSpinner = dialogView.findViewById(R.id.role_tv);
                MaterialButton assignBtn = dialogView.findViewById(R.id.make_committee);

                AlertDialog dialog = new AlertDialog.Builder(context)
                    .setTitle("Assign Role to User")
                    .setView(dialogView)
                    .setNegativeButton("Cancel", null)
                    .create();

                // Prepare lists for roles
                List<String> roleNames = new ArrayList<>();
                String rawToken = new com.innovationIT.fulgazipilotassociation.utils.SessionManager(context).getToken();
                final String token = (rawToken != null && !rawToken.startsWith("Bearer ")) ? "Bearer " + rawToken : rawToken;

                // Pre-fill user field with card's user and disable editing
                final String userName = assigedRoleList.get(holder.getAdapterPosition()).getName();
                final int userId = assigedRoleList.get(holder.getAdapterPosition()).getId();
                userSpinner.setText(userName);
                userSpinner.setEnabled(false);
                userSpinner.setFocusable(false);
                userSpinner.setFocusableInTouchMode(false);

                // Fetch roles
                com.innovationIT.fulgazipilotassociation.api.ApiService apiService = com.innovationIT.fulgazipilotassociation.RetroficClient.getRetrofit().create(com.innovationIT.fulgazipilotassociation.api.ApiService.class);
                apiService.fetchRoles(token, "").enqueue(new retrofit2.Callback<com.innovationIT.fulgazipilotassociation.model.role_list.RoleListResponse>() {
                    @Override
                    public void onResponse(retrofit2.Call<com.innovationIT.fulgazipilotassociation.model.role_list.RoleListResponse> call, retrofit2.Response<com.innovationIT.fulgazipilotassociation.model.role_list.RoleListResponse> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                            for (com.innovationIT.fulgazipilotassociation.model.role_list.Datum d : response.body().getData().getData()) {
                                roleNames.add(d.getName());
                            }
                            ArrayAdapter<String> roleAdapter = new ArrayAdapter<>(context, android.R.layout.simple_dropdown_item_1line, roleNames);
                            roleSpinner.setAdapter(roleAdapter);
                            roleSpinner.setOnClickListener(v -> roleSpinner.showDropDown());
                        }
                    }
                    @Override public void onFailure(retrofit2.Call<com.innovationIT.fulgazipilotassociation.model.role_list.RoleListResponse> call, Throwable t) {
                        android.widget.Toast.makeText(context, "Failed to load roles: " + t.getMessage(), android.widget.Toast.LENGTH_SHORT).show();
                    }
                });

                assignBtn.setOnClickListener(btn -> {
                    final String selectedRoleText = roleSpinner.getText().toString();
                    final int rolePosition = roleNames.indexOf(selectedRoleText);
                    if (rolePosition >= 0) {
                        final String roleName = roleNames.get(rolePosition);
                        new AlertDialog.Builder(context)
                            .setTitle("Confirm Assignment")
                            .setMessage("Assign role '" + roleName + "' to user '" + userName + "'?")
                            .setPositiveButton("Yes", (d, w) -> {
                                final List<String> roles = new ArrayList<>();
                                roles.add(roleName);
                                apiService.assignToUser(token, userId, roles).enqueue(new retrofit2.Callback<com.innovationIT.fulgazipilotassociation.login.LogoutResponse>() {
                                    @Override
                                    public void onResponse(retrofit2.Call<com.innovationIT.fulgazipilotassociation.login.LogoutResponse> call, retrofit2.Response<com.innovationIT.fulgazipilotassociation.login.LogoutResponse> response) {
                                        if (response.isSuccessful()) {
                                            android.widget.Toast.makeText(context, "Role assigned successfully", android.widget.Toast.LENGTH_SHORT).show();
                                            dialog.dismiss();
                                        } else {
                                            android.widget.Toast.makeText(context, "Failed to assign role", android.widget.Toast.LENGTH_SHORT).show();
                                        }
                                    }
                                    @Override public void onFailure(retrofit2.Call<com.innovationIT.fulgazipilotassociation.login.LogoutResponse> call, Throwable t) {
                                        android.widget.Toast.makeText(context, "Error: " + t.getMessage(), android.widget.Toast.LENGTH_SHORT).show();
                                    }
                                });
                            })
                            .setNegativeButton("No", null)
                            .show();
                    } else {
                        new AlertDialog.Builder(context)
                            .setTitle("Confirm Assignment")
                            .setMessage("Assign user '" + userName + "' without any role?")
                            .setPositiveButton("Yes", (d, w) -> {
                                final List<String> roles = new ArrayList<>();
                                apiService.assignToUser(token, userId, roles).enqueue(new retrofit2.Callback<com.innovationIT.fulgazipilotassociation.login.LogoutResponse>() {
                                    @Override
                                    public void onResponse(retrofit2.Call<com.innovationIT.fulgazipilotassociation.login.LogoutResponse> call, retrofit2.Response<com.innovationIT.fulgazipilotassociation.login.LogoutResponse> response) {
                                        if (response.isSuccessful()) {
                                            android.widget.Toast.makeText(context, "User assigned successfully", android.widget.Toast.LENGTH_SHORT).show();
                                            dialog.dismiss();
                                        } else {
                                            android.widget.Toast.makeText(context, "Failed to assign user", android.widget.Toast.LENGTH_SHORT).show();
                                        }
                                    }
                                    @Override public void onFailure(retrofit2.Call<com.innovationIT.fulgazipilotassociation.login.LogoutResponse> call, Throwable t) {
                                        android.widget.Toast.makeText(context, "Error: " + t.getMessage(), android.widget.Toast.LENGTH_SHORT).show();
                                    }
                                });
                            })
                            .setNegativeButton("No", null)
                            .show();
                    }
                });

                dialog.show();
                android.view.Window window = dialog.getWindow();
                if (window != null) {
                    window.setLayout(android.view.ViewGroup.LayoutParams.MATCH_PARENT, android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
                }
            }
        });
        holder.revokeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String rawToken = new com.innovationIT.fulgazipilotassociation.utils.SessionManager(context).getToken();
                final String token = (rawToken != null && !rawToken.startsWith("Bearer ")) ? "Bearer " + rawToken : rawToken;
                final int userId = assigedRoleList.get(holder.getAdapterPosition()).getId();
                final String roleName = assigedRoleList.get(holder.getAdapterPosition()).getRoleName();
                final com.innovationIT.fulgazipilotassociation.api.ApiService apiService = com.innovationIT.fulgazipilotassociation.RetroficClient.getRetrofit().create(com.innovationIT.fulgazipilotassociation.api.ApiService.class);

                View revokeDialogView = LayoutInflater.from(context).inflate(R.layout.dialog_revoke_confirm, null);
                final AlertDialog revokeDialog = new AlertDialog.Builder(context, R.style.MyAlertDialogTheme)
                    .setView(revokeDialogView)
                    .create();
                revokeDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

                TextView dialogMessage = revokeDialogView.findViewById(R.id.dialogMessage);
                dialogMessage.setText("Revoke role '" + roleName + "' from user?");

                Button confirmBtn = revokeDialogView.findViewById(R.id.confirmBtn);
                Button cancelBtn = revokeDialogView.findViewById(R.id.cancelBtn);

                confirmBtn.setOnClickListener(view -> {
                    final List<String> roles = new ArrayList<>();
                    roles.add(roleName);
                    apiService.revokeRole(token, userId, roles).enqueue(new retrofit2.Callback<com.innovationIT.fulgazipilotassociation.login.LogoutResponse>() {
                        @Override
                        public void onResponse(retrofit2.Call<com.innovationIT.fulgazipilotassociation.login.LogoutResponse> call, retrofit2.Response<com.innovationIT.fulgazipilotassociation.login.LogoutResponse> response) {
                            if (response.isSuccessful()) {
                                android.widget.Toast.makeText(context, "Role revoked successfully", android.widget.Toast.LENGTH_SHORT).show();
                            } else {
                                android.widget.Toast.makeText(context, "Failed to revoke role", android.widget.Toast.LENGTH_SHORT).show();
                            }
                            revokeDialog.dismiss();
                        }
                        @Override public void onFailure(retrofit2.Call<com.innovationIT.fulgazipilotassociation.login.LogoutResponse> call, Throwable t) {
                            android.widget.Toast.makeText(context, "Error: " + t.getMessage(), android.widget.Toast.LENGTH_SHORT).show();
                            revokeDialog.dismiss();
                        }
                    });
                });
                cancelBtn.setOnClickListener(view -> revokeDialog.dismiss());

                revokeDialog.show();
                android.view.Window window = revokeDialog.getWindow();
                if (window != null) {
                    window.setLayout(android.view.ViewGroup.LayoutParams.MATCH_PARENT, android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
                }
            }
        });

    }

    @Override
    public int getItemCount() {

        return assigedRoleList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView memberName_tv, memberPhone_tv, role_name_tv, permissions_tv;
        MaterialButton assignBtn, revokeBtn;
        LinearLayout expandableActionsLayout;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            memberName_tv = itemView.findViewById(R.id.memberName_tv);
            memberPhone_tv = itemView.findViewById(R.id.memberPhone_tv);
            role_name_tv = itemView.findViewById(R.id.role_name_tv);
            permissions_tv = itemView.findViewById(R.id.permissions_tv);
            assignBtn = itemView.findViewById(R.id.modifyBtn);
            revokeBtn = itemView.findViewById(R.id.revokeBtn);
            expandableActionsLayout = itemView.findViewById(R.id.expandableActionsLayout);
        }
    }
}
