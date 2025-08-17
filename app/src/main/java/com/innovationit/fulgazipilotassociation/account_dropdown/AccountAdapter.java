package com.innovationit.fulgazipilotassociation.account_dropdown;

import android.content.Context;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.List;

public class AccountAdapter extends ArrayAdapter<Datum> {

    private final List<Datum> fullList = new ArrayList<>();
    private final List<Datum> filteredList = new ArrayList<>();

    public AccountAdapter(@NonNull Context context, @NonNull List<Datum> data) {
        super(context, android.R.layout.simple_dropdown_item_1line, new ArrayList<>());
        setFullList(data);
    }

    public void setFullList(List<Datum> data) {
        fullList.clear();
        fullList.addAll(data);
        updateFilteredList("");  // Initialize with all or empty list
    }

    public void updateFilteredList(String query) {
        filteredList.clear();
        if (query.isEmpty()) {
            // Show nothing or all, here we show empty to reduce clutter
        } else {
            String lower = query.toLowerCase();
            for (Datum d : fullList) {
                if (d.getName().toLowerCase().contains(lower)) {
                    filteredList.add(d);
                }
            }
        }
        clear();
        addAll(filteredList);
        notifyDataSetChanged();
    }

    public void clearFilteredList() {
        filteredList.clear();
        clear();
        notifyDataSetChanged();
    }

    @Override
    public Datum getItem(int position) {
        if (position >= 0 && position < filteredList.size()) {
            return filteredList.get(position);
        }
        return null;
    }

    @Override
    public int getCount() {
        return filteredList.size();
    }

    @Override
    public long getItemId(int position) {
        Datum d = getItem(position);
        return d != null ? d.getId() : super.getItemId(position);
    }
}
