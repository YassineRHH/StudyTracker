package com.example.studytracker.controller;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studytracker.R;
import com.example.studytracker.db.Helper;
import com.example.studytracker.model.Matiere;

import java.util.ArrayList;
import java.util.List;

/** Adapter RecyclerView : carte avec initiale, progression en % et couleur d'alerte (RG1, RG2, RG3). */
public class MatiereAdapter extends RecyclerView.Adapter<MatiereAdapter.ViewHolder> {

    public interface OnMatiereClickListener {
        void onMatiereClick(Matiere matiere);
    }

    private final Helper helper;
    private final OnMatiereClickListener listener;
    private final List<Matiere> items = new ArrayList<>();

    public MatiereAdapter(Helper helper, OnMatiereClickListener listener) {
        this.helper = helper;
        this.listener = listener;
    }

    /** Remplace tout le contenu de la liste. */
    public void submit(List<Matiere> nouvelles) {
        items.clear();
        items.addAll(nouvelles);
        notifyDataSetChanged();
    }

    public Matiere getItem(int position) {
        return items.get(position);
    }

    public void removeAt(int position) {
        items.remove(position);
        notifyItemRemoved(position);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_matiere, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        final Matiere m = items.get(position);
        Context context = h.itemView.getContext();

        String nom = m.getNom() == null ? "" : m.getNom();
        h.tvInitial.setText(nom.isEmpty() ? "?" : nom.substring(0, 1).toUpperCase());
        h.txtNom.setText(nom);

        String coef = formatCoef(m.getCoefficient());
        String ens = m.getEnseignant() == null ? "" : m.getEnseignant().trim();
        h.txtSousTitre.setText(ens.isEmpty()
                ? context.getString(R.string.sous_titre_coef_fmt, coef)
                : context.getString(R.string.sous_titre_matiere_fmt, ens, coef));

        // RG1 : progression
        double progression = helper.getProgression(m.getId());
        h.progressMatiere.setProgress((int) Math.round(progression));
        h.txtProgression.setText(context.getString(R.string.progression_fmt, Math.round(progression)));

        // RG2 + RG3 : jours restants et couleur d'alerte
        int jours = Helper.joursEntre(m.getDateExamen());
        int couleur;
        if (jours < 0) {
            h.txtJours.setText(R.string.examen_passe);
            couleur = R.color.neutral;
        } else {
            h.txtJours.setText(context.getString(R.string.jours_restants_fmt, jours));
            if (jours > 14) couleur = R.color.success;
            else if (jours >= 7) couleur = R.color.warning;
            else couleur = R.color.danger;
        }
        int c = ContextCompat.getColor(context, couleur);
        h.txtJours.setTextColor(c);
        h.txtJours.setBackgroundTintList(ColorStateList.valueOf(ColorUtils.setAlphaComponent(c, 38)));
        h.progressMatiere.setProgressTintList(ColorStateList.valueOf(c));

        h.itemView.setOnClickListener(v -> listener.onMatiereClick(m));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    /** 2.0 -> "2", 1.5 -> "1.5". */
    private static String formatCoef(double coef) {
        return coef == Math.rint(coef) ? String.valueOf((long) coef) : String.valueOf(coef);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvInitial, txtNom, txtSousTitre, txtJours, txtProgression;
        final ProgressBar progressMatiere;

        ViewHolder(View itemView) {
            super(itemView);
            tvInitial = itemView.findViewById(R.id.tvInitial);
            txtNom = itemView.findViewById(R.id.txtNomMatiere);
            txtSousTitre = itemView.findViewById(R.id.txtSousTitre);
            txtJours = itemView.findViewById(R.id.txtJours);
            txtProgression = itemView.findViewById(R.id.txtProgression);
            progressMatiere = itemView.findViewById(R.id.progressMatiere);
        }
    }
}
