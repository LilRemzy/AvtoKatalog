package com.example.avtokatalog;

import java.util.Locale;

/** Model: en avtomobil v katalogu. */
public class Avto {
    public long id = -1;
    public String naziv = "";
    public String podnaslov = "";
    public String kategorija = "";
    public String opis = "";
    public int letnik;
    public int moc;
    public int cena;
    public String pogon = "";
    public boolean priporoceno;
    public boolean priljubljeno;

    public String cenaBesedilo() {
        return String.format(Locale.getDefault(), "%,d €", cena);
    }
}
