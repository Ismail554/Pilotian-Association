package com.innovationit.fulgazipilotassociation.adapter;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.innovationit.fulgazipilotassociation.R;
import com.innovationit.fulgazipilotassociation.events.Image;

import java.util.List;
import android.util.Log;

public class EventImageSliderAdapter extends RecyclerView.Adapter<EventImageSliderAdapter.ViewHolder> {
    private Context context;
    private List<Image> images;
    private boolean isAdmin;
    private OnImageDeleteListener deleteListener;
    private int eventId;
    private TextView imageCountBadge;

    public interface OnImageDeleteListener {
        void onDeleteImage(int eventId, String imageFileName);
    }

    public EventImageSliderAdapter(Context context, List<Image> images, boolean isAdmin, OnImageDeleteListener deleteListener, int eventId, TextView imageCountBadge) {
        this.context = context;
        this.images = images;
        this.isAdmin = isAdmin;
        this.deleteListener = deleteListener;
        this.eventId = eventId;
        this.imageCountBadge = imageCountBadge;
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
        
        // Update image count badge with current position
        if (imageCountBadge != null) {
            imageCountBadge.setText((position + 1) + "/" + images.size());
        }
        
        // Hide the delete button since we're using long press now
        holder.btnDelete.setVisibility(View.GONE);
        
        // Set up long press listener for image deletion (only for admin users)
        if (isAdmin) {
            holder.imageView.setOnLongClickListener(v -> {
                showDeleteConfirmationDialog(imageFileName);
                return true; // Consume the long press event
            });
        }
    }
    
    private void showDeleteConfirmationDialog(String imageFileName) {
        new AlertDialog.Builder(context)
                .setTitle("সতর্কতা")
                .setMessage("আপনি কি নিশ্চিত যে ইভেন্ট ছবি মুছতে চান?")
                .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (deleteListener != null) {
                            deleteListener.onDeleteImage(eventId, imageFileName);
                        }
                        dialog.dismiss();
                    }
                })
                .setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                })
                .setIcon(android.R.drawable.ic_delete)
                .show();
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

