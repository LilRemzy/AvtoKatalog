package com.example.avtokatalog;

import android.content.Context;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * Skupni razred za vse aktivnosti: uporabi temo in velikost pisave iz nastavitev
 * ter poskrbi za robove sistemskih vrstic.
 */
public abstract class BaseActivity extends AppCompatActivity {

    private float uporabljenaPisava = 1.0f;

    @Override
    protected void attachBaseContext(Context newBase) {
        Configuration override = new Configuration(newBase.getResources().getConfiguration());
        override.fontScale = new Prefs(newBase).pisavaFaktor();
        uporabljenaPisava = override.fontScale;
        applyOverrideConfiguration(override);
        super.attachBaseContext(newBase);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        new Prefs(this).uporabiTemo();
        super.onCreate(savedInstanceState);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Če se je velikost pisave spremenila v nastavitvah, ponovno ustvari zaslon.
        if (new Prefs(this).pisavaFaktor() != uporabljenaPisava) {
            recreate();
        }
    }

    @Override
    public void setContentView(int layoutResID) {
        super.setContentView(layoutResID);
        View vsebina = findViewById(android.R.id.content);
        ViewCompat.setOnApplyWindowInsetsListener(vsebina, (v, insets) -> {
            Insets robovi = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(robovi.left, robovi.top, robovi.right, robovi.bottom);
            return insets;
        });
    }
}
