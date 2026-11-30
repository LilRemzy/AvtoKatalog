package com.example.avtokatalog;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.widget.Toolbar;

import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/** Obrazec za dodajanje (id = -1) in urejanje avtomobila. */
public class FormActivity extends BaseActivity {

    private static final String EXTRA_ID = "id";

    public static Intent intent(Context c, long id) {
        Intent i = new Intent(c, FormActivity.class);
        i.putExtra(EXTRA_ID, id);
        return i;
    }

    private DbHelper db;
    private long id = -1;
    private Avto avto;

    private TextInputLayout tilNaziv, tilPodnaslov, tilLetnik, tilMoc, tilCena, tilOpis;
    private TextInputEditText etNaziv, etPodnaslov, etLetnik, etMoc, etCena, etOpis;
    private Spinner spKategorija;
    private RadioGroup rgPogon;
    private CheckBox cbPriporoceno;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_form);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        db = DbHelper.get(this);

        tilNaziv = findViewById(R.id.til_naziv);
        tilPodnaslov = findViewById(R.id.til_podnaslov);
        tilLetnik = findViewById(R.id.til_letnik);
        tilMoc = findViewById(R.id.til_moc);
        tilCena = findViewById(R.id.til_cena);
        tilOpis = findViewById(R.id.til_opis);
        etNaziv = findViewById(R.id.et_naziv);
        etPodnaslov = findViewById(R.id.et_podnaslov);
        etLetnik = findViewById(R.id.et_letnik);
        etMoc = findViewById(R.id.et_moc);
        etCena = findViewById(R.id.et_cena);
        etOpis = findViewById(R.id.et_opis);
        spKategorija = findViewById(R.id.sp_kategorija);
        rgPogon = findViewById(R.id.rg_pogon);
        cbPriporoceno = findViewById(R.id.cb_priporoceno);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.kategorije, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spKategorija.setAdapter(adapter);

        id = getIntent().getLongExtra(EXTRA_ID, -1);
        if (id != -1) {
            avto = db.get(id);
            if (avto == null) {
                finish();
                return;
            }
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle(R.string.naslov_uredi);
            }
            if (savedInstanceState == null) {
                izpolniObrazec();
            }
        } else if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.naslov_dodaj);
        }

        findViewById(R.id.btn_shrani).setOnClickListener(v -> shrani(v));
    }

    /** Obrazec z že izpolnjenimi podatki izbranega elementa. */
    private void izpolniObrazec() {
        etNaziv.setText(avto.naziv);
        etPodnaslov.setText(avto.podnaslov);
        etLetnik.setText(String.valueOf(avto.letnik));
        etMoc.setText(String.valueOf(avto.moc));
        etCena.setText(String.valueOf(avto.cena));
        etOpis.setText(avto.opis);
        cbPriporoceno.setChecked(avto.priporoceno);

        String[] kategorije = Kategorije.imena(this);
        for (int i = 0; i < kategorije.length; i++) {
            if (kategorije[i].equals(avto.kategorija)) {
                spKategorija.setSelection(i);
            }
        }
        for (int i = 0; i < rgPogon.getChildCount(); i++) {
            View child = rgPogon.getChildAt(i);
            if (child instanceof RadioButton && ((RadioButton) child).getText().toString().equals(avto.pogon)) {
                ((RadioButton) child).setChecked(true);
            }
        }
    }

    private static String tekst(TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }

    private static int stevilo(String s) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /** Preveri obvezna polja in shrani avtomobil. */
    private void shrani(View pogled) {
        boolean ok = true;

        String naziv = tekst(etNaziv);
        String podnaslov = tekst(etPodnaslov);
        String opis = tekst(etOpis);
        int letnik = stevilo(tekst(etLetnik));
        int moc = stevilo(tekst(etMoc));
        int cena = stevilo(tekst(etCena));

        if (naziv.isEmpty()) {
            tilNaziv.setError(getString(R.string.napaka_obvezno));
            ok = false;
        } else {
            tilNaziv.setError(null);
        }
        if (podnaslov.isEmpty()) {
            tilPodnaslov.setError(getString(R.string.napaka_obvezno));
            ok = false;
        } else {
            tilPodnaslov.setError(null);
        }
        if (letnik < 1900 || letnik > 2100) {
            tilLetnik.setError(getString(R.string.napaka_letnik));
            ok = false;
        } else {
            tilLetnik.setError(null);
        }
        if (moc <= 0) {
            tilMoc.setError(getString(R.string.napaka_moc));
            ok = false;
        } else {
            tilMoc.setError(null);
        }
        if (cena < 0) {
            tilCena.setError(getString(R.string.napaka_cena));
            ok = false;
        } else {
            tilCena.setError(null);
        }
        if (opis.isEmpty()) {
            tilOpis.setError(getString(R.string.napaka_obvezno));
            ok = false;
        } else {
            tilOpis.setError(null);
        }

        if (!ok) {
            Snackbar.make(pogled, R.string.sporocilo_napaka_vnos, Snackbar.LENGTH_LONG).show();
            return;
        }

        Avto a = (avto != null) ? avto : new Avto();
        a.naziv = naziv;
        a.podnaslov = podnaslov;
        a.opis = opis;
        a.letnik = letnik;
        a.moc = moc;
        a.cena = cena;
        a.kategorija = (String) spKategorija.getSelectedItem();
        a.priporoceno = cbPriporoceno.isChecked();
        RadioButton izbran = findViewById(rgPogon.getCheckedRadioButtonId());
        a.pogon = izbran != null ? izbran.getText().toString() : getString(R.string.pogon_bencin);

        if (id == -1) {
            db.vstavi(a);
        } else {
            db.posodobi(a);
        }
        Toast.makeText(this, R.string.sporocilo_shranjeno, Toast.LENGTH_SHORT).show();
        finish();
    }
}
