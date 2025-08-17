package com.innovationit.fulgazipilotassociation.util;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.innovationit.fulgazipilotassociation.R;
import com.innovationit.fulgazipilotassociation.user_dropdown.Datum;

import java.util.List;

// Adapter for detailed layout (users with images)
public class DropdownAdapter extends ArrayAdapter<Datum> {
    private final LayoutInflater inflater;
    private final int resource;
    private final List<Datum> items;

    public DropdownAdapter(Context context, int resource, List<Datum> items) {
        super(context, resource, items);
        this.inflater = LayoutInflater.from(context);
        this.resource = resource;
        this.items = items;
    }

    @Override
    public View getDropDownView(int position, View convertView, ViewGroup parent) {
        View view = inflater.inflate(resource, parent, false);
        
        android.util.Log.d("DropdownAdapter", "Creating detailed dropdown view for position " + position);
        
        // Handle detailed layout (users with images)
        de.hdodenhof.circleimageview.CircleImageView accountImage = view.findViewById(R.id.accountImage);
        TextView dropdownText = view.findViewById(R.id.dropdownText);
        TextView dropdownSubText = view.findViewById(R.id.dropdownSubText);
        View divider = view.findViewById(R.id.dropdownDivider);

        Datum item = items.get(position);
        
        // Set name
        dropdownText.setText(item.getName() != null ? item.getName() : "Unknown");
        
        // Set phone number
        dropdownSubText.setText(item.getPhone() != null ? item.getPhone() : "No phone");
        
        android.util.Log.d("DropdownAdapter", "Detailed layout - Name: " + item.getName() + ", Phone: " + item.getPhone() + ", Image: " + item.getImage());
        
        // Load image if available
        if (item.getImage() != null && !item.getImage().isEmpty()) {
            String imageUrl = item.getImage();
            if (!imageUrl.startsWith("http")) {
                imageUrl = "https://pilotian2007.digiins.net" + imageUrl;
            }
            
            android.util.Log.d("DropdownAdapter", "Loading image: " + imageUrl);
            
            Glide.with(getContext())
                    .load(imageUrl)
                    .placeholder(R.drawable.ic_sup_person)
                    .error(R.drawable.ic_sup_person)
                    .into(accountImage);
        } else {
            accountImage.setImageResource(R.drawable.ic_sup_person);
            android.util.Log.d("DropdownAdapter", "Using placeholder image");
        }
        
        // Hide divider for last item
        if (position == items.size() - 1 && divider != null) {
            divider.setVisibility(View.GONE);
        }
        
        return view;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        // For the selected item (not dropdown), show a compact version
        View view = inflater.inflate(R.layout.simple_dropdown_item, parent, false);
        TextView textView = view.findViewById(R.id.dropdownText);
        Datum item = items.get(position);
        
        // Show name and phone in the selected view
        String displayText = item.getName() != null ? item.getName() : "Select User";
        if (item.getPhone() != null && !item.getPhone().isEmpty()) {
            displayText += " (" + item.getPhone() + ")";
        }
        
        textView.setText(displayText);
        textView.setTextSize(16);
        textView.setTextColor(getContext().getResources().getColor(R.color.black));
        
        android.util.Log.d("DropdownAdapter", "Selected view - Name: " + item.getName() + ", Phone: " + item.getPhone());
        
        return view;
    }
} 