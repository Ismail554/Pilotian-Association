package com.innovationIT.fulgazipilotassociation.adapter;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.bumptech.glide.Glide;
import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.RetroficClient;
import com.innovationIT.fulgazipilotassociation.activity.EditEventActivity;
import com.innovationIT.fulgazipilotassociation.activity.EditNoticeActivity;
import com.innovationIT.fulgazipilotassociation.api.ApiService;
import com.innovationIT.fulgazipilotassociation.login.LogoutResponse;
import com.innovationIT.fulgazipilotassociation.notice.Datum;
import com.innovationIT.fulgazipilotassociation.utils.SessionManager;
import com.innovationIT.fulgazipilotassociation.utils.TextExpansionHelper;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NoticeAdapter extends RecyclerView.Adapter<NoticeAdapter.NoticeViewHolder> {
    private Context context;
    private List<Datum> noticeList;
    private SessionManager sessionManager;

    public NoticeAdapter(Context context, List<Datum> noticeList) {
        this.context = context;
        this.noticeList = noticeList;
    }

    @NonNull
    @Override
    public NoticeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_notice, parent, false);
        return new NoticeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoticeViewHolder holder, int position) {
        Datum notice = noticeList.get(position);

        holder.title.setText(notice.getTitle());
        holder.date.setText("Published at: "+ notice.getPostingTime());
        
        // Setup expandable description
        TextExpansionHelper.setupExpandableText(holder.description, holder.readMoreBtn, notice.getDescription());

        // Enhanced image loading with slider support
        android.util.Log.d("NoticeAdapter", "Processing notice: " + notice.getTitle());
        android.util.Log.d("NoticeAdapter", "Image list: " + (notice.getImage() != null ? notice.getImage().size() : "null"));
        
        if (notice.getImage() != null && !notice.getImage().isEmpty()) {
            try {
                // Debug: Log each image URL
                for (int i = 0; i < notice.getImage().size(); i++) {
                    android.util.Log.d("NoticeAdapter", "Image " + i + " URL: " + notice.getImage().get(i).getUrl());
                }
                
                if (notice.getImage().size() > 1) {
                    // Multiple images - use slider
                    android.util.Log.d("NoticeAdapter", "Notice has " + notice.getImage().size() + " images, using slider");
                    holder.imageView.setVisibility(View.GONE);
                    holder.imageSlider.setVisibility(View.VISIBLE);
                    
                    NoticeImageSliderAdapter sliderAdapter = new NoticeImageSliderAdapter(context, notice.getImage());
                    holder.imageSlider.setAdapter(sliderAdapter);
                } else {
                    // Single image - use regular ImageView
                    android.util.Log.d("NoticeAdapter", "Notice has 1 image, using regular ImageView");
                    holder.imageSlider.setVisibility(View.GONE);
                    holder.imageView.setVisibility(View.VISIBLE);
                    
                    String imageUrl = notice.getImage().get(0).getUrl();
                    android.util.Log.d("NoticeAdapter", "Loading single image URL: " + imageUrl);
                    
                    if (imageUrl != null && !imageUrl.isEmpty()) {
                        Glide.with(context)
                                .load(imageUrl)
                                .into(holder.imageView);
                        android.util.Log.d("NoticeAdapter", "Glide load called for URL: " + imageUrl);
                    } else {
                        android.util.Log.w("NoticeAdapter", "Image URL is null or empty");
                        holder.imageView.setVisibility(View.GONE);
                    }
                }
            } catch (Exception e) {
                android.util.Log.e("NoticeAdapter", "Error loading image: " + e.getMessage());
                e.printStackTrace();
                holder.imageView.setVisibility(View.GONE);
                holder.imageSlider.setVisibility(View.GONE);
            }
        } else {
            android.util.Log.d("NoticeAdapter", "No image found for notice: " + notice.getTitle());
            holder.imageView.setVisibility(View.GONE);
            holder.imageSlider.setVisibility(View.GONE);
        }

        holder.deleteIV.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new AlertDialog.Builder(context)
                        .setTitle("Confirmation")
                        .setMessage("Are you sure you want to delete this notice?")
                        .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                deleteNotice(notice.getId());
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

        holder.editIV.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, EditNoticeActivity.class);
                intent.putExtra("notice",notice);
                context.startActivity(intent);
            }
        });
    }

    private void deleteNotice(Integer id) {
        sessionManager = new SessionManager(context);
        String savedToken = sessionManager.getToken();
        ApiService apiService = RetroficClient.getRetrofit().create(ApiService.class);
        apiService.deleteNotice("Bearer " +savedToken,id).enqueue(new Callback<LogoutResponse>() {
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
        return noticeList.size();
    }

    public static class NoticeViewHolder extends RecyclerView.ViewHolder {
        TextView title, description, date, readMoreBtn;
        ImageView imageView, editIV, deleteIV;
        ViewPager2 imageSlider;

        public NoticeViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.title);
            description = itemView.findViewById(R.id.description);
            date = itemView.findViewById(R.id.date);
            readMoreBtn = itemView.findViewById(R.id.readMoreBtn);
            imageView = itemView.findViewById(R.id.image);
            imageSlider = itemView.findViewById(R.id.imageSlider);
            editIV = itemView.findViewById(R.id.editIV);
            deleteIV = itemView.findViewById(R.id.deleteIV);
        }
    }
}
