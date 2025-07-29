package com.innovationIT.fulgazipilotassociation.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.account_dropdown.Datum;

import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class CustomAccountDropdownAdapter extends ArrayAdapter<Datum> {
    private final LayoutInflater inflater;
    private final int resource;

    public CustomAccountDropdownAdapter(Context context, int resource, List<Datum> items) {
        super(context, resource, items);
        this.inflater = LayoutInflater.from(context);
        this.resource = resource;
    }

    @Override
    public View getDropDownView(int position, View convertView, ViewGroup parent) {
        View view = convertView;
        if (view == null) {
            view = inflater.inflate(resource, parent, false);
        }
        Datum account = getItem(position);
        TextView nameText = view.findViewById(R.id.acc_holder_name);
        TextView phoneText = view.findViewById(R.id.acc_holder_phone);
        CircleImageView image = view.findViewById(R.id.acc_img);

        nameText.setText(account != null && account.getName() != null ? account.getName() : "");
        phoneText.setText(account != null && account.getPhone() != null ? account.getPhone() : "");
        if (account != null && account.getImage() != null && !account.getImage().isEmpty()) {
            Glide.with(getContext())
                .load(account.getImage())
                .placeholder(R.drawable.ic_man)
                .error(R.drawable.ic_man)
                .into(image);
        } else {
            image.setImageResource(R.drawable.ic_man);
        }
        return view;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        // For the selected item (not dropdown), just show the name
        TextView textView = new TextView(getContext());
        Datum account = getItem(position);
        textView.setText(account != null && account.getName() != null ? account.getName() : "");
        textView.setTextSize(18);
        textView.setPadding(20, 14, 20, 14);
        textView.setTextColor(getContext().getResources().getColor(R.color.black));
        return textView;
    }
} 