package com.innovationIT.fulgazipilotassociation.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.events.Image;

import java.util.List;
import android.util.Log;

public class EventImageSliderAdapter extends RecyclerView.Adapter<EventImageSliderAdapter.ViewHolder> {
    private Context context;
    private List<Image> images;
    private boolean isAdmin;
    private OnImageDeleteListener deleteListener;
    private int eventId;

    public interface OnImageDeleteListener {
        void onDeleteImage(int eventId, String imageFileName);
    }

    public EventImageSliderAdapter(Context context, List<Image> images, boolean isAdmin, OnImageDeleteListener deleteListener, int eventId) {
        this.context = context;
        this.images = images;
        this.isAdmin = isAdmin;
        this.deleteListener = deleteListener;
        this.eventId = eventId;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_event_image, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String imageUrl = images.get(position).getUrl();
        String imageFileName = images.get(position).getFileName();
        Log.d("SliderAdapter", "isAdmin: " + isAdmin + ", position: " + position);
        if (imageUrl != null && !imageUrl.isEmpty()) {
            Glide.with(context)
                    .load(imageUrl)
                    .placeholder(R.drawable.ic_profile)
                    .error(R.drawable.ic_about)
                    .into(holder.imageView);
        }
        holder.btnDelete.setVisibility(View.VISIBLE);
        holder.btnDelete.setOnClickListener(v -> {
//            Log.d("DeleteButton", "Clicked for eventId: " + eventId + ", fileName: " + imageFileName);
//            Toast.makeText(context, "Delete clicked: " + imageFileName, Toast.LENGTH_SHORT).show();
            if (deleteListener != null) {
                deleteListener.onDeleteImage(eventId, imageFileName);
            }
        });
        // Uncomment below for normal admin logic
        /*
        if (isAdmin) {
            holder.btnDelete.setVisibility(View.VISIBLE);
            holder.btnDelete.setOnClickListener(v -> {
                if (deleteListener != null) {
                    deleteListener.onDeleteImage(eventId, imageFileName);
                }
            });
        } else {
            holder.btnDelete.setVisibility(View.GONE);
        }
        */
    }

    @Override
    public int getItemCount() {
        return images.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        ImageButton btnDelete;

        ViewHolder(View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.imageView_slider);
            btnDelete = itemView.findViewById(R.id.btn_delete_image);
        }
    }
}

