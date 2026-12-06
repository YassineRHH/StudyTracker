package com.example.studytracker.model;

public class Chapitre {
    private int id;
    private int matiereId;
    private String titre;
    private boolean termine;

    public Chapitre() { }

    public Chapitre(int id, int matiereId, String titre, boolean termine) {
        this.id = id;
        this.matiereId = matiereId;
        this.titre = titre;
        this.termine = termine;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getMatiereId() { return matiereId; }
    public void setMatiereId(int matiereId) { this.matiereId = matiereId; }
    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }
    public boolean isTermine() { return termine; }
    public void setTermine(boolean termine) { this.termine = termine; }
}
