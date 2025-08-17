package com.innovationit.fulgazipilotassociation.adapter;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.innovationit.fulgazipilotassociation.R;
import com.innovationit.fulgazipilotassociation.RetroficClient;
import com.innovationit.fulgazipilotassociation.activity.EditEventActivity;
import com.innovationit.fulgazipilotassociation.api.ApiService;
import com.innovationit.fulgazipilotassociation.events.Datum;
import com.innovationit.fulgazipilotassociation.events.Image;
import com.innovationit.fulgazipilotassociation.login.LogoutResponse;
import com.innovationit.fulgazipilotassociation.utils.SessionManager;
import com.innovationit.fulgazipilotassociation.utils.TextExpansionHelper;
import com.innovationit.fulgazipilotassociation.api.DeleteImageResponse;
import java.util.ArrayList;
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
        // Get the event from the fetched events list
        Datum datum = events.get(position);
        holder.eventID_TV.setText(datum.getId() +"  ");
        holder.eventTitle_TV.setText(datum.getEventName());
        
        // Setup expandable description
        TextExpansionHelper.setupExpandableText(holder.evDes_TV, holder.readMoreBtn, datum.getDescription());

        // Get the image list from the event
        List<Image> imageList = datum.getImage();
        sessionManager = new SessionManager(context);
        boolean isAdmin = sessionManager.getUserType() == 1;
        
        if (imageList != null && !imageList.isEmpty()) {
            // Show image slider and badge
            holder.imageSlider.setVisibility(View.VISIBLE);
            holder.imageCountBadge.setVisibility(View.VISIBLE);
            holder.imageCountBadge.setText(String.valueOf(imageList.size()));
            
            // Pass the eventId and image fileName to the delete callback
            EventImageSliderAdapter sliderAdapter = new EventImageSliderAdapter(
                context,
                imageList,
                isAdmin,
                (eventId, imageFileName) -> {
                    // Call the delete API directly
                    deleteEventImage(eventId, imageFileName);
                },
                datum.getId(), // Pass the eventId to the adapter
                holder.imageCountBadge // Pass the badge to update count
            );
            holder.imageSlider.setAdapter(sliderAdapter);
            
            // Set up page change listener to update image count badge
            holder.imageSlider.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
                @Override
                public void onPageSelected(int position) {
                    super.onPageSelected(position);
                    holder.imageCountBadge.setText((position + 1) + "/" + imageList.size());
                }
            });
        } else {
            // Hide image slider and badge when no images
            holder.eventImg_frame.setVisibility(View.GONE);
            holder.imageCountBadge.setVisibility(View.GONE);
        }




        holder.deleteButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new AlertDialog.Builder(context)
                        .setTitle("সতর্কতা")
                        .setMessage("আপনি কি নিশ্চিত যে এই ইভেন্টটি মুছতে চান?")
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


//        holder.evImg_IV.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                int imageCount = datum.getImage() != null ? datum.getImage().size() : 0;
//                String message = "Event: " + datum.getEventName() + "\n";
//                message += "Total Images: " + imageCount + "\n";
//
//                if (imageCount > 0) {
//                    message += "First Image: " + datum.getImage().get(0).getUrl();
//                    if (imageCount > 1) {
//                        message += "\n(+" + (imageCount - 1) + " more images)";
//                    }
//                }
//
//                Toast.makeText(context, message, Toast.LENGTH_LONG).show();
//                Log.d("EventAdapter", "Image clicked for event: " + datum.getEventName() + " with " + imageCount + " images");
//            }
//        });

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
                        Toast.makeText(context, "সফলভাবে ডিলিট করা হয়েছে", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(context, "ডিলিট সফল হয়নি।" + eventResponse.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(context, "ডিলিট করা যায়নি।", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<LogoutResponse> call, Throwable t) {
                Toast.makeText(context, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void deleteEventImage(int eventId, String imageFileName) {
        sessionManager = new SessionManager(context);
        String savedToken = sessionManager.getToken();
        ApiService apiService = RetroficClient.getRetrofit().create(ApiService.class);

        List<String> imageFileNames = new ArrayList<>();
        imageFileNames.add(imageFileName);

        apiService.deleteEventImages("Bearer " + savedToken, eventId, imageFileNames)
            .enqueue(new Callback<DeleteImageResponse>() {
                @Override
                public void onResponse(Call<DeleteImageResponse> call, Response<DeleteImageResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        DeleteImageResponse resp = response.body();
                        Toast.makeText(context, resp.getMessage(), Toast.LENGTH_SHORT).show();
                        
                        // Find the event and remove the deleted image
                        for (Datum event : events) {
                            if (event.getId() == eventId) {
                                List<Image> images = event.getImage();
                                if (images != null) {
                                    images.removeIf(img -> imageFileName.equals(img.getFileName()));
                                    // Update the UI
                                    notifyDataSetChanged();
                                }
                                break;
                            }
                        }
                    } else {
                        Toast.makeText(context, "Error: " + response.code(), Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<DeleteImageResponse> call, Throwable t) {
                    Toast.makeText(context, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
    }

    @Override
    public int getItemCount() {
        return events.size();
    }

    public void updateEvents(List<Datum> newEvents) {
        this.events = newEvents;
        notifyDataSetChanged();
        Log.d("EventAdapter", "Events list updated with " + newEvents.size() + " events");
    }

    public static class EventViewHolder extends RecyclerView.ViewHolder {
        public TextView eventID_TV, eventTitle_TV, evDes_TV, imageCountBadge, readMoreBtn;
        public ImageButton deleteButton,editButton;
        public ViewPager2 imageSlider;
        public FrameLayout eventImg_frame;
        public EventViewHolder(@NonNull View itemView) {
            super(itemView);

            eventID_TV = itemView.findViewById(R.id.eventsID_tv);
            eventTitle_TV = itemView.findViewById(R.id.eventTitle_tv);
            evDes_TV = itemView.findViewById(R.id.eventDescription_tv);
            readMoreBtn = itemView.findViewById(R.id.readMoreBtn);
            deleteButton = itemView.findViewById(R.id.deleteButton);
            editButton = itemView.findViewById(R.id.editButton);
            imageCountBadge = itemView.findViewById(R.id.imageCountBadge);
            imageSlider = itemView.findViewById(R.id.eventImg_IV);
            eventImg_frame = itemView.findViewById(R.id.eventImg_frame);
        }
    }
}