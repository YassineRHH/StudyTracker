package com.example.studytracker.controller;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studytracker.R;
import com.example.studytracker.db.Helper;
import com.example.studytracker.model.Matiere;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class ARevoir extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_a_revoir);
        Ui.insets(findViewById(R.id.root));

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        Helper helper = new Helper(this);
        ListView lvPriorites = findViewById(R.id.lvPriorites);
        MaterialButton btnLancer = findViewById(R.id.btnLancerMinuteur);

        // État vide : message + illustration, bouton désactivé
        lvPriorites.setEmptyView(findViewById(R.id.layoutVide));

        List<Matiere> top = helper.getPrioritaires(3);
        if (top.isEmpty()) {
            btnLancer.setEnabled(false);
            return;
        }

        List<String> lignes = new ArrayList<>();
        int rang = 1;
        for (Matiere m : top) {
            lignes.add(getString(R.string.priorite_fmt, rang++, m.getNom(),
                    Math.round(helper.getProgression(m.getId())),
                    Helper.joursEntre(m.getDateExamen())));
        }

        lvPriorites.setChoiceMode(ListView.CHOICE_MODE_SINGLE);
        lvPriorites.setAdapter(new ArrayAdapter<>(this,
                R.layout.item_priorite, lignes));
        lvPriorites.setItemChecked(0, true);

        btnLancer.setOnClickListener(v -> {
            int pos = Math.max(lvPriorites.getCheckedItemPosition(), 0);
            Intent i = new Intent(this, Minuteur.class);
            i.putExtra("matiere_id", top.get(pos).getId());
            startActivity(i);
        });
    }
}
