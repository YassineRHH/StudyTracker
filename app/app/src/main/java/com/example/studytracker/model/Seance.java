package com.example.studytracker.model;

public class Seance {
    private int id;
    private int matiereId;
    private int dureeMin;
    private String date;

    public Seance() { }

    public Seance(int id, int matiereId, int dureeMin, String date) {
        this.id = id;
        this.matiereId = matiereId;
        this.dureeMin = dureeMin;
        this.date = date;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getMatiereId() { return matiereId; }
    public void setMatiereId(int matiereId) { this.matiereId = matiereId; }
    public int getDureeMin() { return dureeMin; }
    public void setDureeMin(int dureeMin) { this.dureeMin = dureeMin; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
}
