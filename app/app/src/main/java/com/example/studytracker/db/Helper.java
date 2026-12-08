package com.example.studytracker.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.studytracker.model.Chapitre;
import com.example.studytracker.model.Matiere;
import com.example.studytracker.model.Seance;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Helper extends SQLiteOpenHelper {

    public static final String DB_NAME = "studyTracker";
    public static final int DB_VERSION = 1;

    public Helper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE matiere(" +
                "_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nom TEXT, enseignant TEXT, email_enseignant TEXT, " +
                "coefficient REAL, date_examen TEXT)");
        db.execSQL("CREATE TABLE chapitre(" +
                "_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "matiere_id INTEGER, titre TEXT, " +
                "termine INTEGER DEFAULT 0, " +
                "FOREIGN KEY(matiere_id) REFERENCES matiere(_id))");
        db.execSQL("CREATE TABLE seance(" +
                "_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "matiere_id INTEGER, duree_min INTEGER, date TEXT, " +
                "FOREIGN KEY(matiere_id) REFERENCES matiere(_id))");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS seance");
        db.execSQL("DROP TABLE IF EXISTS chapitre");
        db.execSQL("DROP TABLE IF EXISTS matiere");
        onCreate(db);
    }

    // ===================== MATIERE =====================

    private ContentValues valeurs(Matiere m) {
        ContentValues v = new ContentValues();
        v.put("nom", m.getNom());
        v.put("enseignant", m.getEnseignant());
        v.put("email_enseignant", m.getEmailEnseignant());
        v.put("coefficient", m.getCoefficient());
        v.put("date_examen", m.getDateExamen());
        return v;
    }

    public long insertMatiere(Matiere m) {
        return getWritableDatabase().insert("matiere", null, valeurs(m));
    }

    public int updateMatiere(Matiere m) {
        return getWritableDatabase().update("matiere", valeurs(m), "_id=?",
                new String[]{String.valueOf(m.getId())});
    }

    /** RG6 : suppression en cascade faite dans le code. */
    public void deleteMatiere(int id) {
        SQLiteDatabase db = getWritableDatabase();
        String[] arg = {String.valueOf(id)};
        db.beginTransaction();
        try {
            db.delete("chapitre", "matiere_id=?", arg);
            db.delete("seance", "matiere_id=?", arg);
            db.delete("matiere", "_id=?", arg);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    public Cursor getAllMatieres() {
        return getReadableDatabase().query("matiere", null, null, null, null, null,
                "date_examen ASC");
    }

    private Matiere depuisCursor(Cursor c) {
        return new Matiere(
                c.getInt(c.getColumnIndexOrThrow("_id")),
                c.getString(c.getColumnIndexOrThrow("nom")),
                c.getString(c.getColumnIndexOrThrow("enseignant")),
                c.getString(c.getColumnIndexOrThrow("email_enseignant")),
                c.getDouble(c.getColumnIndexOrThrow("coefficient")),
                c.getString(c.getColumnIndexOrThrow("date_examen")));
    }

    public Matiere getOneMatiere(int id) {
        Cursor c = getReadableDatabase().query("matiere", null, "_id=?",
                new String[]{String.valueOf(id)}, null, null, null);
        try {
            return c.moveToFirst() ? depuisCursor(c) : null;
        } finally {
            c.close();
        }
    }

    private List<Matiere> getListeMatieres() {
        List<Matiere> liste = new ArrayList<>();
        Cursor c = getAllMatieres();
        try {
            while (c.moveToNext()) liste.add(depuisCursor(c));
        } finally {
            c.close();
        }
        return liste;
    }

    /** Recherche par nom ou enseignant (chaîne vide = toutes les matières), triées par date d'examen. */
    public List<Matiere> searchMatieres(String query) {
        String q = query == null ? "" : query.trim();
        Cursor c;
        if (q.isEmpty()) {
            c = getAllMatieres();
        } else {
            String like = "%" + q + "%";
            c = getReadableDatabase().query("matiere", null,
                    "nom LIKE ? OR enseignant LIKE ?", new String[]{like, like},
                    null, null, "date_examen ASC");
        }
        List<Matiere> liste = new ArrayList<>();
        try {
            while (c.moveToNext()) liste.add(depuisCursor(c));
        } finally {
            c.close();
        }
        return liste;
    }

    /** Toutes les matières sous forme de liste (pour le Spinner du minuteur). */
    public List<Matiere> getMatieres() {
        return getListeMatieres();
    }

    // ===================== CHAPITRE =====================

    public long insertChapitre(Chapitre ch) {
        ContentValues v = new ContentValues();
        v.put("matiere_id", ch.getMatiereId());
        v.put("titre", ch.getTitre());
        v.put("termine", ch.isTermine() ? 1 : 0);
        return getWritableDatabase().insert("chapitre", null, v);
    }

    public int setChapitreTermine(int id, boolean termine) {
        ContentValues v = new ContentValues();
        v.put("termine", termine ? 1 : 0);
        return getWritableDatabase().update("chapitre", v, "_id=?",
                new String[]{String.valueOf(id)});
    }

    public int deleteChapitre(int id) {
        return getWritableDatabase().delete("chapitre", "_id=?",
                new String[]{String.valueOf(id)});
    }

    public Cursor getChapitresByMatiere(int matiereId) {
        return getReadableDatabase().query("chapitre", null, "matiere_id=?",
                new String[]{String.valueOf(matiereId)}, null, null, "_id ASC");
    }

    // ===================== SEANCE =====================

    public long insertSeance(Seance s) {
        ContentValues v = new ContentValues();
        v.put("matiere_id", s.getMatiereId());
        v.put("duree_min", s.getDureeMin());
        v.put("date", s.getDate());
        return getWritableDatabase().insert("seance", null, v);
    }

    public Cursor getSeancesByMatiere(int matiereId) {
        return getReadableDatabase().query("seance", null, "matiere_id=?",
                new String[]{String.valueOf(matiereId)}, null, null, "date DESC");
    }

    private int somme(String sql, String... args) {
        Cursor c = getReadableDatabase().rawQuery(sql, args);
        try {
            return c.moveToFirst() ? c.getInt(0) : 0; // SUM vide -> NULL -> 0
        } finally {
            c.close();
        }
    }

    public int getTotalMinutes() {
        return somme("SELECT SUM(duree_min) FROM seance");
    }

    public int getMinutesByMatiere(int matiereId) {
        return somme("SELECT SUM(duree_min) FROM seance WHERE matiere_id=?",
                String.valueOf(matiereId));
    }

    /** Minutes étudiées depuis une date (incluse), format yyyy-MM-dd. */
    public int getMinutesDepuis(String date) {
        return somme("SELECT SUM(duree_min) FROM seance WHERE date>=?", date);
    }

    // ===================== CALCULS =====================

    /** RG1 : progression en % (0 si aucun chapitre). */
    public double getProgression(int matiereId) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT COUNT(*), SUM(termine) FROM chapitre WHERE matiere_id=?",
                new String[]{String.valueOf(matiereId)});
        try {
            if (!c.moveToFirst()) return 0;
            int total = c.getInt(0);
            int faits = c.getInt(1);
            return total == 0 ? 0 : (faits * 100.0) / total;
        } finally {
            c.close();
        }
    }

    /** RG2 : jours restants (négatif si l'examen est passé). */
    public static int joursEntre(String dateExamen) {
        try {
            return (int) ChronoUnit.DAYS.between(LocalDate.now(), LocalDate.parse(dateExamen));
        } catch (Exception e) {
            return 9999;
        }
    }

    public int getJoursRestants(int matiereId) {
        Matiere m = getOneMatiere(matiereId);
        return m == null ? 9999 : joursEntre(m.getDateExamen());
    }

    /** RG4 : score de priorité. */
    public double getPriorite(Matiere m) {
        double progression = getProgression(m.getId());
        int jours = joursEntre(m.getDateExamen());
        return m.getCoefficient() * (100 - progression) / Math.max(jours, 1);
    }

    /** RG4 : les n matières les plus prioritaires (examens passés exclus). */
    public List<Matiere> getPrioritaires(int n) {
        final List<Matiere> liste = new ArrayList<>();
        final java.util.Map<Integer, Double> scores = new java.util.HashMap<>();
        for (Matiere m : getListeMatieres()) {
            if (joursEntre(m.getDateExamen()) < 0) continue;
            liste.add(m);
            scores.put(m.getId(), getPriorite(m));
        }
        Collections.sort(liste, (a, b) -> Double.compare(scores.get(b.getId()), scores.get(a.getId())));
        return liste.size() > n ? new ArrayList<>(liste.subList(0, n)) : liste;
    }

    /** RG5 : jours consécutifs, jusqu'à aujourd'hui, avec au moins une séance. */
    public int getSerieJours() {
        Set<String> dates = new HashSet<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT DISTINCT date FROM seance", null);
        try {
            while (c.moveToNext()) dates.add(c.getString(0));
        } finally {
            c.close();
        }
        int serie = 0;
        LocalDate jour = LocalDate.now();
        while (dates.contains(jour.toString())) {
            serie++;
            jour = jour.minusDays(1);
        }
        return serie;
    }
}
