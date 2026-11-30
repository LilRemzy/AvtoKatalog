package com.example.avtokatalog;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

/** FragmentStateAdapter za ViewPager2: vsak zavihek je en fragment s seznamom ene kategorije. */
public class KategorijeAdapter extends FragmentStateAdapter {

    private final String[] imena;

    public KategorijeAdapter(@NonNull FragmentActivity activity) {
        super(activity);
        imena = Kategorije.imena(activity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        return AvtoListFragment.nov(imena[position], false);
    }

    @Override
    public int getItemCount() {
        return imena.length;
    }
}
