package com.example.apipreudelallumperhores;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class PreciosDB extends SQLiteOpenHelper {
    public PreciosDB(Context c) { super(c, "luz.db", null, 1); }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE precios (hora INTEGER PRIMARY KEY, fecha TEXT, precio REAL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int o, int n) {
        db.execSQL("DROP TABLE IF EXISTS precios");
        onCreate(db);
    }

    // Borra lo anterior y guarda las 24 horas nuevas
    public void guardar(String fecha, double[] preciosPorHora) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete("precios", null, null);
            for (int h = 0; h < preciosPorHora.length; h++) {
                ContentValues cv = new ContentValues();
                cv.put("hora", h);
                cv.put("fecha", fecha);
                cv.put("precio", preciosPorHora[h]);
                db.insert("precios", null, cv);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    public List<String> leer() {
        List<String> lista = new ArrayList<>();
        Cursor c = getReadableDatabase()
                .rawQuery("SELECT hora, precio FROM precios ORDER BY hora", null);
        while (c.moveToNext()) {
            lista.add(String.format("%02d:00  →  %.5f €/kWh", c.getInt(0), c.getDouble(1)));
        }
        c.close();
        return lista;
    }
}
