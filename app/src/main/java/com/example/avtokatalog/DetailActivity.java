package com.example.avtokatalog;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.Toolbar;

/**
 * Podrobnosti avtomobila (Master/Detail Flow). Podatke dobi prek Intenta (id),
 * daljša vsebina je v ScrollView. Puščica Up je določena z android:parentActivityName.
 */
public class DetailActivity extends BaseActivity {

    private static final String EXTRA_ID = "id";

    public static Intent intent(Context c, long id) {
        Intent i = new Intent(c, DetailActivity.class);
        i.putExtra(EXTRA_ID, id);
        return i;
    }

    private DbHelper db;
    private long id;
    private Avto avto;
    private Menu menu;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);   // puščica Up
        }

        db = DbHelper.get(this);
        id = getIntent().getLongExtra(EXTRA_ID, -1);

        // Kontekstni meni tudi na zaslonu s podrobnostmi
        registerForContextMenu(findViewById(R.id.detail_content));
    }

    @Override
    protected void onResume() {
        super.onResume();
        naloziInPrikazi();
    }

    private void naloziInPrikazi() {
        avto = db.get(id);
        if (avto == null) {   // element je bil izbrisan
            finish();
            return;
        }
        ((ImageView) findViewById(R.id.iv_slika)).setImageResource(Kategorije.slika(this, avto.kategorija));
        ((TextView) findViewById(R.id.tv_naziv)).setText(avto.naziv);
        ((TextView) findViewById(R.id.tv_podnaslov)).setText(avto.podnaslov);
        ((TextView) findViewById(R.id.tv_kategorija)).setText(getString(R.string.podatek_kategorija, avto.kategorija));
        ((TextView) findViewById(R.id.tv_letnik)).setText(getString(R.string.podatek_letnik, avto.letnik));
        ((TextView) findViewById(R.id.tv_moc)).setText(getString(R.string.podatek_moc, avto.moc));
        ((TextView) findViewById(R.id.tv_pogon)).setText(getString(R.string.podatek_pogon, avto.pogon));
        ((TextView) findViewById(R.id.tv_cena)).setText(getString(R.string.podatek_cena, avto.cenaBesedilo()));
        ((TextView) findViewById(R.id.tv_opis)).setText(avto.opis);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(avto.naziv);
        }
        osveziSrce();
    }

    private void osveziSrce() {
        if (menu == null || avto == null) {
            return;
        }
        MenuItem item = menu.findItem(R.id.action_priljubljeno);
        item.setIcon(avto.priljubljeno ? R.drawable.ic_favorite : R.drawable.ic_favorite_border);
        item.setTitle(avto.priljubljeno ? R.string.odstrani_iz_priljubljenih : R.string.dodaj_med_priljubljene);
    }

    // ------------------------------------------------------------------ meni v naslovni vrstici

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.detail_menu, menu);
        this.menu = menu;
        osveziSrce();
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_priljubljeno && avto != null) {
            AvtoActions.preklopiPriljubljeno(this, avto);
            osveziSrce();
            return true;
        }
        return super.onOptionsItemSelected(item);   // puščica Up obravnava AppCompat (parentActivityName)
    }

    // ------------------------------------------------------------------ kontekstni meni

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        if (avto == null) {
            return;
        }
        getMenuInflater().inflate(R.menu.context_menu, menu);
        menu.setHeaderTitle(avto.naziv);
        menu.findItem(R.id.ctx_priljubljeno).setTitle(
                avto.priljubljeno ? R.string.odstrani_iz_priljubljenih : R.string.dodaj_med_priljubljene);
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (avto == null) {
            return super.onContextItemSelected(item);
        }
        int itemId = item.getItemId();
        if (itemId == R.id.ctx_uredi) {
            AvtoActions.uredi(this, avto.id);
        } else if (itemId == R.id.ctx_deli) {
            AvtoActions.deli(this, avto);
        } else if (itemId == R.id.ctx_izbrisi) {
            AvtoActions.izbrisi(this, avto, this::finish);
        } else if (itemId == R.id.ctx_priljubljeno) {
            AvtoActions.preklopiPriljubljeno(this, avto);
            osveziSrce();
        } else if (itemId == R.id.ctx_kopiraj) {
            AvtoActions.kopiraj(this, avto);
        } else {
            return super.onContextItemSelected(item);
        }
        return true;
    }
}
