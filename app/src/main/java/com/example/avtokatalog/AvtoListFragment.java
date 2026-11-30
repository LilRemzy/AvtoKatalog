package com.example.avtokatalog;

import android.content.Context;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.snackbar.Snackbar;

import java.util.List;

/**
 * Fragment s seznamom (ali mrežo) avtomobilov ene kategorije, priljubljenih ali rezultatov iskanja.
 * Vsebuje kontekstni meni (dolg dotik na element).
 */
public class AvtoListFragment extends Fragment implements AvtoAdapter.Listener {

    private static final String ARG_KATEGORIJA = "kategorija";
    private static final String ARG_PRILJUBLJENE = "priljubljene";

    /** Fragment, v katerem se je zgodil zadnji dolg dotik (potrebno za pravilen onContextItemSelected). */
    private static AvtoListFragment zadnjiDolgiKlik;

    public static AvtoListFragment nov(@Nullable String kategorija, boolean samoPriljubljene) {
        AvtoListFragment f = new AvtoListFragment();
        Bundle b = new Bundle();
        b.putString(ARG_KATEGORIJA, kategorija);
        b.putBoolean(ARG_PRILJUBLJENE, samoPriljubljene);
        f.setArguments(b);
        return f;
    }

    private RecyclerView rv;
    private TextView prazno;
    private String kategorija;
    private boolean samoPriljubljene;
    private Avto izbran;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Bundle args = requireArguments();
        kategorija = args.getString(ARG_KATEGORIJA);
        samoPriljubljene = args.getBoolean(ARG_PRILJUBLJENE);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_avto_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        rv = view.findViewById(R.id.rv);
        prazno = view.findViewById(R.id.tv_prazno);
    }

    @Override
    public void onStart() {
        super.onStart();
        reload();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (zadnjiDolgiKlik == this) {
            zadnjiDolgiKlik = null;
        }
        rv = null;
    }

    /** Ponovno prebere podatke iz zbirke ob upoštevanju iskanja, razvrščanja, filtra in prikaza. */
    public void reload() {
        if (rv == null || !isAdded() || !(getActivity() instanceof MainActivity)) {
            return;
        }
        Context c = requireContext();
        MainActivity activity = (MainActivity) requireActivity();
        Prefs prefs = new Prefs(c);

        boolean filterPriljubljene = samoPriljubljene || prefs.samoPriljubljene();
        List<Avto> seznam = DbHelper.get(c).poizvedba(
                kategorija, filterPriljubljene, activity.getIskanje(), prefs.razvrscanje());

        boolean mreza = prefs.mreza();
        rv.setLayoutManager(mreza ? new GridLayoutManager(c, 2) : new LinearLayoutManager(c));
        rv.setAdapter(new AvtoAdapter(seznam, mreza, this));
        prazno.setVisibility(seznam.isEmpty() ? View.VISIBLE : View.GONE);
    }

    // ------------------------------------------------------------------ AvtoAdapter.Listener

    @Override
    public void onKlik(Avto a) {
        // Descendant Navigation: s seznama na podrobnosti
        startActivity(DetailActivity.intent(requireContext(), a.id));
    }

    @Override
    public void onDolgKlik(Avto a) {
        izbran = a;
        zadnjiDolgiKlik = this;
    }

    @Override
    public void registriraj(View v) {
        registerForContextMenu(v);
    }

    // ------------------------------------------------------------------ kontekstni meni

    @Override
    public void onCreateContextMenu(@NonNull ContextMenu menu, @NonNull View v,
                                    @Nullable ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        if (izbran == null) {
            return;
        }
        requireActivity().getMenuInflater().inflate(R.menu.context_menu, menu);
        menu.setHeaderTitle(izbran.naziv);
        menu.findItem(R.id.ctx_priljubljeno).setTitle(
                izbran.priljubljeno ? R.string.odstrani_iz_priljubljenih : R.string.dodaj_med_priljubljene);
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        // Vsi fragmenti prejmejo dogodek - obdela ga samo tisti, v katerem je bil dolg dotik.
        if (zadnjiDolgiKlik != this || izbran == null) {
            return false;
        }
        Avto a = izbran;
        Context c = requireContext();
        int id = item.getItemId();

        if (id == R.id.ctx_uredi) {
            AvtoActions.uredi(c, a.id);
        } else if (id == R.id.ctx_deli) {
            AvtoActions.deli(c, a);
        } else if (id == R.id.ctx_izbrisi) {
            AvtoActions.izbrisi(c, a, () -> {
                osveziVse();
                if (getView() != null) {
                    Snackbar.make(requireView(), R.string.avto_izbrisan, Snackbar.LENGTH_SHORT).show();
                }
            });
        } else if (id == R.id.ctx_priljubljeno) {
            AvtoActions.preklopiPriljubljeno(c, a);
            osveziVse();
        } else if (id == R.id.ctx_kopiraj) {
            AvtoActions.kopiraj(c, a);
        } else {
            return false;
        }
        return true;
    }

    private void osveziVse() {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).osvezi();
        }
    }
}
