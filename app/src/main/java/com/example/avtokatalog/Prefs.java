package com.example.avtokatalog;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

/** Nastavitve aplikacije (SharedPreferences) - ostanejo shranjene po ponovnem zagonu. */
public class Prefs {
    private static final String IME = "nastavitve";
    private static final String TEMA = "tema";                 // 0 svetla, 1 temna, 2 sistemska
    private static final String PISAVA = "pisava";             // 0 majhna, 1 srednja, 2 velika
    private static final String MREZA = "mreza";               // false = seznam, true = mreža
    private static final String RAZVRSCANJE = "razvrscanje";   // 0..4
    private static final String SAMO_PRILJUBLJENE = "samo_priljubljene";

    private final SharedPreferences sp;

    public Prefs(Context c) {
        sp = c.getSharedPreferences(IME, Context.MODE_PRIVATE);
    }

    public int tema() { return sp.getInt(TEMA, 2); }
    public void setTema(int v) { sp.edit().putInt(TEMA, v).apply(); }

    public int pisava() { return sp.getInt(PISAVA, 1); }
    public void setPisava(int v) { sp.edit().putInt(PISAVA, v).apply(); }

    public boolean mreza() { return sp.getBoolean(MREZA, false); }
    public void setMreza(boolean v) { sp.edit().putBoolean(MREZA, v).apply(); }

    public int razvrscanje() { return sp.getInt(RAZVRSCANJE, 0); }
    public void setRazvrscanje(int v) { sp.edit().putInt(RAZVRSCANJE, v).apply(); }

    public boolean samoPriljubljene() { return sp.getBoolean(SAMO_PRILJUBLJENE, false); }
    public void setSamoPriljubljene(boolean v) { sp.edit().putBoolean(SAMO_PRILJUBLJENE, v).apply(); }

    public float pisavaFaktor() {
        switch (pisava()) {
            case 0:
                return 0.85f;
            case 2:
                return 1.25f;
            default:
                return 1.0f;
        }
    }

    /** Nastavi svetlo/temno temo glede na shranjeno nastavitev. */
    public void uporabiTemo() {
        int nacin;
        switch (tema()) {
            case 0:
                nacin = AppCompatDelegate.MODE_NIGHT_NO;
                break;
            case 1:
                nacin = AppCompatDelegate.MODE_NIGHT_YES;
                break;
            default:
                nacin = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
        }
        AppCompatDelegate.setDefaultNightMode(nacin);
    }
}
