package com.innovationIT.fulgazipilotassociation.adapter;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.provider.CalendarContract;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.RetroficClient;
import com.innovationIT.fulgazipilotassociation.activity.AddEventActivity;
import com.innovationIT.fulgazipilotassociation.activity.EditEventActivity;
import com.innovationIT.fulgazipilotassociation.activity.EventActivity;
import com.innovationIT.fulgazipilotassociation.api.ApiService;
import com.innovationIT.fulgazipilotassociation.events.Datum;
import com.innovationIT.fulgazipilotassociation.events.EventsResponse;
import com.innovationIT.fulgazipilotassociation.login.LogoutResponse;
import com.innovationIT.fulgazipilotassociation.utils.SessionManager;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.EventViewHolder> {
    Context context;
    List<Datum> events;
    private SessionManager sessionManager;


    public EventAdapter(Context context, List<Datum> events) {
        this.context = context;
        this.events = events;
    }

    @NonNull
    @Override
    public EventAdapter.EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_events, parent, false);
        return new EventViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EventAdapter.EventViewHolder holder, int position) {
        Datum datum = events.get(position);

        holder.eventID_TV.setText("Event ID: " + datum.getId());
        holder.eventTitle_TV.setText(datum.getEventName());
        holder.evDes_TV.setText(datum.getDescription());

        //Glide.with(context).load(datum.getImage()).into(holder.evImg_IV);

        if (datum.getImage() != null) {
            Glide.with(context)
                    .load(datum.getImage())
                    .placeholder(R.drawable.ic_profile)
                    .error(R.drawable.gallery_vec)
                    .into(holder.evImg_IV);
        } else {
            holder.evImg_IV.setImageResource(R.drawable.gallery_vec);
        }

        holder.deleteButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new AlertDialog.Builder(context)
                        .setTitle("Confirmation")
                        .setMessage("Are you sure you want to Delete this event?")
                        .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                deleteEvent(datum.getId());
                            }
                        })
                        .setNegativeButton("No", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                dialog.dismiss();
                            }
                        })
                        .setIcon(android.R.drawable.ic_delete)
                        .show();
            }
        });

        holder.editButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, EditEventActivity.class);
                intent.putExtra("event",datum);
                context.startActivity(intent);
            }
        });

    }

    private void deleteEvent(Integer id) {
        sessionManager = new SessionManager(context);
        String savedToken = sessionManager.getToken();
        ApiService apiService = RetroficClient.getRetrofit().create(ApiService.class);
        apiService.deleteEvent("Bearer " +savedToken,id).enqueue(new Callback<LogoutResponse>() {
            @Override
            public void onResponse(Call<LogoutResponse> call, Response<LogoutResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    LogoutResponse eventResponse = response.body();
                    if (eventResponse.getStatus().equals("success")) {
                        Toast.makeText(context, "Deleted successfully", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(context, "Failed: " + eventResponse.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(context, "Failed to Delete", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<LogoutResponse> call, Throwable t) {
                Toast.makeText(context, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return events.size();
    }

    public static class EventViewHolder extends RecyclerView.ViewHolder {
        public TextView eventID_TV, eventTitle_TV, evDes_TV;
        public  ImageView evImg_IV;
        public ImageButton deleteButton,editButton;
        public EventViewHolder(@NonNull View itemView) {
            super(itemView);

            evImg_IV = itemView.findViewById(R.id.eventImg_IV);
            eventID_TV = itemView.findViewById(R.id.eventsID_tv);
            eventTitle_TV = itemView.findViewById(R.id.eventTitle_tv);
            evDes_TV = itemView.findViewById(R.id.eventDescription_tv);
            deleteButton = itemView.findViewById(R.id.deleteButton);
            editButton = itemView.findViewById(R.id.editButton);
        }
    }
}
