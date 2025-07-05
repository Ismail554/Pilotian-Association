package com.innovationIT.fulgazipilotassociation.adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.innovationIT.fulgazipilotassociation.fragments.PaidFragment;
import com.innovationIT.fulgazipilotassociation.fragments.UnpaidFragment;

public class ViewPager_Adapter extends FragmentStateAdapter {

    public ViewPager_Adapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position){
            case 0:
                return new PaidFragment();
            case 1:
                return new UnpaidFragment();
            default:
                return new PaidFragment();
        }

    }

    @Override
    public int getItemCount() {

        return 2;
    }
}
