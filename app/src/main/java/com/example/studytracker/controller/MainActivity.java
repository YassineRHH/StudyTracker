package com.example.studytracker.controller;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.example.studytracker.R;
import com.example.studytracker.db.Helper;

public class MainActivity extends AppCompatActivity {

    public static final String PREFS = "prefs_study_tracker";

    private Helper helper;
    private SharedPreferences prefs;
    private MatiereAdapter adapter;
    private TextView txtPrenom;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        AppCompatDelegate.setDefaultNightMode(prefs.getBoolean("theme_sombre", false)
                ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
        setContentView(R.layout.activity_main);
        Ui.insets(findViewById(R.id.root));

        helper = new Helper(this);
        txtPrenom = findViewById(R.id.txtPrenom);
        ListView lvMatieres = findViewById(R.id.lvMatieres);
        Button btnAjouter = findViewById(R.id.btnAjouter);
        Button btnARevoir = findViewById(R.id.btnARevoir);
        Button btnStats = findViewById(R.id.btnStats);

        adapter = new MatiereAdapter(this, helper.getAllMatieres(), helper);
        lvMatieres.setAdapter(adapter);
        lvMatieres.setEmptyView(findViewById(R.id.txtVide));

        // Intent explicite : liste -> détail, avec l'id en extra
        lvMatieres.setOnItemClickListener((parent, view, position, id) -> {
            Intent i = new Intent(this, DetailMatiere.class);
            i.putExtra("matiere_id", (int) id);
            startActivity(i);
        });

        btnAjouter.setOnClickListener(v -> startActivity(new Intent(this, AjoutMatiere.class)));
        btnARevoir.setOnClickListener(v -> startActivity(new Intent(this, ARevoir.class)));
        btnStats.setOnClickListener(v -> startActivity(new Intent(this, Statistiques.class)));
        txtPrenom.setOnClickListener(v -> afficherReglages());

        if (!prefs.contains("prenom")) afficherReglages();
    }

    @Override
    protected void onResume() {
        super.onResume();
        adapter.changeCursor(helper.getAllMatieres());
        majAccueil();
    }

    private void majAccueil() {
        String prenom = prefs.getString("prenom", "");
        txtPrenom.setText(prenom.isEmpty()
                ? getString(R.string.bonjour)
                : getString(R.string.bonjour_prenom, prenom));
    }

    private void afficherReglages() {
        int p = (int) (16 * getResources().getDisplayMetrics().density);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(p, p, p, 0);

        EditText etPrenom = new EditText(this);
        etPrenom.setHint(R.string.hint_prenom);
        etPrenom.setText(prefs.getString("prenom", ""));

        EditText etObjectif = new EditText(this);
        etObjectif.setHint(R.string.hint_objectif);
        etObjectif.setInputType(InputType.TYPE_CLASS_NUMBER);
        etObjectif.setText(String.valueOf(prefs.getInt("objectif_heures_semaine", 10)));

        CheckBox cbSombre = new CheckBox(this);
        cbSombre.setText(R.string.theme_sombre);
        cbSombre.setChecked(prefs.getBoolean("theme_sombre", false));

        box.addView(etPrenom);
        box.addView(etObjectif);
        box.addView(cbSombre);

        new AlertDialog.Builder(this)
                .setTitle(R.string.reglages)
                .setView(box)
                .setPositiveButton(android.R.string.ok, (d, w) -> {
                    int objectif = 10;
                    try {
                        objectif = Integer.parseInt(etObjectif.getText().toString().trim());
                    } catch (NumberFormatException ignored) { }
                    prefs.edit()
                            .putString("prenom", etPrenom.getText().toString().trim())
                            .putInt("objectif_heures_semaine", objectif)
                            .putBoolean("theme_sombre", cbSombre.isChecked())
                            .apply();
                    majAccueil();
                    AppCompatDelegate.setDefaultNightMode(cbSombre.isChecked()
                            ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }
}
