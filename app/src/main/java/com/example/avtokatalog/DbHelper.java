package com.example.avtokatalog;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * SQLite podatkovna zbirka. Začetni podatki se vstavijo samo ob prvi
 * inicializaciji zbirke (metoda onCreate).
 */
public class DbHelper extends SQLiteOpenHelper {

    private static final String IME_ZBIRKE = "avtokatalog.db";
    private static final int VERZIJA = 1;
    private static final String TABELA = "avti";

    private static DbHelper instanca;
    private final Context ctx;

    public static synchronized DbHelper get(Context c) {
        if (instanca == null) {
            instanca = new DbHelper(c.getApplicationContext());
        }
        return instanca;
    }

    private DbHelper(Context c) {
        super(c, IME_ZBIRKE, null, VERZIJA);
        ctx = c;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABELA + " ("
                + "_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "naziv TEXT NOT NULL, "
                + "podnaslov TEXT, "
                + "kategorija TEXT NOT NULL, "
                + "opis TEXT, "
                + "letnik INTEGER, "
                + "moc INTEGER, "
                + "cena INTEGER, "
                + "pogon TEXT, "
                + "priporoceno INTEGER DEFAULT 0, "
                + "priljubljeno INTEGER DEFAULT 0)");
        vstaviZacetnePodatke(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int staraVerzija, int novaVerzija) {
        db.execSQL("DROP TABLE IF EXISTS " + TABELA);
        onCreate(db);
    }

    // ------------------------------------------------------------------ začetni podatki

