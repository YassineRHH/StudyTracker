package com.example.studytracker.controller;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studytracker.R;
import com.example.studytracker.db.Helper;
import com.example.studytracker.model.Matiere;

import java.util.ArrayList;
import java.util.List;

public class ARevoir extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_a_revoir);
        Ui.insets(findViewById(R.id.root));

        Helper helper = new Helper(this);
        TextView txtTitre = findViewById(R.id.txtTitre);
        ListView lvPriorites = findViewById(R.id.lvPriorites);
        Button btnLancer = findViewById(R.id.btnLancerMinuteur);

        List<Matiere> top = helper.getPrioritaires(3);
        if (top.isEmpty()) {
            txtTitre.setText(R.string.rien_a_reviser);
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
