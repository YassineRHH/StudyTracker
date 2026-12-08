package com.example.studytracker.controller;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CursorAdapter;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studytracker.R;
import com.example.studytracker.db.Helper;
import com.example.studytracker.model.Chapitre;
import com.example.studytracker.model.Matiere;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class DetailMatiere extends AppCompatActivity {

    private int matiereId;
    private Helper helper;
    private TextView txtInfos;
    private MaterialToolbar toolbar;
    private TextInputLayout tilNouveauChapitre;
    private TextInputEditText etNouveauChapitre;
    private ChapitreAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        matiereId = getIntent().getIntExtra("matiere_id", -1);
        if (matiereId == -1) { // refuse de s'ouvrir sans id
            finish();
            return;
        }
        setContentView(R.layout.activity_detail_matiere);
        Ui.insets(findViewById(R.id.root));
        helper = new Helper(this);

        toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        txtInfos = findViewById(R.id.txtInfos);
        ListView lvChapitres = findViewById(R.id.lvChapitres);
        tilNouveauChapitre = findViewById(R.id.tilNouveauChapitre);
        etNouveauChapitre = findViewById(R.id.etNouveauChapitre);
        Button btnAjouterChapitre = findViewById(R.id.btnAjouterChapitre);
        Button btnModifier = findViewById(R.id.btnModifier);
        Button btnSupprimer = findViewById(R.id.btnSupprimer);
        Button btnPartager = findViewById(R.id.btnPartager);
        Button btnMail = findViewById(R.id.btnMail);

        adapter = new ChapitreAdapter(this, helper.getChapitresByMatiere(matiereId));
        lvChapitres.setAdapter(adapter);
        lvChapitres.setEmptyView(findViewById(R.id.txtAucunChapitre));

        // Clic : cocher / décocher un chapitre
        lvChapitres.setOnItemClickListener((parent, view, position, id) -> {
            Cursor c = (Cursor) adapter.getItem(position);
            boolean termine = c.getInt(c.getColumnIndexOrThrow("termine")) == 1;
            helper.setChapitreTermine((int) id, !termine);
            rafraichir();
        });

        // Clic long : supprimer un chapitre
        lvChapitres.setOnItemLongClickListener((parent, view, position, id) -> {
            new MaterialAlertDialogBuilder(this)
                    .setMessage(R.string.confirm_suppr_chapitre)
                    .setPositiveButton(android.R.string.ok, (d, w) -> {
                        helper.deleteChapitre((int) id);
                        rafraichir();
                        Snackbar.make(findViewById(R.id.root), R.string.chapitre_supprime,
                                Snackbar.LENGTH_SHORT).show();
                    })
                    .setNegativeButton(android.R.string.cancel, null)
                    .show();
            return true;
        });

        btnAjouterChapitre.setOnClickListener(v -> {
            String titre = etNouveauChapitre.getText() == null
                    ? "" : etNouveauChapitre.getText().toString().trim();
            if (titre.isEmpty()) {
                tilNouveauChapitre.setError(getString(R.string.erreur_titre));
                return;
            }
            tilNouveauChapitre.setError(null);
            helper.insertChapitre(new Chapitre(0, matiereId, titre, false));
            etNouveauChapitre.setText("");
            Ui.haptic(v, true);
            rafraichir();
            Snackbar.make(findViewById(R.id.root), R.string.chapitre_ajoute,
                    Snackbar.LENGTH_SHORT).show();
        });

        btnModifier.setOnClickListener(v -> {
            Intent i = new Intent(this, AjoutMatiere.class);
            i.putExtra("matiere_id", matiereId);
            startActivity(i);
        });

        // RG6 : confirmation avant suppression
        btnSupprimer.setOnClickListener(v -> new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.supprimer)
                .setMessage(R.string.confirm_suppr_matiere)
                .setPositiveButton(android.R.string.ok, (d, w) -> {
                    helper.deleteMatiere(matiereId);
                    finish();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show());

        btnPartager.setOnClickListener(v -> partager());
        btnMail.setOnClickListener(v -> ecrireAEnseignant());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (helper != null) rafraichir();
    }

    private void rafraichir() {
        Matiere m = helper.getOneMatiere(matiereId);
        if (m == null) {
            finish();
            return;
        }
        toolbar.setTitle(m.getNom());
        double progression = helper.getProgression(matiereId);
        ((ProgressBar) findViewById(R.id.progressDetail)).setProgress((int) Math.round(progression));
        int jours = Helper.joursEntre(m.getDateExamen());
        String joursTxt = jours < 0 ? getString(R.string.examen_passe)
                : getString(R.string.jours_restants_fmt, jours);
        txtInfos.setText(getString(R.string.infos_fmt, m.getNom(), m.getEnseignant(),
                m.getEmailEnseignant(), m.getCoefficient(), m.getDateExamen(),
                Math.round(progression), joursTxt));
        adapter.changeCursor(helper.getChapitresByMatiere(matiereId));
    }

    /** Intent implicite ACTION_SEND. Ex. : "Réseaux : 60 % terminé, examen dans 12 jours." */
    private void partager() {
        Matiere m = helper.getOneMatiere(matiereId);
        if (m == null) return;
        long progression = Math.round(helper.getProgression(matiereId));
        int jours = Helper.joursEntre(m.getDateExamen());
        String texte = m.getNom() + " : " + progression + " % terminé, "
                + (jours < 0 ? "examen passé." : "examen dans " + jours + " jours.");

        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("text/plain");
        i.putExtra(Intent.EXTRA_TEXT, texte);
        try {
            startActivity(Intent.createChooser(i, getString(R.string.partager)));
        } catch (ActivityNotFoundException e) {
            Snackbar.make(findViewById(R.id.root), R.string.aucune_app, Snackbar.LENGTH_SHORT).show();
        }
    }

    /** Intent implicite ACTION_SENDTO (mailto:). */
    private void ecrireAEnseignant() {
        Matiere m = helper.getOneMatiere(matiereId);
        if (m == null) return;
        String email = m.getEmailEnseignant();
        if (email == null || email.trim().isEmpty()) {
            Snackbar.make(findViewById(R.id.root), R.string.pas_email, Snackbar.LENGTH_SHORT).show();
            return;
        }
        Intent i = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + email.trim()));
        i.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.sujet_mail, m.getNom()));
        try {
            startActivity(i);
        } catch (ActivityNotFoundException e) {
            Snackbar.make(findViewById(R.id.root), R.string.aucune_app, Snackbar.LENGTH_SHORT).show();
        }
    }

    /** Adapter des chapitres : CheckBox + titre. */
    private static class ChapitreAdapter extends CursorAdapter {
        private final LayoutInflater inflater;

        ChapitreAdapter(Context context, Cursor c) {
            super(context, c, 0);
            inflater = LayoutInflater.from(context);
        }

        @Override
        public View newView(Context context, Cursor cursor, ViewGroup parent) {
            return inflater.inflate(R.layout.item_chapitre, parent, false);
        }

        @Override
        public void bindView(View view, Context context, Cursor cursor) {
            CheckBox cb = view.findViewById(R.id.cbTermine);
            TextView txt = view.findViewById(R.id.txtTitreChapitre);
            boolean fait = cursor.getInt(cursor.getColumnIndexOrThrow("termine")) == 1;
            cb.setChecked(fait);
            txt.setText(cursor.getString(cursor.getColumnIndexOrThrow("titre")));
            txt.setAlpha(fait ? 0.5f : 1f);
            txt.setPaintFlags(fait
                    ? txt.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG
                    : txt.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
        }
    }
}
