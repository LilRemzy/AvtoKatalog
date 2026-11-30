package com.example.avtokatalog;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/** Adapter za horizontalni vrtiljak (Carousel) priporočenih avtomobilov. */
public class CarouselAdapter extends RecyclerView.Adapter<CarouselAdapter.VH> {

    public interface Klik {
        void onKlik(Avto a);
    }

    private final List<Avto> seznam;
    private final Klik klik;

    public CarouselAdapter(List<Avto> seznam, Klik klik) {
        this.seznam = seznam;
        this.klik = klik;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_carousel, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Avto a = seznam.get(position);
        Context c = h.itemView.getContext();
        h.slika.setImageResource(Kategorije.slika(c, a.kategorija));
        h.naziv.setText(a.naziv);
        h.kategorija.setText(a.kategorija);
        h.itemView.setOnClickListener(v -> klik.onKlik(a));
    }

    @Override
    public int getItemCount() {
        return seznam.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final ImageView slika;
        final TextView naziv;
        final TextView kategorija;

        VH(@NonNull View v) {
            super(v);
            slika = v.findViewById(R.id.iv_slika);
            naziv = v.findViewById(R.id.tv_naziv);
            kategorija = v.findViewById(R.id.tv_kategorija);
        }
    }
}
