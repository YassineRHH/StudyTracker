package com.example.studytracker.controller;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studytracker.R;
import com.example.studytracker.db.Helper;
import com.example.studytracker.model.Matiere;
import com.example.studytracker.model.Seance;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.snackbar.Snackbar;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Minuteur extends AppCompatActivity {

    private static final long DUREE_MS = 25 * 60 * 1000L;

    private Helper helper;
    private List<Matiere> matieres;
    private Spinner spMatiere;
    private TextView txtTemps;
    private ProgressBar progressMinuteur;
    private CountDownTimer timer;
    private long restantMs = DUREE_MS;
    private boolean enCours = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_minuteur);
        Ui.insets(findViewById(R.id.root));
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        ((MaterialToolbar) findViewById(R.id.toolbar)).setNavigationOnClickListener(v -> finish());

        helper = new Helper(this);
        spMatiere = findViewById(R.id.spMatiere);
        txtTemps = findViewById(R.id.txtTemps);
        progressMinuteur = findViewById(R.id.progressMinuteur);
        progressMinuteur.setMax((int) (DUREE_MS / 1000));
        Button btnDemarrer = findViewById(R.id.btnDemarrer);
        Button btnArreter = findViewById(R.id.btnArreter);

        matieres = helper.getMatieres();
        List<String> noms = new ArrayList<>();
        for (Matiere m : matieres) noms.add(m.getNom());
        spMatiere.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, noms));

        int id = getIntent().getIntExtra("matiere_id", -1);
        for (int i = 0; i < matieres.size(); i++) {
            if (matieres.get(i).getId() == id) spMatiere.setSelection(i);
        }

        afficher(DUREE_MS);
        btnDemarrer.setOnClickListener(v -> demarrer());
        btnArreter.setOnClickListener(v -> arreter());
    }

    private void demarrer() {
        if (enCours) return;
        if (matieres.isEmpty()) {
            Snackbar.make(findViewById(R.id.root), R.string.aucune_matiere, Snackbar.LENGTH_SHORT).show();
            return;
        }
        enCours = true;
        spMatiere.setEnabled(false);
        timer = new CountDownTimer(DUREE_MS, 1000) {
            @Override
            public void onTick(long ms) {
                restantMs = ms;
                afficher(ms);
            }

            @Override
            public void onFinish() {
                enCours = false;
                enregistrer(25);
            }
        }.start();
    }

    private void arreter() {
        if (!enCours) return;
        timer.cancel();
        enCours = false;
        int minutes = (int) ((DUREE_MS - restantMs) / 60000);
        if (minutes >= 1) {
            enregistrer(minutes);
        } else {
            Snackbar.make(findViewById(R.id.root), R.string.seance_trop_courte, Snackbar.LENGTH_SHORT).show();
            reinitialiser();
        }
    }

    private void enregistrer(int minutes) {
        Matiere m = matieres.get(spMatiere.getSelectedItemPosition());
        helper.insertSeance(new Seance(0, m.getId(), minutes, LocalDate.now().toString()));
        Snackbar.make(findViewById(R.id.root), getString(R.string.seance_enregistree, minutes),
                Snackbar.LENGTH_LONG).show();
        reinitialiser();
    }

    private void reinitialiser() {
        restantMs = DUREE_MS;
        spMatiere.setEnabled(true);
        afficher(DUREE_MS);
    }

    private void afficher(long ms) {
        long s = ms / 1000;
        txtTemps.setText(String.format(java.util.Locale.getDefault(), "%02d:%02d", s / 60, s % 60));
        progressMinuteur.setProgress((int) ((DUREE_MS - ms) / 1000));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) timer.cancel();
    }
}
