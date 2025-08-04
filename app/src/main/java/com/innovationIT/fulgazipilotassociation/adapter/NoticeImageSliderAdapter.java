package com.innovationIT.fulgazipilotassociation.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.notice.Image;

import java.util.List;

public class NoticeImageSliderAdapter extends RecyclerView.Adapter<NoticeImageSliderAdapter.SliderViewHolder> {
    private Context context;
    private List<Image> imageList;

    public NoticeImageSliderAdapter(Context context, List<Image> imageList) {
        this.context = context;
        this.imageList = imageList;
    }

    @NonNull
    @Override
    public SliderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_image_slider, parent, false);
        return new SliderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SliderViewHolder holder, int position) {
        Image image = imageList.get(position);
        
        if (image != null && image.getUrl() != null) {
            Glide.with(context)
                    .load(image.getUrl())
                    .into(holder.imageView);
        }
        
        // Show image counter (e.g., "1/4", "2/4")
        holder.imageCounter.setText((position + 1) + "/" + imageList.size());
    }

    @Override
    public int getItemCount() {
        return imageList != null ? imageList.size() : 0;
    }

    public static class SliderViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView imageCounter;

        public SliderViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.sliderImageView);
            imageCounter = itemView.findViewById(R.id.imageCounter);
        }
    }
} 