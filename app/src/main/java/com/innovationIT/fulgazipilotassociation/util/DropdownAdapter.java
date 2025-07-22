package com.innovationIT.fulgazipilotassociation.util;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import com.innovationIT.fulgazipilotassociation.R;

import java.util.List;

public class DropdownAdapter extends ArrayAdapter<String> {
    private final LayoutInflater inflater;
    private final int resource;
    private final List<String> items;

    public DropdownAdapter(Context context, int resource, List<String> items) {
        super(context, resource, items);
        this.inflater = LayoutInflater.from(context);
        this.resource = resource;
        this.items = items;
    }

    @Override
    public View getDropDownView(int position, View convertView, ViewGroup parent) {
        View view = inflater.inflate(resource, parent, false);
        TextView text = view.findViewById(R.id.dropdownText);
        View divider = view.findViewById(R.id.dropdownDivider);

        text.setText(items.get(position));
        // Hide divider for last item
        if (position == items.size() - 1 && divider != null) {
            divider.setVisibility(View.GONE);
        }
        return view;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        // For the selected item (not dropdown), just show the text with padding
        TextView textView = new TextView(getContext());
        textView.setText(items.get(position));
        textView.setTextSize(18);
        textView.setPadding(20, 14, 20, 14);
        textView.setTextColor(getContext().getResources().getColor(R.color.black));
        return textView;
    }
} 