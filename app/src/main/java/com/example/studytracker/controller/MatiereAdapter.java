package com.example.studytracker.controller;

import android.content.Context;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CursorAdapter;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.example.studytracker.R;
import com.example.studytracker.db.Helper;

/** CursorAdapter personnalisé : progression en % et couleur d'alerte (RG1, RG2, RG3). */
public class MatiereAdapter extends CursorAdapter {

    private final Helper helper;
    private final LayoutInflater inflater;

    public MatiereAdapter(Context context, Cursor c, Helper helper) {
        super(context, c, 0);
        this.helper = helper;
        this.inflater = LayoutInflater.from(context);
    }

    @Override
    public View newView(Context context, Cursor cursor, ViewGroup parent) {
        return inflater.inflate(R.layout.item_matiere, parent, false);
    }

    @Override
    public void bindView(View view, Context context, Cursor cursor) {
        TextView txtNom = view.findViewById(R.id.txtNomMatiere);
        TextView txtProgression = view.findViewById(R.id.txtProgression);
        TextView txtJours = view.findViewById(R.id.txtJours);
        ProgressBar progressMatiere = view.findViewById(R.id.progressMatiere);

        int id = cursor.getInt(cursor.getColumnIndexOrThrow("_id"));
        String nom = cursor.getString(cursor.getColumnIndexOrThrow("nom"));
        String date = cursor.getString(cursor.getColumnIndexOrThrow("date_examen"));

        double progression = helper.getProgression(id);
        int jours = Helper.joursEntre(date);

        txtNom.setText(nom);
        txtProgression.setText(context.getString(R.string.progression_fmt, Math.round(progression)));

        int couleur;
        if (jours < 0) {
            txtJours.setText(R.string.examen_passe);
            couleur = R.color.colorGray;
        } else {
            txtJours.setText(context.getString(R.string.jours_restants_fmt, jours));
            if (jours > 14) couleur = R.color.colorGreen;
            else if (jours >= 7) couleur = R.color.colorOrange;
            else couleur = R.color.colorRed;
        }
        int c = ContextCompat.getColor(context, couleur);
        txtJours.setTextColor(c);
        progressMatiere.setProgress((int) Math.round(progression));
        progressMatiere.setProgressTintList(ColorStateList.valueOf(c));
    }
}
