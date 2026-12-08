package com.example.studytracker.controller;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studytracker.R;
import com.example.studytracker.db.Helper;
import com.example.studytracker.model.Matiere;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputLayout;

import java.time.LocalDate;

public class AjoutMatiere extends AppCompatActivity {

    private TextInputLayout tilNom, tilCoefficient, tilDate;
    private EditText etNom, etEnseignant, etEmail, etCoefficient, etDateExamen;
    private Helper helper;
    private int matiereId = -1; // -1 = ajout, sinon modification

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ajout_matiere);
        Ui.insets(findViewById(R.id.root));
        helper = new Helper(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        tilNom = findViewById(R.id.tilNom);
        tilCoefficient = findViewById(R.id.tilCoefficient);
        tilDate = findViewById(R.id.tilDate);
        etNom = findViewById(R.id.etNom);
        etEnseignant = findViewById(R.id.etEnseignant);
        etEmail = findViewById(R.id.etEmail);
        etCoefficient = findViewById(R.id.etCoefficient);
        etDateExamen = findViewById(R.id.etDateExamen);
        View btnEnregistrer = findViewById(R.id.btnEnregistrer);

        etDateExamen.setOnClickListener(v -> choisirDate());
        tilDate.setEndIconOnClickListener(v -> choisirDate());

        matiereId = getIntent().getIntExtra("matiere_id", -1);
        if (matiereId != -1) {
            Matiere m = helper.getOneMatiere(matiereId);
            if (m == null) {
                finish();
                return;
            }
            toolbar.setTitle(R.string.titre_modifier);
            etNom.setText(m.getNom());
            etEnseignant.setText(m.getEnseignant());
            etEmail.setText(m.getEmailEnseignant());
            etCoefficient.setText(String.valueOf(m.getCoefficient()));
            etDateExamen.setText(m.getDateExamen());
        } else {
            toolbar.setTitle(R.string.titre_ajouter);
        }

        btnEnregistrer.setOnClickListener(v -> enregistrer());
    }

    /** Sélecteur de date : remplit le champ au format yyyy-MM-dd. */
    private void choisirDate() {
        LocalDate base;
        try {
            base = LocalDate.parse(etDateExamen.getText().toString().trim());
        } catch (Exception e) {
            base = LocalDate.now();
        }
        new DatePickerDialog(this, (view, y, m, d) -> {
            etDateExamen.setText(LocalDate.of(y, m + 1, d).toString());
            tilDate.setError(null);
        }, base.getYear(), base.getMonthValue() - 1, base.getDayOfMonth()).show();
    }

    private void enregistrer() {
        String nom = etNom.getText().toString().trim();
        String coefTxt = etCoefficient.getText().toString().trim().replace(',', '.');
        String date = etDateExamen.getText().toString().trim();

        tilNom.setError(null);
        tilCoefficient.setError(null);
        tilDate.setError(null);

        // RG7 : validation de la saisie (erreur rouge sous le champ concerné)
        if (nom.isEmpty()) {
            tilNom.setError(getString(R.string.erreur_nom));
            return;
        }
        double coef;
        try {
            coef = Double.parseDouble(coefTxt);
        } catch (NumberFormatException e) {
            coef = 0;
        }
        if (coef <= 0) {
            tilCoefficient.setError(getString(R.string.erreur_coefficient));
            return;
        }
        try {
            LocalDate.parse(date); // yyyy-MM-dd
        } catch (Exception e) {
            tilDate.setError(getString(R.string.erreur_date));
            return;
        }

        Matiere m = new Matiere(matiereId, nom,
                etEnseignant.getText().toString().trim(),
                etEmail.getText().toString().trim(), coef, date);
        if (matiereId == -1) helper.insertMatiere(m);
        else helper.updateMatiere(m);

        Ui.haptic(etNom, true);
        setResult(RESULT_OK); // MainActivity affiche le Snackbar de confirmation
        finish();
    }
}
