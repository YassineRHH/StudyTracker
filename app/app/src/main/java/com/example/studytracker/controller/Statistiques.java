package com.example.studytracker.controller;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studytracker.R;
import com.example.studytracker.db.Helper;
import com.example.studytracker.model.Matiere;
import com.google.android.material.appbar.MaterialToolbar;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Statistiques extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistiques);
        Ui.insets(findViewById(R.id.root));
        ((MaterialToolbar) findViewById(R.id.toolbar)).setNavigationOnClickListener(v -> finish());

        Helper helper = new Helper(this);
        SharedPreferences prefs = getSharedPreferences(MainActivity.PREFS, MODE_PRIVATE);

        TextView txtTotalHeures = findViewById(R.id.txtTotalHeures);
        TextView txtProgressionGlobale = findViewById(R.id.txtProgressionGlobale);
        TextView txtSerie = findViewById(R.id.txtSerie);
        ListView lvHeures = findViewById(R.id.lvHeuresParMatiere);

        // Total d'heures + comparaison avec l'objectif hebdomadaire
        int total = helper.getTotalMinutes();
        int semaine = helper.getMinutesDepuis(LocalDate.now().minusDays(6).toString());
        int objectif = prefs.getInt("objectif_heures_semaine", 10);
        txtTotalHeures.setText(getString(R.string.total_fmt, duree(total))
                + "\n" + getString(R.string.semaine_fmt, duree(semaine), objectif));

        // Progression globale = moyenne des progressions
        List<Matiere> matieres = helper.getMatieres();
        double somme = 0;
        List<String> lignes = new ArrayList<>();
        for (Matiere m : matieres) {
            somme += helper.getProgression(m.getId());
            lignes.add(m.getNom() + " : " + duree(helper.getMinutesByMatiere(m.getId())));
        }
        long globale = matieres.isEmpty() ? 0 : Math.round(somme / matieres.size());
        txtProgressionGlobale.setText(getString(R.string.globale_fmt, globale));

        txtSerie.setText(getString(R.string.serie_fmt, helper.getSerieJours()));
        lvHeures.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, lignes));
    }

    private String duree(int minutes) {
        return (minutes / 60) + " h " + String.format(java.util.Locale.getDefault(), "%02d", minutes % 60) + " min";
    }
}
