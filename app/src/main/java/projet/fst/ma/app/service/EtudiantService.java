package projet.fst.ma.app.service;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

import projet.fst.ma.app.classes.Etudiant;
import projet.fst.ma.app.util.MySQLiteHelper;

/*
 * Couche service.
 * ---------------
 * Toute la logique CRUD SQLite est regroupée ici.
 * L'Activity demande "ajoute", "cherche", "supprime"; elle ne construit pas de requêtes SQL.
 */
public class EtudiantService {

    private static final String TABLE_NAME = "etudiant";

    private static final String KEY_ID = "id";
    private static final String KEY_NOM = "nom";
    private static final String KEY_PRENOM = "prenom";

    private static final String[] COLUMNS = {KEY_ID, KEY_NOM, KEY_PRENOM};

    private final MySQLiteHelper helper;

    public EtudiantService(Context context) {
        this.helper = new MySQLiteHelper(context);
    }

    public long create(Etudiant e) {
        SQLiteDatabase db = this.helper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(KEY_NOM, e.getNom());
        values.put(KEY_PRENOM, e.getPrenom());

        long newId = db.insert(TABLE_NAME, null, values);
        Log.d("insert", e.getNom());

        db.close();
        return newId;
    }

    public void update(Etudiant e) {
        SQLiteDatabase db = this.helper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(KEY_NOM, e.getNom());
        values.put(KEY_PRENOM, e.getPrenom());

        db.update(TABLE_NAME, values, "id = ?", new String[]{String.valueOf(e.getId())});
        db.close();
    }

    public Etudiant findById(int id) {
        Etudiant e = null;
        SQLiteDatabase db = this.helper.getReadableDatabase();

        Cursor c = db.query(
                TABLE_NAME,
                COLUMNS,
                "id = ?",
                new String[]{String.valueOf(id)},
                null,
                null,
                null,
                null
        );

        if (c.moveToFirst()) {
            e = fromCursor(c);
        }

        c.close();
        db.close();
        return e;
    }

    public void delete(Etudiant e) {
        if (e == null) {
            return;
        }

        SQLiteDatabase db = this.helper.getWritableDatabase();
        db.delete(TABLE_NAME, "id = ?", new String[]{String.valueOf(e.getId())});
        db.close();
    }

    public List<Etudiant> findAll() {
        List<Etudiant> eds = new ArrayList<>();
        SQLiteDatabase db = this.helper.getReadableDatabase();

        Cursor c = db.rawQuery("select * from " + TABLE_NAME + " order by id asc", null);

        if (c.moveToFirst()) {
            do {
                Etudiant e = fromCursor(c);
                eds.add(e);
                Log.d("id = ", String.valueOf(e.getId()));
            } while (c.moveToNext());
        }

        c.close();
        db.close();
        return eds;
    }

    public boolean isEmpty() {
        return findAll().isEmpty();
    }

    private Etudiant fromCursor(Cursor c) {
        Etudiant e = new Etudiant();
        e.setId(c.getInt(0));
        e.setNom(c.getString(1));
        e.setPrenom(c.getString(2));
        return e;
    }
}
