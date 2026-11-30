package com.example.avtokatalog;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/** Skupne operacije nad avtomobilom (uporabljajo jih seznam, podrobnosti in kontekstni meni). */
public final class AvtoActions {

    private AvtoActions() {
    }

    /** Edit: odpre obrazec z že izpolnjenimi podatki. */
    public static void uredi(Context c, long id) {
        c.startActivity(FormActivity.intent(c, id));
    }

    /** Share: implicitni Intent z akcijo ACTION_SEND. */
    public static void deli(Context c, Avto a) {
        String besedilo = c.getString(R.string.deli_besedilo,
                a.naziv, a.podnaslov, a.kategorija, a.letnik, a.moc, a.pogon, a.opis);
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_SUBJECT, c.getString(R.string.deli_zadeva));
        intent.putExtra(Intent.EXTRA_TEXT, besedilo);
        c.startActivity(Intent.createChooser(intent, c.getString(R.string.deli_prek)));
    }

    /** Deljenje same aplikacije (navigacijski predal). */
    public static void deliAplikacijo(Context c) {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_SUBJECT, c.getString(R.string.app_name));
        intent.putExtra(Intent.EXTRA_TEXT, c.getString(R.string.deli_aplikacija_besedilo));
        c.startActivity(Intent.createChooser(intent, c.getString(R.string.deli_prek)));
    }

    /** Copy: kopira naslov in opis v sistemsko odložišče (ClipboardManager). */
    public static void kopiraj(Context c, Avto a) {
        ClipboardManager cm = (ClipboardManager) c.getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText(a.naziv, a.naziv + " – " + a.opis));
            Toast.makeText(c, R.string.kopirano, Toast.LENGTH_SHORT).show();
        }
    }

    /** Favorite: doda ali odstrani element med priljubljenimi. */
    public static void preklopiPriljubljeno(Context c, Avto a) {
        a.priljubljeno = !a.priljubljeno;
        DbHelper.get(c).nastaviPriljubljeno(a.id, a.priljubljeno);
        Toast.makeText(c, a.priljubljeno ? R.string.dodano_priljubljeno : R.string.odstranjeno_priljubljeno,
                Toast.LENGTH_SHORT).show();
    }

    /** Delete: AlertDialog z možnostma Izbriši in Prekliči. */
    public static void izbrisi(Context c, Avto a, Runnable poIzbrisu) {
        new MaterialAlertDialogBuilder(c)
                .setTitle(R.string.izbris_naslov)
                .setMessage(c.getString(R.string.izbris_sporocilo, a.naziv))
                .setPositiveButton(R.string.izbrisi, (dialog, which) -> {
                    DbHelper.get(c).izbrisi(a.id);
                    if (poIzbrisu != null) {
                        poIzbrisu.run();
                    }
                })
                .setNegativeButton(R.string.preklici, null)
                .show();
    }

    /** Pogovorno okno O aplikaciji. */
    public static void pokaziOAplikaciji(Context c) {
        String verzija = "1.0";
        try {
            verzija = c.getPackageManager().getPackageInfo(c.getPackageName(), 0).versionName;
        } catch (Exception ignored) {
        }
        String sporocilo = c.getString(R.string.o_verzija, verzija) + "\n"
                + c.getString(R.string.o_avtor) + "\n\n"
                + c.getString(R.string.o_opis);
        new MaterialAlertDialogBuilder(c)
                .setTitle(R.string.app_name)
                .setMessage(sporocilo)
                .setPositiveButton(R.string.ok, null)
                .show();
    }
}