    private void vstaviZacetnePodatke(SQLiteDatabase db) {
        String[] k = Kategorije.imena(ctx);
        String bencin = ctx.getString(R.string.pogon_bencin);
        String dizel = ctx.getString(R.string.pogon_dizel);
        String hibrid = ctx.getString(R.string.pogon_hibrid);
        String elektrika = ctx.getString(R.string.pogon_elektrika);

        // ---- Limuzine
        vstavi(db, "Audi A4", "Premium limuzina srednjega razreda", k[0],
                "Audi A4 je elegantna limuzina z udobno kabino, kakovostno izdelavo in učinkovitimi motorji. "
                        + "Odlikujejo jo tiha vožnja, uravnoteženo podvozje in napredni sistemi za pomoč vozniku, "
                        + "zato je priljubljena izbira za dolge poti.",
                2022, 150, 41900, dizel, 1);
        vstavi(db, "BMW serije 3", "Športna limuzina z zadnjim pogonom", k[0],
                "BMW serije 3 že desetletja velja za merilo športnih limuzin. Ponuja natančno vodljivost, "
                        + "živahne motorje in sodobno notranjost z digitalnimi zasloni.",
                2023, 135, 46500, bencin, 1);
        vstavi(db, "Mercedes-Benz razred C", "Luksuzna limuzina kompaktnega razreda", k[0],
                "Razred C združuje udobje, razkošno oprema in sodobno tehnologijo. Hibridna izvedba "
                        + "omogoča nižjo porabo goriva pri mestni vožnji.",
                2023, 150, 49800, hibrid, 0);
        vstavi(db, "Škoda Superb", "Prostorna družinska limuzina", k[0],
                "Škoda Superb ponuja izjemno prostornost v kabini in velik prtljažnik. Je odlična izbira "
                        + "za družine in poslovneže, ki iščejo veliko avtomobila za razumno ceno.",
                2022, 110, 37900, dizel, 0);
        vstavi(db, "Volkswagen Passat", "Zanesljiva poslovna limuzina", k[0],
                "Passat je dolga leta ena najbolj priljubljenih poslovnih limuzin. Odlikujejo ga "
                        + "zanesljivost, udobno vzmetenje in nizki stroški vzdrževanja.",
                2021, 110, 33500, dizel, 0);

        // ---- SUV-ji
        vstavi(db, "Volkswagen Tiguan", "Vsestranski kompaktni SUV", k[1],
                "Tiguan je prostoren in praktičen SUV za vsakdanjo uporabo. Ponuja dvignjen sedežni položaj, "
                        + "dober prtljažnik in širok izbor motorjev.",
                2023, 110, 39900, bencin, 1);
        vstavi(db, "Škoda Kodiaq", "Prostorni SUV s sedmimi sedeži", k[1],
                "Kodiaq je velik družinski SUV, ki ga je mogoče opremiti s tremi vrstami sedežev. "
                        + "Odlikuje ga pametna notranjost z veliko odlagalmimi prostori.",
                2022, 147, 44500, dizel, 1);
        vstavi(db, "BMW X5", "Premium SUV z odlično zmogljivostjo", k[1],
                "BMW X5 združuje razkošje, prostornost in športno dinamiko. Priključni hibridni pogon "
                        + "omogoča krajše razdalje brez porabe goriva.",
                2023, 220, 82000, hibrid, 0);
        vstavi(db, "Toyota RAV4", "Varčen hibridni SUV", k[1],
                "Toyota RAV4 je znana po zanesljivosti in nizki porabi goriva. Hibridni pogon je zelo "
                        + "učinkovit v mestu, vozilo pa ima tudi možnost pogona na vsa kolesa.",
                2023, 160, 42900, hibrid, 0);
        vstavi(db, "Audi Q5", "Elegantni SUV srednjega razreda", k[1],
                "Audi Q5 ponuja kakovostno notranjost, pogon quattro in udobno vožnjo. "
                        + "Primeren je tako za mesto kot za dolga potovanja.",
                2022, 150, 54900, dizel, 0);

        // ---- Električni
        vstavi(db, "Tesla Model 3", "Priljubljena električna limuzina", k[2],
                "Tesla Model 3 je minimalistična električna limuzina z veliko zaslonom na sredini armaturne "
                        + "plošče, hitrim pospeševanjem in dostopom do mreže polnilnic Supercharger.",
                2023, 208, 42990, elektrika, 1);
        vstavi(db, "Volkswagen ID.4", "Električni družinski SUV", k[2],
                "ID.4 je prostoren električni SUV z udobno vožnjo in preprosto uporabo. "
                        + "Primeren je za družine, ki želijo preiti na električni pogon.",
                2023, 150, 44900, elektrika, 1);
        vstavi(db, "Hyundai Ioniq 5", "Retro-futuristični električni crossover", k[2],
                "Ioniq 5 navdušuje z izrazitim oblikovanjem, zelo hitrim polnjenjem in prostorno kabino "
                        + "s premakljivo središčno konzolo.",
                2023, 168, 48900, elektrika, 0);
        vstavi(db, "Kia EV6", "Športni električni crossover", k[2],
                "Kia EV6 ponuja dinamično oblikovanje, dober doseg in hitro polnjenje. "
                        + "Vožnja je športna, notranjost pa sodobna in kakovostna.",
                2023, 168, 49900, elektrika, 0);
        vstavi(db, "Škoda Enyaq", "Prostorni električni SUV", k[2],
                "Enyaq je električni SUV z veliko prostora za potnike in prtljago. "
                        + "Izstopa po praktičnih rešitvah in ugodnem razmerju med ceno in opremo.",
                2023, 150, 43900, elektrika, 0);
    }

    private void vstavi(SQLiteDatabase db, String naziv, String podnaslov, String kategorija,
                        String opis, int letnik, int moc, int cena, String pogon, int priporoceno) {
        ContentValues cv = new ContentValues();
        cv.put("naziv", naziv);
        cv.put("podnaslov", podnaslov);
        cv.put("kategorija", kategorija);
        cv.put("opis", opis);
        cv.put("letnik", letnik);
        cv.put("moc", moc);
        cv.put("cena", cena);
        cv.put("pogon", pogon);
        cv.put("priporoceno", priporoceno);
        cv.put("priljubljeno", 0);
        db.insert(TABELA, null, cv);
    }

    // ------------------------------------------------------------------ CRUD

    public long vstavi(Avto a) {
        return getWritableDatabase().insert(TABELA, null, vVrednosti(a));
    }

    public int posodobi(Avto a) {
        return getWritableDatabase().update(TABELA, vVrednosti(a), "_id=?",
                new String[]{String.valueOf(a.id)});
    }

    public void izbrisi(long id) {
        getWritableDatabase().delete(TABELA, "_id=?", new String[]{String.valueOf(id)});
    }

    public void nastaviPriljubljeno(long id, boolean priljubljeno) {
        ContentValues cv = new ContentValues();
        cv.put("priljubljeno", priljubljeno ? 1 : 0);
        getWritableDatabase().update(TABELA, cv, "_id=?", new String[]{String.valueOf(id)});
    }

