package com.example.studytracker.model;

public class Matiere {
    private int id;
    private String nom;
    private String enseignant;
    private String emailEnseignant;
    private double coefficient;
    private String dateExamen;

    public Matiere() { }

    public Matiere(int id, String nom, String enseignant, String emailEnseignant,
                   double coefficient, String dateExamen) {
        this.id = id;
        this.nom = nom;
        this.enseignant = enseignant;
        this.emailEnseignant = emailEnseignant;
        this.coefficient = coefficient;
        this.dateExamen = dateExamen;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getEnseignant() { return enseignant; }
    public void setEnseignant(String enseignant) { this.enseignant = enseignant; }
    public String getEmailEnseignant() { return emailEnseignant; }
    public void setEmailEnseignant(String emailEnseignant) { this.emailEnseignant = emailEnseignant; }
    public double getCoefficient() { return coefficient; }
    public void setCoefficient(double coefficient) { this.coefficient = coefficient; }
    public String getDateExamen() { return dateExamen; }
    public void setDateExamen(String dateExamen) { this.dateExamen = dateExamen; }
}
