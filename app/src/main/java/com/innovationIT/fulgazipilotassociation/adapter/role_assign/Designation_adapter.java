package com.innovationIT.fulgazipilotassociation.adapter.role_assign;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import java.util.ArrayList;
import java.util.Calendar;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.login.LoginResponse;
import com.innovationIT.fulgazipilotassociation.login.LogoutResponse;
import com.innovationIT.fulgazipilotassociation.model.role_assign.designation.Datum;
import com.innovationIT.fulgazipilotassociation.model.role_assign.designation.DesignationResponse;
import com.innovationIT.fulgazipilotassociation.RetroficClient;
import com.innovationIT.fulgazipilotassociation.api.ApiService;
import com.innovationIT.fulgazipilotassociation.utils.SessionManager;


import java.util.List;

public class Designation_adapter extends RecyclerView.Adapter<Designation_adapter.ViewHolder> {
    Context context;
    List<Datum> designationResponses;

    public Designation_adapter(Context context, List<Datum> designationResponses) {
        this.context = context;
        this.designationResponses = designationResponses;
    }

    @NonNull
    @Override
    public Designation_adapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater
                .from(parent.getContext())
                .inflate(R.layout.item_designation_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Designation_adapter.ViewHolder holder, int position) {
        holder.designation.setText("Designation: " + designationResponses.get(position).getName());
        holder.year.setText("Year of : " + designationResponses.get(position).getYear());
        // Format date to show only YYYY-MM-DD
        String createdAt = designationResponses.get(position).getCreatedAt();
        String updatedAt = designationResponses.get(position).getUpdatedAt();
        if (createdAt != null && createdAt.contains("T")) {
            createdAt = createdAt.split("T")[0];
        }
        if (updatedAt != null && updatedAt.contains("T")) {
            updatedAt = updatedAt.split("T")[0];
        }
        holder.createdAt.setText("Created At : " + createdAt);
        // Hide updatedAt if same as createdAt
        if (createdAt.equals(updatedAt)) {
            holder.updatedAt.setVisibility(View.GONE);
        } else {
            holder.updatedAt.setVisibility(View.VISIBLE);
            holder.updatedAt.setText("Updated At : " + updatedAt);
        }

        holder.editBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final int pos = holder.getAdapterPosition();
                final Datum datum = designationResponses.get(pos); // Make datum final for inner class
                // Show dialog to edit name and year using the update layout
                AlertDialog.Builder builder = new AlertDialog.Builder(context);
                builder.setTitle("Edit Designation");
                View dialogView = LayoutInflater.from(context).inflate(R.layout.item_update_designation, null);
                builder.setView(dialogView);

                EditText designationEt = dialogView.findViewById(R.id.designation_et);
                android.widget.AutoCompleteTextView yearEt = dialogView.findViewById(R.id.year_et);
                com.google.android.material.button.MaterialButton btnUpdate = dialogView.findViewById(R.id.btnUpdate);
                com.google.android.material.button.MaterialButton btnCancel = dialogView.findViewById(R.id.btnCancel);

                // Pre-fill fields
                designationEt.setText(datum.getName());
                yearEt.setText(datum.getYear());

                // Populate year dropdown (2025 to current year + 10)
                ArrayList<String> years = new ArrayList<>();
                int startYear = 2025;
                int endYear = Calendar.getInstance().get(Calendar.YEAR) + 10;
                for (int y = startYear; y <= endYear; y++) {
                    years.add(String.valueOf(y));
                }
                ArrayAdapter<String> yearAdapter = new ArrayAdapter<>(context, android.R.layout.simple_dropdown_item_1line, years);
                yearEt.setAdapter(yearAdapter);

                AlertDialog dialog = builder.create();

                btnUpdate.setOnClickListener(view -> {
                    String newName = designationEt.getText().toString().trim();
                    String newYearStr = yearEt.getText().toString().trim();
                    int tempYear = 0;
                    try { tempYear = Integer.parseInt(newYearStr); } catch (Exception e) {}
                    final int finalNewYear = tempYear;
                    final String finalNewName = newName;
                    if (finalNewName.isEmpty() || finalNewYear == 0) {
                        Toast.makeText(context, "Name and year required", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    // Call API to update
                    SessionManager sessionManager = new SessionManager(context);
                    String rawToken = sessionManager.getToken();
                    String token = rawToken != null && !rawToken.isEmpty() ? (rawToken.startsWith("Bearer ") ? rawToken : "Bearer " + rawToken) : "";
                    ApiService apiService = RetroficClient.getRetrofit().create(ApiService.class);
                    apiService.updateDesignation(token, datum.getId(), finalNewName, finalNewYear)
                        .enqueue(new retrofit2.Callback<LogoutResponse>() {
                            @Override
                            public void onResponse(retrofit2.Call<LogoutResponse> call, retrofit2.Response<LogoutResponse> response) {
                                if (response.isSuccessful() && response.body() != null && "success".equalsIgnoreCase(response.body().getStatus())) {
                                    datum.setName(finalNewName);
                                    datum.setYear(String.valueOf(finalNewYear));
                                    notifyItemChanged(pos);
                                    Toast.makeText(context, "Updated successfully", Toast.LENGTH_SHORT).show();
                                    dialog.dismiss();
                                } else if (response.body() != null) {
                                    Toast.makeText(context, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                                } else {
                                    Toast.makeText(context, "Update failed", Toast.LENGTH_SHORT).show();
                                }
                            }
                            @Override
                            public void onFailure(retrofit2.Call<LogoutResponse> call, Throwable t) {
                                Toast.makeText(context, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        });
                });
                btnCancel.setOnClickListener(view -> dialog.dismiss());
                dialog.show();
            }
        });
       holder.deleteBtn.setOnClickListener(new View.OnClickListener() {
           @Override
           public void onClick(View v) {
               // Confirm deletion
               new AlertDialog.Builder(context)
                   .setTitle("Delete Designation")
                   .setMessage("Are you sure you want to delete this designation?")
                   .setPositiveButton("Delete", (dialog, which) -> {
                       Datum datum = designationResponses.get(position);
                       int id = datum.getId();
                       SessionManager sessionManager = new SessionManager(context);
                       String rawToken = sessionManager.getToken();
                       String token = rawToken != null && !rawToken.isEmpty() ? (rawToken.startsWith("Bearer ") ? rawToken : "Bearer " + rawToken) : "";
                       ApiService apiService = RetroficClient.getRetrofit().create(ApiService.class);
                       apiService.deleteDesignation(token, id)
                           .enqueue(new retrofit2.Callback<LoginResponse>() {
                               @Override
                               public void onResponse(retrofit2.Call<com.innovationIT.fulgazipilotassociation.login.LoginResponse> call, retrofit2.Response<com.innovationIT.fulgazipilotassociation.login.LoginResponse> response) {
                                   if (response.isSuccessful() && response.body() != null ) {
                                       designationResponses.remove(position);
                                       notifyItemRemoved(position);
                                       notifyItemRangeChanged(position, designationResponses.size());
                                       Toast.makeText(context, "Deleted successfully", Toast.LENGTH_SHORT).show();
                                   } else if (response.body() != null) {
                                       Toast.makeText(context, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                                   } else {
                                       Toast.makeText(context, "Delete failed", Toast.LENGTH_SHORT).show();
                                   }
                               }
                               @Override
                               public void onFailure(retrofit2.Call<com.innovationIT.fulgazipilotassociation.login.LoginResponse> call, Throwable t) {
                                   Toast.makeText(context, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                               }
                           });
                   })
                   .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                   .show();
           }
       });
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Datum datum = designationResponses.get(position);
                android.content.Intent intent = new android.content.Intent(context, com.innovationIT.fulgazipilotassociation.activity.role_assign.DesignationDetailsActivity.class);
                intent.putExtra("id", datum.getId());
                intent.putExtra("name", datum.getName());
                intent.putExtra("year", datum.getYear());
                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return designationResponses.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView designation, year, createdAt, updatedAt;
        ImageButton editBtn, deleteBtn;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            deleteBtn = itemView.findViewById(R.id.deleteBtn);
            editBtn = itemView.findViewById(R.id.editBtn);
            designation = itemView.findViewById(R.id.designation_tv);
            year = itemView.findViewById(R.id.year_tv);
            createdAt = itemView.findViewById(R.id.createdAt_tv);
            updatedAt = itemView.findViewById(R.id.updated_tv);

        }
    }
}
