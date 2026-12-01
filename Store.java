package com.catatan.keuangan;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;

/** Antrian teks notifikasi yang belum diproses halaman web. */
final class Store {
    private static final String PREF = "queue";
    private static final String KEY = "items";

    private Store() {}

    private static JSONArray load(SharedPreferences sp) {
        try {
            return new JSONArray(sp.getString(KEY, "[]"));
        } catch (Exception e) {
            return new JSONArray();
        }
    }

    static synchronized void add(Context c, String text) {
        SharedPreferences sp = c.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        JSONArray a = load(sp);
        a.put(text);
        if (a.length() > 200) {
            JSONArray n = new JSONArray();
            for (int i = a.length() - 200; i < a.length(); i++) n.put(a.opt(i));
            a = n;
        }
        sp.edit().putString(KEY, a.toString()).commit();
    }

    static synchronized String drain(Context c) {
        SharedPreferences sp = c.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        String s = sp.getString(KEY, "[]");
        sp.edit().putString(KEY, "[]").commit();
        return s;
    }
}
