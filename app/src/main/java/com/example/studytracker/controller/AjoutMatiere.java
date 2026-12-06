package com.example.studytracker.controller;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studytracker.R;
import com.example.studytracker.db.Helper;
import com.example.studytracker.model.Matiere;

import java.time.LocalDate;

public class AjoutMatiere extends AppCompatActivity {

    private EditText etNom, etEnseignant, etEmail, etCoefficient, etDateExamen;
    private Helper helper;
    private int matiereId = -1; // -1 = ajout, sinon modification

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ajout_matiere);
        Ui.insets(findViewById(R.id.root));
        helper = new Helper(this);

        etNom = findViewById(R.id.etNom);
        etEnseignant = findViewById(R.id.etEnseignant);
        etEmail = findViewById(R.id.etEmail);
        etCoefficient = findViewById(R.id.etCoefficient);
        etDateExamen = findViewById(R.id.etDateExamen);
        Button btnEnregistrer = findViewById(R.id.btnEnregistrer);
        etDateExamen.setOnClickListener(v -> choisirDate());

        matiereId = getIntent().getIntExtra("matiere_id", -1);
        if (matiereId != -1) {
            Matiere m = helper.getOneMatiere(matiereId);
            if (m == null) {
                finish();
                return;
            }
            setTitle(R.string.titre_modifier);
            ((TextView) findViewById(R.id.txtEntete)).setText(R.string.titre_modifier);
            etNom.setText(m.getNom());
            etEnseignant.setText(m.getEnseignant());
            etEmail.setText(m.getEmailEnseignant());
            etCoefficient.setText(String.valueOf(m.getCoefficient()));
            etDateExamen.setText(m.getDateExamen());
        } else {
            setTitle(R.string.titre_ajouter);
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
            etDateExamen.setError(null);
        }, base.getYear(), base.getMonthValue() - 1, base.getDayOfMonth()).show();
    }

    private void enregistrer() {
        String nom = etNom.getText().toString().trim();
        String coefTxt = etCoefficient.getText().toString().trim().replace(',', '.');
        String date = etDateExamen.getText().toString().trim();

        // RG7 : validation de la saisie
        if (nom.isEmpty()) {
            etNom.setError(getString(R.string.erreur_nom));
            return;
        }
        double coef;
        try {
            coef = Double.parseDouble(coefTxt);
        } catch (NumberFormatException e) {
            coef = 0;
        }
        if (coef <= 0) {
            etCoefficient.setError(getString(R.string.erreur_coefficient));
            return;
        }
        try {
            LocalDate.parse(date); // yyyy-MM-dd
        } catch (Exception e) {
            etDateExamen.setError(getString(R.string.erreur_date));
            return;
        }

        Matiere m = new Matiere(matiereId, nom,
                etEnseignant.getText().toString().trim(),
                etEmail.getText().toString().trim(), coef, date);
        if (matiereId == -1) helper.insertMatiere(m);
        else helper.updateMatiere(m);

        Toast.makeText(this, R.string.enregistre, Toast.LENGTH_SHORT).show();
        finish();
    }
}
