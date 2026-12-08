package com.example.studytracker.controller;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studytracker.R;
import com.example.studytracker.db.Helper;
import com.example.studytracker.model.Matiere;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.snackbar.BaseTransientBottomBar;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    public static final String PREFS = "prefs_study_tracker";

    private Helper helper;
    private SharedPreferences prefs;
    private MatiereAdapter adapter;
    private TextView txtPrenom;
    private View rootLayout;
    private LinearLayout layoutEmpty;
    private TextView tvEmptyTitle, tvEmptySub;
    private TextInputEditText etSearch;
    private ExtendedFloatingActionButton fabAdd;

    /** Matières glissées pour suppression, en attente de la fin du Snackbar « Annuler ». */
    private final Set<Integer> pendingDelete = new HashSet<>();

    /** Retour de l'écran d'ajout : confirmation par Snackbar. */
    private final ActivityResultLauncher<Intent> ajoutLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK) {
                    Snackbar.make(rootLayout, R.string.enregistre, Snackbar.LENGTH_SHORT)
                            .setAnchorView(fabAdd).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        AppCompatDelegate.setDefaultNightMode(prefs.getBoolean("theme_sombre", false)
                ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
        setContentView(R.layout.activity_main);
        rootLayout = findViewById(R.id.root);
        Ui.insets(rootLayout);

        helper = new Helper(this);
        txtPrenom = findViewById(R.id.txtPrenom);
        layoutEmpty = findViewById(R.id.layoutEmpty);
        tvEmptyTitle = findViewById(R.id.tvEmptyTitle);
        tvEmptySub = findViewById(R.id.tvEmptySub);
        etSearch = findViewById(R.id.etSearch);
        fabAdd = findViewById(R.id.btnAjouter);
        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        View btnARevoir = findViewById(R.id.btnARevoir);
        View btnStats = findViewById(R.id.btnStats);

        // Barre d'outils : menu Réglages
        toolbar.inflateMenu(R.menu.menu_main);
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_reglages) {
                afficherReglages();
                return true;
            }
            return false;
        });

        // RecyclerView + intent explicite liste -> détail
        adapter = new MatiereAdapter(helper, matiere -> {
            Intent i = new Intent(this, DetailMatiere.class);
            i.putExtra("matiere_id", matiere.getId());
            startActivity(i);
        });
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // UX 1 : le bouton flottant se réduit quand on défile vers le bas
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView rv, int dx, int dy) {
                if (dy > 10 && fabAdd.isExtended()) fabAdd.shrink();
                else if (dy < -10 && !fabAdd.isExtended()) fabAdd.extend();
            }
        });

        // UX 2 : glisser à gauche pour supprimer + Snackbar « Annuler »
        setupSwipeToDelete(recyclerView);

        // UX 3 : filtrage en temps réel
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                reload();
            }
            @Override public void afterTextChanged(Editable s) { }
        });

        fabAdd.setOnClickListener(v -> ajoutLauncher.launch(new Intent(this, AjoutMatiere.class)));
        btnARevoir.setOnClickListener(v -> startActivity(new Intent(this, ARevoir.class)));
        btnStats.setOnClickListener(v -> startActivity(new Intent(this, Statistiques.class)));
        txtPrenom.setOnClickListener(v -> afficherReglages());

        if (!prefs.contains("prenom")) afficherReglages();
    }

    @Override
    protected void onResume() {
        super.onResume();
        reload();
        majAccueil();
    }

    /** Recharge la liste depuis SQLite en appliquant la recherche en cours. */
    private void reload() {
        String q = etSearch.getText() == null ? "" : etSearch.getText().toString().trim();
        List<Matiere> liste = helper.searchMatieres(q);
        liste.removeIf(m -> pendingDelete.contains(m.getId()));
        adapter.submit(liste);
        refreshEmptyState();
    }

    private void refreshEmptyState() {
        boolean vide = adapter.getItemCount() == 0;
        layoutEmpty.setVisibility(vide ? View.VISIBLE : View.GONE);
        if (!vide) return;
        boolean recherche = etSearch.getText() != null && etSearch.getText().toString().trim().length() > 0;
        tvEmptyTitle.setText(recherche ? R.string.aucun_resultat : R.string.vide_titre);
        tvEmptySub.setText(recherche ? R.string.aucun_resultat_sous_titre : R.string.vide_sous_titre);
    }

    private void majAccueil() {
        String prenom = prefs.getString("prenom", "");
        txtPrenom.setText(prenom.isEmpty()
                ? getString(R.string.bonjour)
                : getString(R.string.bonjour_prenom, prenom));
    }

    // ===================== SUPPRESSION PAR GLISSEMENT =====================

    private void setupSwipeToDelete(RecyclerView recyclerView) {
        final float density = getResources().getDisplayMetrics().density;
        final float rayon = 16 * density;
        final int tailleIcone = (int) (24 * density);
        final int margeIcone = (int) (24 * density);
        final Paint fond = new Paint(Paint.ANTI_ALIAS_FLAG);
        fond.setColor(ContextCompat.getColor(this, R.color.danger));
        final Drawable icone = ContextCompat.getDrawable(this, R.drawable.ic_delete);

        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            @Override
            public boolean onMove(@NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder vh,
                                  @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int pos = viewHolder.getBindingAdapterPosition();
                if (pos == RecyclerView.NO_POSITION) return;
                supprimerAvecAnnulation(adapter.getItem(pos), pos, viewHolder.itemView);
            }

            @Override
            public void onChildDraw(@NonNull Canvas c, @NonNull RecyclerView rv,
                                    @NonNull RecyclerView.ViewHolder vh,
                                    float dX, float dY, int actionState, boolean isCurrentlyActive) {
                View v = vh.itemView;
                if (dX < 0) {
                    c.drawRoundRect(new RectF(v.getRight() + dX, v.getTop(), v.getRight(), v.getBottom()),
                            rayon, rayon, fond);
                    if (icone != null && -dX > tailleIcone + 2 * margeIcone) {
                        int top = v.getTop() + (v.getHeight() - tailleIcone) / 2;
                        int right = v.getRight() - margeIcone;
                        icone.setBounds(right - tailleIcone, top, right, top + tailleIcone);
                        icone.draw(c);
                    }
                }
                super.onChildDraw(c, rv, vh, dX, dY, actionState, isCurrentlyActive);
            }
        }).attachToRecyclerView(recyclerView);
    }

    /**
     * La carte disparaît tout de suite ; la suppression en base (cascade RG6 : chapitres + séances)
     * n'a lieu que si le Snackbar se ferme sans que l'utilisateur ait appuyé sur « Annuler ».
     */
    private void supprimerAvecAnnulation(Matiere matiere, int position, View itemView) {
        final int id = matiere.getId();
        pendingDelete.add(id);
        adapter.removeAt(position);
        refreshEmptyState();
        Ui.haptic(itemView, false);

        Snackbar.make(rootLayout, getString(R.string.matiere_supprimee, matiere.getNom()),
                        Snackbar.LENGTH_LONG)
                .setAnchorView(fabAdd)
                .setAction(R.string.annuler, v -> {
                    pendingDelete.remove(id);
                    reload();
                })
                .addCallback(new BaseTransientBottomBar.BaseCallback<Snackbar>() {
                    @Override
                    public void onDismissed(Snackbar sb, int event) {
                        if (event != DISMISS_EVENT_ACTION && pendingDelete.remove(id)) {
                            helper.deleteMatiere(id);
                        }
                    }
                })
                .show();
    }

    // ===================== RÉGLAGES (SharedPreferences) =====================

    private void afficherReglages() {
        View form = LayoutInflater.from(this).inflate(R.layout.dialog_reglages, null);
        TextInputEditText etPrenom = form.findViewById(R.id.etPrenom);
        TextInputLayout tilObjectif = form.findViewById(R.id.tilObjectif);
        TextInputEditText etObjectif = form.findViewById(R.id.etObjectif);
        MaterialSwitch swSombre = form.findViewById(R.id.swSombre);

        etPrenom.setText(prefs.getString("prenom", ""));
        etObjectif.setText(String.valueOf(prefs.getInt("objectif_heures_semaine", 10)));
        swSombre.setChecked(prefs.getBoolean("theme_sombre", false));

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.reglages)
                .setView(form)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(android.R.string.ok, null) // clic géré ci-dessous : validation sans fermer
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(btn -> {
            int objectif;
            try {
                objectif = Integer.parseInt(etObjectif.getText() == null ? "" : etObjectif.getText().toString().trim());
            } catch (NumberFormatException e) {
                objectif = 0;
            }
            if (objectif <= 0) {
                tilObjectif.setError(getString(R.string.erreur_objectif));
                return;
            }
            tilObjectif.setError(null);

            boolean sombre = swSombre.isChecked();
            prefs.edit()
                    .putString("prenom", etPrenom.getText() == null ? "" : etPrenom.getText().toString().trim())
                    .putInt("objectif_heures_semaine", objectif)
                    .putBoolean("theme_sombre", sombre)
                    .apply();
            majAccueil();
            dialog.dismiss();
            // En dernier : change le thème et recrée l'activité si nécessaire
            AppCompatDelegate.setDefaultNightMode(sombre
                    ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
        }));
        dialog.show();
    }
}