    public Avto get(long id) {
        Cursor c = getReadableDatabase().query(TABELA, null, "_id=?",
                new String[]{String.valueOf(id)}, null, null, null);
        try {
            if (c.moveToFirst()) {
                return izKurzorja(c);
            }
            return null;
        } finally {
            c.close();
        }
    }

    /** Poizvedba z neobveznim filtrom po kategoriji, priljubljenosti, iskanjem in razvrščanjem. */
    public List<Avto> poizvedba(String kategorija, boolean samoPriljubljene, String iskanje, int razvrscanje) {
        StringBuilder where = new StringBuilder("1=1");
        List<String> args = new ArrayList<>();
        if (kategorija != null) {
            where.append(" AND kategorija=?");
            args.add(kategorija);
        }
        if (samoPriljubljene) {
            where.append(" AND priljubljeno=1");
        }
        Cursor c = getReadableDatabase().query(TABELA, null, where.toString(),
                args.toArray(new String[0]), null, null, razvrsti(razvrscanje));
        List<Avto> rezultat = new ArrayList<>();
        String q = iskanje == null ? "" : iskanje.trim().toLowerCase(Locale.getDefault());
        try {
            while (c.moveToNext()) {
                Avto a = izKurzorja(c);
                if (q.isEmpty()
                        || a.naziv.toLowerCase(Locale.getDefault()).contains(q)
                        || a.opis.toLowerCase(Locale.getDefault()).contains(q)
                        || a.podnaslov.toLowerCase(Locale.getDefault()).contains(q)) {
                    rezultat.add(a);
                }
            }
        } finally {
            c.close();
        }
        return rezultat;
    }

    public List<Avto> priporoceni() {
        Cursor c = getReadableDatabase().query(TABELA, null, "priporoceno=1", null, null, null, "_id ASC");
        List<Avto> rezultat = new ArrayList<>();
        try {
            while (c.moveToNext()) {
                rezultat.add(izKurzorja(c));
            }
        } finally {
            c.close();
        }
        return rezultat;
    }

    // ------------------------------------------------------------------ pomožne metode

    private static String razvrsti(int r) {
        switch (r) {
            case 1:
                return "naziv COLLATE NOCASE DESC";
            case 2:
                return "cena ASC, naziv COLLATE NOCASE ASC";
            case 3:
                return "cena DESC, naziv COLLATE NOCASE ASC";
            case 4:
                return "letnik DESC, naziv COLLATE NOCASE ASC";
            default:
                return "naziv COLLATE NOCASE ASC";
        }
    }

    private static ContentValues vVrednosti(Avto a) {
        ContentValues cv = new ContentValues();
        cv.put("naziv", a.naziv);
        cv.put("podnaslov", a.podnaslov);
        cv.put("kategorija", a.kategorija);
        cv.put("opis", a.opis);
        cv.put("letnik", a.letnik);
        cv.put("moc", a.moc);
        cv.put("cena", a.cena);
        cv.put("pogon", a.pogon);
        cv.put("priporoceno", a.priporoceno ? 1 : 0);
        cv.put("priljubljeno", a.priljubljeno ? 1 : 0);
        return cv;
    }

    private static Avto izKurzorja(Cursor c) {
        Avto a = new Avto();
        a.id = c.getLong(c.getColumnIndexOrThrow("_id"));
        a.naziv = c.getString(c.getColumnIndexOrThrow("naziv"));
        a.podnaslov = nvl(c.getString(c.getColumnIndexOrThrow("podnaslov")));
        a.kategorija = c.getString(c.getColumnIndexOrThrow("kategorija"));
        a.opis = nvl(c.getString(c.getColumnIndexOrThrow("opis")));
        a.letnik = c.getInt(c.getColumnIndexOrThrow("letnik"));
        a.moc = c.getInt(c.getColumnIndexOrThrow("moc"));
        a.cena = c.getInt(c.getColumnIndexOrThrow("cena"));
        a.pogon = nvl(c.getString(c.getColumnIndexOrThrow("pogon")));
        a.priporoceno = c.getInt(c.getColumnIndexOrThrow("priporoceno")) == 1;
        a.priljubljeno = c.getInt(c.getColumnIndexOrThrow("priljubljeno")) == 1;
        return a;
    }

    private static String nvl(String s) {
        return s == null ? "" : s;
    }
}
