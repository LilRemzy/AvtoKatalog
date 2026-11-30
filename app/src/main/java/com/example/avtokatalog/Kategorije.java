package com.example.avtokatalog;

import android.content.Context;

/** Pomočnik za kategorije: imena in slike. */
public final class Kategorije {

    private static final int[] SLIKE = {
            R.drawable.ic_car_sedan,
            R.drawable.ic_car_suv,
            R.drawable.ic_car_electric
    };

    private Kategorije() {
    }

    public static String[] imena(Context c) {
        return c.getResources().getStringArray(R.array.kategorije);
    }

    public static int slika(Context c, String kategorija) {
        String[] imena = imena(c);
        for (int i = 0; i < imena.length; i++) {
            if (imena[i].equals(kategorija)) {
                return SLIKE[i];
            }
        }
        return SLIKE[0];
    }
}
