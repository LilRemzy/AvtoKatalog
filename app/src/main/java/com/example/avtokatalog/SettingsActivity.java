package com.example.avtokatalog;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.widget.Toolbar;

import com.google.android.material.switchmaterial.SwitchMaterial;

/**
 * Nastavitve: tema, velikost pisave, privzeti prikaz in razvrščanje.
 * Vrednosti se shranijo v SharedPreferences in dejansko vplivajo na videz in delovanje aplikacije.
 */
public class SettingsActivity extends BaseActivity {

    private Prefs prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.nastavitve);
        }

        prefs = new Prefs(this);

        // --- Tema
        final int[] temaIds = {R.id.rb_tema_svetla, R.id.rb_tema_temna, R.id.rb_tema_sistem};
        RadioGroup rgTema = findViewById(R.id.rg_tema);
        rgTema.check(temaIds[prefs.tema()]);
        rgTema.setOnCheckedChangeListener((group, checkedId) -> {
            for (int i = 0; i < temaIds.length; i++) {
                if (checkedId == temaIds[i] && prefs.tema() != i) {
                    prefs.setTema(i);
                    prefs.uporabiTemo();   // AppCompat samodejno ponovno ustvari zaslone
                    obvesti();
                }
            }
        });

        // --- Velikost pisave
        final int[] pisavaIds = {R.id.rb_pisava_majhna, R.id.rb_pisava_srednja, R.id.rb_pisava_velika};
        RadioGroup rgPisava = findViewById(R.id.rg_pisava);
        rgPisava.check(pisavaIds[prefs.pisava()]);
        rgPisava.setOnCheckedChangeListener((group, checkedId) -> {
            for (int i = 0; i < pisavaIds.length; i++) {
                if (checkedId == pisavaIds[i] && prefs.pisava() != i) {
                    prefs.setPisava(i);
                    obvesti();
                    recreate();
                }
            }
        });

        // --- Privzeti prikaz (mreža / seznam)
        SwitchMaterial swMreza = findViewById(R.id.sw_mreza);
        swMreza.setChecked(prefs.mreza());
        swMreza.setOnCheckedChangeListener((button, checked) -> {
            prefs.setMreza(checked);
            obvesti();
        });

        // --- Privzeto razvrščanje
        Spinner spRazvrscanje = findViewById(R.id.sp_razvrscanje);
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.sort_options, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spRazvrscanje.setAdapter(adapter);
        spRazvrscanje.setSelection(prefs.razvrscanje(), false);
        spRazvrscanje.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position != prefs.razvrscanje()) {
                    prefs.setRazvrscanje(position);
                    obvesti();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void obvesti() {
        Toast.makeText(this, R.string.nastavitev_shranjena, Toast.LENGTH_SHORT).show();
    }
}
