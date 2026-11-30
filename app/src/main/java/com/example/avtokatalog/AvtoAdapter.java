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

/** Adapter za RecyclerView: seznamski (LinearLayoutManager) ali mrežni (GridLayoutManager) prikaz. */
public class AvtoAdapter extends RecyclerView.Adapter<AvtoAdapter.VH> {

    public interface Listener {
        void onKlik(Avto a);

        void onDolgKlik(Avto a);

        /** Pogled se registrira za kontekstni meni (registerForContextMenu). */
        void registriraj(View v);
    }

    private final List<Avto> seznam;
    private final boolean mreza;
    private final Listener listener;

    public AvtoAdapter(List<Avto> seznam, boolean mreza, Listener listener) {
        this.seznam = seznam;
        this.mreza = mreza;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(mreza ? R.layout.item_avto_grid : R.layout.item_avto_list, parent, false);
        listener.registriraj(v);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Avto a = seznam.get(position);
        Context c = h.itemView.getContext();
        h.slika.setImageResource(Kategorije.slika(c, a.kategorija));
        h.naziv.setText(a.naziv);
        h.opis.setText(a.opis);
        h.cena.setText(a.cenaBesedilo());
        h.srce.setVisibility(a.priljubljeno ? View.VISIBLE : View.GONE);

        h.itemView.setOnClickListener(v -> listener.onKlik(a));
        // false => dogodek ni "porabljen", zato sistem prikaže kontekstni meni
        h.itemView.setOnLongClickListener(v -> {
            listener.onDolgKlik(a);
            return false;
        });
    }

    @Override
    public int getItemCount() {
        return seznam.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final ImageView slika;
        final ImageView srce;
        final TextView naziv;
        final TextView opis;
        final TextView cena;

        VH(@NonNull View v) {
            super(v);
            slika = v.findViewById(R.id.iv_slika);
            srce = v.findViewById(R.id.iv_priljubljeno);
            naziv = v.findViewById(R.id.tv_naziv);
            opis = v.findViewById(R.id.tv_opis);
            cena = v.findViewById(R.id.tv_cena);
        }
    }
}
