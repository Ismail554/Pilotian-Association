package com.innovationIT.fulgazipilotassociation.adapter;

import android.content.Context;
import android.provider.CalendarContract;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.events.Datum;
import com.innovationIT.fulgazipilotassociation.events.EventsResponse;

import java.util.List;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.EventViewHolder> {
    Context context;
    List<Datum> events;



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

    }

    @Override
    public int getItemCount() {
        return events.size();
    }

    public static class EventViewHolder extends RecyclerView.ViewHolder {
        public TextView eventID_TV, eventTitle_TV, evDes_TV;
        public  ImageView evImg_IV;
        public EventViewHolder(@NonNull View itemView) {
            super(itemView);

            evImg_IV = itemView.findViewById(R.id.eventImg_IV);
            eventID_TV = itemView.findViewById(R.id.eventsID_tv);
            eventTitle_TV = itemView.findViewById(R.id.eventTitle_tv);
            evDes_TV = itemView.findViewById(R.id.eventDescription_tv);


        }
    }
}
