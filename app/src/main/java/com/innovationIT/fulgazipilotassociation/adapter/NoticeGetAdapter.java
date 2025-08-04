package com.innovationIT.fulgazipilotassociation.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.bumptech.glide.Glide;
import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.utils.SessionManager;
import com.innovationIT.fulgazipilotassociation.notice.Datum;
import com.innovationIT.fulgazipilotassociation.utils.TextExpansionHelper;

import java.util.List;

public class NoticeGetAdapter extends RecyclerView.Adapter<NoticeGetAdapter.NoticeViewHolder> {
    private Context context;
    private List<Datum> noticeList;
    private SessionManager sessionManager;

    public NoticeGetAdapter(Context context, List<Datum> noticeList, SessionManager sessionManager) {
        this.context = context;
        this.noticeList = noticeList;
        this.sessionManager = sessionManager;
    }

    @NonNull
    @Override
    public NoticeGetAdapter.NoticeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_notice, parent, false);
        return new NoticeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoticeGetAdapter.NoticeViewHolder holder, int position) {
        Datum notice = noticeList.get(position);
        holder.title.setText(notice.getTitle());
        holder.date.setText("Published at: " + notice.getPostingTime());
        holder.editbtn.setVisibility(View.GONE);
        holder.deletebtn.setVisibility(View.GONE);
        
        // Setup expandable description
        TextExpansionHelper.setupExpandableText(holder.description, holder.readMoreBtn, notice.getDescription());

        
        // Enhanced image loading with slider support and debugging
        android.util.Log.d("NoticeGetAdapter", "Processing notice: " + notice.getTitle());
        android.util.Log.d("NoticeGetAdapter", "Image list: " + (notice.getImage() != null ? notice.getImage().size() : "null"));
        
        if (notice.getImage() != null && !notice.getImage().isEmpty()) {
            try {
                // Debug: Log each image URL
                for (int i = 0; i < notice.getImage().size(); i++) {
                    android.util.Log.d("NoticeGetAdapter", "Image " + i + " URL: " + notice.getImage().get(i).getUrl());
                }
                
                if (notice.getImage().size() > 1) {
                    // Multiple images - use slider
                    android.util.Log.d("NoticeGetAdapter", "Notice has " + notice.getImage().size() + " images, using slider");
                    holder.imageView.setVisibility(View.GONE);
                    holder.imageSlider.setVisibility(View.VISIBLE);
                    
                    NoticeImageSliderAdapter sliderAdapter = new NoticeImageSliderAdapter(context, notice.getImage());
                    holder.imageSlider.setAdapter(sliderAdapter);
                } else {
                    // Single image - use regular ImageView
                    android.util.Log.d("NoticeGetAdapter", "Notice has 1 image, using regular ImageView");
                    holder.imageSlider.setVisibility(View.GONE);
                    holder.imageView.setVisibility(View.VISIBLE);
                    
                    String imageUrl = notice.getImage().get(0).getUrl();
                    android.util.Log.d("NoticeGetAdapter", "Loading single image URL: " + imageUrl);
                    
                    if (imageUrl != null && !imageUrl.isEmpty()) {
                        Glide.with(context)
                                .load(imageUrl)
                                .into(holder.imageView);
                        android.util.Log.d("NoticeGetAdapter", "Glide load called for URL: " + imageUrl);
                    } else {
                        android.util.Log.w("NoticeGetAdapter", "Image URL is null or empty");
                        holder.imageView.setVisibility(View.GONE);
                    }
                }
            } catch (Exception e) {
                android.util.Log.e("NoticeGetAdapter", "Error loading image: " + e.getMessage());
                e.printStackTrace();
                holder.imageView.setVisibility(View.GONE);
                holder.imageSlider.setVisibility(View.GONE);
            }
        } else {
            android.util.Log.d("NoticeGetAdapter", "No image found for notice: " + notice.getTitle());
            holder.imageView.setVisibility(View.GONE);
            holder.imageSlider.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return noticeList.size();
    }

    public class NoticeViewHolder extends RecyclerView.ViewHolder {
        TextView title, description, date, readMoreBtn;
        ImageView imageView, editbtn, deletebtn;
        ViewPager2 imageSlider;
        
        public NoticeViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.title);
            description = itemView.findViewById(R.id.description);
            date = itemView.findViewById(R.id.date);
            readMoreBtn = itemView.findViewById(R.id.readMoreBtn);
            imageView = itemView.findViewById(R.id.image);
            imageSlider = itemView.findViewById(R.id.imageSlider);
            editbtn = itemView.findViewById(R.id.editIV);
            deletebtn = itemView.findViewById(R.id.deleteIV);
        }
    }
}
